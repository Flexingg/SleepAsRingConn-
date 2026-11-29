package com.randallengineering.sleepasringconn.alarm

import com.randallengineering.sleepasringconn.data.EpochEntity
import com.randallengineering.sleepasringconn.protocol.BulkRecord
import kotlin.math.roundToInt

enum class AlarmScheduleMode(val label: String, val subtitle: String) {
    FIXED_TIME("Fixed Time", "Wake at a set clock time or recurring weekdays"),
    SPECIFIC_DATE("Specific Date", "One-time alarm on a chosen calendar date"),
    SLEEP_DURATION("Sleep Cycles", "Wake after a target sleep duration (e.g. 5 cycles)"),
    QUICK_NAP("Power Nap", "Countdown timer for 20, 45, or 90 min naps");

    companion object {
        fun fromName(name: String?): AlarmScheduleMode {
            return entries.firstOrNull { it.name == name } ?: FIXED_TIME
        }
    }
}

enum class VibrationPattern(val label: String) {
    GENTLE_PULSE("Gentle Pulse"),
    HEARTBEAT("Heartbeat"),
    ESCALATING("Escalating"),
    OFF("Off");

    companion object {
        fun fromName(name: String?): VibrationPattern {
            return entries.firstOrNull { it.name == name } ?: GENTLE_PULSE
        }
    }
}

data class SmartWakeDecision(
    val shouldWakeNow: Boolean,
    val reason: String,
    val minutesEarly: Int
)

object SmartWakeEvaluator {

    private const val MOTION_LIVE_THRESHOLD = 0.25f
    private const val LIGHT_SLEEP_MOTION_THRESHOLD = 3
    private const val LIGHT_SLEEP_HR_RISE_BPM = 6
    private const val LATE_WINDOW_PROGRESS = 0.75
    private const val LATE_WINDOW_MOTION_THRESHOLD = 1
    private const val LATE_WINDOW_HR_RISE_FROM_FLOOR_BPM = 3
    private const val RECENT_WINDOW_MS = 10 * 60_000L
    private const val BASELINE_LOOKBACK_MS = 40 * 60_000L

    fun evaluate(
        nowMillis: Long,
        windowStartMillis: Long,
        deadlineMillis: Long,
        recentEpochs: List<EpochEntity>,
        currentMotionMagnitude: Float
    ): SmartWakeDecision {
        if (nowMillis >= deadlineMillis) {
            return SmartWakeDecision(
                shouldWakeNow = true,
                reason = "Scheduled wake time",
                minutesEarly = 0
            )
        }

        if (nowMillis < windowStartMillis) {
            return SmartWakeDecision(
                shouldWakeNow = false,
                reason = "Before smart wake window",
                minutesEarly = 0
            )
        }

        val minutesEarly = ((deadlineMillis - nowMillis) / 60_000.0)
            .roundToInt()
            .coerceAtLeast(0)

        if (currentMotionMagnitude >= MOTION_LIVE_THRESHOLD) {
            return SmartWakeDecision(
                shouldWakeNow = true,
                reason = "Movement detected in wake window",
                minutesEarly = minutesEarly
            )
        }

        val sorted = recentEpochs
            .filter { it.timestampMillis <= nowMillis && it.layout != "IDLE" }
            .sortedBy { it.timestampMillis }

        val recent = sorted.filter { it.timestampMillis >= nowMillis - RECENT_WINDOW_MS }
        if (recent.isEmpty()) {
            return SmartWakeDecision(
                shouldWakeNow = false,
                reason = "Waiting for recent ring epochs",
                minutesEarly = minutesEarly
            )
        }

        val decoded = sorted.map { entity ->
            val parsed = if (entity.rawBytes.size == BulkRecord.RECORD_LENGTH) {
                BulkRecord.parseRecord(entity.rawBytes)
            } else {
                null
            }
            val rawMotionBins = when {
                parsed != null -> parsed.motion
                entity.rawBytes.size >= 15 -> (10 until 15).map { entity.rawBytes[it].toInt() and 0xFF }
                else -> emptyList()
            }
            val hr = entity.heartRate ?: parsed?.heartRate
            DecodedEpoch(entity.timestampMillis, hr, rawMotionBins, parsed)
        }

        val floorSubtracted = computeFloorSubtractedMotion(decoded)
        val latestIdx = decoded.lastIndex
        val latestEpoch = decoded[latestIdx]
        val latestMotion = floorSubtracted[latestIdx]
        val latestHr = latestEpoch.heartRate

        val baselineWindowStart = nowMillis - BASELINE_LOOKBACK_MS
        val prevEnd = nowMillis - RECENT_WINDOW_MS
        val strictBaselineHrs = decoded
            .filter { it.timestampMillis in baselineWindowStart until prevEnd }
            .mapNotNull { it.heartRate }
        val baselineHrs = if (strictBaselineHrs.isNotEmpty()) {
            strictBaselineHrs
        } else {
            decoded
                .dropLast(1)
                .filter { it.timestampMillis >= baselineWindowStart }
                .mapNotNull { it.heartRate }
        }

        val sortedBaselineHrs = baselineHrs.sorted()
        val baselineMedianHr = if (sortedBaselineHrs.isNotEmpty()) {
            sortedBaselineHrs[sortedBaselineHrs.size / 2]
        } else {
            null
        }
        val baselineFloorHr = if (sortedBaselineHrs.isNotEmpty()) {
            sortedBaselineHrs[(sortedBaselineHrs.size * 0.15).toInt().coerceIn(0, sortedBaselineHrs.size - 1)]
        } else {
            null
        }

        val hasElevatedMotion = latestMotion >= LIGHT_SLEEP_MOTION_THRESHOLD
        val hasHrArousal = latestHr != null &&
            baselineMedianHr != null &&
            latestHr >= baselineMedianHr + LIGHT_SLEEP_HR_RISE_BPM

        if (hasElevatedMotion || hasHrArousal) {
            return SmartWakeDecision(
                shouldWakeNow = true,
                reason = "Woke you in Light Sleep",
                minutesEarly = minutesEarly
            )
        }

        val windowDuration = (deadlineMillis - windowStartMillis).coerceAtLeast(1L)
        val progress = (nowMillis - windowStartMillis).toDouble() / windowDuration.toDouble()
        if (progress >= LATE_WINDOW_PROGRESS) {
            val notDeepStillness = latestMotion >= LATE_WINDOW_MOTION_THRESHOLD ||
                (latestHr != null && baselineFloorHr != null && latestHr >= baselineFloorHr + LATE_WINDOW_HR_RISE_FROM_FLOOR_BPM)
            if (notDeepStillness) {
                return SmartWakeDecision(
                    shouldWakeNow = true,
                    reason = "Optimal light-sleep phase",
                    minutesEarly = minutesEarly
                )
            }
        }

        return SmartWakeDecision(
            shouldWakeNow = false,
            reason = "Waiting for lighter sleep phase",
            minutesEarly = minutesEarly
        )
    }

    private fun computeFloorSubtractedMotion(decoded: List<DecodedEpoch>): List<Int> {
        val parsedAll = decoded.mapNotNull { it.parsed }
        if (parsedAll.size == decoded.size && parsedAll.isNotEmpty()) {
            return BulkRecord.floorSubtractedMotion(parsedAll)
        }
        val n = decoded.size
        if (n == 0) return emptyList()
        val half = BulkRecord.MOTION_FLOOR_WINDOW_EPOCHS / 2
        return List(n) { i ->
            val lo = maxOf(0, i - half)
            val hi = minOf(n - 1, i + half)
            val vals = ArrayList<Int>((hi - lo + 1) * 5)
            for (j in lo..hi) vals.addAll(decoded[j].motionBins)
            val floor = if (vals.isEmpty()) 0 else {
                vals.sort()
                vals[(vals.size * 0.10).toInt().coerceIn(0, vals.size - 1)]
            }
            val peak = decoded[i].motionBins.maxOrNull() ?: 0
            (peak - floor).coerceAtLeast(0)
        }
    }

    private data class DecodedEpoch(
        val timestampMillis: Long,
        val heartRate: Int?,
        val motionBins: List<Int>,
        val parsed: BulkRecord?
    )
}
