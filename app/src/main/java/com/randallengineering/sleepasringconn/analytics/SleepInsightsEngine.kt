package com.randallengineering.sleepasringconn.analytics

import android.content.Context
import com.randallengineering.sleepasringconn.goals.GoalPreferences
import com.randallengineering.sleepasringconn.goals.GoalType
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class SleepPillar(val title: String, val shortTitle: String) {
    DURATION("Sleep Duration", "Duration"),
    CONSISTENCY("Schedule Consistency", "Consistency"),
    DEPTH("Deep & REM Depth", "Depth"),
    CONTINUITY("Sleep Continuity", "Continuity"),
    RECOVERY("Biometric Recovery", "Recovery")
}

enum class WeakPointSeverity(val label: String) {
    CRITICAL("Critical"),
    MODERATE("Moderate"),
    MILD("Mild")
}

data class PillarScore(
    val pillar: SleepPillar,
    val score: Int,
    val summaryMetric: String,
    val statusLabel: String
)

data class SleepWeakPoint(
    val id: String,
    val pillar: SleepPillar,
    val severity: WeakPointSeverity,
    val title: String,
    val metricDelta: String,
    val explanation: String,
    val actionableTip: String,
    val impactScore: Int
)

data class DailySleepDebt(
    val dayLabel: String,
    val startMillis: Long,
    val actualHours: Float,
    val targetHours: Float,
    /** Signed minutes relative to target (negative = deficit, positive = surplus). */
    val deltaMinutes: Int
)

data class SleepDebtSummary(
    val dailyEntries: List<DailySleepDebt>,
    /** Positive = sleep debt owed; negative = sleep surplus banked. */
    val cumulativeDebtMinutes: Int,
    val averageHours: Float,
    val targetHours: Float,
    val statusLabel: String
)

data class SocialJetlagSummary(
    val weekdayAvgHours: Float,
    val weekendAvgHours: Float,
    val weekdayAvgBedtimeHour: Float,
    val weekendAvgBedtimeHour: Float,
    val weekdayAvgScore: Int,
    val weekendAvgScore: Int,
    /** Weekend midpoint minus weekday midpoint in minutes (positive = later weekend schedule). */
    val socialJetlagMinutes: Int,
    val hasEnoughData: Boolean
)

data class SleepSchedulePoint(
    val dayLabel: String,
    val startMillis: Long,
    /** Bedtime hour where hours before noon wrap as hour + 24 (e.g., 12:30 AM = 24.5f). */
    val bedtimeDecimalHour: Float,
    /** Morning wake hour in [0, 24) (e.g., 7:30 AM = 7.5f). */
    val wakeDecimalHour: Float,
    /** Sleep midpoint hour wrapped around noon (hour < 12 -> hour + 24, e.g., 3:00 AM = 27.0f). */
    val midpointDecimalHour: Float,
    val durationHours: Float,
    val sleepScore: Int
)

data class SleepInsightsReport(
    val analyzedNightsCount: Int,
    val overallReadinessScore: Int,
    val verdictTitle: String,
    val verdictSubtitle: String,
    val pillars: List<PillarScore>,
    val strongestPillar: PillarScore?,
    val weakestPillar: PillarScore?,
    val weakPoints: List<SleepWeakPoint>,
    val debtSummary: SleepDebtSummary,
    val socialJetlag: SocialJetlagSummary,
    val schedulePoints: List<SleepSchedulePoint>,
    val bedtimeStdDevMinutes: Int,
    val avgLatencyMinutes: Int,
    val avgAwakeningsPerNight: Float,
    val avgEfficiencyPercent: Int,
    val avgDeepPercent: Int,
    val avgRemPercent: Int,
    val avgRestingHr: Int?,
    val avgHrvMs: Int?,
    val avgSpo2Percent: Int?
)

object SleepInsightsEngine {

    private const val MAX_ANALYZED_NIGHTS = 14
    private const val DEBT_WINDOW_NIGHTS = 7

    fun analyzeWithPreferences(
        context: Context,
        sessions: List<SleepSession>,
        zone: ZoneId = ZoneId.systemDefault()
    ): SleepInsightsReport {
        return analyze(
            sessions = sessions,
            targetSleepHours = GoalPreferences.getTarget(context, GoalType.SLEEP_DURATION),
            targetDeepPercent = GoalPreferences.getTarget(context, GoalType.DEEP_SLEEP_PCT),
            targetBedtimeHour = GoalPreferences.getTarget(context, GoalType.BEDTIME_CONSISTENCY),
            targetRestingHr = GoalPreferences.getTarget(context, GoalType.RESTING_HR),
            targetHrvMs = GoalPreferences.getTarget(context, GoalType.HRV_RECOVERY),
            targetSpo2 = GoalPreferences.getTarget(context, GoalType.SPO2_FLOOR),
            zone = zone
        )
    }

    fun analyze(
        sessions: List<SleepSession>,
        targetSleepHours: Float = 8.0f,
        targetDeepPercent: Float = 20.0f,
        targetRemPercent: Float = 22.0f,
        targetBedtimeHour: Float = 23.0f,
        targetRestingHr: Float = 58.0f,
        targetHrvMs: Float = 50.0f,
        targetSpo2: Float = 95.0f,
        zone: ZoneId = ZoneId.systemDefault()
    ): SleepInsightsReport {
        val overnightNights = sessions
            .filter { !it.isNap }
            .sortedBy { it.startTimeMillis }
            .takeLast(MAX_ANALYZED_NIGHTS)

        if (overnightNights.isEmpty()) {
            return emptyReport(targetSleepHours)
        }

        val dayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())

        // Build chronological schedule points (oldest -> newest)
        val schedulePoints = overnightNights.map { session ->
            val startZdt = Instant.ofEpochMilli(session.startTimeMillis).atZone(zone)
            val endZdt = Instant.ofEpochMilli(session.endTimeMillis).atZone(zone)
            val midMillis = session.startTimeMillis + (session.endTimeMillis - session.startTimeMillis) / 2L
            val midZdt = Instant.ofEpochMilli(midMillis).atZone(zone)

            val rawBed = startZdt.hour + startZdt.minute / 60f + startZdt.second / 3600f
            val bedtimeWrapped = wrapBeforeNoon(rawBed)

            val wakeDecimal = endZdt.hour + endZdt.minute / 60f + endZdt.second / 3600f

            val rawMid = midZdt.hour + midZdt.minute / 60f + midZdt.second / 3600f
            val midpointWrapped = wrapBeforeNoon(rawMid)

            val nightDate = if (startZdt.hour < 12) startZdt.toLocalDate().minusDays(1) else startZdt.toLocalDate()
            SleepSchedulePoint(
                dayLabel = nightDate.format(dayFormatter),
                startMillis = session.startTimeMillis,
                bedtimeDecimalHour = bedtimeWrapped,
                wakeDecimalHour = wakeDecimal,
                midpointDecimalHour = midpointWrapped,
                durationHours = session.sleepDurationMinutes / 60f,
                sleepScore = session.sleepScore
            )
        }

        // Sleep debt across the most recent 7 overnight nights
        val debtNights = overnightNights.takeLast(DEBT_WINDOW_NIGHTS)
        val targetMinutesPerNight = (targetSleepHours * 60f).roundToInt()
        val debtEntries = debtNights.map { session ->
            val startZdt = Instant.ofEpochMilli(session.startTimeMillis).atZone(zone)
            val nightDate = if (startZdt.hour < 12) startZdt.toLocalDate().minusDays(1) else startZdt.toLocalDate()
            val actualHours = session.sleepDurationMinutes / 60f
            val deltaMinutes = session.sleepDurationMinutes - targetMinutesPerNight
            DailySleepDebt(
                dayLabel = nightDate.format(dayFormatter),
                startMillis = session.startTimeMillis,
                actualHours = actualHours,
                targetHours = targetSleepHours,
                deltaMinutes = deltaMinutes
            )
        }
        val cumulativeDebtMinutes = debtEntries.sumOf { -it.deltaMinutes }
        val debtAvgHours = debtEntries.map { it.actualHours }.average().toFloat()
        val debtStatusLabel = when {
            cumulativeDebtMinutes >= 240 -> "High Sleep Debt"
            cumulativeDebtMinutes >= 90 -> "Moderate Debt"
            cumulativeDebtMinutes > 30 -> "Mild Debt"
            cumulativeDebtMinutes < -60 -> "Sleep Surplus"
            else -> "Balanced"
        }
        val debtSummary = SleepDebtSummary(
            dailyEntries = debtEntries,
            cumulativeDebtMinutes = cumulativeDebtMinutes,
            averageHours = debtAvgHours,
            targetHours = targetSleepHours,
            statusLabel = debtStatusLabel
        )

        // Social jetlag (weekend = waking on Saturday or Sunday, i.e., Friday & Saturday nights)
        val indexedWithPoints = overnightNights.zip(schedulePoints)
        val weekdayPairs = mutableListOf<Pair<SleepSession, SleepSchedulePoint>>()
        val weekendPairs = mutableListOf<Pair<SleepSession, SleepSchedulePoint>>()
        for (pair in indexedWithPoints) {
            val wakeDay = Instant.ofEpochMilli(pair.first.finalWakeMillis).atZone(zone).dayOfWeek
            if (wakeDay == DayOfWeek.SATURDAY || wakeDay == DayOfWeek.SUNDAY) {
                weekendPairs.add(pair)
            } else {
                weekdayPairs.add(pair)
            }
        }

        val hasEnoughJetlagData = weekdayPairs.isNotEmpty() && weekendPairs.isNotEmpty()
        val weekdayAvgHours = if (weekdayPairs.isNotEmpty()) {
            weekdayPairs.map { it.second.durationHours }.average().toFloat()
        } else 0f
        val weekendAvgHours = if (weekendPairs.isNotEmpty()) {
            weekendPairs.map { it.second.durationHours }.average().toFloat()
        } else 0f
        val weekdayAvgBedtime = if (weekdayPairs.isNotEmpty()) {
            weekdayPairs.map { it.second.bedtimeDecimalHour }.average().toFloat()
        } else 0f
        val weekendAvgBedtime = if (weekendPairs.isNotEmpty()) {
            weekendPairs.map { it.second.bedtimeDecimalHour }.average().toFloat()
        } else 0f
        val weekdayAvgScore = if (weekdayPairs.isNotEmpty()) {
            weekdayPairs.map { it.first.sleepScore }.average().roundToInt()
        } else 0
        val weekendAvgScore = if (weekendPairs.isNotEmpty()) {
            weekendPairs.map { it.first.sleepScore }.average().roundToInt()
        } else 0
        val socialJetlagMinutes = if (hasEnoughJetlagData) {
            val weekdayMid = weekdayPairs.map { it.second.midpointDecimalHour }.average().toFloat()
            val weekendMid = weekendPairs.map { it.second.midpointDecimalHour }.average().toFloat()
            ((weekendMid - weekdayMid) * 60f).roundToInt()
        } else 0

        val socialJetlag = SocialJetlagSummary(
            weekdayAvgHours = weekdayAvgHours,
            weekendAvgHours = weekendAvgHours,
            weekdayAvgBedtimeHour = weekdayAvgBedtime,
            weekendAvgBedtimeHour = weekendAvgBedtime,
            weekdayAvgScore = weekdayAvgScore,
            weekendAvgScore = weekendAvgScore,
            socialJetlagMinutes = socialJetlagMinutes,
            hasEnoughData = hasEnoughJetlagData
        )

        // Core aggregate sleep & biometric averages across all analyzed nights
        val avgDurationHours = overnightNights.map { it.sleepDurationMinutes / 60f }.average().toFloat()
        val bedtimeStdDevMinutes = computeStdDevMinutes(schedulePoints.map { it.bedtimeDecimalHour })
        val avgBedtimeHour = schedulePoints.map { it.bedtimeDecimalHour }.average().toFloat()
        val avgLatencyMinutes = overnightNights.map { it.sleepLatencyMinutes }.average().roundToInt().coerceAtLeast(0)
        val avgAwakeningsPerNight = overnightNights.map { it.awakenings.size.toFloat() }.average().toFloat()
        val avgEfficiencyPercent = overnightNights.map { session ->
            if (session.totalInBedMinutes > 0) {
                ((session.sleepDurationMinutes.toFloat() / session.totalInBedMinutes.toFloat()) * 100f)
                    .roundToInt()
                    .coerceIn(0, 100)
            } else {
                session.sleepEfficiencyPercent.coerceIn(0, 100)
            }
        }.average().roundToInt().coerceIn(0, 100)

        val avgDeepPercent = overnightNights.map { session ->
            if (session.sleepDurationMinutes > 0) {
                (session.deepMinutes.toFloat() / session.sleepDurationMinutes.toFloat()) * 100f
            } else 0f
        }.average().roundToInt().coerceIn(0, 100)

        val avgRemPercent = overnightNights.map { session ->
            if (session.sleepDurationMinutes > 0) {
                (session.remMinutes.toFloat() / session.sleepDurationMinutes.toFloat()) * 100f
            } else 0f
        }.average().roundToInt().coerceIn(0, 100)

        val hrSamples = overnightNights.mapNotNull { it.averageHeartRate }
        val avgRestingHr = if (hrSamples.isNotEmpty()) hrSamples.average().roundToInt() else null

        val hrvSamples = overnightNights.mapNotNull { it.averageHrvRmssd }
        val avgHrvMs = if (hrvSamples.isNotEmpty()) hrvSamples.average().roundToInt() else null

        val spo2Samples = overnightNights.mapNotNull { it.averageSpo2 }
        val avgSpo2Percent = if (spo2Samples.isNotEmpty()) spo2Samples.average().roundToInt() else null

        val minNightSpo2 = overnightNights
            .mapNotNull { session ->
                listOfNotNull(session.lowestSpo2?.value?.roundToInt(), session.averageSpo2).minOrNull()
            }
            .minOrNull()

        // Pillar Scores (0..100)
        val durationPillar = scoreDurationPillar(
            avgDurationHours = avgDurationHours,
            targetSleepHours = targetSleepHours,
            cumulativeDebtMinutes = cumulativeDebtMinutes
        )
        val consistencyPillar = scoreConsistencyPillar(
            nightsCount = overnightNights.size,
            bedtimeStdDevMinutes = bedtimeStdDevMinutes,
            avgBedtimeHour = avgBedtimeHour,
            targetBedtimeHour = targetBedtimeHour,
            socialJetlag = socialJetlag
        )
        val depthPillar = scoreDepthPillar(
            avgDeepPercent = avgDeepPercent,
            targetDeepPercent = targetDeepPercent,
            avgRemPercent = avgRemPercent,
            targetRemPercent = targetRemPercent
        )
        val continuityPillar = scoreContinuityPillar(
            avgEfficiencyPercent = avgEfficiencyPercent,
            avgLatencyMinutes = avgLatencyMinutes,
            avgAwakeningsPerNight = avgAwakeningsPerNight
        )
        val recoveryPillar = scoreRecoveryPillar(
            avgRestingHr = avgRestingHr,
            targetRestingHr = targetRestingHr,
            avgHrvMs = avgHrvMs,
            targetHrvMs = targetHrvMs,
            avgSpo2Percent = avgSpo2Percent,
            minNightSpo2 = minNightSpo2,
            targetSpo2 = targetSpo2
        )

        val pillars = listOf(
            durationPillar,
            consistencyPillar,
            depthPillar,
            continuityPillar,
            recoveryPillar
        )

        val overallReadinessScore = (
            durationPillar.score * 0.25f +
                depthPillar.score * 0.22f +
                consistencyPillar.score * 0.20f +
                recoveryPillar.score * 0.20f +
                continuityPillar.score * 0.13f
            ).roundToInt().coerceIn(0, 100)

        val strongestPillar = pillars.maxByOrNull { it.score }
        val weakestPillar = pillars.minByOrNull { it.score }

        // Weak-Point Diagnostics
        val weakPoints = detectWeakPoints(
            nightsCount = overnightNights.size,
            avgDurationHours = avgDurationHours,
            targetSleepHours = targetSleepHours,
            debtSummary = debtSummary,
            bedtimeStdDevMinutes = bedtimeStdDevMinutes,
            socialJetlag = socialJetlag,
            avgDeepPercent = avgDeepPercent,
            targetDeepPercent = targetDeepPercent,
            avgRemPercent = avgRemPercent,
            targetRemPercent = targetRemPercent,
            avgLatencyMinutes = avgLatencyMinutes,
            avgEfficiencyPercent = avgEfficiencyPercent,
            avgAwakeningsPerNight = avgAwakeningsPerNight,
            avgRestingHr = avgRestingHr,
            targetRestingHr = targetRestingHr,
            avgHrvMs = avgHrvMs,
            targetHrvMs = targetHrvMs,
            avgSpo2Percent = avgSpo2Percent,
            minNightSpo2 = minNightSpo2,
            targetSpo2 = targetSpo2
        )

        val (verdictTitle, verdictSubtitle) = buildVerdict(
            nightsCount = overnightNights.size,
            overallScore = overallReadinessScore,
            weakPoints = weakPoints
        )

        return SleepInsightsReport(
            analyzedNightsCount = overnightNights.size,
            overallReadinessScore = overallReadinessScore,
            verdictTitle = verdictTitle,
            verdictSubtitle = verdictSubtitle,
            pillars = pillars,
            strongestPillar = strongestPillar,
            weakestPillar = weakestPillar,
            weakPoints = weakPoints,
            debtSummary = debtSummary,
            socialJetlag = socialJetlag,
            schedulePoints = schedulePoints,
            bedtimeStdDevMinutes = bedtimeStdDevMinutes,
            avgLatencyMinutes = avgLatencyMinutes,
            avgAwakeningsPerNight = avgAwakeningsPerNight,
            avgEfficiencyPercent = avgEfficiencyPercent,
            avgDeepPercent = avgDeepPercent,
            avgRemPercent = avgRemPercent,
            avgRestingHr = avgRestingHr,
            avgHrvMs = avgHrvMs,
            avgSpo2Percent = avgSpo2Percent
        )
    }

    private fun emptyReport(targetSleepHours: Float): SleepInsightsReport {
        return SleepInsightsReport(
            analyzedNightsCount = 0,
            overallReadinessScore = 0,
            verdictTitle = "Sync Your Ring to Unlock Insights",
            verdictSubtitle = "Record overnight sleep with your RingConn ring to diagnose sleep debt, circadian timing, and recovery weak points.",
            pillars = emptyList(),
            strongestPillar = null,
            weakestPillar = null,
            weakPoints = emptyList(),
            debtSummary = SleepDebtSummary(
                dailyEntries = emptyList(),
                cumulativeDebtMinutes = 0,
                averageHours = 0f,
                targetHours = targetSleepHours,
                statusLabel = "No Data"
            ),
            socialJetlag = SocialJetlagSummary(
                weekdayAvgHours = 0f,
                weekendAvgHours = 0f,
                weekdayAvgBedtimeHour = 0f,
                weekendAvgBedtimeHour = 0f,
                weekdayAvgScore = 0,
                weekendAvgScore = 0,
                socialJetlagMinutes = 0,
                hasEnoughData = false
            ),
            schedulePoints = emptyList(),
            bedtimeStdDevMinutes = 0,
            avgLatencyMinutes = 0,
            avgAwakeningsPerNight = 0f,
            avgEfficiencyPercent = 0,
            avgDeepPercent = 0,
            avgRemPercent = 0,
            avgRestingHr = null,
            avgHrvMs = null,
            avgSpo2Percent = null
        )
    }

    private fun wrapBeforeNoon(decimalHour: Float): Float {
        return if (decimalHour < 12f) decimalHour + 24f else decimalHour
    }

    private fun computeStdDevMinutes(hours: List<Float>): Int {
        if (hours.size <= 1) return 0
        val mean = hours.average()
        val variance = hours.sumOf { (it - mean) * (it - mean) } / hours.size
        return (sqrt(variance) * 60.0).roundToInt().coerceAtLeast(0)
    }

    private fun pillarStatusLabel(score: Int): String = when {
        score >= 85 -> "Optimal"
        score >= 70 -> "Good"
        score >= 50 -> "Fair"
        else -> "Needs Focus"
    }

    private fun scoreDurationPillar(
        avgDurationHours: Float,
        targetSleepHours: Float,
        cumulativeDebtMinutes: Int
    ): PillarScore {
        val deficitHours = (targetSleepHours - avgDurationHours).coerceAtLeast(0f)
        val oversleepPenalty = (avgDurationHours - targetSleepHours - 1.5f).coerceAtLeast(0f) * 5f
        val baseScore = 100f - (deficitHours * 24f) - oversleepPenalty
        val debtPenalty = ((cumulativeDebtMinutes - 60).coerceAtLeast(0) / 30f).coerceIn(0f, 10f)
        val score = (baseScore - debtPenalty).roundToInt().coerceIn(10, 100)
        return PillarScore(
            pillar = SleepPillar.DURATION,
            score = score,
            summaryMetric = "%.1fh avg".format(Locale.US, avgDurationHours),
            statusLabel = pillarStatusLabel(score)
        )
    }

    private fun scoreConsistencyPillar(
        nightsCount: Int,
        bedtimeStdDevMinutes: Int,
        avgBedtimeHour: Float,
        targetBedtimeHour: Float,
        socialJetlag: SocialJetlagSummary
    ): PillarScore {
        val normalizedTarget = wrapBeforeNoon(targetBedtimeHour)
        val targetOffsetMinutes = abs(avgBedtimeHour - normalizedTarget) * 60f
        val stdDevPenalty = bedtimeStdDevMinutes * 0.65f
        val jetlagPenalty = if (socialJetlag.hasEnoughData) {
            (abs(socialJetlag.socialJetlagMinutes) - 20).coerceAtLeast(0) * 0.25f
        } else 0f
        val targetPenalty = (targetOffsetMinutes - 20f).coerceAtLeast(0f) * 0.15f
        val score = (100f - stdDevPenalty - jetlagPenalty - targetPenalty).roundToInt().coerceIn(10, 100)

        val summary = if (nightsCount == 1) {
            formatHourClock(avgBedtimeHour)
        } else {
            "±${bedtimeStdDevMinutes}m"
        }

        return PillarScore(
            pillar = SleepPillar.CONSISTENCY,
            score = score,
            summaryMetric = summary,
            statusLabel = pillarStatusLabel(score)
        )
    }

    private fun scoreDepthPillar(
        avgDeepPercent: Int,
        targetDeepPercent: Float,
        avgRemPercent: Int,
        targetRemPercent: Float
    ): PillarScore {
        val deepRatio = (avgDeepPercent / targetDeepPercent.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val remRatio = (avgRemPercent / targetRemPercent.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val score = (deepRatio * 50f + remRatio * 50f).roundToInt().coerceIn(10, 100)
        return PillarScore(
            pillar = SleepPillar.DEPTH,
            score = score,
            summaryMetric = "$avgDeepPercent% Deep · $avgRemPercent% REM",
            statusLabel = pillarStatusLabel(score)
        )
    }

    private fun scoreContinuityPillar(
        avgEfficiencyPercent: Int,
        avgLatencyMinutes: Int,
        avgAwakeningsPerNight: Float
    ): PillarScore {
        val effScore = ((avgEfficiencyPercent - 65).coerceAtLeast(0) / 30f * 100f).coerceIn(0f, 100f)
        val latencyPenalty = (avgLatencyMinutes - 15).coerceAtLeast(0) * 0.9f
        val awakeningPenalty = (avgAwakeningsPerNight - 1.5f).coerceAtLeast(0f) * 8f
        val score = (effScore - latencyPenalty - awakeningPenalty).roundToInt().coerceIn(10, 100)
        return PillarScore(
            pillar = SleepPillar.CONTINUITY,
            score = score,
            summaryMetric = "$avgEfficiencyPercent% eff",
            statusLabel = pillarStatusLabel(score)
        )
    }

    private fun scoreRecoveryPillar(
        avgRestingHr: Int?,
        targetRestingHr: Float,
        avgHrvMs: Int?,
        targetHrvMs: Float,
        avgSpo2Percent: Int?,
        minNightSpo2: Int?,
        targetSpo2: Float
    ): PillarScore {
        val weightedScores = mutableListOf<Pair<Float, Float>>()

        if (avgRestingHr != null) {
            val hrExcess = (avgRestingHr - targetRestingHr).coerceAtLeast(0f)
            val hrScore = (100f - hrExcess * 4.0f).coerceIn(20f, 100f)
            weightedScores.add(hrScore to 1.0f)
        }

        if (avgHrvMs != null) {
            val hrvScore = if (avgHrvMs >= targetHrvMs) {
                100f
            } else {
                (avgHrvMs / targetHrvMs.coerceAtLeast(1f) * 100f).coerceIn(20f, 100f)
            }
            weightedScores.add(hrvScore to 1.2f)
        }

        if (avgSpo2Percent != null || minNightSpo2 != null) {
            val avgGap = if (avgSpo2Percent != null) (targetSpo2 - avgSpo2Percent).coerceAtLeast(0f) else 0f
            val floorPenalty = if (minNightSpo2 != null && minNightSpo2 <= 92) (93 - minNightSpo2) * 8f else 0f
            val spo2Score = (100f - avgGap * 12f - floorPenalty).coerceIn(20f, 100f)
            weightedScores.add(spo2Score to 1.0f)
        }

        val score = if (weightedScores.isEmpty()) {
            75
        } else {
            val totalWeight = weightedScores.sumOf { it.second.toDouble() }.toFloat()
            val weightedTotal = weightedScores.sumOf { (it.first * it.second).toDouble() }.toFloat()
            (weightedTotal / totalWeight).roundToInt().coerceIn(10, 100)
        }

        val summaryParts = buildList {
            if (avgHrvMs != null) add("${avgHrvMs}ms HRV")
            if (avgRestingHr != null) add("$avgRestingHr bpm")
            if (isEmpty() && avgSpo2Percent != null) add("$avgSpo2Percent% SpO2")
        }
        val summaryMetric = if (summaryParts.isNotEmpty()) summaryParts.joinToString(" · ") else "No vitals"

        return PillarScore(
            pillar = SleepPillar.RECOVERY,
            score = score,
            summaryMetric = summaryMetric,
            statusLabel = if (weightedScores.isEmpty()) "No Vitals" else pillarStatusLabel(score)
        )
    }

    private fun detectWeakPoints(
        nightsCount: Int,
        avgDurationHours: Float,
        targetSleepHours: Float,
        debtSummary: SleepDebtSummary,
        bedtimeStdDevMinutes: Int,
        socialJetlag: SocialJetlagSummary,
        avgDeepPercent: Int,
        targetDeepPercent: Float,
        avgRemPercent: Int,
        targetRemPercent: Float,
        avgLatencyMinutes: Int,
        avgEfficiencyPercent: Int,
        avgAwakeningsPerNight: Float,
        avgRestingHr: Int?,
        targetRestingHr: Float,
        avgHrvMs: Int?,
        targetHrvMs: Float,
        avgSpo2Percent: Int?,
        minNightSpo2: Int?,
        targetSpo2: Float
    ): List<SleepWeakPoint> {
        val findings = mutableListOf<SleepWeakPoint>()

        // 1. Sleep Debt / Short Sleep
        val debtMins = debtSummary.cumulativeDebtMinutes
        val durationGapHours = targetSleepHours - avgDurationHours
        if (debtMins >= 90 || durationGapHours > 0.5f) {
            val severity = when {
                debtMins >= 240 || durationGapHours >= 1.5f -> WeakPointSeverity.CRITICAL
                debtMins >= 90 -> WeakPointSeverity.MODERATE
                else -> WeakPointSeverity.MILD
            }
            val deltaText = if (debtMins >= 90) {
                "+${formatMinutesAsHoursMinutes(debtMins)} debt (7d)"
            } else {
                "-${(durationGapHours * 60f).roundToInt()}m vs ${"%.1fh".format(Locale.US, targetSleepHours)} goal"
            }
            val impact = (debtMins / 4 + (durationGapHours * 25f).roundToInt()).coerceIn(35, 98)
            findings.add(
                SleepWeakPoint(
                    id = "sleep_debt",
                    pillar = SleepPillar.DURATION,
                    severity = severity,
                    title = if (debtMins >= 90) "Accumulated Sleep Debt" else "Short Average Sleep",
                    metricDelta = deltaText,
                    explanation = buildString {
                        append("Your average sleep is ${"%.1fh".format(Locale.US, avgDurationHours)} against a ${"%.1fh".format(Locale.US, targetSleepHours)} target")
                        if (debtMins > 0) {
                            append(", accumulating ${formatMinutesAsHoursMinutes(debtMins)} of debt over the past week")
                        }
                        append(".")
                    },
                    actionableTip = "Move lights-out 30 minutes earlier for the next 3 nights rather than trying to recover everything in a single weekend lie-in.",
                    impactScore = impact
                )
            )
        }

        // 2. Irregular Bedtime / Circadian Drift
        if (nightsCount >= 2 && bedtimeStdDevMinutes >= 40) {
            val severity = if (bedtimeStdDevMinutes >= 75) WeakPointSeverity.CRITICAL else WeakPointSeverity.MODERATE
            val impact = (bedtimeStdDevMinutes + 10).coerceIn(40, 95)
            findings.add(
                SleepWeakPoint(
                    id = "irregular_bedtime",
                    pillar = SleepPillar.CONSISTENCY,
                    severity = severity,
                    title = "Irregular Bedtime Timing",
                    metricDelta = "±${bedtimeStdDevMinutes}m swing",
                    explanation = "Your sleep onset varied by a standard deviation of $bedtimeStdDevMinutes minutes, blunting melatonin onset timing and morning alertness.",
                    actionableTip = "Anchor a consistent 30-minute bedtime window and dim overhead lights 60 minutes before bed to stabilize your circadian clock.",
                    impactScore = impact
                )
            )
        }

        // 3. Weekend Social Jetlag
        if (socialJetlag.hasEnoughData && abs(socialJetlag.socialJetlagMinutes) >= 60) {
            val absJetlag = abs(socialJetlag.socialJetlagMinutes)
            val severity = when {
                absJetlag >= 120 -> WeakPointSeverity.CRITICAL
                absJetlag >= 90 -> WeakPointSeverity.MODERATE
                else -> WeakPointSeverity.MILD
            }
            val direction = if (socialJetlag.socialJetlagMinutes >= 0) "later" else "earlier"
            findings.add(
                SleepWeakPoint(
                    id = "social_jetlag",
                    pillar = SleepPillar.CONSISTENCY,
                    severity = severity,
                    title = "Weekend Social Jetlag",
                    metricDelta = "${if (socialJetlag.socialJetlagMinutes >= 0) "+" else "-"}${absJetlag}m shift",
                    explanation = "Your weekend sleep midpoint shifts $absJetlag minutes $direction than weekdays, creating Monday-morning circadian grogginess.",
                    actionableTip = "Keep weekend wake-up times within 45 minutes of your weekday alarm and use a short 20-minute afternoon nap if needed.",
                    impactScore = (absJetlag * 0.7f).roundToInt().coerceIn(35, 90)
                )
            )
        }

        // 4. Low Deep Sleep
        if (avgDeepPercent < targetDeepPercent - 4f) {
            val deficitPct = (targetDeepPercent - avgDeepPercent).roundToInt()
            val severity = when {
                avgDeepPercent < 10 -> WeakPointSeverity.CRITICAL
                avgDeepPercent < targetDeepPercent - 7f -> WeakPointSeverity.MODERATE
                else -> WeakPointSeverity.MILD
            }
            findings.add(
                SleepWeakPoint(
                    id = "low_deep_sleep",
                    pillar = SleepPillar.DEPTH,
                    severity = severity,
                    title = "Low Deep Sleep",
                    metricDelta = "$avgDeepPercent% vs ${targetDeepPercent.roundToInt()}% goal",
                    explanation = "Deep slow-wave sleep averaged $avgDeepPercent% ($deficitPct% below target), limiting physical tissue repair and growth hormone release.",
                    actionableTip = "Keep your bedroom cool (65–68°F / 18–20°C), finish heavy meals 3 hours before bed, and avoid evening alcohol.",
                    impactScore = (45 + deficitPct * 4).coerceIn(35, 92)
                )
            )
        }

        // 5. Low REM Sleep
        if (avgRemPercent < targetRemPercent - 5f) {
            val deficitPct = (targetRemPercent - avgRemPercent).roundToInt()
            val severity = when {
                avgRemPercent < 12 -> WeakPointSeverity.CRITICAL
                avgRemPercent < targetRemPercent - 8f -> WeakPointSeverity.MODERATE
                else -> WeakPointSeverity.MILD
            }
            findings.add(
                SleepWeakPoint(
                    id = "low_rem_sleep",
                    pillar = SleepPillar.DEPTH,
                    severity = severity,
                    title = "Reduced REM Sleep",
                    metricDelta = "$avgRemPercent% vs ${targetRemPercent.roundToInt()}% goal",
                    explanation = "REM sleep averaged $avgRemPercent% ($deficitPct% below target). Because REM concentrates in the final morning cycles, cutting sleep short hits REM hardest.",
                    actionableTip = "Protect the final 90 minutes of your sleep window from early alarms and avoid late-night alcohol or sedatives.",
                    impactScore = (40 + deficitPct * 4).coerceIn(30, 88)
                )
            )
        }

        // 6. Long Sleep Onset Latency
        if (avgLatencyMinutes >= 25) {
            val severity = if (avgLatencyMinutes >= 40) WeakPointSeverity.CRITICAL else WeakPointSeverity.MODERATE
            findings.add(
                SleepWeakPoint(
                    id = "long_latency",
                    pillar = SleepPillar.CONTINUITY,
                    severity = severity,
                    title = "Long Sleep Onset Latency",
                    metricDelta = "${avgLatencyMinutes}m to fall asleep",
                    explanation = "It took an average of $avgLatencyMinutes minutes to fall asleep after getting into bed, indicating lingering cognitive arousal or mistimed bedtime.",
                    actionableTip = "Cut caffeine 10 hours before bed, add a 15-minute screen-free wind-down, and only get into bed when genuinely sleepy.",
                    impactScore = (30 + avgLatencyMinutes).coerceIn(35, 86)
                )
            )
        }

        // 7. Fragmented Sleep / Frequent Awakenings
        if (avgEfficiencyPercent < 85 || avgAwakeningsPerNight >= 3.5f) {
            val severity = when {
                avgEfficiencyPercent < 75 || avgAwakeningsPerNight >= 6.0f -> WeakPointSeverity.CRITICAL
                avgEfficiencyPercent < 82 || avgAwakeningsPerNight >= 4.5f -> WeakPointSeverity.MODERATE
                else -> WeakPointSeverity.MILD
            }
            val metricDelta = if (avgEfficiencyPercent < 85) {
                "$avgEfficiencyPercent% eff · ${"%.1f".format(Locale.US, avgAwakeningsPerNight)} wakes"
            } else {
                "${"%.1f".format(Locale.US, avgAwakeningsPerNight)} wakes/night"
            }
            findings.add(
                SleepWeakPoint(
                    id = "fragmented_sleep",
                    pillar = SleepPillar.CONTINUITY,
                    severity = severity,
                    title = "Fragmented Sleep Continuity",
                    metricDelta = metricDelta,
                    explanation = "Sleep efficiency averaged $avgEfficiencyPercent% with ${"%.1f".format(Locale.US, avgAwakeningsPerNight)} awakenings per night, interrupting continuous sleep cycles.",
                    actionableTip = "Limit fluids 90 minutes before bed, block ambient noise or light spikes, and ensure bedding doesn't cause overheating.",
                    impactScore = ((90 - avgEfficiencyPercent).coerceAtLeast(0) * 3 + (avgAwakeningsPerNight * 6f).roundToInt()).coerceIn(35, 90)
                )
            )
        }

        // 8. Elevated Nocturnal Heart Rate
        if (avgRestingHr != null && avgRestingHr > targetRestingHr + 5f) {
            val excess = (avgRestingHr - targetRestingHr).roundToInt()
            val severity = when {
                avgRestingHr > targetRestingHr + 12f -> WeakPointSeverity.CRITICAL
                avgRestingHr > targetRestingHr + 8f -> WeakPointSeverity.MODERATE
                else -> WeakPointSeverity.MILD
            }
            findings.add(
                SleepWeakPoint(
                    id = "elevated_rhr",
                    pillar = SleepPillar.RECOVERY,
                    severity = severity,
                    title = "Elevated Nocturnal Heart Rate",
                    metricDelta = "+$excess bpm above baseline",
                    explanation = "Overnight heart rate averaged $avgRestingHr bpm (baseline target ${targetRestingHr.roundToInt()} bpm), a sign of incomplete cardiovascular recovery or late stress.",
                    actionableTip = "Finish dinner and vigorous workouts at least 3 hours before bedtime and prioritize hydration with electrolytes.",
                    impactScore = (35 + excess * 4).coerceIn(35, 92)
                )
            )
        }

        // 9. Suppressed HRV Recovery
        if (avgHrvMs != null && avgHrvMs < targetHrvMs * 0.80f) {
            val pctDrop = (((targetHrvMs - avgHrvMs) / targetHrvMs.coerceAtLeast(1f)) * 100f).roundToInt()
            val severity = when {
                avgHrvMs < targetHrvMs * 0.60f -> WeakPointSeverity.CRITICAL
                avgHrvMs < targetHrvMs * 0.72f -> WeakPointSeverity.MODERATE
                else -> WeakPointSeverity.MILD
            }
            findings.add(
                SleepWeakPoint(
                    id = "suppressed_hrv",
                    pillar = SleepPillar.RECOVERY,
                    severity = severity,
                    title = "Suppressed HRV Recovery",
                    metricDelta = "${avgHrvMs}ms (-$pctDrop%)",
                    explanation = "Nocturnal HRV averaged $avgHrvMs ms ($pctDrop% below your ${targetHrvMs.roundToInt()} ms target), signaling elevated sympathetic nervous system strain.",
                    actionableTip = "Swap high-intensity training for Zone 2 aerobic recovery today and practice 5 minutes of slow nasal breathing before bed.",
                    impactScore = (35 + pctDrop * 2).coerceIn(35, 94)
                )
            )
        }

        // 10. Low Blood Oxygen Floor
        if ((minNightSpo2 != null && minNightSpo2 <= 92) || (avgSpo2Percent != null && avgSpo2Percent < targetSpo2)) {
            val floor = minNightSpo2 ?: avgSpo2Percent ?: 92
            val severity = when {
                (minNightSpo2 != null && minNightSpo2 <= 89) || (avgSpo2Percent != null && avgSpo2Percent < targetSpo2 - 3f) -> WeakPointSeverity.CRITICAL
                (minNightSpo2 != null && minNightSpo2 <= 92) || (avgSpo2Percent != null && avgSpo2Percent < targetSpo2 - 1f) -> WeakPointSeverity.MODERATE
                else -> WeakPointSeverity.MILD
            }
            val deltaText = if (minNightSpo2 != null && minNightSpo2 <= 92) {
                "$minNightSpo2% floor"
            } else {
                "${avgSpo2Percent ?: floor}% avg"
            }
            findings.add(
                SleepWeakPoint(
                    id = "low_spo2",
                    pillar = SleepPillar.RECOVERY,
                    severity = severity,
                    title = "Low Blood Oxygen Floor",
                    metricDelta = deltaText,
                    explanation = "Blood oxygen dipped to $floor% overnight${if (avgSpo2Percent != null) " (avg $avgSpo2Percent%)" else ""}, which can fragment deep sleep and reduce cellular recovery.",
                    actionableTip = "Try side-sleeping with supportive pillow alignment to keep airways open, and clear nasal congestion before sleep.",
                    impactScore = (50 + (95 - floor).coerceAtLeast(1) * 8).coerceIn(40, 96)
                )
            )
        }

        return findings.sortedWith(
            compareBy<SleepWeakPoint> { it.severity.ordinal }
                .thenByDescending { it.impactScore }
        )
    }

    private fun buildVerdict(
        nightsCount: Int,
        overallScore: Int,
        weakPoints: List<SleepWeakPoint>
    ): Pair<String, String> {
        val hasCritical = weakPoints.any { it.severity == WeakPointSeverity.CRITICAL }
        val nightUnit = if (nightsCount == 1) "night" else "nights"

        return when {
            overallScore >= 85 && !hasCritical && weakPoints.isEmpty() -> {
                "Peak Sleep Recovery" to
                    "Your sleep duration, timing, architecture, and biometrics are aligned across $nightsCount $nightUnit."
            }
            overallScore >= 85 && !hasCritical -> {
                "Peak Sleep Recovery" to
                    "Strong readiness overall across $nightsCount $nightUnit, with a minor focus area in ${weakPoints.first().title.lowercase()}."
            }
            overallScore >= 70 && !hasCritical -> {
                val focus = weakPoints.firstOrNull()?.title?.lowercase()
                "Solid Rest, Room to Sharpen" to
                    if (focus != null) {
                        "Healthy sleep baseline over $nightsCount $nightUnit—addressing $focus will unlock higher readiness."
                    } else {
                        "Consistent sleep foundation across $nightsCount $nightUnit with modest room to optimize."
                    }
            }
            else -> {
                val hasDebt = weakPoints.any { it.id == "sleep_debt" }
                val hasTiming = weakPoints.any { it.id == "irregular_bedtime" || it.id == "social_jetlag" }
                val title = when {
                    hasDebt && hasTiming -> "Sleep Debt & Timing Need Attention"
                    weakPoints.isNotEmpty() -> "${weakPoints.first().title} Needs Attention"
                    else -> "Sleep Recovery Needs Attention"
                }
                val topAreas = weakPoints.take(2).joinToString(" and ") { it.title.lowercase() }
                val subtitle = if (topAreas.isNotEmpty()) {
                    "Across $nightsCount $nightUnit, prioritizing $topAreas will yield the fastest recovery gains."
                } else {
                    "Your recent $nightsCount $nightUnit show room to rebuild sleep duration and biometric recovery."
                }
                title to subtitle
            }
        }
    }

    private fun formatMinutesAsHoursMinutes(totalMinutes: Int): String {
        val absMins = abs(totalMinutes)
        val h = absMins / 60
        val m = absMins % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    private fun formatHourClock(wrappedDecimalHour: Float): String {
        val normalized = ((wrappedDecimalHour % 24f) + 24f) % 24f
        var hour = normalized.toInt()
        var minute = ((normalized - hour) * 60f).roundToInt()
        if (minute == 60) {
            minute = 0
            hour = (hour + 1) % 24
        }
        val amPm = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return "%d:%02d %s".format(Locale.US, displayHour, minute, amPm)
    }
}
