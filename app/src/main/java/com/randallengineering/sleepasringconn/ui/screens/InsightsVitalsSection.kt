@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.randallengineering.sleepasringconn.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.randallengineering.sleepasringconn.data.AppDatabase
import com.randallengineering.sleepasringconn.data.DeviceStatusEntity
import com.randallengineering.sleepasringconn.protocol.BulkRecord
import com.randallengineering.sleepasringconn.protocol.StepAccumulator
import com.randallengineering.sleepasringconn.ui.components.ExpressiveBounceEntrance
import com.randallengineering.sleepasringconn.ui.components.ExpressiveHeroCard
import com.randallengineering.sleepasringconn.ui.components.ExpressiveShapeIconBadge
import com.randallengineering.sleepasringconn.ui.components.ExpressiveTonalCard
import com.randallengineering.sleepasringconn.ui.components.ExpressiveWavyProgress
import com.randallengineering.sleepasringconn.ui.theme.AwakeSleepOrange
import com.randallengineering.sleepasringconn.ui.theme.DeepSleepBlue
import com.randallengineering.sleepasringconn.ui.theme.HrvViolet
import com.randallengineering.sleepasringconn.ui.theme.LightSleepTeal
import com.randallengineering.sleepasringconn.ui.theme.LocalSemanticColors
import com.randallengineering.sleepasringconn.ui.theme.RemSleepCyan
import com.randallengineering.sleepasringconn.ui.theme.StepsGreen
import com.randallengineering.sleepasringconn.ui.theme.SunriseCoral
import com.randallengineering.sleepasringconn.ui.theme.TempAmber
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class InsightsTimeRange(val label: String, val durationMillis: Long) {
    LAST_24_HOURS("24 Hours", 24 * 60 * 60 * 1000L),
    LAST_NIGHT("Last Night", 12 * 60 * 60 * 1000L),
    LAST_7_DAYS("7 Days", 7 * 24 * 60 * 60 * 1000L),
    LAST_14_DAYS("14 Days", 14 * 24 * 60 * 60 * 1000L),
    LAST_30_DAYS("30 Days", 30 * 24 * 60 * 60 * 1000L)
}

enum class InsightsMetricCategory(val label: String) {
    ALL("All Insights"),
    HEART_RATE("Heart & HRV"),
    SPO2("SpO2 & Breathing"),
    TEMPERATURE("Skin Temp"),
    ACTIVITY("Motion & Steps"),
    BATTERY("Battery")
}

@Composable
fun InsightsVitalsSection(
    modifier: Modifier = Modifier,
    headerContent: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }

    var selectedRange by remember { mutableStateOf(InsightsTimeRange.LAST_24_HOURS) }
    var selectedCategory by remember { mutableStateOf(InsightsMetricCategory.ALL) }

    val now = remember { System.currentTimeMillis() }
    val start = remember(selectedRange, now) { now - selectedRange.durationMillis }

    val rawEpochsFlow = remember(start) { database.epochDao().getEpochsSinceFlow(start) }
    val statusLogsFlow = remember(start) { database.deviceStatusDao().getStatusLogsSinceFlow(start) }
    val rawEpochs by rawEpochsFlow.collectAsState(initial = emptyList())
    val statusLogs by statusLogsFlow.collectAsState(initial = emptyList())

    val epochList by produceState(initialValue = emptyList<BulkRecord>(), rawEpochs) {
        value = withContext(Dispatchers.Default) {
            rawEpochs.mapNotNull { BulkRecord.parseRecord(it.rawBytes) }
        }
    }

    val sem = LocalSemanticColors.current
    val bottomNavPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 104.dp

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomNavPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "vitals_header") {
            headerContent()
        }

        // Expressive Time Range & Metric Category Filter Chips
        item(key = "vitals_filters") {
            ExpressiveTonalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Biometric & Health Telemetry",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(InsightsTimeRange.entries) { range ->
                            val isSelected = selectedRange == range
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedRange = range },
                                label = {
                                    Text(
                                        text = range.label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else null,
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InsightsMetricCategory.entries.forEach { cat ->
                            val isSelected = selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = cat },
                                label = {
                                    Text(
                                        text = cat.label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                }
            }
        }

        if (epochList.isEmpty() && statusLogs.isEmpty()) {
            item(key = "vitals_empty") {
                ExpressiveHeroCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.AutoMirrored.Rounded.ShowChart,
                            contentDescription = null,
                            tint = sem.sleep,
                            containerColor = sem.sleep.copy(alpha = 0.18f),
                            polygon = MaterialShapes.Cookie9Sided,
                            size = 64.dp,
                            iconSize = 32.dp
                        )
                        Text(
                            text = "No historical telemetry in this time range",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sync your RingConn ring from the Ring tab to pull 2.5-minute biometric epochs and live device descriptors.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            if (selectedCategory == InsightsMetricCategory.ALL || selectedCategory == InsightsMetricCategory.HEART_RATE) {
                item(key = "vitals_hr_hrv") {
                    ExpressiveBounceEntrance(delayMillis = 0) {
                        ExpressiveHeartRateAnalyticsCard(epochList)
                    }
                }
                item(key = "vitals_hrv_dist") {
                    ExpressiveBounceEntrance(delayMillis = 40) {
                        ExpressiveHrvDistributionCard(epochList)
                    }
                }
                item(key = "vitals_hr_zones") {
                    ExpressiveBounceEntrance(delayMillis = 80) {
                        ExpressiveHeartRateZonesCard(epochList)
                    }
                }
                item(key = "vitals_circadian_dip") {
                    ExpressiveBounceEntrance(delayMillis = 120) {
                        ExpressiveCircadianDipCard(epochList)
                    }
                }
            }

            if (selectedCategory == InsightsMetricCategory.ALL || selectedCategory == InsightsMetricCategory.SPO2) {
                item(key = "vitals_spo2") {
                    ExpressiveBounceEntrance(delayMillis = 60) {
                        ExpressiveSpo2AnalyticsCard(epochList)
                    }
                }
            }

            if (selectedCategory == InsightsMetricCategory.ALL || selectedCategory == InsightsMetricCategory.TEMPERATURE) {
                item(key = "vitals_temp") {
                    ExpressiveBounceEntrance(delayMillis = 80) {
                        ExpressiveTemperatureAnalyticsCard(statusLogs)
                    }
                }
            }

            if (selectedCategory == InsightsMetricCategory.ALL || selectedCategory == InsightsMetricCategory.ACTIVITY) {
                item(key = "vitals_activity") {
                    ExpressiveBounceEntrance(delayMillis = 100) {
                        ExpressiveActivityMotionAnalyticsCard(epochList, statusLogs)
                    }
                }
            }

            if (selectedCategory == InsightsMetricCategory.ALL || selectedCategory == InsightsMetricCategory.BATTERY) {
                item(key = "vitals_battery") {
                    ExpressiveBounceEntrance(delayMillis = 120) {
                        ExpressiveBatteryVoltageAnalyticsCard(statusLogs)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveHeartRateAnalyticsCard(epochs: List<BulkRecord>) {
    val sem = LocalSemanticColors.current
    val hrRecords = remember(epochs) { epochs.filter { it.heartRate != null } }
    val hrvRecords = remember(epochs) { epochs.filter { it.hrvRmssd != null } }

    val hrValues = remember(hrRecords) { hrRecords.mapNotNull { it.heartRate } }
    val hrvValues = remember(hrvRecords) { hrvRecords.mapNotNull { it.hrvRmssd } }

    var selectedRecord by remember(epochs) { mutableStateOf<BulkRecord?>(null) }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = Icons.Rounded.Favorite,
                    contentDescription = "Heart Rate & HRV",
                    tint = sem.heartRate,
                    containerColor = sem.heartRate.copy(alpha = 0.16f),
                    polygon = MaterialShapes.Cookie4Sided
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Heart Rate & HRV (RMSSD)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${hrRecords.size} HR · ${hrvRecords.size} HRV epochs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (hrValues.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VitalsStatPill("Min HR", "${hrValues.minOrNull()} BPM", sem.heartRate, Modifier.weight(1f))
                    VitalsStatPill("Avg HR", "${hrValues.average().toInt()} BPM", sem.heartRate, Modifier.weight(1f))
                    VitalsStatPill("Max HR", "${hrValues.maxOrNull()} BPM", sem.heartRate, Modifier.weight(1f))
                }
            }

            if (hrvValues.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VitalsStatPill("Min HRV", "${hrvValues.minOrNull()} ms", sem.hrv, Modifier.weight(1f))
                    VitalsStatPill("Avg HRV", "${hrvValues.average().toInt()} ms", sem.hrv, Modifier.weight(1f))
                    VitalsStatPill("Max HRV", "${hrvValues.maxOrNull()} ms", sem.steps, Modifier.weight(1f))
                }
            }

            if (hrRecords.isEmpty() && hrvRecords.isEmpty()) {
                Text(
                    text = "No heart rate or HRV points in this window.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Tap the timeline to inspect individual points (Coral: HR, Violet: HRV).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                ExpressiveInteractiveLineChart(
                    dataPoints = hrRecords.map { it.timestampMillis to it.heartRate!!.toFloat() },
                    secondaryPoints = hrvRecords.map { it.timestampMillis to it.hrvRmssd!!.toFloat() },
                    primaryColor = sem.heartRate,
                    secondaryColor = sem.hrv,
                    minVal = ((hrValues + hrvValues).minOrNull() ?: 40).toFloat() - 5f,
                    maxVal = ((hrValues + hrvValues).maxOrNull() ?: 120).toFloat() + 5f,
                    selectedTimestamp = selectedRecord?.timestampMillis,
                    onPointSelected = { ts ->
                        selectedRecord = epochs.minByOrNull { abs(it.timestampMillis - ts) }
                    }
                )

                AnimatedVisibility(
                    visible = selectedRecord != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    selectedRecord?.let { rec ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val timeStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                                    .format(Date(rec.timestampMillis))
                                Text(
                                    text = timeStr,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                rec.heartRate?.let {
                                    Text(
                                        text = "HR: $it BPM",
                                        color = sem.heartRate,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                rec.hrvRmssd?.let {
                                    Text(
                                        text = "HRV: $it ms",
                                        color = sem.hrv,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveHrvDistributionCard(epochs: List<BulkRecord>) {
    val sem = LocalSemanticColors.current
    val hrvValues = remember(epochs) { epochs.mapNotNull { it.hrvRmssd } }
    if (hrvValues.isEmpty()) return

    val total = hrvValues.size.toFloat()
    val lowCount = hrvValues.count { it < 25 }
    val moderateCount = hrvValues.count { it in 25..49 }
    val optimalCount = hrvValues.count { it in 50..75 }
    val peakCount = hrvValues.count { it > 75 }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = Icons.Rounded.Timeline,
                    contentDescription = "HRV Distribution",
                    tint = sem.steps,
                    containerColor = sem.steps.copy(alpha = 0.16f),
                    polygon = MaterialShapes.Sunny
                )
                Column {
                    Text(
                        text = "Autonomic Recovery (HRV Distribution)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Higher RMSSD reflects parasympathetic tone & readiness",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (lowCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(lowCount / total)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(SunriseCoral)
                    )
                }
                if (moderateCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(moderateCount / total)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(TempAmber)
                    )
                }
                if (optimalCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(optimalCount / total)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(LightSleepTeal)
                    )
                }
                if (peakCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(peakCount / total)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(StepsGreen)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExpressiveHrvLegendItem("<25ms Stress", "${(lowCount * 100 / total).toInt()}%", sem.sunriseCoral, Modifier.weight(1f))
                ExpressiveHrvLegendItem("25-50ms Mod", "${(moderateCount * 100 / total).toInt()}%", sem.temp, Modifier.weight(1f))
                ExpressiveHrvLegendItem("50-75ms Recov", "${(optimalCount * 100 / total).toInt()}%", sem.lightSleep, Modifier.weight(1f))
                ExpressiveHrvLegendItem(">75ms Peak", "${(peakCount * 100 / total).toInt()}%", sem.steps, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ExpressiveHrvLegendItem(
    label: String,
    pct: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = pct,
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun ExpressiveHeartRateZonesCard(epochs: List<BulkRecord>) {
    val sem = LocalSemanticColors.current
    val hrs = remember(epochs) { epochs.mapNotNull { it.heartRate } }
    if (hrs.isEmpty()) return

    val total = hrs.size.toFloat()
    val restingCount = hrs.count { it < 60 }
    val lightCount = hrs.count { it in 60..99 }
    val moderateCount = hrs.count { it in 100..129 }
    val highCount = hrs.count { it >= 130 }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = Icons.Rounded.Speed,
                    contentDescription = "Heart Rate Zones",
                    tint = sem.heartRate,
                    containerColor = sem.heartRate.copy(alpha = 0.16f),
                    polygon = MaterialShapes.Cookie6Sided
                )
                Text(
                    text = "Heart Rate Intensity Zones",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            ExpressiveZoneRow("Resting (< 60 BPM)", restingCount, total, sem.deepSleep)
            ExpressiveZoneRow("Normal / Light (60-99 BPM)", lightCount, total, sem.lightSleep)
            ExpressiveZoneRow("Moderate (100-129 BPM)", moderateCount, total, sem.awake)
            ExpressiveZoneRow("High / Active (≥ 130 BPM)", highCount, total, sem.heartRate)
        }
    }
}

@Composable
private fun ExpressiveZoneRow(label: String, count: Int, total: Float, color: Color) {
    val ratio = if (total > 0f) count / total else 0f
    val pct = (ratio * 100).toInt()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "$pct% ($count epochs)",
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        ExpressiveWavyProgress(
            progress = ratio,
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    }
}

@Composable
private fun ExpressiveCircadianDipCard(epochs: List<BulkRecord>) {
    val sem = LocalSemanticColors.current
    val validHrs = remember(epochs) { epochs.filter { it.heartRate != null } }
    if (validHrs.size < 12) return

    val cal = remember { Calendar.getInstance() }
    val (dayAvg, nightAvg) = remember(validHrs) {
        val dayHrs = mutableListOf<Int>()
        val nightHrs = mutableListOf<Int>()
        for (rec in validHrs) {
            cal.timeInMillis = rec.timestampMillis
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            val hr = rec.heartRate!!
            if (hour in 7..21) {
                dayHrs.add(hr)
            } else {
                nightHrs.add(hr)
            }
        }
        if (dayHrs.isEmpty() || nightHrs.isEmpty()) {
            0.0 to 0.0
        } else {
            dayHrs.average() to nightHrs.average()
        }
    }
    if (dayAvg == 0.0 || nightAvg == 0.0) return

    val dipPct = ((dayAvg - nightAvg) / dayAvg * 100.0).coerceIn(-50.0, 50.0)
    val dipStatus = when {
        dipPct in 10.0..20.0 -> "Healthy Dipper (Optimal 10-20%)"
        dipPct > 20.0 -> "Extreme Dipper (> 20%)"
        dipPct > 0.0 -> "Non-Dipper (< 10%)"
        else -> "Reverse Dipper (Nocturnal Elevation)"
    }
    val dipColor = if (dipPct in 10.0..20.0) sem.steps else sem.awake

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
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ExpressiveShapeIconBadge(
                        icon = Icons.Rounded.NightsStay,
                        contentDescription = "Circadian Nocturnal Dip",
                        tint = sem.sleep,
                        containerColor = sem.sleep.copy(alpha = 0.16f),
                        polygon = MaterialShapes.Cookie9Sided
                    )
                    Column {
                        Text(
                            text = "Circadian Nocturnal Dip",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = dipStatus,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = dipColor
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = dipColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "%.1f%% Dip".format(Locale.US, dipPct),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = dipColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VitalsStatPill(
                    label = "Daytime HR (7am-10pm)",
                    value = "${dayAvg.toInt()} BPM",
                    color = sem.awake,
                    modifier = Modifier.weight(1f)
                )
                VitalsStatPill(
                    label = "Nighttime HR (10pm-7am)",
                    value = "${nightAvg.toInt()} BPM",
                    color = sem.sleep,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ExpressiveSpo2AnalyticsCard(epochs: List<BulkRecord>) {
    val sem = LocalSemanticColors.current
    val spo2Records = remember(epochs) { epochs.filter { it.spo2Percent != null } }
    val respRecords = remember(epochs) { epochs.filter { it.respiratoryRate != null } }

    val spo2Values = remember(spo2Records) { spo2Records.mapNotNull { it.spo2Percent } }
    val respValues = remember(respRecords) { respRecords.mapNotNull { it.respiratoryRate } }

    val total = spo2Values.size.toFloat().coerceAtLeast(1f)
    val optimalCount = spo2Values.count { it >= 96 }
    val mildDipCount = spo2Values.count { it in 93..95 }
    val lowDipCount = spo2Values.count { it < 93 }

    val desaturations = spo2Values.count { it < 95 }
    val hoursOfData = (epochs.size * 2.5) / 60.0
    val odiEstimate = if (hoursOfData > 0.5) (desaturations / hoursOfData) else 0.0

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = Icons.Rounded.Air,
                    contentDescription = "SpO2 & Respiration",
                    tint = sem.spo2,
                    containerColor = sem.spo2.copy(alpha = 0.16f),
                    polygon = MaterialShapes.Cookie4Sided
                )
                Text(
                    text = "Blood Oxygen (SpO2) & Respiration",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (spo2Values.isNotEmpty() || respValues.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (spo2Values.isNotEmpty()) {
                        VitalsStatPill(
                            label = "Avg SpO2",
                            value = "${"%.1f".format(Locale.US, spo2Values.average())}%",
                            color = sem.spo2,
                            modifier = Modifier.weight(1f)
                        )
                        val minSpo2 = spo2Values.minOrNull() ?: 100
                        VitalsStatPill(
                            label = "Min SpO2",
                            value = "$minSpo2%",
                            color = if (minSpo2 < 90) sem.sunriseCoral else sem.spo2,
                            modifier = Modifier.weight(1f)
                        )
                        VitalsStatPill(
                            label = "Dip Rate",
                            value = "%.1f/h".format(Locale.US, odiEstimate),
                            color = if (odiEstimate > 5) sem.awake else sem.steps,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (respValues.isNotEmpty()) {
                        VitalsStatPill(
                            label = "Avg RR",
                            value = "%.1f brpm".format(Locale.US, respValues.average()),
                            color = sem.lightSleep,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (spo2Records.isEmpty()) {
                Text(
                    text = "No SpO2 readings in this window.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (optimalCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(optimalCount / total)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(StepsGreen)
                        )
                    }
                    if (mildDipCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(mildDipCount / total)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(TempAmber)
                        )
                    }
                    if (lowDipCount > 0) {
                        Box(
                            modifier = Modifier
                                .weight(lowDipCount / total)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(SunriseCoral)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Optimal ≥96%: ${(optimalCount * 100 / total).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.steps,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Mild 93-95%: ${(mildDipCount * 100 / total).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.temp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Low <93%: ${(lowDipCount * 100 / total).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = sem.sunriseCoral,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                ExpressiveInteractiveLineChart(
                    dataPoints = spo2Records.map { it.timestampMillis to it.spo2Percent!!.toFloat() },
                    primaryColor = sem.spo2,
                    minVal = 80f,
                    maxVal = 100f,
                    referenceLines = listOf(
                        95f to sem.steps.copy(alpha = 0.5f),
                        90f to sem.sunriseCoral.copy(alpha = 0.55f)
                    )
                )
            }
        }
    }
}

@Composable
private fun ExpressiveTemperatureAnalyticsCard(logs: List<DeviceStatusEntity>) {
    val sem = LocalSemanticColors.current
    val tempLogs = remember(logs) { logs.filter { it.skinTemperatureC != null } }
    val tempValues = remember(tempLogs) { tempLogs.mapNotNull { it.skinTemperatureC } }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = Icons.Rounded.Thermostat,
                    contentDescription = "Skin Temperature",
                    tint = sem.awake,
                    containerColor = sem.awake.copy(alpha = 0.16f),
                    polygon = MaterialShapes.Cookie6Sided
                )
                Text(
                    text = "Skin Temperature & Thermal Rhythm",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (tempValues.isNotEmpty()) {
                val avgC = tempValues.average()
                val avgF = (avgC * 9.0 / 5.0) + 32.0
                val minC = tempValues.minOrNull() ?: 0.0
                val maxC = tempValues.maxOrNull() ?: 0.0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VitalsStatPill("Avg (°C)", "%.1f °C".format(Locale.US, avgC), sem.awake, Modifier.weight(1f))
                    VitalsStatPill("Avg (°F)", "%.1f °F".format(Locale.US, avgF), sem.awake, Modifier.weight(1f))
                    VitalsStatPill(
                        "Range",
                        "%.1f–%.1f°C".format(Locale.US, minC, maxC),
                        MaterialTheme.colorScheme.onSurfaceVariant,
                        Modifier.weight(1f)
                    )
                }

                ExpressiveInteractiveLineChart(
                    dataPoints = tempLogs.map { it.timestampMillis to it.skinTemperatureC!!.toFloat() },
                    primaryColor = sem.awake,
                    minVal = (minC.toFloat()) - 0.5f,
                    maxVal = (maxC.toFloat()) + 0.5f
                )
            } else {
                Text(
                    text = "No skin temperature descriptor frames recorded in this time range.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ExpressiveActivityMotionAnalyticsCard(
    epochs: List<BulkRecord>,
    logs: List<DeviceStatusEntity>
) {
    val sem = LocalSemanticColors.current
    val motionEpochs = remember(epochs) {
        val sortedEpochs = epochs.sortedBy { it.timestampMillis }
        val floored = BulkRecord.floorSubtractedMotion(sortedEpochs)
        sortedEpochs.mapIndexed { i, e -> e.timestampMillis to floored[i] }
    }
    val totalMotion = remember(motionEpochs) { motionEpochs.sumOf { it.second } }
    val totalSteps = remember(logs) { StepAccumulator.total(logs) }
    val activeEpochs = remember(motionEpochs) { motionEpochs.count { it.second > 2 } }
    val activeHours = (activeEpochs * 2.5) / 60.0

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    contentDescription = "Activity & Motion",
                    tint = sem.lightSleep,
                    containerColor = sem.lightSleep.copy(alpha = 0.16f),
                    polygon = MaterialShapes.Sunny
                )
                Text(
                    text = "Activity & Motion Intensity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VitalsStatPill("Total Steps", "%,d".format(Locale.US, totalSteps), sem.lightSleep, Modifier.weight(1f))
                VitalsStatPill("Motion Index", "$totalMotion", sem.remSleep, Modifier.weight(1f))
                VitalsStatPill("Active Time", "%.1fh".format(Locale.US, activeHours), sem.deepSleep, Modifier.weight(1f))
            }

            if (motionEpochs.isNotEmpty()) {
                Text(
                    text = "2.5-Minute Epoch Motion Intensity",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ExpressiveMotionBarChart(motionEpochs)
            }
        }
    }
}

@Composable
private fun ExpressiveBatteryVoltageAnalyticsCard(logs: List<DeviceStatusEntity>) {
    val sem = LocalSemanticColors.current
    val validLogs = remember(logs) { logs.filter { it.batteryVoltageMv != null } }

    ExpressiveTonalCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExpressiveShapeIconBadge(
                    icon = Icons.Rounded.BatteryChargingFull,
                    contentDescription = "Battery & Voltage",
                    tint = sem.battery,
                    containerColor = sem.battery.copy(alpha = 0.16f),
                    polygon = MaterialShapes.Cookie4Sided
                )
                Text(
                    text = "Battery & Voltage Telemetry",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (validLogs.isNotEmpty()) {
                val latest = validLogs.last()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VitalsStatPill("Current Level", "${latest.batteryPercent}%", sem.battery, Modifier.weight(1f))
                    VitalsStatPill("Raw Voltage", "${latest.batteryVoltageMv} mV", sem.battery, Modifier.weight(1f))
                    VitalsStatPill(
                        "Status",
                        if (latest.isOnCharger) "On Charger" else "Worn",
                        MaterialTheme.colorScheme.onSurfaceVariant,
                        Modifier.weight(1f)
                    )
                }

                ExpressiveInteractiveLineChart(
                    dataPoints = validLogs.map { it.timestampMillis to it.batteryVoltageMv!!.toFloat() },
                    primaryColor = sem.battery,
                    minVal = 3700f,
                    maxVal = 4400f
                )
            } else {
                Text(
                    text = "No battery voltage logs recorded yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun VitalsStatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpressiveInteractiveLineChart(
    dataPoints: List<Pair<Long, Float>>,
    secondaryPoints: List<Pair<Long, Float>> = emptyList(),
    primaryColor: Color,
    secondaryColor: Color = HrvViolet,
    minVal: Float,
    maxVal: Float,
    referenceLines: List<Pair<Float, Color>> = emptyList(),
    selectedTimestamp: Long? = null,
    onPointSelected: ((Long) -> Unit)? = null
) {
    if (dataPoints.isEmpty() && secondaryPoints.isEmpty()) return

    val allTimestamps = remember(dataPoints, secondaryPoints) {
        (dataPoints.map { it.first } + secondaryPoints.map { it.first })
    }
    val minTs = allTimestamps.minOrNull() ?: 0L
    val maxTs = allTimestamps.maxOrNull() ?: minTs
    val tsSpan = (maxTs - minTs).coerceAtLeast(1L)
    val snapTargets = remember(dataPoints, secondaryPoints) {
        dataPoints.ifEmpty { secondaryPoints }
    }
    val currentOnPointSelected by rememberUpdatedState(onPointSelected)

    val range = (maxVal - minVal).coerceAtLeast(1f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(144.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .pointerInput(snapTargets, minTs, tsSpan) {
                if (currentOnPointSelected != null && snapTargets.isNotEmpty()) {
                    detectTapGestures { offset ->
                        if (size.width <= 0) return@detectTapGestures
                        val tappedTs = minTs + ((offset.x / size.width).coerceIn(0f, 1f) * tsSpan).toLong()
                        val nearest = snapTargets.minByOrNull { abs(it.first - tappedTs) } ?: return@detectTapGestures
                        currentOnPointSelected?.invoke(nearest.first)
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Subtle horizontal guide lines
            listOf(0.25f, 0.5f, 0.75f).forEach { ratio ->
                drawLine(
                    color = gridColor,
                    start = Offset(0f, height * ratio),
                    end = Offset(width, height * ratio),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Reference threshold lines
            referenceLines.forEach { (refVal, refColor) ->
                val y = height - (((refVal - minVal) / range) * height)
                drawLine(
                    color = refColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            }

            // Primary line & soft area gradient
            if (dataPoints.size == 1) {
                val pt = dataPoints.first()
                val x = if (maxTs == minTs) width * 0.5f else ((pt.first - minTs).toFloat() / tsSpan) * width
                val y = height - (((pt.second.coerceIn(minVal, maxVal) - minVal) / range) * height)
                drawCircle(color = primaryColor, radius = 4.5.dp.toPx(), center = Offset(x, y))
            } else if (dataPoints.isNotEmpty()) {
                val path = Path()
                val fillPath = Path()
                var firstX = 0f
                var lastX = 0f

                dataPoints.forEachIndexed { i, pt ->
                    val x = ((pt.first - minTs).toFloat() / tsSpan) * width
                    val y = height - (((pt.second.coerceIn(minVal, maxVal) - minVal) / range) * height)
                    if (i == 0) {
                        firstX = x
                        path.moveTo(x, y)
                        fillPath.moveTo(firstX, height)
                        fillPath.lineTo(x, y)
                    } else {
                        path.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                    lastX = x
                }
                fillPath.lineTo(lastX, height)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.28f), primaryColor.copy(alpha = 0.0f))
                    )
                )
                drawPath(
                    path = path,
                    color = primaryColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Secondary points (e.g. HRV)
            if (secondaryPoints.size == 1) {
                val pt = secondaryPoints.first()
                val x = if (maxTs == minTs) width * 0.5f else ((pt.first - minTs).toFloat() / tsSpan) * width
                val y = height - (((pt.second.coerceIn(minVal, maxVal) - minVal) / range) * height)
                drawCircle(color = secondaryColor, radius = 4.dp.toPx(), center = Offset(x, y))
            } else if (secondaryPoints.isNotEmpty()) {
                val secPath = Path()
                secondaryPoints.forEachIndexed { i, pt ->
                    val x = ((pt.first - minTs).toFloat() / tsSpan) * width
                    val y = height - (((pt.second.coerceIn(minVal, maxVal) - minVal) / range) * height)
                    if (i == 0) secPath.moveTo(x, y) else secPath.lineTo(x, y)
                }
                drawPath(
                    path = secPath,
                    color = secondaryColor,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Selected tap crosshair
            if (selectedTimestamp != null) {
                val ratioX = if (maxTs == minTs) 0.5f else ((selectedTimestamp - minTs).toFloat() / tsSpan).coerceIn(0f, 1f)
                val selX = ratioX * width
                drawLine(
                    color = primaryColor.copy(alpha = 0.7f),
                    start = Offset(selX, 0f),
                    end = Offset(selX, height),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
            }
        }
    }
}

@Composable
private fun ExpressiveMotionBarChart(motionList: List<Pair<Long, Int>>) {
    if (motionList.isEmpty()) return

    val maxMotion = (motionList.maxOfOrNull { it.second } ?: 10).coerceAtLeast(5)
    val idleColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val stepX = width / motionList.size.coerceAtLeast(1)
            val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

            motionList.forEachIndexed { i, item ->
                val x = i * stepX
                val barHeight = ((item.second.toFloat() / maxMotion) * height).coerceAtLeast(3.dp.toPx())
                val barColor = when {
                    item.second > 15 -> AwakeSleepOrange
                    item.second > 5 -> RemSleepCyan
                    item.second > 0 -> LightSleepTeal
                    else -> idleColor
                }

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, height - barHeight),
                    size = Size((stepX * 0.8f).coerceAtLeast(2f), barHeight),
                    cornerRadius = corner
                )
            }
        }
    }
}
