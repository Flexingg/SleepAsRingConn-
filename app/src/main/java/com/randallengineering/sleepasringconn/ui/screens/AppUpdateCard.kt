package com.randallengineering.sleepasringconn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.randallengineering.sleepasringconn.ui.components.ExpressiveMorphingLoader
import com.randallengineering.sleepasringconn.ui.components.ExpressiveShapeIconBadge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveTonalCard
import com.randallengineering.sleepasringconn.ui.components.ExpressiveWavyProgress
import com.randallengineering.sleepasringconn.ui.theme.LocalSemanticColors
import com.randallengineering.sleepasringconn.update.AppUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

private sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val latestTitle: String?) : UpdateUiState
    data class Available(val release: AppUpdater.Release) : UpdateUiState
    data class Downloading(val release: AppUpdater.Release, val progress: Float) : UpdateUiState
    data class ReadyToInstall(val release: AppUpdater.Release, val apk: File) : UpdateUiState
    data class Error(val message: String, val release: AppUpdater.Release?) : UpdateUiState
}

private object AppUpdateCheckCache {
    var lastCheckedMillis: Long = 0L
    var cachedState: UpdateUiState? = null
    const val TTL_MS = 30 * 60_000L
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppUpdateCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sem = LocalSemanticColors.current
    var state by remember { mutableStateOf<UpdateUiState>(UpdateUiState.Idle) }
    var awaitingInstallPermission by remember { mutableStateOf(false) }
    val installedName = remember { AppUpdater.installedVersionName(context) }
    val installedCode = remember { AppUpdater.installedVersionCode(context) }

    fun check(force: Boolean = false) {
        val now = System.currentTimeMillis()
        val cached = AppUpdateCheckCache.cachedState
        if (!force && cached != null && (now - AppUpdateCheckCache.lastCheckedMillis) < AppUpdateCheckCache.TTL_MS) {
            state = cached
            return
        }
        state = UpdateUiState.Checking
        scope.launch {
            val nextState = when (val r = AppUpdater.check(context)) {
                is AppUpdater.CheckResult.UpdateAvailable -> UpdateUiState.Available(r.release)
                is AppUpdater.CheckResult.UpToDate -> UpdateUiState.UpToDate(r.release?.title)
                is AppUpdater.CheckResult.Failed -> UpdateUiState.Error(r.message, null)
            }
            AppUpdateCheckCache.lastCheckedMillis = System.currentTimeMillis()
            AppUpdateCheckCache.cachedState = nextState
            state = nextState
        }
    }

    fun install(release: AppUpdater.Release, apk: File) {
        if (AppUpdater.canInstall(context)) {
            AppUpdater.launchInstaller(context, apk)
        } else {
            // The user grants "Install unknown apps" in Settings; we continue on resume.
            awaitingInstallPermission = true
            AppUpdater.openInstallPermissionSettings(context)
        }
        state = UpdateUiState.ReadyToInstall(release, apk)
    }

    fun downloadAndInstall(release: AppUpdater.Release) {
        state = UpdateUiState.Downloading(release, 0f)
        scope.launch {
            state = try {
                val apk = AppUpdater.download(context, release) { p ->
                    scope.launch(Dispatchers.Main) {
                        state = UpdateUiState.Downloading(release, p)
                    }
                }
                install(release, apk)
                UpdateUiState.ReadyToInstall(release, apk)
            } catch (e: Exception) {
                UpdateUiState.Error(e.message ?: "Download failed", release)
            }
        }
    }

    LaunchedEffect(Unit) { check(force = false) }

    // Coming back from the "Install unknown apps" screen: continue the install if now allowed.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val s = state
            if (event == Lifecycle.Event.ON_RESUME && awaitingInstallPermission &&
                s is UpdateUiState.ReadyToInstall && AppUpdater.canInstall(context) && s.apk.exists()
            ) {
                awaitingInstallPermission = false
                AppUpdater.launchInstaller(context, s.apk)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = Icons.Rounded.SystemUpdate,
                    contentDescription = "App Updates",
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    polygon = MaterialShapes.Cookie6Sided
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "App Updates",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Installed: v$installedName (build $installedCode)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalIconButton(
                    onClick = { check(force = true) },
                    enabled = state !is UpdateUiState.Checking && state !is UpdateUiState.Downloading
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Check for updates")
                }
            }

            when (val s = state) {
                UpdateUiState.Idle, UpdateUiState.Checking -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExpressiveMorphingLoader(
                        contained = false,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Checking GitHub for a newer release…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is UpdateUiState.UpToDate -> Text(
                    text = if (s.latestTitle != null) {
                        "You're up to date (latest: ${s.latestTitle})."
                    } else {
                        "No releases published yet."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (s.latestTitle != null) sem.steps else MaterialTheme.colorScheme.onSurfaceVariant
                )

                is UpdateUiState.Available -> {
                    Text(
                        text = "${s.release.title} is available.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    ReleaseNotes(s.release.notes)
                    Button(
                        onClick = { downloadAndInstall(s.release) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
                        Text("Download & install")
                    }
                }

                is UpdateUiState.Downloading -> {
                    Text(
                        text = "Downloading ${s.release.title}…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (s.progress >= 0f) {
                        ExpressiveWavyProgress(
                            progress = s.progress,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LinearWavyProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                is UpdateUiState.ReadyToInstall -> {
                    Text(
                        text = if (AppUpdater.canInstall(context)) {
                            "Downloaded. Confirm the install in the system prompt."
                        } else {
                            "Allow \"Install unknown apps\" for RingConn Sleep, then tap Install."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { install(s.release, s.apk) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.InstallMobile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(Modifier.size(8.dp))
                        Text("Install ${s.release.title}")
                    }
                }

                is UpdateUiState.Error -> {
                    Text(
                        text = "Update failed: ${s.message}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (s.release != null) {
                            OutlinedButton(
                                onClick = { downloadAndInstall(s.release) },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Retry")
                            }
                        }
                        TextButton(onClick = { AppUpdater.openReleasesPage(context) }) {
                            Text("Open releases page")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReleaseNotes(notes: String) {
    val trimmed = notes.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("**Full Changelog") }
    if (trimmed.isEmpty()) return
    Text(
        trimmed.take(8).joinToString("\n"),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
