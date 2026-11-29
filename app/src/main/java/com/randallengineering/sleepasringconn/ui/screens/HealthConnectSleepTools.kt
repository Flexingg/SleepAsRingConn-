package com.randallengineering.sleepasringconn.ui.screens

import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.randallengineering.sleepasringconn.healthconnect.HealthConnectExporter
import com.randallengineering.sleepasringconn.healthconnect.HealthConnectManager
import com.randallengineering.sleepasringconn.ui.components.ExpressiveMorphingLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Shows which apps wrote the sleep sessions Health Connect has for the last 30 days, and
 * offers a full rebuild of this app's sleep history there.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HealthConnectSleepTools(manager: HealthConnectManager) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sources by remember { mutableStateOf<List<Pair<String, Int>>?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var confirmRebuild by remember { mutableStateOf(false) }

    suspend fun loadSources() {
        sources = withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                manager.sleepSessionCountsBySource(now - HealthConnectExporter.SLEEP_WINDOW_MS, now)
                    .map { (pkg, n) -> appLabel(context, pkg) to n }
                    .sortedByDescending { it.second }
            } catch (e: Exception) {
                message = "Couldn't read Health Connect: ${e.message}"
                emptyList()
            }
        }
    }

    LaunchedEffect(Unit) { loadSources() }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Sleep in Health Connect (last 30 days)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            when (val list = sources) {
                null -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExpressiveMorphingLoader(
                        contained = false,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Reading…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                else -> if (list.isEmpty()) {
                    Text(
                        text = "No sleep sessions found.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        list.forEach { (name, n) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "• $name",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$n session${if (n == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    if (list.size > 1) {
                        Text(
                            text = "Other apps' sessions show up next to ours in Health Connect and in apps that read it. " +
                                "This app can only change its own; turn off sleep writing in the other app if nights look split.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { confirmRebuild = true },
                enabled = !busy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (busy) {
                    ExpressiveMorphingLoader(
                        contained = false,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Rebuilding…")
                } else {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Rebuild sleep history in Health Connect")
                }
            }

            message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (confirmRebuild) {
        AlertDialog(
            onDismissRequest = { confirmRebuild = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Rebuild sleep history?") },
            text = {
                Text(
                    "Deletes every sleep session this app has written to Health Connect and writes them again " +
                        "from the ring data stored on this phone, one session per night. Other apps' data isn't touched."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmRebuild = false
                    busy = true
                    message = null
                    scope.launch {
                        message = withContext(Dispatchers.IO) {
                            try {
                                val n = HealthConnectExporter.rebuildSleepHistory(context, manager)
                                "Rebuilt: wrote $n sleep sessions."
                            } catch (e: Exception) {
                                "Rebuild failed: ${e.message ?: e.javaClass.simpleName}"
                            }
                        }
                        loadSources()
                        busy = false
                    }
                }) { Text("Rebuild") }
            },
            dismissButton = { TextButton(onClick = { confirmRebuild = false }) { Text("Cancel") } }
        )
    }
}

private fun appLabel(context: android.content.Context, pkg: String): String =
    if (pkg == context.packageName) "RingConn Sleep (this app)" else try {
        val pm = context.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(pkg, PackageManager.GET_META_DATA)).toString()
    } catch (e: Exception) {
        pkg
    }
