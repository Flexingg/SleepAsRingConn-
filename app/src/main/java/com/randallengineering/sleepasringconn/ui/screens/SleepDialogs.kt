@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.randallengineering.sleepasringconn.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.randallengineering.sleepasringconn.analytics.SleepSession
import com.randallengineering.sleepasringconn.ui.components.ExpressivePillToggleBar
import com.randallengineering.sleepasringconn.ui.components.ExpressiveShapeIconBadge
import com.randallengineering.sleepasringconn.ui.theme.LocalSemanticColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Confirmation dialog before permanently deleting or suppressing a sleep or nap session.
 */
@Composable
fun ExpressiveDeleteSessionConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            ExpressiveShapeIconBadge(
                icon = Icons.Rounded.DeleteOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                polygon = MaterialShapes.Cookie9Sided,
                size = 52.dp,
                iconSize = 26.dp
            )
        },
        title = {
            Text(
                text = "Delete Session?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "Remove this sleep session? It will no longer appear in your sleep or nap history, " +
                    "and it will be removed from Health Connect on the next sync. It won't be detected again.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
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
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Expressive dialog to adjust start/end times and category (Overnight vs Nap) of a sleep session.
 * Also supports Reset Auto (for edited sessions) and Delete.
 */
@Composable
fun ExpressiveEditSleepSessionDialog(
    session: SleepSession,
    onDismiss: () -> Unit,
    onSave: (newStart: Long, newEnd: Long, isNap: Boolean) -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit,
    isAddMode: Boolean = false
) {
    var startMillis by remember(session.originalStartTimeMillis) { mutableLongStateOf(session.startTimeMillis) }
    var endMillis by remember(session.originalStartTimeMillis) { mutableLongStateOf(session.endTimeMillis) }
    var isNap by remember(session.originalStartTimeMillis) { mutableStateOf(session.isNap) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val isValidWindow = endMillis > startMillis
    val durMinutes = maxOf(0, ((endMillis - startMillis) / 60_000L).toInt())
    val durHours = durMinutes / 60
    val durMinsRem = durMinutes % 60
    val durText = if (durHours > 0) "${durHours}h ${durMinsRem}m" else "${durMinsRem}m"

    val sem = LocalSemanticColors.current
    val categoryAccent by animateColorAsState(
        targetValue = if (isNap) sem.temp else sem.sleep,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "edit_dialog_accent"
    )

    if (showDeleteConfirm) {
        ExpressiveDeleteSessionConfirmDialog(
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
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
                            icon = if (isNap) Icons.Rounded.WbSunny else Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = categoryAccent,
                            containerColor = categoryAccent.copy(alpha = 0.16f),
                            polygon = if (isNap) MaterialShapes.Sunny else MaterialShapes.Cookie9Sided,
                            size = 44.dp,
                            iconSize = 22.dp
                        )
                        Column {
                            Text(
                                text = if (isAddMode) "Add Sleep / Nap" else "Edit Sleep Times",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isAddMode) "Log a manual rest window" else "Refine bed & wake boundaries",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Category Toggle Pill Bar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Session Category",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ExpressivePillToggleBar(
                        options = listOf(
                            "Overnight" to Icons.Rounded.Bedtime,
                            "Nap" to Icons.Rounded.WbSunny
                        ),
                        selectedIndex = if (isNap) 1 else 0,
                        onSelected = { idx -> isNap = (idx == 1) }
                    )
                }

                // Live Duration & Validation Banner
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (isValidWindow) {
                        categoryAccent.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isValidWindow) {
                            categoryAccent.copy(alpha = 0.28f)
                        } else {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Total Sleep Window",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isValidWindow) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                }
                            )
                            Text(
                                text = if (isValidWindow) durText else "Invalid Window",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isValidWindow) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                }
                            )
                        }

                        AnimatedVisibility(
                            visible = !isValidWindow,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "End must be after start",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Start Time Picker & Nudges
                ExpressiveTimeAdjustCard(
                    label = "Sleep Start (Bedtime / Onset)",
                    timestampMillis = startMillis,
                    accentColor = categoryAccent,
                    onAdjust = { deltaMin ->
                        startMillis += deltaMin * 60_000L
                    },
                    onPickTime = { hour, minute ->
                        val cal = Calendar.getInstance().apply {
                            timeInMillis = startMillis
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                        }
                        startMillis = cal.timeInMillis
                    },
                    onPickDate = { year, month, day ->
                        val cal = Calendar.getInstance().apply {
                            timeInMillis = startMillis
                            set(Calendar.YEAR, year)
                            set(Calendar.MONTH, month)
                            set(Calendar.DAY_OF_MONTH, day)
                        }
                        startMillis = cal.timeInMillis
                    }
                )

                // End Time Picker & Nudges
                ExpressiveTimeAdjustCard(
                    label = "Sleep End (Wake-up Time)",
                    timestampMillis = endMillis,
                    accentColor = sem.awake,
                    onAdjust = { deltaMin ->
                        endMillis += deltaMin * 60_000L
                    },
                    onPickTime = { hour, minute ->
                        val cal = Calendar.getInstance().apply {
                            timeInMillis = endMillis
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                        }
                        endMillis = cal.timeInMillis
                    },
                    onPickDate = { year, month, day ->
                        val cal = Calendar.getInstance().apply {
                            timeInMillis = endMillis
                            set(Calendar.YEAR, year)
                            set(Calendar.MONTH, month)
                            set(Calendar.DAY_OF_MONTH, day)
                        }
                        endMillis = cal.timeInMillis
                    }
                )

                // Reset Auto / Delete utility row (edit mode)
                if (!isAddMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (session.isUserEdited) {
                            TextButton(
                                onClick = onReset,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Reset Auto", fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }

                        TextButton(
                            onClick = { showDeleteConfirm = true },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Delete", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Bottom Save / Cancel Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            if (isValidWindow) {
                                onSave(startMillis, endMillis, isNap)
                            }
                        },
                        enabled = isValidWindow,
                        shape = CircleShape,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isAddMode) "Save Session" else "Save Changes",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Expressive dialog to log a manual sleep or daytime nap session.
 */
@Composable
fun ExpressiveAddSleepSessionDialog(
    onDismiss: () -> Unit,
    onSave: (startTime: Long, endTime: Long, isNap: Boolean) -> Unit
) {
    val now = remember { System.currentTimeMillis() }
    val oneHourAgo = remember(now) { now - 60 * 60 * 1000L }

    val syntheticSession = remember(now, oneHourAgo) {
        SleepSession(
            startTimeMillis = oneHourAgo,
            endTimeMillis = now,
            totalInBedMinutes = 60,
            sleepDurationMinutes = 55,
            awakeMinutes = 5,
            lightMinutes = 35,
            deepMinutes = 10,
            remMinutes = 10,
            averageHeartRate = null,
            averageHrvRmssd = null,
            averageSpo2 = null,
            averageRespiratoryRate = null,
            sleepScore = 80,
            epochs = emptyList(),
            isNap = true,
            sessionLabel = "Daytime Nap",
            isUserEdited = false
        )
    }

    ExpressiveEditSleepSessionDialog(
        session = syntheticSession,
        onDismiss = onDismiss,
        onSave = onSave,
        onReset = onDismiss,
        onDelete = onDismiss,
        isAddMode = true
    )
}

@Composable
private fun ExpressiveTimeAdjustCard(
    label: String,
    timestampMillis: Long,
    accentColor: Color,
    onAdjust: (Int) -> Unit,
    onPickTime: (Int, Int) -> Unit,
    onPickDate: (Int, Int, Int) -> Unit
) {
    val context = LocalContext.current
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val dateFmt = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = timeFmt.format(Date(timestampMillis)),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor
                        )
                        Text(
                            text = dateFmt.format(Date(timestampMillis)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilledTonalButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
                                TimePickerDialog(
                                    context,
                                    { _, h, m -> onPickTime(h, m) },
                                    cal.get(Calendar.HOUR_OF_DAY),
                                    cal.get(Calendar.MINUTE),
                                    DateFormat.is24HourFormat(context)
                                ).show()
                            },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Time", style = MaterialTheme.typography.labelMedium)
                        }

                        FilledTonalButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d -> onPickDate(y, m, d) },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Date", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // Quick Nudge Pills: -30m, -15m, +15m, +30m
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-30, -15, 15, 30).forEach { delta ->
                        NudgePillButton(
                            label = if (delta > 0) "+${delta}m" else "${delta}m",
                            accentColor = accentColor,
                            onClick = { onAdjust(delta) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NudgePillButton(
    label: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = 0.6f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "nudge_scale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed) 10.dp else 18.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "nudge_corner"
    )
    val shape = RoundedCornerShape(corner)

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick
            ),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = accentColor
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
