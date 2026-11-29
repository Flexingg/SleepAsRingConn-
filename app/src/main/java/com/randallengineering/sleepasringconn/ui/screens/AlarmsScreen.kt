@file:OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class
)

package com.randallengineering.sleepasringconn.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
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
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AlarmOn
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.randallengineering.sleepasringconn.alarm.AlarmScheduleMode
import com.randallengineering.sleepasringconn.alarm.AlarmScheduler
import com.randallengineering.sleepasringconn.alarm.AlarmTimeCalculator
import com.randallengineering.sleepasringconn.alarm.VibrationPattern
import com.randallengineering.sleepasringconn.data.AppDatabase
import com.randallengineering.sleepasringconn.data.SleepDetectionPreferences
import com.randallengineering.sleepasringconn.data.SmartAlarmEntity
import com.randallengineering.sleepasringconn.ui.components.ExpressiveBounceEntrance
import com.randallengineering.sleepasringconn.ui.components.ExpressiveHeroCard
import com.randallengineering.sleepasringconn.ui.components.ExpressiveSectionHeader
import com.randallengineering.sleepasringconn.ui.components.ExpressiveShapeIconBadge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveTonalCard
import com.randallengineering.sleepasringconn.ui.theme.LocalSemanticColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class QuickNapSpec(
    val minutes: Int,
    val title: String,
    val accent: Color,
    val icon: ImageVector
)

private val alarmDayIndicators = listOf(
    AlarmTimeCalculator.DAY_SUN to "S",
    AlarmTimeCalculator.DAY_MON to "M",
    AlarmTimeCalculator.DAY_TUE to "T",
    AlarmTimeCalculator.DAY_WED to "W",
    AlarmTimeCalculator.DAY_THU to "T",
    AlarmTimeCalculator.DAY_FRI to "F",
    AlarmTimeCalculator.DAY_SAT to "S"
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AlarmsScreen() {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val alarmDao = remember(database) { database.smartAlarmDao() }
    val coroutineScope = rememberCoroutineScope()

    val alarms by alarmDao.getAllAlarms().collectAsStateWithLifecycle(initialValue = emptyList())
    val manualSleepStart by SleepDetectionPreferences.manualStart.collectAsState()

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        SleepDetectionPreferences.refreshManualStart(context)
        while (true) {
            delay(30_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    var canScheduleExact by remember {
        mutableStateOf(AlarmScheduler.canScheduleExactAlarms(context))
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canScheduleExact = AlarmScheduler.canScheduleExactAlarms(context)
                nowMillis = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showEditorSheet by remember { mutableStateOf(false) }
    var editingAlarm by remember { mutableStateOf<SmartAlarmEntity?>(null) }
    var alarmPendingDelete by remember { mutableStateOf<SmartAlarmEntity?>(null) }

    val sem = LocalSemanticColors.current
    val quickNapSpecs = remember(sem) {
        listOf(
            QuickNapSpec(20, "Power Nap", sem.sunriseGold, Icons.Rounded.Bolt),
            QuickNapSpec(45, "Recharge", sem.lightSleep, Icons.Rounded.WbTwilight),
            QuickNapSpec(90, "Full Cycle", sem.sleep, Icons.Rounded.Bedtime)
        )
    }

    val nextAlarmPair = remember(alarms, manualSleepStart, nowMillis) {
        alarms
            .filter { it.isEnabled }
            .mapNotNull { alarm ->
                val trigger = AlarmTimeCalculator.computeNextTriggerMillis(
                    alarm = alarm,
                    nowMillis = nowMillis,
                    manualSleepStartMillis = manualSleepStart
                )
                trigger?.let { alarm to it }
            }
            .minByOrNull { it.second }
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = navBottom + 168.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Smart Alarms",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Gentle wake tuned to your ring",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Exact Alarm Permission Banner (Android 12+)
            item(key = "exact_alarm_banner") {
                AnimatedVisibility(
                    visible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canScheduleExact,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    ExactAlarmPermissionBanner(
                        onAllowClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                runCatching { context.startActivity(intent) }
                            }
                        }
                    )
                }
            }

            // Next Alarm Hero Card
            item(key = "next_alarm_hero") {
                ExpressiveBounceEntrance(delayMillis = 30) {
                    NextAlarmHeroCard(
                        nextAlarmPair = nextAlarmPair,
                        nowMillis = nowMillis,
                        onClick = {
                            nextAlarmPair?.first?.let {
                                editingAlarm = it
                                showEditorSheet = true
                            }
                        }
                    )
                }
            }

            // Quick Nap Expressive Strip
            item(key = "quick_naps") {
                ExpressiveBounceEntrance(delayMillis = 70) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ExpressiveSectionHeader(
                            title = "Quick Naps",
                            subtitle = "One-tap smart nap timers"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            quickNapSpecs.forEach { spec ->
                                QuickNapTile(
                                    spec = spec,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val now = System.currentTimeMillis()
                                        val triggerMillis = now + spec.minutes * 60_000L
                                        val smartWindow = if (spec.minutes >= 45) 10 else 0
                                        val entity = SmartAlarmEntity(
                                            label = spec.title,
                                            scheduleMode = AlarmScheduleMode.QUICK_NAP.name,
                                            repeatDaysMask = 0,
                                            targetSleepMinutes = spec.minutes,
                                            smartWakeWindowMinutes = smartWindow,
                                            gentleFadeSeconds = 45,
                                            vibrationPattern = VibrationPattern.GENTLE_PULSE.name,
                                            snoozeMinutes = 5,
                                            maxSnoozes = 2,
                                            bedtimeReminderMinutesBefore = 0,
                                            scheduledTriggerMillis = triggerMillis,
                                            isEnabled = true
                                        )
                                        coroutineScope.launch {
                                            val saved = withContext(Dispatchers.IO) {
                                                val newId = alarmDao.insert(entity)
                                                val created = entity.copy(id = newId)
                                                AlarmScheduler.schedule(context, created, now)
                                                created
                                            }
                                            nowMillis = System.currentTimeMillis()
                                            val wakeFormatted = formatClockMillis(
                                                saved.scheduledTriggerMillis ?: triggerMillis
                                            )
                                            Toast.makeText(
                                                context,
                                                "${spec.minutes}m ${spec.title} set for $wakeFormatted",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Scheduled Alarms Header
            item(key = "alarms_section_header") {
                ExpressiveSectionHeader(
                    title = "Scheduled Alarms",
                    subtitle = if (alarms.isEmpty()) {
                        "Create a recurring wake or sleep-cycle alarm"
                    } else {
                        val armedCount = alarms.count { it.isEnabled }
                        "$armedCount of ${alarms.size} armed"
                    }
                )
            }

            // Empty State or Alarms List
            if (alarms.isEmpty()) {
                item(key = "alarms_empty_state") {
                    ExpressiveTonalCard(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        onClick = {
                            editingAlarm = null
                            showEditorSheet = true
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ExpressiveShapeIconBadge(
                                icon = Icons.Rounded.Alarm,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                polygon = MaterialShapes.Cookie6Sided,
                                size = 52.dp,
                                iconSize = 26.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "No smart alarms yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tap New Alarm to craft a ring-aware wake window or cycle timer.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = alarms,
                    key = { _, alarm -> alarm.id }
                ) { index, alarm ->
                    ExpressiveBounceEntrance(delayMillis = (index * 35).coerceAtMost(180)) {
                        SmartAlarmCard(
                            alarm = alarm,
                            manualSleepStartMillis = manualSleepStart,
                            nowMillis = nowMillis,
                            onCardClick = {
                                editingAlarm = alarm
                                showEditorSheet = true
                            },
                            onToggleEnabled = { enable ->
                                coroutineScope.launch {
                                    val now = System.currentTimeMillis()
                                    withContext(Dispatchers.IO) {
                                        if (enable) {
                                            val mode = AlarmScheduleMode.fromName(alarm.scheduleMode)
                                            val clearedForCalc = alarm.copy(
                                                isEnabled = true,
                                                skipNextEpochMillis = null,
                                                scheduledTriggerMillis = null
                                            )
                                            val freshTrigger = if (
                                                mode == AlarmScheduleMode.QUICK_NAP ||
                                                mode == AlarmScheduleMode.SLEEP_DURATION
                                            ) {
                                                AlarmTimeCalculator.computeNextTriggerMillis(
                                                    alarm = clearedForCalc,
                                                    nowMillis = now,
                                                    manualSleepStartMillis = manualSleepStart
                                                )
                                            } else {
                                                null
                                            }
                                            val updated = clearedForCalc.copy(
                                                scheduledTriggerMillis = freshTrigger
                                            )
                                            alarmDao.update(updated)
                                            AlarmScheduler.schedule(context, updated, now)
                                        } else {
                                            val updated = alarm.copy(
                                                isEnabled = false,
                                                skipNextEpochMillis = null
                                            )
                                            alarmDao.update(updated)
                                            AlarmScheduler.cancel(context, alarm.id)
                                        }
                                    }
                                    nowMillis = System.currentTimeMillis()
                                }
                            },
                            onToggleDayBit = { bit ->
                                if (AlarmScheduleMode.fromName(alarm.scheduleMode) == AlarmScheduleMode.FIXED_TIME) {
                                    coroutineScope.launch {
                                        val now = System.currentTimeMillis()
                                        withContext(Dispatchers.IO) {
                                            val nextMask = alarm.repeatDaysMask xor bit
                                            val updated = alarm.copy(
                                                repeatDaysMask = nextMask,
                                                skipNextEpochMillis = null
                                            )
                                            alarmDao.update(updated)
                                            if (updated.isEnabled) {
                                                AlarmScheduler.schedule(context, updated, now)
                                            }
                                        }
                                        nowMillis = System.currentTimeMillis()
                                    }
                                }
                            },
                            onToggleSkipNext = { nextTrigger ->
                                coroutineScope.launch {
                                    val now = System.currentTimeMillis()
                                    withContext(Dispatchers.IO) {
                                        val nextSkip = if (alarm.skipNextEpochMillis != null) {
                                            null
                                        } else {
                                            nextTrigger
                                        }
                                        val updated = alarm.copy(skipNextEpochMillis = nextSkip)
                                        alarmDao.update(updated)
                                        if (updated.isEnabled) {
                                            AlarmScheduler.schedule(context, updated, now)
                                        }
                                    }
                                    nowMillis = System.currentTimeMillis()
                                }
                            },
                            onDelete = {
                                alarmPendingDelete = alarm
                            }
                        )
                    }
                }
            }
        }

        // Playful Extended Floating Action Button
        ExtendedFloatingActionButton(
            onClick = {
                editingAlarm = null
                showEditorSheet = true
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.AddAlarm,
                    contentDescription = "New Alarm"
                )
            },
            text = {
                Text(
                    text = "New Alarm",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 96.dp)
        )
    }

    alarmPendingDelete?.let { pendingAlarm ->
        AlertDialog(
            onDismissRequest = { alarmPendingDelete = null },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                ExpressiveShapeIconBadge(
                    icon = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    polygon = MaterialShapes.Cookie9Sided,
                    size = 48.dp,
                    iconSize = 24.dp
                )
            },
            title = {
                Text(
                    text = "Delete alarm?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Remove \"${pendingAlarm.label}\"? Any scheduled smart wake window and bedtime reminder will be cancelled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        alarmPendingDelete = null
                        coroutineScope.launch {
                            withContext(Dispatchers.IO) {
                                AlarmScheduler.cancel(context, pendingAlarm.id)
                                alarmDao.deleteById(pendingAlarm.id)
                            }
                            nowMillis = System.currentTimeMillis()
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { alarmPendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showEditorSheet) {
        AlarmEditorSheet(
            initialAlarm = editingAlarm,
            manualSleepStartMillis = manualSleepStart,
            onDismiss = {
                showEditorSheet = false
                editingAlarm = null
            },
            onSave = { savedCandidate ->
                showEditorSheet = false
                editingAlarm = null
                coroutineScope.launch {
                    val now = System.currentTimeMillis()
                    withContext(Dispatchers.IO) {
                        val persisted = if (savedCandidate.id == 0L) {
                            val newId = alarmDao.insert(savedCandidate)
                            savedCandidate.copy(id = newId)
                        } else {
                            alarmDao.update(savedCandidate)
                            savedCandidate
                        }
                        AlarmScheduler.schedule(context, persisted, now)
                    }
                    nowMillis = System.currentTimeMillis()
                }
            },
            onDelete = { toDelete ->
                showEditorSheet = false
                editingAlarm = null
                coroutineScope.launch {
                    withContext(Dispatchers.IO) {
                        AlarmScheduler.cancel(context, toDelete.id)
                        alarmDao.deleteById(toDelete.id)
                    }
                    nowMillis = System.currentTimeMillis()
                }
            }
        )
    }
}

@Composable
private fun ExactAlarmPermissionBanner(
    onAllowClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                polygon = MaterialShapes.Cookie4Sided,
                size = 42.dp,
                iconSize = 20.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Exact alarms needed",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Allow exact alarm timing so your smart wake window fires right on time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAllowClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Allow Exact Alarms",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun NextAlarmHeroCard(
    nextAlarmPair: Pair<SmartAlarmEntity, Long>?,
    nowMillis: Long,
    onClick: () -> Unit
) {
    val sem = LocalSemanticColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "next_alarm_badge")
    val badgeRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 32_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sun_badge_rotation"
    )
    val badgePulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sun_badge_pulse"
    )

    if (nextAlarmPair == null) {
        ExpressiveHeroCard(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        scaleX = badgePulse
                        scaleY = badgePulse
                    }
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Rounded.Bedtime,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        polygon = MaterialShapes.Cookie9Sided,
                        size = 64.dp,
                        iconSize = 30.dp
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "No alarms scheduled",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap + to schedule a smart alarm or pick a quick nap below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    val (alarm, triggerMillis) = nextAlarmPair
    val countdown = remember(triggerMillis, nowMillis) {
        AlarmTimeCalculator.formatCountdown(triggerMillis, nowMillis)
    }
    val wakeTimeText = remember(triggerMillis) {
        formatClockMillis(triggerMillis)
    }
    val smartWindowStart = remember(alarm, triggerMillis) {
        AlarmTimeCalculator.computeSmartWindowStartMillis(alarm, triggerMillis)
    }
    val windowBadgeText = remember(alarm, smartWindowStart, triggerMillis) {
        if (smartWindowStart != null && alarm.smartWakeWindowMinutes > 0) {
            val startStr = formatClockShortMillis(smartWindowStart)
            val endStr = formatClockMillis(triggerMillis)
            "Smart window $startStr – $endStr"
        } else {
            "Exact wake"
        }
    }

    ExpressiveHeroCard(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "NEXT ALARM",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Rings in $countdown",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = wakeTimeText,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Text(
                    text = alarm.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = badgePulse
                    scaleY = badgePulse
                },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.graphicsLayer { rotationZ = badgeRotation }
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = Color.Transparent,
                        containerColor = sem.sunriseGold.copy(alpha = 0.28f),
                        polygon = MaterialShapes.Sunny,
                        size = 74.dp,
                        iconSize = 1.dp
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = "Next alarm armed",
                    tint = sem.sunriseGold,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = CircleShape,
            color = if (smartWindowStart != null) {
                sem.lightSleep.copy(alpha = 0.22f)
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)
            }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (smartWindowStart != null) {
                        Icons.Rounded.WbTwilight
                    } else {
                        Icons.Rounded.AlarmOn
                    },
                    contentDescription = null,
                    tint = if (smartWindowStart != null) {
                        sem.lightSleep
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = windowBadgeText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun QuickNapTile(
    spec: QuickNapSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "nap_tile_scale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed) 16.dp else 24.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "nap_tile_corner"
    )

    Surface(
        shape = RoundedCornerShape(corner),
        color = spec.accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.35f)),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(corner))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            ExpressiveShapeIconBadge(
                icon = spec.icon,
                contentDescription = spec.title,
                tint = spec.accent,
                containerColor = spec.accent.copy(alpha = 0.22f),
                polygon = MaterialShapes.Cookie4Sided,
                size = 36.dp,
                iconSize = 18.dp
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "${spec.minutes}m",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = spec.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SmartAlarmCard(
    alarm: SmartAlarmEntity,
    manualSleepStartMillis: Long?,
    nowMillis: Long,
    onCardClick: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleDayBit: (Int) -> Unit,
    onToggleSkipNext: (Long) -> Unit,
    onDelete: () -> Unit
) {
    val mode = remember(alarm.scheduleMode) {
        AlarmScheduleMode.fromName(alarm.scheduleMode)
    }

    val cardContainerColor by animateColorAsState(
        targetValue = if (alarm.isEnabled) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "alarm_card_bg"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (alarm.isEnabled) 1f else 0.62f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "alarm_card_alpha"
    )

    val nextTriggerMillis = remember(alarm, manualSleepStartMillis, nowMillis) {
        if (!alarm.isEnabled) {
            null
        } else {
            AlarmTimeCalculator.computeNextTriggerMillis(
                alarm = alarm,
                nowMillis = nowMillis,
                manualSleepStartMillis = manualSleepStartMillis
            )
        }
    }

    val unskippedNextMillis = remember(alarm, nowMillis) {
        if (mode == AlarmScheduleMode.FIXED_TIME && alarm.repeatDaysMask != 0 && alarm.isEnabled) {
            AlarmTimeCalculator.computeNextTriggerMillis(
                alarm = alarm.copy(skipNextEpochMillis = null),
                nowMillis = nowMillis
            )
        } else {
            null
        }
    }

    val sem = LocalSemanticColors.current
    val modeIcon = when (mode) {
        AlarmScheduleMode.FIXED_TIME -> Icons.Rounded.Alarm
        AlarmScheduleMode.SPECIFIC_DATE -> Icons.Rounded.CalendarMonth
        AlarmScheduleMode.SLEEP_DURATION -> Icons.Rounded.Bedtime
        AlarmScheduleMode.QUICK_NAP -> Icons.Rounded.Bolt
    }
    val modeAccent = when (mode) {
        AlarmScheduleMode.FIXED_TIME -> MaterialTheme.colorScheme.primary
        AlarmScheduleMode.SPECIFIC_DATE -> sem.sunriseCoral
        AlarmScheduleMode.SLEEP_DURATION -> sem.sleep
        AlarmScheduleMode.QUICK_NAP -> sem.sunriseGold
    }

    ExpressiveTonalCard(
        containerColor = cardContainerColor,
        onClick = onCardClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(contentAlpha),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Mode icon + Label + Schedule summary pill + Delete button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = modeIcon,
                        contentDescription = null,
                        tint = modeAccent,
                        containerColor = modeAccent.copy(alpha = 0.16f),
                        polygon = MaterialShapes.Cookie4Sided,
                        size = 32.dp,
                        iconSize = 17.dp
                    )
                    Text(
                        text = alarm.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Text(
                            text = AlarmTimeCalculator.formatRepeatSummary(alarm),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete alarm",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // Main Row: Huge tabular time + Bouncy Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    when (mode) {
                        AlarmScheduleMode.SLEEP_DURATION -> {
                            Text(
                                text = formatHoursMinutesCompact(alarm.targetSleepMinutes),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val estTrigger = nextTriggerMillis ?: AlarmTimeCalculator.computeNextTriggerMillis(
                                alarm = alarm.copy(scheduledTriggerMillis = null),
                                nowMillis = nowMillis,
                                manualSleepStartMillis = manualSleepStartMillis
                            )
                            if (estTrigger != null) {
                                Text(
                                    text = "Est. ${formatClockMillis(estTrigger)}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = sem.sleep,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        AlarmScheduleMode.QUICK_NAP -> {
                            val napTimeText = if (alarm.isEnabled && nextTriggerMillis != null) {
                                formatClockMillis(nextTriggerMillis)
                            } else {
                                "${alarm.targetSleepMinutes}m"
                            }
                            Text(
                                text = napTimeText,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (alarm.isEnabled && nextTriggerMillis != null) {
                                    "Rings in ${AlarmTimeCalculator.formatCountdown(nextTriggerMillis, nowMillis)}"
                                } else {
                                    "Tap switch to start ${alarm.targetSleepMinutes}m countdown"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AlarmScheduleMode.FIXED_TIME,
                        AlarmScheduleMode.SPECIFIC_DATE -> {
                            val clockText = remember(alarm.hour, alarm.minute) {
                                LocalTime.of(alarm.hour.coerceIn(0, 23), alarm.minute.coerceIn(0, 59))
                                    .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
                            }
                            Text(
                                text = clockText,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (alarm.isEnabled && nextTriggerMillis != null) {
                                Text(
                                    text = "Rings in ${AlarmTimeCalculator.formatCountdown(nextTriggerMillis, nowMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = onToggleEnabled
                )
            }

            // Compact interactive 7-day indicator row for repeating FIXED_TIME alarms
            if (mode == AlarmScheduleMode.FIXED_TIME && alarm.repeatDaysMask != 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    alarmDayIndicators.forEach { (bit, letter) ->
                        val active = (alarm.repeatDaysMask and bit) != 0
                        val pillColor by animateColorAsState(
                            targetValue = if (active) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "card_day_bg"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (active) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                            },
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "card_day_fg"
                        )
                        val scale by animateFloatAsState(
                            targetValue = if (active) 1f else 0.94f,
                            animationSpec = spring(
                                dampingRatio = 0.65f,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "card_day_scale"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(RoundedCornerShape(10.dp))
                                .background(pillColor)
                                .clickable(role = Role.Checkbox) {
                                    onToggleDayBit(bit)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                color = textColor
                            )
                        }
                    }
                }
            }

            // Feature tags row
            val vibPattern = VibrationPattern.fromName(alarm.vibrationPattern)
            val showAnyTag = alarm.smartWakeWindowMinutes > 0 ||
                alarm.gentleFadeSeconds > 0 ||
                vibPattern != VibrationPattern.OFF ||
                (alarm.bedtimeReminderMinutesBefore > 0 &&
                    (mode == AlarmScheduleMode.FIXED_TIME || mode == AlarmScheduleMode.SPECIFIC_DATE))

            if (showAnyTag) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (alarm.smartWakeWindowMinutes > 0) {
                        FeatureTagPill(
                            icon = Icons.Rounded.WbTwilight,
                            text = "Smart ${alarm.smartWakeWindowMinutes}m",
                            accent = sem.lightSleep
                        )
                    }
                    if (alarm.gentleFadeSeconds > 0) {
                        FeatureTagPill(
                            icon = Icons.Rounded.GraphicEq,
                            text = "Fade ${alarm.gentleFadeSeconds}s",
                            accent = sem.sunriseGold
                        )
                    }
                    if (vibPattern != VibrationPattern.OFF) {
                        FeatureTagPill(
                            icon = Icons.Rounded.Vibration,
                            text = vibPattern.label,
                            accent = sem.sleep
                        )
                    }
                    if (alarm.bedtimeReminderMinutesBefore > 0 &&
                        (mode == AlarmScheduleMode.FIXED_TIME || mode == AlarmScheduleMode.SPECIFIC_DATE)
                    ) {
                        FeatureTagPill(
                            icon = Icons.Rounded.Bedtime,
                            text = "Bedtime -${alarm.bedtimeReminderMinutesBefore}m",
                            accent = sem.sunriseCoral
                        )
                    }
                }
            }

            // Skip Next Occurrence pill for enabled repeating FIXED_TIME alarms
            if (mode == AlarmScheduleMode.FIXED_TIME &&
                alarm.repeatDaysMask != 0 &&
                alarm.isEnabled &&
                (unskippedNextMillis != null || alarm.skipNextEpochMillis != null)
            ) {
                val isSkipped = AlarmTimeCalculator.isNextOccurrenceSkipped(alarm, nowMillis)
                if (isSkipped) {
                    Surface(
                        shape = CircleShape,
                        color = sem.temp.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, sem.temp.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                onToggleSkipNext(unskippedNextMillis ?: nowMillis)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = null,
                                tint = sem.temp,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Skipping next · Undo",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else if (unskippedNextMillis != null) {
                    OutlinedButton(
                        onClick = { onToggleSkipNext(unskippedNextMillis) },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Skip next",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureTagPill(
    icon: ImageVector,
    text: String,
    accent: Color
) {
    Surface(
        shape = CircleShape,
        color = accent.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun formatClockMillis(millis: Long): String {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
}

private fun formatClockShortMillis(millis: Long): String {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("h:mm", Locale.getDefault()))
}

private fun formatHoursMinutesCompact(totalMinutes: Int): String {
    val safe = totalMinutes.coerceAtLeast(1)
    val h = safe / 60
    val m = safe % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}
