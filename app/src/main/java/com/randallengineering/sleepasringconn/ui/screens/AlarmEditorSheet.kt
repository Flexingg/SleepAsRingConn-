@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class
)

package com.randallengineering.sleepasringconn.ui.screens

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.randallengineering.sleepasringconn.alarm.AlarmScheduleMode
import com.randallengineering.sleepasringconn.alarm.AlarmTimeCalculator
import com.randallengineering.sleepasringconn.alarm.VibrationPattern
import com.randallengineering.sleepasringconn.data.SmartAlarmEntity
import com.randallengineering.sleepasringconn.ui.components.ExpressivePillToggleBar
import com.randallengineering.sleepasringconn.ui.components.ExpressiveShapeIconBadge
import com.randallengineering.sleepasringconn.ui.theme.LocalSemanticColors
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private data class DayChipSpec(
    val bit: Int,
    val letter: String,
    val fullName: String
)

private val orderedEditorDays = listOf(
    DayChipSpec(AlarmTimeCalculator.DAY_SUN, "S", "Sunday"),
    DayChipSpec(AlarmTimeCalculator.DAY_MON, "M", "Monday"),
    DayChipSpec(AlarmTimeCalculator.DAY_TUE, "T", "Tuesday"),
    DayChipSpec(AlarmTimeCalculator.DAY_WED, "W", "Wednesday"),
    DayChipSpec(AlarmTimeCalculator.DAY_THU, "T", "Thursday"),
    DayChipSpec(AlarmTimeCalculator.DAY_FRI, "F", "Friday"),
    DayChipSpec(AlarmTimeCalculator.DAY_SAT, "S", "Saturday")
)

private data class CyclePreset(
    val minutes: Int,
    val title: String,
    val subtitle: String
)

private val cyclePresets = listOf(
    CyclePreset(270, "4.5h", "3 cycles"),
    CyclePreset(360, "6h", "4 cycles"),
    CyclePreset(450, "7.5h", "5 cycles"),
    CyclePreset(540, "9h", "6 cycles")
)

private val smartWindowChoices = listOf(0, 10, 15, 20, 30, 45)
private val fadeChoices = listOf(0, 30, 60, 120, 300)
private val snoozeChoices = listOf(5, 9, 10, 15)
private val maxSnoozeChoices = listOf(1, 2, 3, 5)
private val bedtimeChoices = listOf(0, 15, 30, 45, 60)
private val quickNapChoices = listOf(15, 20, 30, 45, 60, 90)

@Composable
fun AlarmEditorSheet(
    initialAlarm: SmartAlarmEntity?,
    manualSleepStartMillis: Long?,
    onDismiss: () -> Unit,
    onSave: (SmartAlarmEntity) -> Unit,
    onDelete: ((SmartAlarmEntity) -> Unit)? = null
) {
    val context = LocalContext.current
    val isEditing = initialAlarm != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialMode = remember(initialAlarm) {
        AlarmScheduleMode.fromName(initialAlarm?.scheduleMode)
    }
    var scheduleMode by remember(initialAlarm) { mutableStateOf(initialMode) }
    var label by remember(initialAlarm) {
        mutableStateOf(initialAlarm?.label ?: "Morning Alarm")
    }
    var hour by remember(initialAlarm) { mutableIntStateOf(initialAlarm?.hour ?: 7) }
    var minute by remember(initialAlarm) { mutableIntStateOf(initialAlarm?.minute ?: 0) }
    var repeatDaysMask by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm?.repeatDaysMask ?: AlarmTimeCalculator.WEEKDAYS)
    }
    var specificDateEpochDay by remember(initialAlarm) {
        mutableLongStateOf(
            initialAlarm?.specificDateEpochDay ?: LocalDate.now().plusDays(1).toEpochDay()
        )
    }
    var targetSleepMinutes by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm?.targetSleepMinutes ?: 450)
    }
    var smartWakeWindowMinutes by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm?.smartWakeWindowMinutes ?: 20)
    }
    var gentleFadeSeconds by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm?.gentleFadeSeconds ?: 60)
    }
    var vibrationPattern by remember(initialAlarm) {
        mutableStateOf(VibrationPattern.fromName(initialAlarm?.vibrationPattern))
    }
    var ringtoneUri by remember(initialAlarm) {
        mutableStateOf(initialAlarm?.ringtoneUri)
    }
    var snoozeMinutes by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm?.snoozeMinutes ?: 9)
    }
    var maxSnoozes by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm?.maxSnoozes ?: 3)
    }
    var bedtimeReminderMinutesBefore by remember(initialAlarm) {
        mutableIntStateOf(initialAlarm?.bedtimeReminderMinutesBefore ?: 30)
    }

    var showTimePickerDialog by remember { mutableStateOf(false) }

    val ringtoneLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data ?: return@rememberLauncherForActivityResult
        @Suppress("DEPRECATION")
        val pickedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
        } else {
            data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        }
        ringtoneUri = pickedUri?.toString()
    }

    val ringtoneTitle = remember(ringtoneUri) {
        resolveRingtoneTitle(context, ringtoneUri)
    }

    val sem = LocalSemanticColors.current
    val modeOptions = remember {
        listOf(
            "Fixed" to Icons.Rounded.Alarm,
            "Date" to Icons.Rounded.CalendarMonth,
            "Cycles" to Icons.Rounded.Bedtime,
            "Nap" to Icons.Rounded.Bolt
        )
    }
    val selectedModeIndex = when (scheduleMode) {
        AlarmScheduleMode.FIXED_TIME -> 0
        AlarmScheduleMode.SPECIFIC_DATE -> 1
        AlarmScheduleMode.SLEEP_DURATION -> 2
        AlarmScheduleMode.QUICK_NAP -> 3
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val previewEntity = remember(
        scheduleMode,
        hour,
        minute,
        repeatDaysMask,
        specificDateEpochDay,
        targetSleepMinutes
    ) {
        SmartAlarmEntity(
            hour = hour,
            minute = minute,
            scheduleMode = scheduleMode.name,
            repeatDaysMask = repeatDaysMask,
            specificDateEpochDay = if (scheduleMode == AlarmScheduleMode.SPECIFIC_DATE) {
                specificDateEpochDay
            } else {
                null
            },
            targetSleepMinutes = targetSleepMinutes
        )
    }
    val isSpecificDateInPast = scheduleMode == AlarmScheduleMode.SPECIFIC_DATE &&
        AlarmTimeCalculator.computeNextTriggerMillis(previewEntity, nowMillis) == null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = when (scheduleMode) {
                            AlarmScheduleMode.FIXED_TIME -> Icons.Rounded.Alarm
                            AlarmScheduleMode.SPECIFIC_DATE -> Icons.Rounded.CalendarMonth
                            AlarmScheduleMode.SLEEP_DURATION -> Icons.Rounded.NightsStay
                            AlarmScheduleMode.QUICK_NAP -> Icons.Rounded.Bolt
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        polygon = MaterialShapes.Cookie9Sided,
                        size = 44.dp,
                        iconSize = 22.dp
                    )
                    Column {
                        Text(
                            text = if (isEditing) "Edit Smart Alarm" else "New Smart Alarm",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = scheduleMode.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable Editor Body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Schedule Mode Selector
                ExpressivePillToggleBar(
                    options = modeOptions,
                    selectedIndex = selectedModeIndex,
                    onSelected = { idx ->
                        val nextMode = when (idx) {
                            0 -> AlarmScheduleMode.FIXED_TIME
                            1 -> AlarmScheduleMode.SPECIFIC_DATE
                            2 -> AlarmScheduleMode.SLEEP_DURATION
                            else -> AlarmScheduleMode.QUICK_NAP
                        }
                        if (nextMode != scheduleMode) {
                            scheduleMode = nextMode
                            when (nextMode) {
                                AlarmScheduleMode.QUICK_NAP -> {
                                    if (targetSleepMinutes > 120) targetSleepMinutes = 20
                                    smartWakeWindowMinutes = clampQuickNapSmartWake(
                                        targetMinutes = targetSleepMinutes,
                                        currentWindow = smartWakeWindowMinutes
                                    )
                                    if (!isEditing && label == "Morning Alarm") label = "Power Nap"
                                }
                                AlarmScheduleMode.SLEEP_DURATION -> {
                                    if (targetSleepMinutes < 180) targetSleepMinutes = 450
                                    if (smartWakeWindowMinutes > targetSleepMinutes / 3) {
                                        smartWakeWindowMinutes = targetSleepMinutes / 3
                                    }
                                    if (!isEditing && label == "Power Nap") label = "Sleep Cycle Alarm"
                                }
                                AlarmScheduleMode.FIXED_TIME,
                                AlarmScheduleMode.SPECIFIC_DATE -> {
                                    if (!isEditing && (label == "Power Nap" || label == "Sleep Cycle Alarm")) {
                                        label = "Morning Alarm"
                                    }
                                }
                            }
                        }
                    }
                )

                // Mode-specific Scheduling Hero Panel
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = scheduleMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "editor_mode_content"
                    ) { mode ->
                        when (mode) {
                            AlarmScheduleMode.FIXED_TIME -> {
                                FixedTimeEditorSection(
                                    hour = hour,
                                    minute = minute,
                                    repeatDaysMask = repeatDaysMask,
                                    onOpenTimePicker = { showTimePickerDialog = true },
                                    onToggleDayBit = { bit ->
                                        repeatDaysMask = repeatDaysMask xor bit
                                    },
                                    onSetMask = { mask -> repeatDaysMask = mask }
                                )
                            }

                            AlarmScheduleMode.SPECIFIC_DATE -> {
                                SpecificDateEditorSection(
                                    hour = hour,
                                    minute = minute,
                                    specificDateEpochDay = specificDateEpochDay,
                                    isInPast = isSpecificDateInPast,
                                    onOpenTimePicker = { showTimePickerDialog = true },
                                    onOpenDatePicker = {
                                        val selectedDate = LocalDate.ofEpochDay(specificDateEpochDay)
                                        val dialog = DatePickerDialog(
                                            context,
                                            { _, year, monthZeroBased, dayOfMonth ->
                                                specificDateEpochDay = LocalDate.of(
                                                    year,
                                                    monthZeroBased + 1,
                                                    dayOfMonth
                                                ).toEpochDay()
                                                nowMillis = System.currentTimeMillis()
                                            },
                                            selectedDate.year,
                                            selectedDate.monthValue - 1,
                                            selectedDate.dayOfMonth
                                        )
                                        dialog.datePicker.minDate = System.currentTimeMillis() - 60_000L
                                        dialog.show()
                                    }
                                )
                            }

                            AlarmScheduleMode.SLEEP_DURATION -> {
                                SleepDurationEditorSection(
                                    targetSleepMinutes = targetSleepMinutes,
                                    manualSleepStartMillis = manualSleepStartMillis,
                                    nowMillis = nowMillis,
                                    onTargetSleepChanged = { targetSleepMinutes = it }
                                )
                            }

                            AlarmScheduleMode.QUICK_NAP -> {
                                QuickNapEditorSection(
                                    targetSleepMinutes = targetSleepMinutes,
                                    nowMillis = nowMillis,
                                    onDurationSelected = { mins ->
                                        targetSleepMinutes = mins
                                        smartWakeWindowMinutes = clampQuickNapSmartWake(
                                            targetMinutes = mins,
                                            currentWindow = smartWakeWindowMinutes
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Alarm Label
                OutlinedTextField(
                    value = label,
                    onValueChange = { if (it.length <= 40) label = it },
                    label = { Text("Alarm label") },
                    placeholder = { Text("Morning Alarm") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Smart Wake Window Section
                val isDurationMode = scheduleMode == AlarmScheduleMode.QUICK_NAP ||
                    scheduleMode == AlarmScheduleMode.SLEEP_DURATION
                val maxSmartWindow = if (isDurationMode) {
                    if (targetSleepMinutes < 30) 0 else targetSleepMinutes / 3
                } else {
                    Int.MAX_VALUE
                }
                val visibleSmartChoices = remember(maxSmartWindow) {
                    smartWindowChoices.filter { mins -> mins == 0 || mins <= maxSmartWindow }
                }

                EditorSectionCard(
                    title = "RingConn Smart Wake",
                    icon = Icons.Rounded.WbTwilight,
                    accentColor = sem.lightSleep,
                    caption = "Watches your ring's live heart rate and movement inside the window to wake you during light sleep."
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        visibleSmartChoices.forEach { mins ->
                            val selected = smartWakeWindowMinutes == mins
                            ExpressiveChoicePill(
                                label = if (mins == 0) "Off" else "${mins}m",
                                selected = selected,
                                selectedColor = sem.lightSleep,
                                onClick = { smartWakeWindowMinutes = mins }
                            )
                        }
                    }

                    if (scheduleMode == AlarmScheduleMode.QUICK_NAP && targetSleepMinutes < 30) {
                        Text(
                            text = "Smart wake disabled for naps under 30m",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Gentle Wake & Sound Section
                EditorSectionCard(
                    title = "Gentle Wake & Sound",
                    icon = Icons.Rounded.GraphicEq,
                    accentColor = sem.sunriseGold
                ) {
                    Text(
                        text = "Gradual fade-in",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        fadeChoices.forEach { secs ->
                            ExpressiveChoicePill(
                                label = formatFadeLabel(secs),
                                selected = gentleFadeSeconds == secs,
                                selectedColor = sem.sunriseGold,
                                onClick = { gentleFadeSeconds = secs }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Vibration pattern",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VibrationPattern.entries.forEach { pattern ->
                            ExpressiveChoicePill(
                                label = pattern.label,
                                selected = vibrationPattern == pattern,
                                selectedColor = sem.sleep,
                                onClick = { vibrationPattern = pattern }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Ringtone Picker Row
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(role = Role.Button) {
                                val pickerIntent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                    putExtra(
                                        RingtoneManager.EXTRA_RINGTONE_TYPE,
                                        RingtoneManager.TYPE_ALARM
                                    )
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Choose Alarm Sound")
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                    val existingUri = ringtoneUri
                                        ?.takeIf { it.isNotBlank() }
                                        ?.let { Uri.parse(it) }
                                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                                }
                                runCatching {
                                    ringtoneLauncher.launch(pickerIntent)
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        "No alarm sound picker available on this device",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "Alarm sound",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = ringtoneTitle,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = "Change",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Snooze & Bedtime Wind-Down Section
                EditorSectionCard(
                    title = "Snooze & Bedtime Cue",
                    icon = Icons.Rounded.Snooze,
                    accentColor = sem.sunriseCoral
                ) {
                    Text(
                        text = "Snooze duration",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        snoozeChoices.forEach { mins ->
                            ExpressiveChoicePill(
                                label = "${mins}m",
                                selected = snoozeMinutes == mins,
                                selectedColor = sem.sunriseCoral,
                                onClick = { snoozeMinutes = mins }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Max snoozes",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        maxSnoozeChoices.forEach { count ->
                            ExpressiveChoicePill(
                                label = "${count}×",
                                selected = maxSnoozes == count,
                                selectedColor = sem.sunriseCoral,
                                onClick = { maxSnoozes = count }
                            )
                        }
                    }

                    if (scheduleMode == AlarmScheduleMode.FIXED_TIME ||
                        scheduleMode == AlarmScheduleMode.SPECIFIC_DATE
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Bedtime wind-down reminder",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            bedtimeChoices.forEach { mins ->
                                ExpressiveChoicePill(
                                    label = if (mins == 0) "Off" else "${mins}m before",
                                    selected = bedtimeReminderMinutesBefore == mins,
                                    selectedColor = sem.sleep,
                                    onClick = { bedtimeReminderMinutesBefore = mins }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            // Bottom Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (initialAlarm != null && onDelete != null) {
                    FilledTonalButton(
                        onClick = { onDelete(initialAlarm) },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete alarm",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Text("Cancel")
                }

                Button(
                    enabled = !isSpecificDateInPast,
                    onClick = {
                        val saveNow = System.currentTimeMillis()
                        val cleanedLabel = label.trim().ifBlank {
                            when (scheduleMode) {
                                AlarmScheduleMode.QUICK_NAP -> "${targetSleepMinutes}m Nap"
                                AlarmScheduleMode.SLEEP_DURATION -> "Sleep Cycle Alarm"
                                else -> "Morning Alarm"
                            }
                        }
                        val base = (initialAlarm ?: SmartAlarmEntity()).copy(
                            label = cleanedLabel,
                            hour = hour,
                            minute = minute,
                            isEnabled = true,
                            scheduleMode = scheduleMode.name,
                            repeatDaysMask = if (scheduleMode == AlarmScheduleMode.FIXED_TIME) {
                                repeatDaysMask
                            } else {
                                0
                            },
                            specificDateEpochDay = if (scheduleMode == AlarmScheduleMode.SPECIFIC_DATE) {
                                specificDateEpochDay
                            } else {
                                null
                            },
                            targetSleepMinutes = targetSleepMinutes,
                            smartWakeWindowMinutes = smartWakeWindowMinutes,
                            gentleFadeSeconds = gentleFadeSeconds,
                            vibrationPattern = vibrationPattern.name,
                            ringtoneUri = ringtoneUri,
                            snoozeMinutes = snoozeMinutes,
                            maxSnoozes = maxSnoozes,
                            bedtimeReminderMinutesBefore = bedtimeReminderMinutesBefore,
                            skipNextEpochMillis = null,
                            scheduledTriggerMillis = null
                        )
                        val computedTrigger = when (scheduleMode) {
                            AlarmScheduleMode.SLEEP_DURATION,
                            AlarmScheduleMode.QUICK_NAP -> AlarmTimeCalculator.computeNextTriggerMillis(
                                alarm = base,
                                nowMillis = saveNow,
                                manualSleepStartMillis = manualSleepStartMillis
                            )
                            else -> null
                        }
                        onSave(base.copy(scheduledTriggerMillis = computedTrigger))
                    },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save Alarm",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showTimePickerDialog) {
        val timePickerState = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = DateFormat.is24HourFormat(context)
        )
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    text = "Set Wake Time",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        hour = timePickerState.hour
                        minute = timePickerState.minute
                        nowMillis = System.currentTimeMillis()
                        showTimePickerDialog = false
                    },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Set Time")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun FixedTimeEditorSection(
    hour: Int,
    minute: Int,
    repeatDaysMask: Int,
    onOpenTimePicker: () -> Unit,
    onToggleDayBit: (Int) -> Unit,
    onSetMask: (Int) -> Unit
) {
    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BigTimePickerButton(
            hour = hour,
            minute = minute,
            subtitle = "Tap to pick wake time",
            onClick = onOpenTimePicker
        )

        // 7-day squircle toggles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            orderedEditorDays.forEach { day ->
                val isSelected = (repeatDaysMask and day.bit) != 0
                BouncyDayTogglePill(
                    letter = day.letter,
                    selected = isSelected,
                    onClick = { onToggleDayBit(day.bit) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick repeat presets
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ExpressiveChoicePill(
                label = "Weekdays",
                selected = repeatDaysMask == AlarmTimeCalculator.WEEKDAYS,
                selectedColor = MaterialTheme.colorScheme.primary,
                onClick = { onSetMask(AlarmTimeCalculator.WEEKDAYS) }
            )
            ExpressiveChoicePill(
                label = "Weekends",
                selected = repeatDaysMask == AlarmTimeCalculator.WEEKENDS,
                selectedColor = MaterialTheme.colorScheme.primary,
                onClick = { onSetMask(AlarmTimeCalculator.WEEKENDS) }
            )
            ExpressiveChoicePill(
                label = "Every day",
                selected = repeatDaysMask == AlarmTimeCalculator.EVERY_DAY,
                selectedColor = MaterialTheme.colorScheme.primary,
                onClick = { onSetMask(AlarmTimeCalculator.EVERY_DAY) }
            )
            ExpressiveChoicePill(
                label = "Once",
                selected = repeatDaysMask == 0,
                selectedColor = MaterialTheme.colorScheme.primary,
                onClick = { onSetMask(0) }
            )
        }
    }
}

@Composable
private fun SpecificDateEditorSection(
    hour: Int,
    minute: Int,
    specificDateEpochDay: Long,
    isInPast: Boolean,
    onOpenTimePicker: () -> Unit,
    onOpenDatePicker: () -> Unit
) {
    val dateFormatted = remember(specificDateEpochDay) {
        LocalDate.ofEpochDay(specificDateEpochDay)
            .format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US))
    }

    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BigTimePickerButton(
            hour = hour,
            minute = minute,
            subtitle = "Tap to pick wake time",
            onClick = onOpenTimePicker
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .clickable(role = Role.Button, onClick = onOpenDatePicker)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null
                    )
                    Column {
                        Text(
                            text = "Alarm date",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = dateFormatted,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "Pick Date",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isInPast) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Selected date & time is in the past",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun SleepDurationEditorSection(
    targetSleepMinutes: Int,
    manualSleepStartMillis: Long?,
    nowMillis: Long,
    onTargetSleepChanged: (Int) -> Unit
) {
    val sem = LocalSemanticColors.current
    val clamped = targetSleepMinutes.coerceIn(180, 660)
    val previewTrigger = remember(clamped, manualSleepStartMillis, nowMillis) {
        val dummy = SmartAlarmEntity(
            scheduleMode = AlarmScheduleMode.SLEEP_DURATION.name,
            targetSleepMinutes = clamped,
            scheduledTriggerMillis = null
        )
        AlarmTimeCalculator.computeNextTriggerMillis(
            alarm = dummy,
            nowMillis = nowMillis,
            manualSleepStartMillis = manualSleepStartMillis
        )
    }
    val estWakeFormatted = remember(previewTrigger) {
        previewTrigger?.let {
            Instant.ofEpochMilli(it)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
        } ?: "--"
    }

    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "TARGET SLEEP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = formatDurationHoursMinutes(clamped),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Est. wake",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = estWakeFormatted,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Cycle Preset Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            cyclePresets.forEach { preset ->
                val selected = clamped == preset.minutes
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) {
                        sem.sleep.copy(alpha = 0.22f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    border = if (selected) {
                        BorderStroke(1.5.dp, sem.sleep)
                    } else {
                        null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(role = Role.Button) {
                            onTargetSleepChanged(preset.minutes)
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = preset.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.Bold,
                            color = if (selected) sem.sleep else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = preset.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Stepped Slider 180..660 in 15m steps -> 32 steps
        Slider(
            value = clamped.toFloat(),
            onValueChange = { raw ->
                val snapped = ((raw / 15f).roundToInt() * 15).coerceIn(180, 660)
                onTargetSleepChanged(snapped)
            },
            valueRange = 180f..660f,
            steps = 31,
            colors = SliderDefaults.colors(
                thumbColor = sem.sleep,
                activeTrackColor = sem.sleep
            )
        )

        Text(
            text = if (manualSleepStartMillis != null) {
                "Anchored to your active manual sleep session."
            } else {
                "Includes a 15m sleep-onset buffer from when armed."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuickNapEditorSection(
    targetSleepMinutes: Int,
    nowMillis: Long,
    onDurationSelected: (Int) -> Unit
) {
    val sem = LocalSemanticColors.current
    val safeMins = targetSleepMinutes.coerceIn(5, 180)
    val wakeText = remember(safeMins, nowMillis) {
        Instant.ofEpochMilli(nowMillis + safeMins * 60_000L)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
    }

    Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "NAP TIMER",
                    style = MaterialTheme.typography.labelSmall,
                    color = sem.sunriseGold
                )
                Text(
                    text = "${safeMins} min",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Wakes at",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = wakeText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickNapChoices.forEach { mins ->
                ExpressiveChoicePill(
                    label = "${mins}m",
                    selected = safeMins == mins,
                    selectedColor = sem.sunriseGold,
                    onClick = { onDurationSelected(mins) }
                )
            }
        }
    }
}

@Composable
private fun BigTimePickerButton(
    hour: Int,
    minute: Int,
    subtitle: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "time_btn_scale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed) 18.dp else 28.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "time_btn_corner"
    )
    val formatted = remember(hour, minute) {
        LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
            .format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
    }

    Surface(
        shape = RoundedCornerShape(corner),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .fillMaxWidth()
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = "Edit time",
                    modifier = Modifier
                        .padding(12.dp)
                        .size(24.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun BouncyDayTogglePill(
    letter: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "day_bg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "day_fg"
    )
    val corner by animateDpAsState(
        targetValue = if (selected) 16.dp else 24.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "day_corner"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = 0.6f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "day_scale"
    )

    Box(
        modifier = modifier
            .height(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(corner))
            .background(bgColor)
            .clickable(role = Role.Checkbox, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = fgColor
        )
    }
}

@Composable
private fun EditorSectionCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    caption: String? = null,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = icon,
                    contentDescription = null,
                    tint = accentColor,
                    containerColor = accentColor.copy(alpha = 0.16f),
                    polygon = MaterialShapes.Cookie4Sided,
                    size = 34.dp,
                    iconSize = 18.dp
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (!caption.isNullOrBlank()) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@Composable
private fun ExpressiveChoicePill(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            selectedColor.copy(alpha = 0.22f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "choice_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "choice_fg"
    )
    val corner by animateDpAsState(
        targetValue = if (selected) 16.dp else 24.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "choice_corner"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "choice_scale"
    )

    Surface(
        shape = RoundedCornerShape(corner),
        color = containerColor,
        border = if (selected) BorderStroke(1.5.dp, selectedColor) else null,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(corner))
            .clickable(role = Role.RadioButton, onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

private fun formatDurationHoursMinutes(totalMinutes: Int): String {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return when {
        h > 0 && m > 0 -> "${h}h ${m}m"
        h > 0 -> "${h}h"
        else -> "${m}m"
    }
}

private fun formatFadeLabel(seconds: Int): String = when {
    seconds <= 0 -> "Off"
    seconds < 60 -> "${seconds}s"
    else -> "${seconds / 60}m"
}

private fun clampQuickNapSmartWake(targetMinutes: Int, currentWindow: Int): Int {
    if (targetMinutes < 30) return 0
    val maxWindow = targetMinutes / 3
    return if (targetMinutes >= 45 && currentWindow > maxWindow) {
        minOf(10, maxWindow)
    } else {
        minOf(currentWindow, maxWindow)
    }
}

private fun resolveRingtoneTitle(context: Context, uriString: String?): String {
    val parsed = uriString?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
        ?: return "Default alarm sound"
    return runCatching {
        RingtoneManager.getRingtone(context, parsed)?.getTitle(context)
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Default alarm sound"
}
