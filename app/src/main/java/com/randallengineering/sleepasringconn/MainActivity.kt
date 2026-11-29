package com.randallengineering.sleepasringconn

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.randallengineering.sleepasringconn.ble.BleConnectionManager
import com.randallengineering.sleepasringconn.data.SleepDetectionPreferences
import com.randallengineering.sleepasringconn.service.RingSyncService
import com.randallengineering.sleepasringconn.ui.components.ExpressiveFloatingNavBar
import com.randallengineering.sleepasringconn.ui.components.NavTabItem
import com.randallengineering.sleepasringconn.ui.screens.AlarmsScreen
import com.randallengineering.sleepasringconn.ui.screens.DiagnosticsScreen
import com.randallengineering.sleepasringconn.ui.screens.InsightsScreen
import com.randallengineering.sleepasringconn.ui.screens.RingHubScreen
import com.randallengineering.sleepasringconn.ui.screens.SleepHomeScreen
import com.randallengineering.sleepasringconn.ui.theme.SleepAsRingConnTheme

enum class AppTab(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    Sleep("Sleep", Icons.Outlined.Bedtime, Icons.Rounded.Bedtime),
    Alarms("Alarms", Icons.Outlined.Alarm, Icons.Rounded.Alarm),
    Insights("Insights", Icons.Outlined.Insights, Icons.Rounded.Insights),
    Ring("Ring", Icons.Outlined.Watch, Icons.Rounded.Watch)
}

class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        checkAndStartService()
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        requestRequiredPermissions()

        setContent {
            SleepAsRingConnTheme {
                val context = LocalContext.current
                var currentTab by remember { mutableStateOf(AppTab.Sleep) }
                var showDiagnostics by remember { mutableStateOf(false) }
                var pendingSleepSessionStartMillis by remember { mutableStateOf<Long?>(null) }

                LaunchedEffect(Unit) {
                    SleepDetectionPreferences.refreshManualStart(context)
                }
                val manualStart by SleepDetectionPreferences.manualStart.collectAsState()
                val isConnected by BleConnectionManager.isConnected.collectAsState()

                BackHandler(enabled = showDiagnostics) {
                    showDiagnostics = false
                }

                val navItems = remember(manualStart, isConnected) {
                    AppTab.entries.map { tab ->
                        val badge = when (tab) {
                            AppTab.Sleep -> if (manualStart != null) "REC" else null
                            AppTab.Ring -> if (isConnected) "ON" else null
                            else -> null
                        }
                        NavTabItem(
                            label = tab.label,
                            icon = tab.icon,
                            selectedIcon = tab.selectedIcon,
                            badgeText = badge
                        )
                    }
                }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { _ ->
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
                        val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()

                        AnimatedContent(
                            targetState = if (showDiagnostics) null else currentTab,
                            transitionSpec = {
                                (fadeIn(animationSpec = effectsSpec) +
                                    scaleIn(initialScale = 0.97f, animationSpec = spatialSpec))
                                    .togetherWith(
                                        fadeOut(animationSpec = effectsSpec) +
                                            scaleOut(targetScale = 0.98f, animationSpec = spatialSpec)
                                    )
                            },
                            label = "main_tab_transition"
                        ) { targetTab ->
                            if (targetTab == null) {
                                DiagnosticsScreen(
                                    onBack = { showDiagnostics = false }
                                )
                            } else {
                                when (targetTab) {
                                    AppTab.Sleep -> SleepHomeScreen(
                                        initialSelectedSessionStartMillis = pendingSleepSessionStartMillis,
                                        onConsumeSelectedSession = { pendingSleepSessionStartMillis = null },
                                        onOpenAlarms = { currentTab = AppTab.Alarms },
                                        onOpenInsights = { currentTab = AppTab.Insights },
                                        onOpenRingHub = { currentTab = AppTab.Ring }
                                    )

                                    AppTab.Alarms -> AlarmsScreen()

                                    AppTab.Insights -> InsightsScreen(
                                        onOpenSessionInSleepTab = { startMs ->
                                            pendingSleepSessionStartMillis = startMs
                                            currentTab = AppTab.Sleep
                                        }
                                    )

                                    AppTab.Ring -> RingHubScreen(
                                        onOpenDiagnostics = { showDiagnostics = true }
                                    )
                                }
                            }
                        }

                        if (!showDiagnostics) {
                            ExpressiveFloatingNavBar(
                                items = navItems,
                                selectedIndex = currentTab.ordinal,
                                onSelect = { index ->
                                    currentTab = AppTab.entries[index]
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                            )
                        }
                    }
                }
            }
        }
    }

    private fun requestRequiredPermissions() {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
        } else {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val needed = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        } else {
            checkAndStartService()
        }
    }

    private fun checkAndStartService() {
        val hasBtPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        if (hasBtPermission) {
            RingSyncService.startService(this)
        }
    }
}
