@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.randallengineering.sleepasringconn.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AirlineSeatIndividualSuite
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.randallengineering.sleepasringconn.alarm.AlarmScheduleMode
import com.randallengineering.sleepasringconn.alarm.AlarmScheduler
import com.randallengineering.sleepasringconn.alarm.AlarmTimeCalculator
import com.randallengineering.sleepasringconn.analytics.SleepDetectionMode
import com.randallengineering.sleepasringconn.analytics.SleepDetectionSensitivity
import com.randallengineering.sleepasringconn.analytics.SleepInsightsEngine
import com.randallengineering.sleepasringconn.analytics.SleepSession
import com.randallengineering.sleepasringconn.analytics.SleepStage
import com.randallengineering.sleepasringconn.analytics.StagedEpoch
import com.randallengineering.sleepasringconn.ble.BleConnectionManager
import com.randallengineering.sleepasringconn.data.AppDatabase
import com.randallengineering.sleepasringconn.data.SleepDetectionPreferences
import com.randallengineering.sleepasringconn.data.SleepSessionManager
import com.randallengineering.sleepasringconn.data.SmartAlarmEntity
import com.randallengineering.sleepasringconn.protocol.DeviceStatus
import com.randallengineering.sleepasringconn.ui.components.ExpressiveBounceEntrance
import com.randallengineering.sleepasringconn.ui.components.ExpressiveCircularWavyGauge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveHeroCard
import com.randallengineering.sleepasringconn.ui.components.ExpressiveMetricTile
import com.randallengineering.sleepasringconn.ui.components.ExpressiveMorphingLoader
import com.randallengineering.sleepasringconn.ui.components.ExpressiveScoreBadge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveSectionHeader
import com.randallengineering.sleepasringconn.ui.components.ExpressiveShapeIconBadge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveStagePillBar
import com.randallengineering.sleepasringconn.ui.components.ExpressiveTonalCard
import com.randallengineering.sleepasringconn.ui.components.ExpressiveWavyProgress
import com.randallengineering.sleepasringconn.ui.theme.LocalSemanticColors
import com.randallengineering.sleepasringconn.ui.theme.SemanticColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class NextAlarmPreview(
    val alarm: SmartAlarmEntity,
    val triggerMillis: Long
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SleepHomeScreen(
    initialSelectedSessionStartMillis: Long? = null,
    onConsumeSelectedSession: () -> Unit = {},
    onOpenAlarms: () -> Unit = {},
    onOpenInsights: () -> Unit = {},
    onOpenRingHub: () -> Unit = {}
) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val coroutineScope = rememberCoroutineScope()

    // Ring & Sleep Tracking State
    val isConnected by BleConnectionManager.isConnected.collectAsState()
    val isReady by BleConnectionManager.isReady.collectAsState()
    val deviceStatus by BleConnectionManager.latestDeviceStatus.collectAsState()

    LaunchedEffect(Unit) { SleepDetectionPreferences.refreshManualStart(context) }
    val manualStart by SleepDetectionPreferences.manualStart.collectAsState()

    var detectionMode by remember { mutableStateOf(SleepDetectionPreferences.getMode(context)) }
    var detectionSensitivity by remember { mutableStateOf(SleepDetectionPreferences.getSensitivity(context)) }
    var showDetectionSheet by remember { mutableStateOf(false) }

    // Alarms for "Next Alarm" pill
    val alarmsFlow = remember { database.smartAlarmDao().getAllAlarms() }
    val allAlarms by alarmsFlow.collectAsState(initial = emptyList())

    // Live clock ticker (updates every 30s for live sleep duration & next alarm countdown)
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(manualStart, allAlarms) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    // Epochs & Processed Sleep Sessions
    val thirtyDaysAgo = remember { System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000L }
    val epochsFlow = remember(thirtyDaysAgo) { database.epochDao().getEpochsSinceFlow(thirtyDaysAgo) }
    val epochEntities by epochsFlow.collectAsState(initial = emptyList())

    var allSessions by remember { mutableStateOf<List<SleepSession>>(emptyList()) }
    var isLoadingSessions by remember { mutableStateOf(true) }
    var refreshKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(epochEntities, refreshKey) {
        val sessions = withContext(Dispatchers.Default) {
            SleepSessionManager.getProcessedSessions(context, epochEntities)
        }
        allSessions = sessions
        isLoadingSessions = false
    }

    var selectedSessionIndex by remember { mutableIntStateOf(0) }
    var selectedEpoch by remember { mutableStateOf<StagedEpoch?>(null) }

    // Consume deep-link / Insights selection
    LaunchedEffect(initialSelectedSessionStartMillis, allSessions) {
        val targetStart = initialSelectedSessionStartMillis ?: return@LaunchedEffect
        if (allSessions.isNotEmpty()) {
            val matchIdx = allSessions.indexOfFirst { it.startTimeMillis == targetStart }
            if (matchIdx >= 0) {
                selectedSessionIndex = matchIdx
                selectedEpoch = null
                onConsumeSelectedSession()
            } else if (!isLoadingSessions) {
                onConsumeSelectedSession()
            }
        }
    }

    // Clamp selectedSessionIndex safely
    LaunchedEffect(allSessions.size) {
        if (allSessions.isNotEmpty() && selectedSessionIndex >= allSessions.size) {
            selectedSessionIndex = 0
            selectedEpoch = null
        }
    }

    // Dialog states
    var showEditDialog by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var sessionToEdit by remember { mutableStateOf<SleepSession?>(null) }
    var sessionToDelete by remember { mutableStateOf<SleepSession?>(null) }

    // Next Armed Alarm
    val nextAlarm = remember(allAlarms, nowMillis, manualStart) {
        allAlarms
            .filter { it.isEnabled }
            .mapNotNull { alarm ->
                AlarmTimeCalculator.computeNextTriggerMillis(
                    alarm = alarm,
                    nowMillis = nowMillis,
                    manualSleepStartMillis = manualStart
                )?.let { trigger -> NextAlarmPreview(alarm, trigger) }
            }
            .minByOrNull { it.triggerMillis }
    }

    // Holistic Insights summary for mini quick-insight banner
    val insightsReport = remember(allSessions, context) {
        if (allSessions.any { !it.isNap }) {
            SleepInsightsEngine.analyzeWithPreferences(context, allSessions)
        } else null
    }

    val selectedSession = allSessions.getOrNull(selectedSessionIndex) ?: allSessions.firstOrNull()
    val sessionRowState = rememberLazyListState()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = navBottom + 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Top Greeting & Interactive Ring Status Pill
        item {
            SleepHomeHeader(
                nowMillis = nowMillis,
                isConnected = isConnected,
                isReady = isReady,
                deviceStatus = deviceStatus,
                onOpenRingHub = onOpenRingHub
            )
        }

        // 2. Live Sleep Tracking & Tonight Hero Card
        item {
            ExpressiveBounceEntrance(delayMillis = 0) {
                LiveTrackingTonightCard(
                    manualStart = manualStart,
                    nowMillis = nowMillis,
                    nextAlarm = nextAlarm,
                    detectionMode = detectionMode,
                    detectionSensitivity = detectionSensitivity,
                    isRingConnected = isConnected,
                    onStartSleep = {
                        val startMillis = System.currentTimeMillis()
                        SleepDetectionPreferences.startManualSession(context, startMillis)
                        BleConnectionManager.setSleepTracking(true, owner = "manual_sleep")
                        coroutineScope.launch(Dispatchers.IO) {
                            val alarmDao = database.smartAlarmDao()
                            val enabledAlarms = alarmDao.getEnabledAlarms()
                            enabledAlarms
                                .filter { it.scheduleMode == AlarmScheduleMode.SLEEP_DURATION.name }
                                .forEach { alarm ->
                                    val updated = alarm.copy(
                                        scheduledTriggerMillis = startMillis + alarm.targetSleepMinutes * 60_000L
                                    )
                                    alarmDao.update(updated)
                                    AlarmScheduler.schedule(context, updated, startMillis)
                                }
                        }
                    },
                    onStopAndSave = {
                        val saved = SleepDetectionPreferences.stopManualSession(context)
                        BleConnectionManager.setSleepTracking(false, owner = "manual_sleep")
                        Toast.makeText(
                            context,
                            if (saved) "Sleep session saved" else "Under 10 minutes, so it wasn't saved",
                            Toast.LENGTH_SHORT
                        ).show()
                        selectedSessionIndex = 0
                        selectedEpoch = null
                        refreshKey++
                    },
                    onDiscardSleep = {
                        SleepDetectionPreferences.cancelManualSession(context)
                        BleConnectionManager.setSleepTracking(false, owner = "manual_sleep")
                    },
                    onOpenAlarms = onOpenAlarms,
                    onOpenDetectionSheet = { showDetectionSheet = true }
                )
            }
        }

        // 3. Empty / Loading / Active Sleep Content
        if (isLoadingSessions && allSessions.isEmpty()) {
            item {
                ExpressiveTonalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ExpressiveMorphingLoader(contained = true)
                        Text(
                            text = "Staging sleep sessions...",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (allSessions.isEmpty()) {
            item {
                ExpressiveBounceEntrance(delayMillis = 80) {
                    EmptySleepHeroCard(
                        onAddManualClick = { showAddDialog = true },
                        onOpenRingHub = onOpenRingHub,
                        isRingConnected = isConnected
                    )
                }
            }
        } else if (selectedSession != null) {
            // 4. Session Switcher Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExpressiveSectionHeader(
                        title = "Nights & Naps (${allSessions.size})",
                        actionLabel = "+ Add",
                        onAction = { showAddDialog = true }
                    )

                    LazyRow(
                        state = sessionRowState,
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(
                            items = allSessions,
                            key = { idx, sess -> "${sess.originalStartTimeMillis}_$idx" }
                        ) { idx, sess ->
                            SessionSwitcherPill(
                                session = sess,
                                selected = idx == selectedSessionIndex,
                                onClick = {
                                    selectedSessionIndex = idx
                                    selectedEpoch = null
                                }
                            )
                        }
                    }
                }
            }

            // 5. Selected Session Hero Card
            item {
                ExpressiveBounceEntrance(delayMillis = 40) {
                    SelectedSessionHeroCard(
                        session = selectedSession,
                        insightsReport = insightsReport,
                        onEdit = {
                            sessionToEdit = selectedSession
                            showEditDialog = true
                        },
                        onDelete = { sessionToDelete = selectedSession },
                        onOpenInsights = onOpenInsights
                    )
                }
            }

            // 6. Interactive Hypnogram Card
            if (selectedSession.epochs.isNotEmpty()) {
                item {
                    ExpressiveBounceEntrance(delayMillis = 80) {
                        HypnogramCard(
                            session = selectedSession,
                            selectedEpoch = selectedEpoch,
                            onEpochSelected = { epoch ->
                                selectedEpoch = if (selectedEpoch == epoch) null else epoch
                            }
                        )
                    }
                }
            }

            // 7. Sleep Architecture & Timings (2x2 Grid)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExpressiveSectionHeader(
                        title = "Sleep Architecture & Timings",
                        actionLabel = "Edit Times",
                        onAction = {
                            sessionToEdit = selectedSession
                            showEditDialog = true
                        }
                    )
                    SleepArchitectureGrid(session = selectedSession)
                }
            }

            // 8. Biometric Extremes & Stability (2x2 Grid)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExpressiveSectionHeader(title = "Biometric Extremes & Stability")
                    BiometricExtremesGrid(session = selectedSession)
                }
            }

            // 9. Stage Breakdown 2x2 Cards with ExpressiveWavyProgress
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ExpressiveSectionHeader(title = "Stage Breakdown & Targets")
                    StageBreakdownGrid(session = selectedSession)
                }
            }

            // 10. Ultradian Sleep Cycles Card
            if (selectedSession.cycles.isNotEmpty()) {
                item {
                    UltradianCyclesCard(session = selectedSession)
                }
            }

            // 11. Nocturnal Awakenings Log Card
            if (selectedSession.awakenings.isNotEmpty()) {
                item {
                    NocturnalAwakeningsCard(session = selectedSession)
                }
            }

            // 12. Overnight Heart Rate & HRV Trend Chart Card
            item {
                HeartRateTrendCard(session = selectedSession)
            }

            // 13. Overnight SpO2 Stability Chart Card
            item {
                Spo2StabilityCard(session = selectedSession)
            }
        }
    }

    // Detection Mode & Sensitivity Modal Bottom Sheet
    if (showDetectionSheet) {
        DetectionSettingsBottomSheet(
            mode = detectionMode,
            sensitivity = detectionSensitivity,
            onModeSelected = { newMode ->
                detectionMode = newMode
                SleepDetectionPreferences.setMode(context, newMode)
                refreshKey++
            },
            onSensitivitySelected = { newSensitivity ->
                detectionSensitivity = newSensitivity
                SleepDetectionPreferences.setSensitivity(context, newSensitivity)
                refreshKey++
            },
            onDismiss = { showDetectionSheet = false }
        )
    }

    // Edit Session Dialog
    if (showEditDialog && sessionToEdit != null) {
        val sess = sessionToEdit!!
        ExpressiveEditSleepSessionDialog(
            session = sess,
            onDismiss = {
                showEditDialog = false
                sessionToEdit = null
            },
            onSave = { newStart, newEnd, isNap ->
                SleepSessionManager.saveSessionEdit(
                    context = context,
                    originalStart = sess.originalStartTimeMillis,
                    newStart = newStart,
                    newEnd = newEnd,
                    isNap = isNap
                )
                showEditDialog = false
                sessionToEdit = null
                refreshKey++
            },
            onReset = {
                SleepSessionManager.resetSessionEdit(context, sess.originalStartTimeMillis)
                showEditDialog = false
                sessionToEdit = null
                refreshKey++
            },
            onDelete = {
                SleepSessionManager.deleteSession(context, sess.originalStartTimeMillis)
                showEditDialog = false
                sessionToEdit = null
                if (selectedSessionIndex >= allSessions.size - 1) {
                    selectedSessionIndex = maxOf(0, allSessions.size - 2)
                }
                selectedEpoch = null
                refreshKey++
            }
        )
    }

    // Delete Confirmation Dialog
    sessionToDelete?.let { sess ->
        ExpressiveDeleteSessionConfirmDialog(
            onConfirm = {
                SleepSessionManager.deleteSession(context, sess.originalStartTimeMillis)
                sessionToDelete = null
                if (selectedSessionIndex >= allSessions.size - 1) {
                    selectedSessionIndex = maxOf(0, allSessions.size - 2)
                }
                selectedEpoch = null
                refreshKey++
            },
            onDismiss = { sessionToDelete = null }
        )
    }

    // Add Manual Sleep / Nap Dialog
    if (showAddDialog) {
        ExpressiveAddSleepSessionDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newStart, newEnd, isNap ->
                SleepSessionManager.addManualSession(
                    context = context,
                    startTime = newStart,
                    endTime = newEnd,
                    isNap = isNap
                )
                showAddDialog = false
                selectedSessionIndex = 0
                selectedEpoch = null
                refreshKey++
            }
        )
    }
}

// ============================================================================
// Header + Ring Status Pill
// ============================================================================

@Composable
private fun SleepHomeHeader(
    nowMillis: Long,
    isConnected: Boolean,
    isReady: Boolean,
    deviceStatus: DeviceStatus?,
    onOpenRingHub: () -> Unit
) {
    val sem = LocalSemanticColors.current
    val (greeting, dateLabel) = remember(nowMillis / 60_000L) {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val greet = when (cal.get(Calendar.HOUR_OF_DAY)) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
        val date = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMillis))
        greet to date
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pillScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "ring_pill_scale"
    )

    val dotColor = when {
        isConnected && isReady -> sem.battery
        isConnected -> sem.temp
        else -> MaterialTheme.colorScheme.outline
    }

    val pillContainerColor by animateColorAsState(
        targetValue = if (isConnected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "ring_pill_bg"
    )
    val pillContentColor = if (isConnected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Surface(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = pillScale
                    scaleY = pillScale
                }
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    role = Role.Button,
                    onClick = onOpenRingHub
                ),
            shape = CircleShape,
            color = pillContainerColor,
            contentColor = pillContentColor,
            border = BorderStroke(
                1.dp,
                if (isConnected) {
                    sem.battery.copy(alpha = 0.35f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                }
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )

                if (isConnected) {
                    val batteryText = deviceStatus?.let { "${it.batteryPercent}%" } ?: "Ring"
                    Text(
                        text = batteryText,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold
                    )
                    if (deviceStatus?.isOnCharger == true) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Charging",
                            tint = sem.sunriseGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Text(
                        text = "Connect Ring",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ============================================================================
// Live Sleep Tracking & Tonight Hero Card
// ============================================================================

@Composable
private fun LiveTrackingTonightCard(
    manualStart: Long?,
    nowMillis: Long,
    nextAlarm: NextAlarmPreview?,
    detectionMode: SleepDetectionMode,
    detectionSensitivity: SleepDetectionSensitivity,
    isRingConnected: Boolean,
    onStartSleep: () -> Unit,
    onStopAndSave: () -> Unit,
    onDiscardSleep: () -> Unit,
    onOpenAlarms: () -> Unit,
    onOpenDetectionSheet: () -> Unit
) {
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    AnimatedContent(
        targetState = manualStart != null,
        transitionSpec = {
            (fadeIn(tween(240)) + scaleIn(
                initialScale = 0.96f,
                animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
            )) togetherWith fadeOut(tween(180))
        },
        label = "tonight_hero_state"
    ) { isRecording ->
        if (isRecording && manualStart != null) {
            val elapsedMinutes = ((nowMillis - manualStart) / 60_000L).coerceAtLeast(0L)
            val elapsedHours = elapsedMinutes / 60L
            val elapsedMinsRem = elapsedMinutes % 60L
            val durationStr = if (elapsedHours > 0) "${elapsedHours}h ${elapsedMinsRem}m" else "${elapsedMinsRem}m"
            val startText = timeFmt.format(Date(manualStart))

            // Gentle pulsing animation while sleep recording is active
            val infiniteTransition = rememberInfiniteTransition(label = "live_sleep_pulse")
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 0.96f,
                targetValue = 1.04f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2200, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulse_scale"
            )

            ExpressiveHeroCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val gaugeProgress = ((elapsedMinutes % 60L) / 60f).coerceIn(0.08f, 1f)
                        ExpressiveCircularWavyGauge(
                            progress = gaugeProgress,
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.16f),
                            size = 86.dp,
                            modifier = Modifier.graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = "Sleeping",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = if (isRingConnected) "LIVE RING TRACKING" else "SLEEP TIMER ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = durationStr,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Text(
                                text = "Sleeping since $startText",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }

                    if (nextAlarm != null) {
                        NextAlarmChip(
                            nextAlarm = nextAlarm,
                            nowMillis = nowMillis,
                            onClick = onOpenAlarms,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.28f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStopAndSave,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(50.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Stop & Save",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onDiscardSleep,
                            shape = CircleShape,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.4f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text(
                                text = "Discard",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        } else {
            ExpressiveTonalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ExpressiveShapeIconBadge(
                                icon = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                polygon = MaterialShapes.Cookie9Sided,
                                size = 46.dp,
                                iconSize = 24.dp
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Tonight's Sleep",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isRingConnected) {
                                        "RingConn ready · drains epochs every 90s"
                                    } else {
                                        "Start timer now or sync ring later"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Primary Bouncy Start Sleep Pill Button
                    BouncyStartSleepButton(
                        onClick = onStartSleep,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Quick Action Pills Row: Next Alarm + Detection Mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (nextAlarm != null) {
                            NextAlarmChip(
                                nextAlarm = nextAlarm,
                                nowMillis = nowMillis,
                                onClick = onOpenAlarms,
                                modifier = Modifier.weight(1.25f)
                            )
                        } else {
                            Surface(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button, onClick = onOpenAlarms),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Alarm,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Set Smart Alarm",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        val modeChipText = when (detectionMode) {
                            SleepDetectionMode.AUTOMATIC -> "Auto · ${detectionSensitivity.label}"
                            SleepDetectionMode.OVERNIGHT_ONLY -> "Night · ${detectionSensitivity.label}"
                            SleepDetectionMode.MANUAL -> "Manual only"
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = onOpenDetectionSheet),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Detection settings",
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = modeChipText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BouncyStartSleepButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "start_sleep_scale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed) 18.dp else 28.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "start_sleep_corner"
    )

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = PaddingValues(vertical = 15.dp, horizontal = 20.dp),
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Start Sleep",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun NextAlarmChip(
    nextAlarm: NextAlarmPreview,
    nowMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.tertiaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onTertiaryContainer
) {
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val alarmTime = timeFmt.format(Date(nextAlarm.triggerMillis))
    val smartSuffix = if (nextAlarm.alarm.smartWakeWindowMinutes > 0) {
        " · Smart ${nextAlarm.alarm.smartWakeWindowMinutes}m"
    } else {
        " · ${AlarmTimeCalculator.formatCountdown(nextAlarm.triggerMillis, nowMillis)}"
    }

    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Next $alarmTime$smartSuffix",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ============================================================================
// Empty State
// ============================================================================

@Composable
private fun EmptySleepHeroCard(
    onAddManualClick: () -> Unit,
    onOpenRingHub: () -> Unit,
    isRingConnected: Boolean
) {
    ExpressiveHeroCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.Bedtime,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                polygon = MaterialShapes.Cookie9Sided,
                size = 76.dp,
                iconSize = 36.dp
            )

            Text(
                text = "Ready for your first night",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Wear your RingConn Gen 2 overnight or tap Start Sleep above. " +
                    "Sleep stages, resting HR floor, HRV recovery, and SpO2 trends are processed privately on-device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onAddManualClick,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Add Sleep / Nap Manually",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!isRingConnected) {
                    OutlinedButton(
                        onClick = onOpenRingHub,
                        shape = CircleShape,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Pair Ring", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// ============================================================================
// Session Switcher Strip
// ============================================================================

@Composable
private fun SessionSwitcherPill(
    session: SleepSession,
    selected: Boolean,
    onClick: () -> Unit
) {
    val durHours = session.sleepDurationMinutes / 60
    val durMins = session.sleepDurationMinutes % 60
    val durText = if (durHours > 0) "${durHours}h ${durMins}m" else "${durMins}m"

    val dateStr = remember(session.startTimeMillis, session.isNap, session.sessionLabel) {
        if (session.isNap) {
            val timeStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                .format(Date(session.startTimeMillis))
            "$timeStr · ${session.sessionLabel}"
        } else {
            SimpleDateFormat("EEE, MMM d", Locale.getDefault())
                .format(Date(session.startTimeMillis))
        }
    }

    val sem = LocalSemanticColors.current
    val accentColor = if (session.isNap) sem.temp else sem.sleep
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "session_chip_bg"
    )
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val corner by animateDpAsState(
        targetValue = if (selected) 24.dp else 18.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "session_chip_corner"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.0f else 0.96f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "session_chip_scale"
    )

    val shape = RoundedCornerShape(corner)
    Surface(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(role = Role.Tab, onClick = onClick),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = if (selected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveShapeIconBadge(
                icon = if (session.isNap) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                contentDescription = null,
                tint = accentColor,
                containerColor = accentColor.copy(alpha = 0.16f),
                polygon = if (session.isNap) MaterialShapes.Sunny else MaterialShapes.Cookie4Sided,
                size = 34.dp,
                iconSize = 18.dp
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1
                    )
                    if (session.isUserEdited) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
                Text(
                    text = "$durText · Score ${session.sleepScore}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (selected) {
                        contentColor.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

// ============================================================================
// Selected Session Hero Card
// ============================================================================

@Composable
private fun SelectedSessionHeroCard(
    session: SleepSession,
    insightsReport: com.randallengineering.sleepasringconn.analytics.SleepInsightsReport?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenInsights: () -> Unit
) {
    val sem = LocalSemanticColors.current
    val categoryColor = if (session.isNap) sem.temp else sem.sleep
    val scoreAccent = when {
        session.isNap -> sem.temp
        session.sleepScore >= 85 -> sem.steps
        session.sleepScore >= 70 -> MaterialTheme.colorScheme.primary
        else -> sem.awake
    }
    val scoreContainer = scoreAccent.copy(alpha = 0.18f)

    val sleepHours = session.sleepDurationMinutes / 60
    val sleepMins = session.sleepDurationMinutes % 60
    val sleepText = if (sleepHours > 0) "${sleepHours}h ${sleepMins}m" else "${sleepMins}m"

    val bedHours = session.totalInBedMinutes / 60
    val bedMins = session.totalInBedMinutes % 60
    val bedText = if (bedHours > 0) "${bedHours}h ${bedMins}m" else "${bedMins}m"

    ExpressiveHeroCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveScoreBadge(
                    score = session.sleepScore,
                    label = if (session.isNap) "Recovery" else "Score",
                    accentColor = scoreAccent,
                    containerColor = scoreContainer,
                    size = 114.dp
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = categoryColor.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (session.isNap) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                                        contentDescription = null,
                                        tint = categoryColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = session.sessionLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = categoryColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (session.isUserEdited) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "EDITED",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilledTonalIconButton(
                                onClick = onEdit,
                                modifier = Modifier.size(34.dp),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit Sleep Times",
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            FilledTonalIconButton(
                                onClick = onDelete,
                                modifier = Modifier.size(34.dp),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete Session",
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = sleepText,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "In Bed $bedText · Efficiency ${session.sleepEfficiencyPercent}%",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Stage Pill Bar + Compact Legend
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExpressiveStagePillBar(
                    deepMinutes = session.deepMinutes,
                    remMinutes = session.remMinutes,
                    lightMinutes = session.lightMinutes,
                    awakeMinutes = session.awakeMinutes,
                    height = 14.dp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CompactStageLegend("Deep", "${session.deepMinutes}m", sem.deepSleep)
                    CompactStageLegend("REM", "${session.remMinutes}m", sem.remSleep)
                    CompactStageLegend("Light", "${session.lightMinutes}m", sem.lightSleep)
                    CompactStageLegend("Awake", "${session.awakeMinutes}m", sem.awake)
                }
            }

            // Mini Quick-Insight Banner from SleepInsightsEngine
            if (insightsReport != null && insightsReport.analyzedNightsCount > 0) {
                val topWeakPoint = insightsReport.weakPoints.firstOrNull()
                val isCelebrating = topWeakPoint == null
                val insightBg = if (isCelebrating) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f)
                }
                val insightFg = if (isCelebrating) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onTertiaryContainer
                }
                val insightText = if (topWeakPoint != null) {
                    "Focus: ${topWeakPoint.title} (${topWeakPoint.metricDelta})"
                } else {
                    "All 5 sleep pillars strong!"
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(role = Role.Button, onClick = onOpenInsights),
                    shape = RoundedCornerShape(18.dp),
                    color = insightBg,
                    contentColor = insightFg
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isCelebrating) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = insightText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Inspect",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Inspect Insights",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStageLegend(
    label: String,
    value: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ============================================================================
// Interactive Hypnogram Card + Epoch Inspector
// ============================================================================

@Composable
private fun HypnogramCard(
    session: SleepSession,
    selectedEpoch: StagedEpoch?,
    onEpochSelected: (StagedEpoch) -> Unit
) {
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val sem = LocalSemanticColors.current

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Hypnogram",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap timeline to inspect 2.5m epochs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Text(
                        text = "${timeFmt.format(Date(session.startTimeMillis))} – ${timeFmt.format(Date(session.endTimeMillis))}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Stage Y-Axis labels + Canvas
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .height(172.dp)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Awake", style = MaterialTheme.typography.labelSmall, color = sem.awake)
                    Text("REM", style = MaterialTheme.typography.labelSmall, color = sem.remSleep)
                    Text("Light", style = MaterialTheme.typography.labelSmall, color = sem.lightSleep)
                    Text("Deep", style = MaterialTheme.typography.labelSmall, color = sem.deepSleep)
                }

                ExpressiveHypnogramCanvas(
                    epochs = session.epochs,
                    selectedEpoch = selectedEpoch,
                    onEpochSelected = onEpochSelected,
                    modifier = Modifier
                        .weight(1f)
                        .height(172.dp)
                )
            }

            // Spring-animated Epoch Inspector pill card
            AnimatedVisibility(
                visible = selectedEpoch != null,
                enter = fadeIn(tween(180)) + expandVertically(
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                ),
                exit = fadeOut(tween(140)) + shrinkVertically()
            ) {
                selectedEpoch?.let { epoch ->
                    val stageColor = stageColorFor(epoch.stage, sem)
                    val epochTimeStr = remember(epoch.timestampMillis) {
                        SimpleDateFormat("h:mm:ss a", Locale.getDefault()).format(Date(epoch.timestampMillis))
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = BorderStroke(1.dp, stageColor.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = epochTimeStr,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = stageColor.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = epoch.stage.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = stageColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                EpochStatChip("HR", epoch.heartRate?.let { "$it bpm" } ?: "--", sem.heartRate)
                                EpochStatChip("HRV", epoch.hrvRmssd?.let { "${it} ms" } ?: "--", sem.hrv)
                                EpochStatChip("SpO2", epoch.spo2?.let { "$it%" } ?: "--", sem.spo2)
                                EpochStatChip("Motion", "${epoch.motionIntensity}", sem.awake)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EpochStatChip(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun ExpressiveHypnogramCanvas(
    epochs: List<StagedEpoch>,
    selectedEpoch: StagedEpoch?,
    onEpochSelected: (StagedEpoch) -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalSemanticColors.current
    val currentOnEpochSelected by rememberUpdatedState(onEpochSelected)
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val lineColor = MaterialTheme.colorScheme.primary
    val cursorColor = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .pointerInput(epochs) {
                detectTapGestures { offset ->
                    if (epochs.isNotEmpty() && size.width > 0) {
                        val index = ((offset.x / size.width) * epochs.size)
                            .toInt()
                            .coerceIn(0, epochs.size - 1)
                        currentOnEpochSelected(epochs[index])
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            if (epochs.isEmpty() || width <= 0f || height <= 0f) return@Canvas

            val stepX = width / epochs.size.toFloat()
            val stageY = mapOf(
                SleepStage.AWAKE to height * 0.10f,
                SleepStage.REM to height * 0.36f,
                SleepStage.LIGHT to height * 0.63f,
                SleepStage.DEEP to height * 0.89f
            )

            // Reference dashed horizontal grid lines
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            listOf(0.10f, 0.36f, 0.63f, 0.89f).forEach { yRatio ->
                drawLine(
                    color = gridColor,
                    start = Offset(0f, height * yRatio),
                    end = Offset(width, height * yRatio),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
            }

            // Rounded stepped bars per stage + smooth connecting path
            val path = Path()
            val firstY = stageY[epochs.first().stage] ?: (height * 0.63f)
            path.moveTo(0f, firstY)

            val cornerRad = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            epochs.forEachIndexed { idx, epoch ->
                val x = idx * stepX
                val nextX = (idx + 1) * stepX
                val y = stageY[epoch.stage] ?: (height * 0.63f)
                val color = stageColorFor(epoch.stage, sem)

                val topY = (y - 6.dp.toPx()).coerceAtLeast(0f)
                val barHeight = (height - topY).coerceAtLeast(4.dp.toPx())
                drawRoundRect(
                    color = color.copy(alpha = 0.45f),
                    topLeft = Offset(x, topY),
                    size = Size((nextX - x + 1f).coerceAtLeast(2f), barHeight),
                    cornerRadius = cornerRad
                )

                // Top crisp highlight cap
                drawLine(
                    color = color,
                    start = Offset(x, y),
                    end = Offset(nextX, y),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )

                path.lineTo(x, y)
                path.lineTo(nextX, y)
            }

            drawPath(
                path = path,
                color = lineColor.copy(alpha = 0.5f),
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Vertical touch crosshair
            selectedEpoch?.let { selected ->
                val selectedIndex = epochs.indexOf(selected)
                if (selectedIndex >= 0) {
                    val selX = selectedIndex * stepX + (stepX / 2f)
                    val selY = stageY[selected.stage] ?: (height * 0.63f)
                    val selColor = stageColorFor(selected.stage, sem)

                    drawLine(
                        color = cursorColor.copy(alpha = 0.8f),
                        start = Offset(selX, 0f),
                        end = Offset(selX, height),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawCircle(
                        color = selColor,
                        radius = 6.dp.toPx(),
                        center = Offset(selX, selY)
                    )
                    drawCircle(
                        color = cursorColor,
                        radius = 3.dp.toPx(),
                        center = Offset(selX, selY)
                    )
                }
            }
        }
    }
}

private fun stageColorFor(stage: SleepStage, sem: SemanticColors): Color = when (stage) {
    SleepStage.AWAKE -> sem.awake
    SleepStage.REM -> sem.remSleep
    SleepStage.LIGHT -> sem.lightSleep
    SleepStage.DEEP -> sem.deepSleep
}

// ============================================================================
// 2x2 Architecture & Biometric Grids (ExpressiveMetricTile)
// ============================================================================

@Composable
private fun SleepArchitectureGrid(session: SleepSession) {
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val sem = LocalSemanticColors.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveMetricTile(
                title = "In Bed / Out",
                value = "${timeFmt.format(Date(session.startTimeMillis))} – ${timeFmt.format(Date(session.endTimeMillis))}",
                subtitle = "${session.totalInBedMinutes} min total window",
                icon = Icons.Rounded.Bedtime,
                accentColor = sem.sleep,
                polygon = MaterialShapes.Cookie4Sided,
                valueTextStyle = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            ExpressiveMetricTile(
                title = "Sleep Onset",
                value = timeFmt.format(Date(session.sleepOnsetMillis)),
                subtitle = "Latency ${session.sleepLatencyMinutes} min",
                icon = Icons.Rounded.AirlineSeatIndividualSuite,
                accentColor = sem.remSleep,
                polygon = MaterialShapes.Arch,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveMetricTile(
                title = "Mid-Sleep Point",
                value = timeFmt.format(Date(session.midSleepMillis)),
                subtitle = "Circadian midpoint",
                icon = Icons.Rounded.AccessTime,
                accentColor = sem.lightSleep,
                polygon = MaterialShapes.Pill,
                modifier = Modifier.weight(1f)
            )
            ExpressiveMetricTile(
                title = "Final Wake-up",
                value = timeFmt.format(Date(session.finalWakeMillis)),
                subtitle = "Efficiency ${session.sleepEfficiencyPercent}%",
                icon = Icons.Rounded.WbSunny,
                accentColor = sem.awake,
                polygon = MaterialShapes.Sunny,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BiometricExtremesGrid(session: SleepSession) {
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val sem = LocalSemanticColors.current

    val hrFloorStr = session.lowestHr?.let { "${it.value.toInt()} bpm" }
        ?: (session.averageHeartRate?.let { "$it bpm" } ?: "--")
    val hrFloorSub = session.lowestHr?.let { "@ ${timeFmt.format(Date(it.timestampMillis))}" }
        ?: "Avg ${session.averageHeartRate ?: "--"} bpm"

    val peakHrvStr = session.peakHrv?.let { "${it.value.toInt()} ms" }
        ?: (session.averageHrvRmssd?.let { "$it ms" } ?: "--")
    val peakHrvSub = session.peakHrv?.let { "@ ${timeFmt.format(Date(it.timestampMillis))}" }
        ?: "Avg ${session.averageHrvRmssd ?: "--"} ms"

    val lowestSpo2Str = session.lowestSpo2?.let { "${it.value.toInt()}%" }
        ?: (session.averageSpo2?.let { "$it%" } ?: "--")
    val lowestSpo2Sub = session.lowestSpo2?.let { "@ ${timeFmt.format(Date(it.timestampMillis))}" }
        ?: "Avg ${session.averageSpo2 ?: "--"}%"

    val hasResp = session.averageRespiratoryRate != null
    val respValue = session.averageRespiratoryRate?.let {
        String.format(Locale.US, "%.1f br/m", it)
    } ?: "${session.stillEpochsPercent}%"
    val respTitle = if (hasResp) "Respiratory Rate" else "Stillness"
    val respSub = if (hasResp && session.minRespiratoryRate != null && session.maxRespiratoryRate != null) {
        String.format(Locale.US, "Range %.1f–%.1f br/m", session.minRespiratoryRate, session.maxRespiratoryRate)
    } else {
        "${session.stillEpochsPercent}% still body"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveMetricTile(
                title = "Resting HR Floor",
                value = hrFloorStr,
                subtitle = hrFloorSub,
                icon = Icons.Rounded.Favorite,
                accentColor = sem.heartRate,
                polygon = MaterialShapes.Cookie9Sided,
                modifier = Modifier.weight(1f)
            )
            ExpressiveMetricTile(
                title = "Peak HRV Recovery",
                value = peakHrvStr,
                subtitle = peakHrvSub,
                icon = Icons.Rounded.Timeline,
                accentColor = sem.hrv,
                polygon = MaterialShapes.Gem,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveMetricTile(
                title = "Lowest SpO2 Trough",
                value = lowestSpo2Str,
                subtitle = lowestSpo2Sub,
                icon = Icons.Rounded.Air,
                accentColor = sem.spo2,
                polygon = MaterialShapes.Cookie4Sided,
                modifier = Modifier.weight(1f)
            )
            ExpressiveMetricTile(
                title = respTitle,
                value = respValue,
                subtitle = respSub,
                icon = Icons.Rounded.GraphicEq,
                accentColor = sem.remSleep,
                polygon = MaterialShapes.Arch,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ============================================================================
// Stage Breakdown 2x2 Cards with ExpressiveWavyProgress
// ============================================================================

@Composable
private fun StageBreakdownGrid(session: SleepSession) {
    val sem = LocalSemanticColors.current
    val total = session.totalInBedMinutes.coerceAtLeast(1)
    val deepFrac = session.deepMinutes.toFloat() / total
    val remFrac = session.remMinutes.toFloat() / total
    val lightFrac = session.lightMinutes.toFloat() / total
    val awakeFrac = session.awakeMinutes.toFloat() / total

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveStageProgressCard(
                title = "Deep Sleep",
                duration = "${session.deepMinutes}m",
                percentage = "${(deepFrac * 100).toInt()}%",
                goal = "Goal: 15–25%",
                progress = deepFrac,
                color = sem.deepSleep,
                polygon = MaterialShapes.Cookie9Sided,
                modifier = Modifier.weight(1f)
            )
            ExpressiveStageProgressCard(
                title = "REM Sleep",
                duration = "${session.remMinutes}m",
                percentage = "${(remFrac * 100).toInt()}%",
                goal = "Goal: 20–25%",
                progress = remFrac,
                color = sem.remSleep,
                polygon = MaterialShapes.Gem,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExpressiveStageProgressCard(
                title = "Light Sleep",
                duration = "${session.lightMinutes}m",
                percentage = "${(lightFrac * 100).toInt()}%",
                goal = "Goal: 45–55%",
                progress = lightFrac,
                color = sem.lightSleep,
                polygon = MaterialShapes.Pill,
                modifier = Modifier.weight(1f)
            )
            ExpressiveStageProgressCard(
                title = "Awake / Restless",
                duration = "${session.awakeMinutes}m",
                percentage = "${(awakeFrac * 100).toInt()}%",
                goal = "Ideal: < 10%",
                progress = awakeFrac,
                color = sem.awake,
                polygon = MaterialShapes.Sunny,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ExpressiveStageProgressCard(
    title: String,
    duration: String,
    percentage: String,
    goal: String,
    progress: Float,
    color: Color,
    polygon: RoundedPolygon,
    modifier: Modifier = Modifier
) {
    ExpressiveTonalCard(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(polygon.toShape())
                        .background(color)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = duration,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = percentage,
                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }

            ExpressiveWavyProgress(
                progress = progress,
                color = color,
                trackColor = color.copy(alpha = 0.16f)
            )

            Text(
                text = goal,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ============================================================================
// Ultradian Sleep Cycles & Nocturnal Awakenings
// ============================================================================

@Composable
private fun UltradianCyclesCard(session: SleepSession) {
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val sem = LocalSemanticColors.current

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Rounded.Hotel,
                        contentDescription = null,
                        tint = sem.deepSleep,
                        containerColor = sem.deepSleep.copy(alpha = 0.16f),
                        polygon = MaterialShapes.Cookie4Sided,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Text(
                        text = "Ultradian Sleep Cycles (${session.cycles.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            session.cycles.forEach { cycle ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Cycle ${cycle.cycleIndex} · ${cycle.durationMinutes}m",
                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${timeFmt.format(Date(cycle.startTimeMillis))} – ${timeFmt.format(Date(cycle.endTimeMillis))}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (cycle.deepMinutes > 0) {
                                Text(
                                    text = "${cycle.deepMinutes}m Deep",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = sem.deepSleep
                                )
                            }
                            if (cycle.remMinutes > 0) {
                                Text(
                                    text = "${cycle.remMinutes}m REM",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = sem.remSleep
                                )
                            }
                            if (cycle.lightMinutes > 0) {
                                Text(
                                    text = "${cycle.lightMinutes}m Light",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = sem.lightSleep
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NocturnalAwakeningsCard(session: SleepSession) {
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val sem = LocalSemanticColors.current
    val totalAwake = session.awakenings.sumOf { it.durationMinutes }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = sem.awake,
                        containerColor = sem.awake.copy(alpha = 0.16f),
                        polygon = MaterialShapes.Sunny,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Text(
                        text = "Nocturnal Awakenings (${session.awakenings.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "${totalAwake}m total",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.SemiBold,
                    color = sem.awake
                )
            }

            session.awakenings.forEach { awake ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(sem.awake)
                            )
                            Text(
                                text = "${timeFmt.format(Date(awake.startTimeMillis))} – ${timeFmt.format(Date(awake.endTimeMillis))}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${awake.durationMinutes}m · Mot ${awake.peakMotion}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// Overnight Heart Rate & HRV Trend Chart Card
// ============================================================================

@Composable
private fun HeartRateTrendCard(session: SleepSession) {
    val hrList = session.epochs.mapNotNull { it.heartRate }
    val sem = LocalSemanticColors.current

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = sem.heartRate,
                        containerColor = sem.heartRate.copy(alpha = 0.16f),
                        polygon = MaterialShapes.Cookie9Sided,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Column {
                        Text(
                            text = "Heart Rate & HRV Trend",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val hrvSub = session.averageHrvRmssd?.let { "Avg HRV ${it} ms" } ?: "Overnight cardiac curve"
                        Text(
                            text = hrvSub,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                session.averageHeartRate?.let { avg ->
                    Surface(
                        shape = CircleShape,
                        color = sem.heartRate.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "Avg $avg bpm",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = sem.heartRate,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (hrList.isEmpty()) {
                Text(
                    text = "No heart rate telemetry recorded for this session.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val minHr = (hrList.minOrNull() ?: 50) - 5
                val maxHr = (hrList.maxOrNull() ?: 100) + 5
                val range = (maxHr - minHr).coerceAtLeast(1)
                val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                val haloColor = MaterialTheme.colorScheme.surfaceContainer

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(124.dp)
                ) {
                    val width = size.width
                    val height = size.height
                    val epochs = session.epochs
                    val stepX = if (epochs.size > 1) width / (epochs.size - 1).toFloat() else width

                    drawLine(
                        color = gridColor,
                        start = Offset(0f, height * 0.5f),
                        end = Offset(width, height * 0.5f),
                        strokeWidth = 1.dp.toPx()
                    )

                    val linePath = Path()
                    val fillPath = Path()
                    var firstX = 0f
                    var lastX = 0f
                    var firstPoint = true
                    var minPoint: Offset? = null
                    var minVal = Int.MAX_VALUE

                    epochs.forEachIndexed { idx, epoch ->
                        val hr = epoch.heartRate ?: return@forEachIndexed
                        val x = idx * stepX
                        val y = height - (((hr - minHr).toFloat() / range) * height)
                        if (firstPoint) {
                            linePath.moveTo(x, y)
                            fillPath.moveTo(x, height)
                            fillPath.lineTo(x, y)
                            firstX = x
                            firstPoint = false
                        } else {
                            linePath.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                        lastX = x
                        if (hr < minVal) {
                            minVal = hr
                            minPoint = Offset(x, y)
                        }
                    }

                    if (!firstPoint) {
                        fillPath.lineTo(lastX, height)
                        fillPath.lineTo(firstX, height)
                        fillPath.close()

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(
                                    sem.heartRate.copy(alpha = 0.30f),
                                    sem.heartRate.copy(alpha = 0.02f)
                                )
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = sem.heartRate,
                            style = Stroke(
                                width = 2.5.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }

                    minPoint?.let { pt ->
                        drawCircle(color = sem.heartRate, radius = 6.dp.toPx(), center = pt)
                        drawCircle(color = haloColor, radius = 3.dp.toPx(), center = pt)
                    }
                }
            }
        }
    }
}

// ============================================================================
// Overnight SpO2 Stability Chart Card
// ============================================================================

@Composable
private fun Spo2StabilityCard(session: SleepSession) {
    val spo2List = session.epochs.mapNotNull { it.spo2 }
    val sem = LocalSemanticColors.current

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Rounded.Air,
                        contentDescription = null,
                        tint = sem.spo2,
                        containerColor = sem.spo2.copy(alpha = 0.16f),
                        polygon = MaterialShapes.Cookie4Sided,
                        size = 36.dp,
                        iconSize = 18.dp
                    )
                    Column {
                        Text(
                            text = "Blood Oxygen (SpO2) Stability",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Reference lines at 95% & 90%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                session.averageSpo2?.let { avg ->
                    Surface(
                        shape = CircleShape,
                        color = sem.spo2.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "Avg $avg%",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.Bold,
                            color = sem.spo2,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (spo2List.isEmpty()) {
                Text(
                    text = "No SpO2 samples recorded for this session.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val minSpo2 = 85
                val maxSpo2 = 100
                val range = maxSpo2 - minSpo2
                val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f) }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                ) {
                    val width = size.width
                    val height = size.height
                    val epochs = session.epochs
                    val stepX = if (epochs.size > 1) width / (epochs.size - 1).toFloat() else width

                    val y95 = height - (((95 - minSpo2).toFloat() / range) * height)
                    val y90 = height - (((90 - minSpo2).toFloat() / range) * height)

                    drawLine(
                        color = sem.battery.copy(alpha = 0.45f),
                        start = Offset(0f, y95),
                        end = Offset(width, y95),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                    drawLine(
                        color = sem.heartRate.copy(alpha = 0.45f),
                        start = Offset(0f, y90),
                        end = Offset(width, y90),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )

                    val linePath = Path()
                    val fillPath = Path()
                    var firstX = 0f
                    var lastX = 0f
                    var firstPoint = true

                    epochs.forEachIndexed { idx, epoch ->
                        val spo2 = epoch.spo2 ?: return@forEachIndexed
                        val x = idx * stepX
                        val y = height - (((spo2.coerceIn(minSpo2, maxSpo2) - minSpo2).toFloat() / range) * height)
                        if (firstPoint) {
                            linePath.moveTo(x, y)
                            fillPath.moveTo(x, height)
                            fillPath.lineTo(x, y)
                            firstX = x
                            firstPoint = false
                        } else {
                            linePath.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                        lastX = x
                    }

                    if (!firstPoint) {
                        fillPath.lineTo(lastX, height)
                        fillPath.lineTo(firstX, height)
                        fillPath.close()

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                listOf(
                                    sem.spo2.copy(alpha = 0.28f),
                                    sem.spo2.copy(alpha = 0.02f)
                                )
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = sem.spo2,
                            style = Stroke(
                                width = 2.2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// Detection Mode & Sensitivity Modal Bottom Sheet
// ============================================================================

@Composable
private fun DetectionSettingsBottomSheet(
    mode: SleepDetectionMode,
    sensitivity: SleepDetectionSensitivity,
    onModeSelected: (SleepDetectionMode) -> Unit,
    onSensitivitySelected: (SleepDetectionSensitivity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    polygon = MaterialShapes.Cookie9Sided,
                    size = 44.dp,
                    iconSize = 22.dp
                )
                Column {
                    Text(
                        text = "Sleep Detection Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Choose how RingConn epochs are grouped into sleep",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Detection Mode",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SleepDetectionMode.entries.forEach { option ->
                    DetectionOptionRow(
                        selected = mode == option,
                        title = option.label,
                        description = option.description,
                        onClick = { onModeSelected(option) }
                    )
                }
            }

            AnimatedVisibility(visible = mode != SleepDetectionMode.MANUAL) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Sensitivity",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    SleepDetectionSensitivity.entries.forEach { option ->
                        DetectionOptionRow(
                            selected = sensitivity == option,
                            title = option.label,
                            description = option.description,
                            onClick = { onSensitivitySelected(option) }
                        )
                    }
                }
            }

            Text(
                text = if (mode == SleepDetectionMode.MANUAL) {
                    "Use Start Sleep or + Add to record your sleep manually."
                } else {
                    "Changing these updates your past sessions and, on the next sync, Health Connect."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onDismiss,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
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
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "detection_option_bg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            ),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = if (selected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
