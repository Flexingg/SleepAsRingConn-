@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class
)

package com.randallengineering.sleepasringconn.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.graphics.shapes.RoundedPolygon
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.randallengineering.sleepasringconn.analytics.SleepDetectionMode
import com.randallengineering.sleepasringconn.analytics.SleepDetectionSensitivity
import com.randallengineering.sleepasringconn.ble.BleConnectionManager
import com.randallengineering.sleepasringconn.ble.HrBroadcastManager
import com.randallengineering.sleepasringconn.data.AppDatabase
import com.randallengineering.sleepasringconn.data.SleepDetectionPreferences
import com.randallengineering.sleepasringconn.healthconnect.HealthConnectExporter
import com.randallengineering.sleepasringconn.healthconnect.HealthConnectManager
import com.randallengineering.sleepasringconn.healthconnect.HealthConnectSyncScheduler
import com.randallengineering.sleepasringconn.protocol.StepAccumulator
import com.randallengineering.sleepasringconn.sensor.MotionSensorManager
import com.randallengineering.sleepasringconn.service.HrBroadcastService
import com.randallengineering.sleepasringconn.ui.components.ExpressiveBounceEntrance
import com.randallengineering.sleepasringconn.ui.components.ExpressiveCircularWavyGauge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveHeroCard
import com.randallengineering.sleepasringconn.ui.components.ExpressiveMetricTile
import com.randallengineering.sleepasringconn.ui.components.ExpressiveMorphingLoader
import com.randallengineering.sleepasringconn.ui.components.ExpressiveSectionHeader
import com.randallengineering.sleepasringconn.ui.components.ExpressiveShapeIconBadge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveTonalCard
import com.randallengineering.sleepasringconn.ui.theme.HeartRateRed
import com.randallengineering.sleepasringconn.ui.theme.HrvViolet
import com.randallengineering.sleepasringconn.ui.theme.LocalSemanticColors
import com.randallengineering.sleepasringconn.ui.theme.RemSleepCyan
import com.randallengineering.sleepasringconn.ui.theme.Spo2Blue
import com.randallengineering.sleepasringconn.ui.theme.StepsGreen
import com.randallengineering.sleepasringconn.ui.theme.TempAmber
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class RingTelemetryMetric(
    val title: String,
    val unit: String,
    val icon: ImageVector,
    val color: Color,
    val polygon: RoundedPolygon
) {
    HEART_RATE("Heart Rate", "BPM", Icons.Rounded.Favorite, HeartRateRed, MaterialShapes.Heart),
    HRV("HRV (RMSSD)", "ms", Icons.Rounded.MonitorHeart, HrvViolet, MaterialShapes.Cookie6Sided),
    SPO2("Blood Oxygen", "%", Icons.Rounded.Air, Spo2Blue, MaterialShapes.Clover4Leaf),
    SKIN_TEMP("Skin Temp", "°C", Icons.Rounded.DeviceThermostat, TempAmber, MaterialShapes.Sunny),
    STEPS("Steps Today", "steps", Icons.AutoMirrored.Rounded.DirectionsWalk, StepsGreen, MaterialShapes.Cookie4Sided),
    MOTION("Ring Motion", "m/s²", Icons.Rounded.Speed, RemSleepCyan, MaterialShapes.Pill)
}

@Composable
private fun RingTelemetryMetric.semanticAccent(): Color {
    val sem = LocalSemanticColors.current
    return when (this) {
        RingTelemetryMetric.HEART_RATE -> sem.heartRate
        RingTelemetryMetric.HRV -> sem.hrv
        RingTelemetryMetric.SPO2 -> sem.spo2
        RingTelemetryMetric.SKIN_TEMP -> sem.temp
        RingTelemetryMetric.STEPS -> sem.steps
        RingTelemetryMetric.MOTION -> sem.remSleep
    }
}

private fun currentDayStartMillis(): Long =
    Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

private data class RingTelemetrySample(val timestamp: Long, val value: Float)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RingHubScreen(
    onOpenDiagnostics: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }

    val isConnected by BleConnectionManager.isConnected.collectAsState()
    val connectionState by BleConnectionManager.connectionState.collectAsState()
    val deviceStatus by BleConnectionManager.latestDeviceStatus.collectAsState()
    val liveHr by BleConnectionManager.liveHeartRate.collectAsState()
    val liveSpo2 by BleConnectionManager.liveSpo2.collectAsState()
    val liveHrv by BleConnectionManager.liveHrv.collectAsState()
    val isLiveMonitoring by BleConnectionManager.isLiveMonitoring.collectAsState()
    val isSyncing by BleConnectionManager.isSyncing.collectAsState()
    val isRingLedOn by BleConnectionManager.isRingLedOn.collectAsState()
    val discoveredDevices by BleConnectionManager.discoveredDevices.collectAsState()

    val isBroadcasting by HrBroadcastManager.isBroadcasting.collectAsState()
    val broadcastStatus by HrBroadcastManager.statusMessage.collectAsState()
    val connectedReceiver by HrBroadcastManager.connectedDeviceName.collectAsState()
    val broadcastBpm by HrBroadcastManager.lastBroadcastBpm.collectAsState()

    val sem = LocalSemanticColors.current
    var dayStartMillis by remember { mutableLongStateOf(currentDayStartMillis()) }
    val todayStatusLogs by remember(dayStartMillis) {
        database.deviceStatusDao().getStatusLogsSinceFlow(dayStartMillis)
    }.collectAsState(initial = emptyList())
    val todaySteps: Int? = if (todayStatusLogs.isEmpty()) null else StepAccumulator.total(todayStatusLogs)
    val latestTodaySteps by rememberUpdatedState(todaySteps)

    val motionSensorManager = remember { MotionSensorManager.getInstance(context) }
    val rawAccel by motionSensorManager.rawAcceleration.collectAsState()
    val currentMagnitude by motionSensorManager.currentMagnitude.collectAsState()
    val last10sMaxAccel by motionSensorManager.last10sMaxAcceleration.collectAsState()

    var showDeviceSheet by remember { mutableStateOf(false) }
    var selectedModalMetric by remember { mutableStateOf<RingTelemetryMetric?>(null) }

    // Health Connect state
    val healthConnectManager = remember { HealthConnectManager(context) }
    var hasHCPermissions by remember { mutableStateOf(false) }
    var unsyncedCount by remember { mutableIntStateOf(0) }
    var isSyncingToHC by remember { mutableStateOf(false) }
    var isAutoSync by remember { mutableStateOf(HealthConnectSyncScheduler.isAutoSyncEnabled(context)) }
    var syncInterval by remember { mutableIntStateOf(HealthConnectSyncScheduler.getSyncIntervalMinutes(context)) }
    var lastSyncTime by remember { mutableLongStateOf(HealthConnectSyncScheduler.getLastSyncMillis(context)) }
    var lastStatus by remember { mutableStateOf(HealthConnectSyncScheduler.getLastSyncStatus(context)) }

    // MotionSensorManager lifecycle
    DisposableEffect(Unit) {
        motionSensorManager.start()
        onDispose {
            motionSensorManager.stop()
        }
    }

    // Auto-sync ring history when connected and idle
    LaunchedEffect(isConnected) {
        if (isConnected && !BleConnectionManager.isSyncing.value) {
            BleConnectionManager.syncHistory()
        }
    }

    // Refresh unsynced count when ring sync completes
    LaunchedEffect(isSyncing) {
        if (!isSyncing) {
            unsyncedCount = withContext(Dispatchers.IO) {
                database.epochDao().getUnsyncedEpochs().size
            }
        }
    }

    // Lifecycle-aware live monitoring & resume refreshes
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> BleConnectionManager.startLiveMonitoring(hrMode = true, owner = "ring_hub")
                Lifecycle.Event.ON_RESUME -> {
                    val freshDayStart = currentDayStartMillis()
                    if (freshDayStart != dayStartMillis) {
                        dayStartMillis = freshDayStart
                    }
                    scope.launch {
                        hasHCPermissions = healthConnectManager.hasAllPermissions()
                        unsyncedCount = withContext(Dispatchers.IO) {
                            database.epochDao().getUnsyncedEpochs().size
                        }
                    }
                }
                Lifecycle.Event.ON_STOP -> BleConnectionManager.stopLiveMonitoring(owner = "ring_hub")
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            BleConnectionManager.stopLiveMonitoring(owner = "ring_hub")
        }
    }

    // 60-second rolling buffers
    val hrHistory = remember { mutableStateListOf<RingTelemetrySample>() }
    val hrvHistory = remember { mutableStateListOf<RingTelemetrySample>() }
    val spo2History = remember { mutableStateListOf<RingTelemetrySample>() }
    val tempHistory = remember { mutableStateListOf<RingTelemetrySample>() }
    val stepsHistory = remember { mutableStateListOf<RingTelemetrySample>() }
    val motionHistory = remember { mutableStateListOf<RingTelemetrySample>() }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            val now = System.currentTimeMillis()
            val cutoff = now - 60_000L

            liveHr?.let { hrHistory.add(RingTelemetrySample(now, it.toFloat())) }
            liveHrv?.let { hrvHistory.add(RingTelemetrySample(now, it.toFloat())) }
            liveSpo2?.let { spo2History.add(RingTelemetrySample(now, it.toFloat())) }
            deviceStatus?.skinTemperature?.celsius?.let { tempHistory.add(RingTelemetrySample(now, it.toFloat())) }
            latestTodaySteps?.let { stepsHistory.add(RingTelemetrySample(now, it.toFloat())) }
            motionHistory.add(RingTelemetrySample(now, currentMagnitude))

            hrHistory.removeAll { it.timestamp < cutoff }
            hrvHistory.removeAll { it.timestamp < cutoff }
            spo2History.removeAll { it.timestamp < cutoff }
            tempHistory.removeAll { it.timestamp < cutoff }
            stepsHistory.removeAll { it.timestamp < cutoff }
            motionHistory.removeAll { it.timestamp < cutoff }
        }
    }

    val hcPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { _ ->
        scope.launch {
            hasHCPermissions = healthConnectManager.hasAllPermissions()
        }
    }

    LaunchedEffect(Unit) {
        hasHCPermissions = healthConnectManager.hasAllPermissions()
        unsyncedCount = withContext(Dispatchers.IO) {
            database.epochDao().getUnsyncedEpochs().size
        }
    }

    val bottomNavPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 104.dp

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomNavPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ring & Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "RingConn Gen 2 · Health Connect · Sensors",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(12.dp))

                if (!isConnected) {
                    FilledTonalButton(
                        onClick = {
                            BleConnectionManager.startScan()
                            showDeviceSheet = true
                        },
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.BluetoothSearching,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Connect")
                    }
                } else {
                    OutlinedButton(
                        onClick = { BleConnectionManager.disconnect() },
                        shape = CircleShape
                    ) {
                        Text("Disconnect")
                    }
                }
            }
        }

        // 2. Hero Ring Status & Battery Card
        item {
            ExpressiveBounceEntrance(delayMillis = 30) {
                val batteryPct = deviceStatus?.batteryPercent ?: if (isConnected) 100 else 0
                val gaugeColor = when {
                    !isConnected -> MaterialTheme.colorScheme.outline
                    batteryPct > 20 -> sem.battery
                    else -> sem.sunriseCoral
                }
                val badgeColor = if (isConnected) sem.steps else sem.sunriseCoral

                ExpressiveHeroCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExpressiveCircularWavyGauge(
                                progress = if (isConnected && deviceStatus != null) batteryPct / 100f else if (isConnected) 1f else 0f,
                                color = gaugeColor,
                                size = 108.dp
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (isConnected && deviceStatus != null) {
                                        Text(
                                            text = "${deviceStatus!!.batteryPercent}%",
                                            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (deviceStatus!!.isOnCharger) "Charging" else "Battery",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isConnected) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
                                            contentDescription = null,
                                            tint = if (isConnected) sem.steps else sem.sunriseCoral,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Text(
                                            text = if (isConnected) "Active" else "Offline",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = badgeColor.copy(alpha = 0.18f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(badgeColor)
                                        )
                                        Text(
                                            text = if (isConnected) "Smart Ring Connected" else "Not Connected",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeColor
                                        )
                                    }
                                }

                                Text(
                                    text = connectionState,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    deviceStatus?.batteryVoltageMv?.let { mv ->
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = "${mv} mV",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }

                                    deviceStatus?.caseBattery?.let { case ->
                                        Surface(
                                            shape = CircleShape,
                                            color = sem.temp.copy(alpha = 0.16f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.BatteryChargingFull,
                                                    contentDescription = null,
                                                    tint = sem.temp,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = "Case ${case.percent}%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = sem.temp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Action Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = { BleConnectionManager.syncHistory(force = true) },
                                enabled = isConnected && !isSyncing,
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                if (isSyncing) {
                                    ExpressiveMorphingLoader(
                                        contained = false,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Sync,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isSyncing) "Syncing" else "Sync Now",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isRingLedOn) {
                                FilledTonalButton(
                                    modifier = Modifier.weight(1f),
                                    onClick = { BleConnectionManager.toggleFindRingLed(false) },
                                    enabled = isConnected,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Highlight,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("LED On", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            } else {
                                OutlinedButton(
                                    modifier = Modifier.weight(1f),
                                    onClick = { BleConnectionManager.toggleFindRingLed(true) },
                                    enabled = isConnected,
                                    shape = RoundedCornerShape(18.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Highlight,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Light LED", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            OutlinedButton(
                                modifier = Modifier.weight(1f),
                                onClick = onOpenDiagnostics,
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Terminal,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Console", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // 3. Live Telemetry Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveSectionHeader(
                    title = "Live Telemetry",
                    subtitle = "Tap any card for 60s live graph",
                    modifier = Modifier.weight(1f)
                )
                if (isLiveMonitoring) {
                    val pulseTransition = rememberInfiniteTransition(label = "streaming_pulse")
                    val pulseAlpha by pulseTransition.animateFloat(
                        initialValue = 0.4f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(900),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "streaming_dot_alpha"
                    )
                    Surface(
                        shape = CircleShape,
                        color = sem.steps.copy(alpha = 0.18f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(sem.steps.copy(alpha = pulseAlpha))
                            )
                            Text(
                                text = "Streaming",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = sem.steps
                            )
                        }
                    }
                }
            }
        }

        // 2x3 Expressive Live Telemetry Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveMetricTile(
                    title = RingTelemetryMetric.HEART_RATE.title,
                    value = liveHr?.toString() ?: "--",
                    subtitle = RingTelemetryMetric.HEART_RATE.unit,
                    icon = RingTelemetryMetric.HEART_RATE.icon,
                    accentColor = RingTelemetryMetric.HEART_RATE.semanticAccent(),
                    polygon = RingTelemetryMetric.HEART_RATE.polygon,
                    onClick = { selectedModalMetric = RingTelemetryMetric.HEART_RATE },
                    modifier = Modifier.weight(1f)
                )
                ExpressiveMetricTile(
                    title = RingTelemetryMetric.HRV.title,
                    value = liveHrv?.toString() ?: "--",
                    subtitle = RingTelemetryMetric.HRV.unit,
                    icon = RingTelemetryMetric.HRV.icon,
                    accentColor = RingTelemetryMetric.HRV.semanticAccent(),
                    polygon = RingTelemetryMetric.HRV.polygon,
                    onClick = { selectedModalMetric = RingTelemetryMetric.HRV },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveMetricTile(
                    title = RingTelemetryMetric.SPO2.title,
                    value = liveSpo2?.toString() ?: "--",
                    subtitle = RingTelemetryMetric.SPO2.unit,
                    icon = RingTelemetryMetric.SPO2.icon,
                    accentColor = RingTelemetryMetric.SPO2.semanticAccent(),
                    polygon = RingTelemetryMetric.SPO2.polygon,
                    onClick = { selectedModalMetric = RingTelemetryMetric.SPO2 },
                    modifier = Modifier.weight(1f)
                )
                ExpressiveMetricTile(
                    title = RingTelemetryMetric.SKIN_TEMP.title,
                    value = deviceStatus?.skinTemperature?.let { "%.1f".format(it.celsius) } ?: "--",
                    subtitle = RingTelemetryMetric.SKIN_TEMP.unit,
                    icon = RingTelemetryMetric.SKIN_TEMP.icon,
                    accentColor = RingTelemetryMetric.SKIN_TEMP.semanticAccent(),
                    polygon = RingTelemetryMetric.SKIN_TEMP.polygon,
                    onClick = { selectedModalMetric = RingTelemetryMetric.SKIN_TEMP },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveMetricTile(
                    title = RingTelemetryMetric.STEPS.title,
                    value = todaySteps?.toString() ?: "--",
                    subtitle = RingTelemetryMetric.STEPS.unit,
                    icon = RingTelemetryMetric.STEPS.icon,
                    accentColor = RingTelemetryMetric.STEPS.semanticAccent(),
                    polygon = RingTelemetryMetric.STEPS.polygon,
                    onClick = { selectedModalMetric = RingTelemetryMetric.STEPS },
                    modifier = Modifier.weight(1f)
                )
                ExpressiveMetricTile(
                    title = RingTelemetryMetric.MOTION.title,
                    value = "%.2f".format(currentMagnitude),
                    subtitle = RingTelemetryMetric.MOTION.unit,
                    icon = RingTelemetryMetric.MOTION.icon,
                    accentColor = RingTelemetryMetric.MOTION.semanticAccent(),
                    polygon = RingTelemetryMetric.MOTION.polygon,
                    onClick = { selectedModalMetric = RingTelemetryMetric.MOTION },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Google Health Connect Card
        item {
            val intervals = remember {
                listOf(
                    15 to "15m",
                    30 to "30m",
                    60 to "1h",
                    180 to "3h",
                    360 to "6h",
                    720 to "12h",
                    1440 to "24h"
                )
            }

            ExpressiveTonalCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Rounded.HealthAndSafety,
                            contentDescription = "Google Health Connect",
                            tint = sem.steps,
                            containerColor = sem.steps.copy(alpha = 0.16f),
                            polygon = MaterialShapes.Cookie6Sided
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Google Health Connect",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (hasHCPermissions) "Connected & Authorized" else "Permissions required",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasHCPermissions) sem.steps else MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Text(
                        text = "Exports Heart Rate, HRV (RMSSD), SpO2, Skin Temp, Respiratory Rate, and Sleep Stages into Google Health Connect entirely on-device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!hasHCPermissions) {
                        Button(
                            onClick = { hcPermissionLauncher.launch(healthConnectManager.requiredPermissions) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text("Grant Health Connect Permissions")
                        }
                    } else {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Background Auto-Sync",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = if (isAutoSync) "Runs periodically in background via WorkManager" else "Disabled (Manual export only)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isAutoSync,
                                onCheckedChange = { enabled ->
                                    isAutoSync = enabled
                                    HealthConnectSyncScheduler.setAutoSyncEnabled(context, enabled)
                                }
                            )
                        }

                        if (isAutoSync) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Sync Interval",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(intervals) { (mins, label) ->
                                        FilterChip(
                                            selected = syncInterval == mins,
                                            onClick = {
                                                syncInterval = mins
                                                HealthConnectSyncScheduler.setSyncIntervalMinutes(context, mins)
                                            },
                                            label = { Text(label) },
                                            shape = CircleShape
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Last Sync",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val timeStr = if (lastSyncTime > 0) {
                                        SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(lastSyncTime))
                                    } else {
                                        "Never"
                                    }
                                    Text(
                                        text = timeStr,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = lastStatus,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                FilledTonalButton(
                                    onClick = {
                                        scope.launch {
                                            isSyncingToHC = true
                                            val (remaining, syncTime, message) = withContext(Dispatchers.IO) {
                                                var error: String? = null
                                                val total = try {
                                                    HealthConnectExporter.exportAll(context, healthConnectManager).total
                                                } catch (e: Exception) {
                                                    error = e.message ?: e.javaClass.simpleName
                                                    0
                                                }
                                                val msg = error?.let { "Sync error: $it" } ?: "Exported $total records"
                                                HealthConnectSyncScheduler.recordSyncResult(context, msg, total)
                                                Triple(
                                                    database.epochDao().getUnsyncedEpochs().size,
                                                    System.currentTimeMillis(),
                                                    msg
                                                )
                                            }
                                            unsyncedCount = remaining
                                            lastSyncTime = syncTime
                                            lastStatus = message
                                            isSyncingToHC = false
                                        }
                                    },
                                    enabled = !isSyncingToHC,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    if (isSyncingToHC) {
                                        ExpressiveMorphingLoader(
                                            contained = false,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text("Sync Now ($unsyncedCount)")
                                }
                            }
                        }

                        HealthConnectSleepTools(healthConnectManager)
                    }
                }
            }
        }

        // 5. Sleep Detection Settings Card
        item {
            var mode by remember { mutableStateOf(SleepDetectionPreferences.getMode(context)) }
            var sensitivity by remember { mutableStateOf(SleepDetectionPreferences.getSensitivity(context)) }
            var expanded by remember { mutableStateOf(false) }

            ExpressiveTonalCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { expanded = !expanded },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Rounded.Tune,
                            contentDescription = "Sleep Detection Settings",
                            tint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            polygon = MaterialShapes.Cookie4Sided
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sleep Detection",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (mode == SleepDetectionMode.MANUAL) mode.label else "${mode.label} · ${sensitivity.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { expanded = !expanded }) {
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (expanded) "Collapse" else "Expand"
                            )
                        }
                    }

                    AnimatedVisibility(visible = expanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            Text(
                                text = "Detection Mode",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            SleepDetectionMode.entries.forEach { option ->
                                DetectionOptionRow(
                                    selected = mode == option,
                                    title = option.label,
                                    description = option.description,
                                    onClick = {
                                        mode = option
                                        SleepDetectionPreferences.setMode(context, option)
                                    }
                                )
                            }

                            if (mode != SleepDetectionMode.MANUAL) {
                                Text(
                                    text = "Sensitivity",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                SleepDetectionSensitivity.entries.forEach { option ->
                                    DetectionOptionRow(
                                        selected = sensitivity == option,
                                        title = option.label,
                                        description = option.description,
                                        onClick = {
                                            sensitivity = option
                                            SleepDetectionPreferences.setSensitivity(context, option)
                                        }
                                    )
                                }
                            }

                            Text(
                                text = if (mode == SleepDetectionMode.MANUAL) {
                                    "Use Start Sleep or Add Session on the Sleep tab to record sessions manually."
                                } else {
                                    "Updating these preferences re-evaluates your ring sleep history and updates Health Connect on the next sync."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 6. Peloton & Fitness HR Broadcast Card
        item {
            ExpressiveTonalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = if (isBroadcasting) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ExpressiveShapeIconBadge(
                                icon = Icons.AutoMirrored.Rounded.DirectionsBike,
                                contentDescription = "Peloton & Fitness HR Broadcast",
                                tint = sem.heartRate,
                                containerColor = sem.heartRate.copy(alpha = 0.16f),
                                polygon = MaterialShapes.Pill
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Peloton & Fitness HR Broadcast",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (isBroadcasting) broadcastStatus else "Standard BLE HRS (0x180D)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isBroadcasting) sem.heartRate else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isBroadcasting,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    val needsBtPerms = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                                    val hasConnect = !needsBtPerms || ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.BLUETOOTH_CONNECT
                                    ) == PackageManager.PERMISSION_GRANTED
                                    val hasAdvertise = !needsBtPerms || ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.BLUETOOTH_ADVERTISE
                                    ) == PackageManager.PERMISSION_GRANTED

                                    if (!hasConnect || !hasAdvertise) {
                                        Toast.makeText(
                                            context,
                                            "Bluetooth Nearby Devices permission is required to broadcast heart rate",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    } else {
                                        HrBroadcastService.start(context)
                                    }
                                } else {
                                    HrBroadcastService.stop(context)
                                }
                            }
                        )
                    }

                    if (isBroadcasting) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (connectedReceiver != null) "Connected Receiver" else "Broadcasting As",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = connectedReceiver ?: "RingConn HR Broadcast",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = sem.heartRate.copy(alpha = 0.18f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            tint = sem.heartRate,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = broadcastBpm?.let { "$it BPM" } ?: "-- BPM",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = sem.heartRate
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "How to pair with Peloton / Fitness Equipment:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("1. Turn on the broadcast switch above.", style = MaterialTheme.typography.bodySmall)
                        Text("2. On Peloton: Tap Settings (top-right) → 'Heart Rate Monitor'.", style = MaterialTheme.typography.bodySmall)
                        Text("3. Look for 'RingConn HR Broadcast' in the list and tap 'Connect'.", style = MaterialTheme.typography.bodySmall)
                        Text("4. Your live ring heart rate will appear in your workout HUD and Strive score!", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // 7. App Updates
        item {
            AppUpdateCard()
        }

        // 8. BLE Protocol Console Entry Card
        item {
            ExpressiveTonalCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenDiagnostics
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Rounded.Terminal,
                            contentDescription = "BLE Protocol Console",
                            tint = MaterialTheme.colorScheme.secondary,
                            containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                            polygon = MaterialShapes.Cookie9Sided
                        )
                        Column {
                            Text(
                                text = "BLE Protocol Console",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Inspect raw GATT packets & send debug commands",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "Open",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }

    // Nearby Bluetooth Devices ModalBottomSheet
    if (showDeviceSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                BleConnectionManager.stopScan()
                showDeviceSheet = false
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nearby Devices",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { BleConnectionManager.startScan() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Rescan")
                    }
                }

                if (discoveredDevices.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ExpressiveMorphingLoader(contained = true)
                            Text(
                                text = "Searching for RingConn Gen 2...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(discoveredDevices) { device ->
                            val name = device.name ?: "Unknown Device"
                            val isRingConn = name.contains("RingConn", ignoreCase = true)

                            if (isRingConn) {
                                OutlinedCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            BleConnectionManager.stopScan()
                                            BleConnectionManager.connect(device)
                                            showDeviceSheet = false
                                        },
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.outlinedCardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                    ),
                                    border = BorderStroke(
                                        width = 1.5.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            ExpressiveShapeIconBadge(
                                                icon = Icons.Rounded.Watch,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                polygon = MaterialShapes.Cookie6Sided,
                                                size = 42.dp,
                                                iconSize = 22.dp
                                            )
                                            Column {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = name,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.primary
                                                    ) {
                                                        Text(
                                                            text = "RingConn",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onPrimary,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = device.address,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Spacer(Modifier.width(8.dp))

                                        Button(
                                            onClick = {
                                                BleConnectionManager.stopScan()
                                                BleConnectionManager.connect(device)
                                                showDeviceSheet = false
                                            },
                                            shape = CircleShape
                                        ) {
                                            Text("Connect")
                                        }
                                    }
                                }
                            } else {
                                ListItem(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            BleConnectionManager.stopScan()
                                            BleConnectionManager.connect(device)
                                            showDeviceSheet = false
                                        },
                                    headlineContent = { Text(name, fontWeight = FontWeight.Medium) },
                                    supportingContent = { Text(device.address) },
                                    leadingContent = { Icon(Icons.Rounded.Bluetooth, contentDescription = null) },
                                    trailingContent = {
                                        OutlinedButton(
                                            onClick = {
                                                BleConnectionManager.stopScan()
                                                BleConnectionManager.connect(device)
                                                showDeviceSheet = false
                                            },
                                            shape = CircleShape
                                        ) {
                                            Text("Pair")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 60-Second Live Telemetry ModalBottomSheet
    val activeMetric = selectedModalMetric
    if (activeMetric != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedModalMetric = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            RingTelemetryModalContent(
                metric = activeMetric,
                samples = when (activeMetric) {
                    RingTelemetryMetric.HEART_RATE -> hrHistory
                    RingTelemetryMetric.HRV -> hrvHistory
                    RingTelemetryMetric.SPO2 -> spo2History
                    RingTelemetryMetric.SKIN_TEMP -> tempHistory
                    RingTelemetryMetric.STEPS -> stepsHistory
                    RingTelemetryMetric.MOTION -> motionHistory
                },
                currentValue = when (activeMetric) {
                    RingTelemetryMetric.HEART_RATE -> liveHr?.toString() ?: "--"
                    RingTelemetryMetric.HRV -> liveHrv?.toString() ?: "--"
                    RingTelemetryMetric.SPO2 -> liveSpo2?.toString() ?: "--"
                    RingTelemetryMetric.SKIN_TEMP -> deviceStatus?.skinTemperature?.let { "%.1f".format(it.celsius) } ?: "--"
                    RingTelemetryMetric.STEPS -> todaySteps?.toString() ?: "--"
                    RingTelemetryMetric.MOTION -> "%.2f".format(currentMagnitude)
                },
                currentMagnitude = currentMagnitude,
                isConnected = isConnected,
                rawAccel = rawAccel,
                peak10s = last10sMaxAccel,
                onClose = { selectedModalMetric = null }
            )
        }
    }
}

@Composable
private fun DetectionOptionRow(
    selected: Boolean,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun formatRingMetricVal(metric: RingTelemetryMetric, value: Float): String = when (metric) {
    RingTelemetryMetric.HEART_RATE, RingTelemetryMetric.HRV, RingTelemetryMetric.STEPS -> value.toInt().toString()
    RingTelemetryMetric.SPO2 -> "%.0f".format(value)
    RingTelemetryMetric.SKIN_TEMP -> "%.1f".format(value)
    RingTelemetryMetric.MOTION -> "%.2f".format(value)
}

@Composable
private fun RingStatSummaryChip(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    unit: String,
    color: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                if (value != "--") {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RingTelemetryLineGraph(
    samples: List<RingTelemetrySample>,
    color: Color,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    Canvas(modifier = modifier) {
        if (samples.isEmpty()) return@Canvas
        val w = size.width
        val h = size.height

        val values = samples.map { it.value }
        var minV = values.minOrNull() ?: 0f
        var maxV = values.maxOrNull() ?: 1f
        if (maxV - minV < 0.001f) {
            maxV += 1f
            minV -= 1f
        }
        val range = maxV - minV

        drawLine(gridColor, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1f)
        drawLine(gridColor, Offset(0f, h * 0.50f), Offset(w, h * 0.50f), strokeWidth = 1f)
        drawLine(gridColor, Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 1f)

        val stepX = if (samples.size > 1) w / (samples.size - 1) else w
        val path = Path()
        val fillPath = Path()

        val firstNormY = 1f - ((samples[0].value - minV) / range).coerceIn(0f, 1f)
        val firstY = firstNormY * (h - 20.dp.toPx()) + 10.dp.toPx()
        path.moveTo(0f, firstY)
        fillPath.moveTo(0f, h)
        fillPath.lineTo(0f, firstY)

        for (i in 1 until samples.size) {
            val currX = i * stepX
            val normY = 1f - ((samples[i].value - minV) / range).coerceIn(0f, 1f)
            val currY = normY * (h - 20.dp.toPx()) + 10.dp.toPx()
            path.lineTo(currX, currY)
            fillPath.lineTo(currX, currY)
        }

        val lastX = (samples.size - 1) * stepX
        fillPath.lineTo(lastX, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(color.copy(alpha = 0.35f), Color.Transparent)
            )
        )

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )

        val latestNormY = 1f - ((samples.last().value - minV) / range).coerceIn(0f, 1f)
        val latestY = latestNormY * (h - 20.dp.toPx()) + 10.dp.toPx()
        val latestOffset = Offset(lastX, latestY)
        drawCircle(color.copy(alpha = 0.3f), radius = 8.dp.toPx(), center = latestOffset)
        drawCircle(color, radius = 4.dp.toPx(), center = latestOffset)
    }
}

@Composable
private fun RingLiveMotionVisualizer(
    magnitude: Float,
    x: Float,
    y: Float
) {
    val sem = LocalSemanticColors.current
    val history = remember { mutableStateListOf<Float>() }

    LaunchedEffect(magnitude) {
        history.add(magnitude)
        if (history.size > 60) {
            history.removeAt(0)
        }
    }

    val motionColor = when {
        magnitude < 0.05f -> sem.steps
        magnitude < 0.30f -> sem.temp
        else -> sem.heartRate
    }
    val reticleStrokeColor = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(motionColor)
                )
                Text(
                    text = "Live Ring Motion & Actigraphy Seismograph",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "%.2f m/s²".format(magnitude),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = motionColor
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    val gridColor = reticleStrokeColor.copy(alpha = 0.45f)
                    drawLine(gridColor, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1f)
                    drawLine(gridColor, Offset(0f, h * 0.50f), Offset(w, h * 0.50f), strokeWidth = 1f)
                    drawLine(gridColor, Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 1f)

                    if (history.size >= 2) {
                        val stepX = w / 59f
                        val path = Path()
                        val fillPath = Path()

                        val firstY = h - (history[0] / 2.0f).coerceIn(0f, 1f) * h
                        path.moveTo(0f, firstY)
                        fillPath.moveTo(0f, h)
                        fillPath.lineTo(0f, firstY)

                        for (i in 1 until history.size) {
                            val currX = i * stepX
                            val currY = h - (history[i] / 2.0f).coerceIn(0f, 1f) * h
                            path.lineTo(currX, currY)
                            fillPath.lineTo(currX, currY)
                        }

                        val lastX = (history.size - 1) * stepX
                        fillPath.lineTo(lastX, h)
                        fillPath.close()

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(motionColor.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )

                        drawPath(
                            path = path,
                            color = motionColor,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }

            // 3D Tilt Reticle
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                ) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = size.minDimension / 2

                    drawCircle(reticleStrokeColor.copy(alpha = 0.55f), radius = radius, center = center, style = Stroke(1.dp.toPx()))
                    drawCircle(reticleStrokeColor.copy(alpha = 0.35f), radius = radius * 0.5f, center = center, style = Stroke(1.dp.toPx()))

                    val normX = (x / 9.81f).coerceIn(-1f, 1f)
                    val normY = (y / 9.81f).coerceIn(-1f, 1f)
                    val bubbleOffset = Offset(
                        center.x + normX * (radius * 0.75f),
                        center.y - normY * (radius * 0.75f)
                    )

                    drawCircle(motionColor.copy(alpha = 0.3f), radius = 10.dp.toPx(), center = bubbleOffset)
                    drawCircle(motionColor, radius = 5.dp.toPx(), center = bubbleOffset)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RingTelemetryModalContent(
    metric: RingTelemetryMetric,
    samples: List<RingTelemetrySample>,
    currentValue: String,
    currentMagnitude: Float,
    isConnected: Boolean,
    rawAccel: Triple<Float, Float, Float>,
    peak10s: Float,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val sem = LocalSemanticColors.current
    val metricAccent = metric.semanticAccent()
    val values = samples.map { it.value }
    val minVal = values.minOrNull()
    val maxVal = values.maxOrNull()
    val avgVal = if (values.isNotEmpty()) values.average().toFloat() else null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = metric.icon,
                    contentDescription = metric.title,
                    tint = metricAccent,
                    containerColor = metricAccent.copy(alpha = 0.18f),
                    polygon = metric.polygon,
                    size = 44.dp,
                    iconSize = 22.dp
                )
                Column {
                    Text(
                        text = metric.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(sem.steps)
                        )
                        Text(
                            text = "Live Stream · Past 60 Seconds",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = currentValue,
                    style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = metric.unit,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            if (metric == RingTelemetryMetric.MOTION) {
                val (stageText, stageColor) = when {
                    peak10s < 0.05f -> "Still (Deep/REM)" to sem.steps
                    peak10s in 0.05f..0.30f -> "Light Motion" to sem.temp
                    else -> "Active (Awake)" to sem.heartRate
                }
                Surface(
                    color = stageColor.copy(alpha = 0.2f),
                    shape = CircleShape
                ) {
                    Text(
                        text = stageText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = stageColor
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RingStatSummaryChip(
                modifier = Modifier.weight(1f),
                label = "Current",
                value = currentValue,
                unit = metric.unit,
                color = metricAccent
            )
            RingStatSummaryChip(
                modifier = Modifier.weight(1f),
                label = "60s Min",
                value = minVal?.let { formatRingMetricVal(metric, it) } ?: "--",
                unit = metric.unit,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            RingStatSummaryChip(
                modifier = Modifier.weight(1f),
                label = "60s Avg",
                value = avgVal?.let { formatRingMetricVal(metric, it) } ?: "--",
                unit = metric.unit,
                color = MaterialTheme.colorScheme.primary
            )
            RingStatSummaryChip(
                modifier = Modifier.weight(1f),
                label = "60s Max",
                value = maxVal?.let { formatRingMetricVal(metric, it) } ?: "--",
                unit = metric.unit,
                color = sem.heartRate
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                if (samples.size < 2) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Accumulating live samples (${samples.size}/60s)...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    RingTelemetryLineGraph(
                        samples = samples,
                        color = metricAccent,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        if (metric == RingTelemetryMetric.SPO2) {
            FilledTonalButton(
                onClick = {
                    BleConnectionManager.launchSpo2Measurement()
                    Toast.makeText(context, "Measuring SpO2 on ring...", Toast.LENGTH_SHORT).show()
                },
                enabled = isConnected,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Air,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Measure SpO2 Now")
            }
        }

        if (metric == RingTelemetryMetric.MOTION) {
            RingLiveMotionVisualizer(
                magnitude = currentMagnitude,
                x = rawAccel.first,
                y = rawAccel.second
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = when (metric) {
                        RingTelemetryMetric.HEART_RATE -> "Streamed in real-time from the ring's PPG sensor for live monitoring and sleep analysis."
                        RingTelemetryMetric.HRV -> "Calculated RMSSD heart rate variability reflecting autonomic nervous system balance."
                        RingTelemetryMetric.SPO2 -> "Continuous blood oxygen saturation monitored via red and infrared photoplethysmography."
                        RingTelemetryMetric.SKIN_TEMP -> "High-precision ring thermistor reading finger temperature across sleep periods."
                        RingTelemetryMetric.STEPS -> "Cumulative steps recorded today by the ring's internal step counter."
                        RingTelemetryMetric.MOTION -> "Ring 3-axis accelerometer actigraphy with zero reliance on phone sensors."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
