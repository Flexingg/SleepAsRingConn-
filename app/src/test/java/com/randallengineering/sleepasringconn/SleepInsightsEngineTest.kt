package com.randallengineering.sleepasringconn

import com.randallengineering.sleepasringconn.analytics.SleepBout
import com.randallengineering.sleepasringconn.analytics.SleepInsightsEngine
import com.randallengineering.sleepasringconn.analytics.SleepPillar
import com.randallengineering.sleepasringconn.analytics.SleepSession
import com.randallengineering.sleepasringconn.analytics.SleepStage
import com.randallengineering.sleepasringconn.analytics.VitalExtreme
import com.randallengineering.sleepasringconn.analytics.WeakPointSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.abs

class SleepInsightsEngineTest {

    private val utc: ZoneId = ZoneId.of("UTC")

    private fun buildOvernightSession(
        bedtimeDate: LocalDate,
        bedtimeHour: Int,
        bedtimeMinute: Int,
        sleepDurationMinutes: Int,
        inBedMinutes: Int = sleepDurationMinutes + 15,
        latencyMinutes: Int = 10,
        deepPercent: Int = 21,
        remPercent: Int = 23,
        awakeningsCount: Int = 1,
        avgHr: Int? = 55,
        avgHrv: Int? = 60,
        avgSpo2: Int? = 98,
        lowestSpo2: Int? = 95,
        sleepScore: Int = 88,
        isNap: Boolean = false
    ): SleepSession {
        val startZdt = ZonedDateTime.of(bedtimeDate, LocalTime.of(bedtimeHour, bedtimeMinute), utc)
        val startMillis = startZdt.toInstant().toEpochMilli()
        val endMillis = startMillis + inBedMinutes * 60_000L
        val onsetMillis = startMillis + latencyMinutes * 60_000L
        val finalWakeMillis = endMillis - 5 * 60_000L
        val deepMin = (sleepDurationMinutes * deepPercent) / 100
        val remMin = (sleepDurationMinutes * remPercent) / 100
        val lightMin = (sleepDurationMinutes - deepMin - remMin).coerceAtLeast(0)
        val awakeMin = (inBedMinutes - sleepDurationMinutes).coerceAtLeast(0)
        val efficiency = if (inBedMinutes > 0) {
            ((sleepDurationMinutes.toFloat() / inBedMinutes.toFloat()) * 100f).toInt()
        } else 0

        val awakenings = (0 until awakeningsCount).map { idx ->
            val boutStart = onsetMillis + (idx + 1) * 30 * 60_000L
            SleepBout(
                stage = SleepStage.AWAKE,
                startTimeMillis = boutStart,
                endTimeMillis = boutStart + 5 * 60_000L,
                durationMinutes = 5,
                avgHr = (avgHr ?: 60) + 12,
                peakMotion = 8
            )
        }

        return SleepSession(
            startTimeMillis = startMillis,
            endTimeMillis = endMillis,
            totalInBedMinutes = inBedMinutes,
            sleepDurationMinutes = sleepDurationMinutes,
            awakeMinutes = awakeMin,
            lightMinutes = lightMin,
            deepMinutes = deepMin,
            remMinutes = remMin,
            averageHeartRate = avgHr,
            averageHrvRmssd = avgHrv,
            averageSpo2 = avgSpo2,
            averageRespiratoryRate = 14.5,
            sleepScore = sleepScore,
            epochs = emptyList(),
            isNap = isNap,
            sleepOnsetMillis = onsetMillis,
            sleepLatencyMinutes = latencyMinutes,
            finalWakeMillis = finalWakeMillis,
            midSleepMillis = (startMillis + endMillis) / 2L,
            sleepEfficiencyPercent = efficiency,
            awakenings = awakenings,
            lowestSpo2 = lowestSpo2?.let { VitalExtreme(it.toDouble(), startMillis + 120 * 60_000L, "%") }
        )
    }

    @Test
    fun emptyAndNapOnlySessionsReturnSafeEmptyReport() {
        val emptyReport = SleepInsightsEngine.analyze(emptyList(), zone = utc)
        assertEquals(0, emptyReport.analyzedNightsCount)
        assertEquals(0, emptyReport.overallReadinessScore)
        assertEquals("Sync Your Ring to Unlock Insights", emptyReport.verdictTitle)
        assertTrue(emptyReport.pillars.isEmpty())
        assertTrue(emptyReport.weakPoints.isEmpty())
        assertTrue(emptyReport.schedulePoints.isEmpty())
        assertNull(emptyReport.strongestPillar)
        assertNull(emptyReport.weakestPillar)
        assertFalse(emptyReport.socialJetlag.hasEnoughData)
        assertEquals("No Data", emptyReport.debtSummary.statusLabel)

        val napOnly = listOf(
            buildOvernightSession(
                bedtimeDate = LocalDate.of(2026, 11, 20),
                bedtimeHour = 14,
                bedtimeMinute = 0,
                sleepDurationMinutes = 40,
                inBedMinutes = 45,
                isNap = true
            )
        )
        val napReport = SleepInsightsEngine.analyze(napOnly, zone = utc)
        assertEquals(0, napReport.analyzedNightsCount)
        assertEquals("Sync Your Ring to Unlock Insights", napReport.verdictTitle)
    }

    @Test
    fun singleNightHandledWithoutNaNOrDivisionByZero() {
        val session = buildOvernightSession(
            bedtimeDate = LocalDate.of(2026, 11, 20),
            bedtimeHour = 23,
            bedtimeMinute = 0,
            sleepDurationMinutes = 480,
            inBedMinutes = 500,
            avgHr = null,
            avgHrv = null,
            avgSpo2 = null,
            lowestSpo2 = null
        )

        val report = SleepInsightsEngine.analyze(listOf(session), zone = utc)

        assertEquals(1, report.analyzedNightsCount)
        assertEquals(5, report.pillars.size)
        assertEquals(0, report.bedtimeStdDevMinutes)
        assertFalse(report.socialJetlag.hasEnoughData)
        assertFalse(report.debtSummary.averageHours.isNaN())
        assertFalse(report.avgAwakeningsPerNight.isNaN())
        assertTrue(report.overallReadinessScore in 1..100)
        assertNull(report.avgRestingHr)
        assertNull(report.avgHrvMs)
        assertNull(report.avgSpo2Percent)
        assertNotNull(report.strongestPillar)
        assertNotNull(report.weakestPillar)
    }

    @Test
    fun optimalTwoWeeksProducesHighPillarsAndPeakVerdict() {
        // 16 nights provided; engine must cap to latest 14 overnight nights and ignore naps
        val baseDate = LocalDate.of(2026, 11, 1)
        val sessions = (0 until 16).map { dayOffset ->
            buildOvernightSession(
                bedtimeDate = baseDate.plusDays(dayOffset.toLong()),
                bedtimeHour = 23,
                bedtimeMinute = 0,
                sleepDurationMinutes = 485,
                inBedMinutes = 500,
                latencyMinutes = 8,
                deepPercent = 22,
                remPercent = 24,
                awakeningsCount = 1,
                avgHr = 54,
                avgHrv = 64,
                avgSpo2 = 98,
                lowestSpo2 = 96,
                sleepScore = 92
            )
        } + buildOvernightSession(
            bedtimeDate = baseDate.plusDays(10),
            bedtimeHour = 13,
            bedtimeMinute = 30,
            sleepDurationMinutes = 30,
            inBedMinutes = 35,
            isNap = true
        )

        val report = SleepInsightsEngine.analyze(sessions.shuffled(), zone = utc)

        assertEquals(14, report.analyzedNightsCount)
        assertEquals(14, report.schedulePoints.size)
        assertEquals(7, report.debtSummary.dailyEntries.size)
        assertTrue("Expected readiness >= 90, got ${report.overallReadinessScore}", report.overallReadinessScore >= 90)
        assertEquals("Peak Sleep Recovery", report.verdictTitle)
        assertTrue("Expected no weak points, got ${report.weakPoints}", report.weakPoints.isEmpty())
        assertTrue(report.debtSummary.cumulativeDebtMinutes < 0)
        assertEquals(0, report.bedtimeStdDevMinutes)
        // Schedule points must be oldest -> newest
        for (i in 1 until report.schedulePoints.size) {
            assertTrue(report.schedulePoints[i].startMillis > report.schedulePoints[i - 1].startMillis)
        }
    }

    @Test
    fun sleepDebtCalculatesCumulativeDeficitAcrossLastSevenNights() {
        val baseDate = LocalDate.of(2026, 11, 10)
        // First 2 older nights have 8h, last 7 nights have 6.5h (390m) -> 90m deficit per night * 7 = 630m debt
        val sessions = (0 until 9).map { i ->
            val dur = if (i < 2) 480 else 390
            buildOvernightSession(
                bedtimeDate = baseDate.plusDays(i.toLong()),
                bedtimeHour = 23,
                bedtimeMinute = 30,
                sleepDurationMinutes = dur,
                inBedMinutes = dur + 15
            )
        }

        val report = SleepInsightsEngine.analyze(sessions, targetSleepHours = 8.0f, zone = utc)

        assertEquals(9, report.analyzedNightsCount)
        assertEquals(7, report.debtSummary.dailyEntries.size)
        assertEquals(630, report.debtSummary.cumulativeDebtMinutes)
        assertEquals(6.5f, report.debtSummary.averageHours, 0.01f)
        assertEquals("High Sleep Debt", report.debtSummary.statusLabel)

        val debtWeakPoint = report.weakPoints.find { it.id == "sleep_debt" }
        assertNotNull(debtWeakPoint)
        assertEquals(SleepPillar.DURATION, debtWeakPoint!!.pillar)
        assertEquals(WeakPointSeverity.CRITICAL, debtWeakPoint.severity)
    }

    @Test
    fun midnightWraparoundBedtimeAveragingAndStdDevWorkCleanly() {
        // 23:45 (23.75) and 00:15 (wrapped 24.25) -> mean 24.00, stdDev 15 minutes (NOT ~12 hours!)
        val baseDate = LocalDate.of(2026, 11, 16)
        val sessions = listOf(
            buildOvernightSession(baseDate, bedtimeHour = 23, bedtimeMinute = 45, sleepDurationMinutes = 480),
            buildOvernightSession(baseDate.plusDays(2), bedtimeHour = 0, bedtimeMinute = 15, sleepDurationMinutes = 480),
            buildOvernightSession(baseDate.plusDays(2), bedtimeHour = 23, bedtimeMinute = 45, sleepDurationMinutes = 480),
            buildOvernightSession(baseDate.plusDays(4), bedtimeHour = 0, bedtimeMinute = 15, sleepDurationMinutes = 480)
        )

        val report = SleepInsightsEngine.analyze(sessions, zone = utc)

        assertEquals(15, report.bedtimeStdDevMinutes)
        assertEquals(23.75f, report.schedulePoints[0].bedtimeDecimalHour, 0.01f)
        assertEquals(24.25f, report.schedulePoints[1].bedtimeDecimalHour, 0.01f)
        assertNull(report.weakPoints.find { it.id == "irregular_bedtime" })
    }

    @Test
    fun socialJetlagDetectsLateWeekendShift() {
        // Mon 2026-11-16 through Sun 2026-11-22 (bedtime dates)
        // Mon-Thu nights (wake Tue-Fri): 23:00 -> 07:00 (midpoint 03:00 = 27.0f, 8h, score 88)
        // Fri-Sat nights (wake Sat-Sun): 01:30 -> 10:30 (midpoint 06:00 = 30.0f, 9h, score 74)
        // Social jetlag = (30.0 - 27.0) * 60 = +180 minutes!
        val monday = LocalDate.of(2026, 11, 16)
        val sessions = listOf(
            buildOvernightSession(monday, 23, 0, sleepDurationMinutes = 480, inBedMinutes = 480, sleepScore = 88),
            buildOvernightSession(monday.plusDays(1), 23, 0, sleepDurationMinutes = 480, inBedMinutes = 480, sleepScore = 88),
            buildOvernightSession(monday.plusDays(2), 23, 0, sleepDurationMinutes = 480, inBedMinutes = 480, sleepScore = 88),
            buildOvernightSession(monday.plusDays(3), 23, 0, sleepDurationMinutes = 480, inBedMinutes = 480, sleepScore = 88),
            // Friday night -> wakes Saturday morning
            buildOvernightSession(monday.plusDays(5), 1, 30, sleepDurationMinutes = 540, inBedMinutes = 540, sleepScore = 74),
            // Saturday night -> wakes Sunday morning
            buildOvernightSession(monday.plusDays(6), 1, 30, sleepDurationMinutes = 540, inBedMinutes = 540, sleepScore = 74)
        )

        val report = SleepInsightsEngine.analyze(sessions, zone = utc)

        assertTrue(report.socialJetlag.hasEnoughData)
        assertEquals(8.0f, report.socialJetlag.weekdayAvgHours, 0.01f)
        assertEquals(9.0f, report.socialJetlag.weekendAvgHours, 0.01f)
        assertEquals(23.0f, report.socialJetlag.weekdayAvgBedtimeHour, 0.01f)
        assertEquals(25.5f, report.socialJetlag.weekendAvgBedtimeHour, 0.01f)
        assertEquals(88, report.socialJetlag.weekdayAvgScore)
        assertEquals(74, report.socialJetlag.weekendAvgScore)
        assertEquals(180, report.socialJetlag.socialJetlagMinutes)

        val jetlagWeakPoint = report.weakPoints.find { it.id == "social_jetlag" }
        assertNotNull(jetlagWeakPoint)
        assertEquals(WeakPointSeverity.CRITICAL, jetlagWeakPoint!!.severity)
    }

    @Test
    fun detectsAllArchitectureContinuityAndBiometricWeakPointsSortedBySeverityAndImpact() {
        val baseDate = LocalDate.of(2026, 11, 10)
        // Deliberately trigger all 10 weak-point rules across a week
        val sessions = listOf(
            // Mon night (wakes Tue): 22:00, 5.5h sleep, fragmented, poor depth, elevated HR, low HRV, low SpO2
            buildOvernightSession(
                bedtimeDate = baseDate,
                bedtimeHour = 22,
                bedtimeMinute = 0,
                sleepDurationMinutes = 330,
                inBedMinutes = 440, // 75% efficiency
                latencyMinutes = 42,
                deepPercent = 8,
                remPercent = 10,
                awakeningsCount = 6,
                avgHr = 72,
                avgHrv = 28,
                avgSpo2 = 93,
                lowestSpo2 = 89,
                sleepScore = 52
            ),
            // Tue night (wakes Wed): 01:00
            buildOvernightSession(
                bedtimeDate = baseDate.plusDays(2),
                bedtimeHour = 1,
                bedtimeMinute = 0,
                sleepDurationMinutes = 340,
                inBedMinutes = 450,
                latencyMinutes = 40,
                deepPercent = 9,
                remPercent = 11,
                awakeningsCount = 5,
                avgHr = 71,
                avgHrv = 29,
                avgSpo2 = 93,
                lowestSpo2 = 90,
                sleepScore = 54
            ),
            // Fri night (wakes Sat): 03:00 -> big social jetlag & std dev
            buildOvernightSession(
                bedtimeDate = baseDate.plusDays(5),
                bedtimeHour = 3,
                bedtimeMinute = 0,
                sleepDurationMinutes = 360,
                inBedMinutes = 460,
                latencyMinutes = 38,
                deepPercent = 9,
                remPercent = 11,
                awakeningsCount = 5,
                avgHr = 73,
                avgHrv = 27,
                avgSpo2 = 92,
                lowestSpo2 = 88,
                sleepScore = 50
            )
        )

        val report = SleepInsightsEngine.analyze(
            sessions = sessions,
            targetSleepHours = 8.0f,
            targetDeepPercent = 20.0f,
            targetRemPercent = 22.0f,
            targetRestingHr = 58.0f,
            targetHrvMs = 50.0f,
            targetSpo2 = 95.0f,
            zone = utc
        )

        val ids = report.weakPoints.map { it.id }.toSet()
        assertTrue(ids.contains("sleep_debt"))
        assertTrue(ids.contains("irregular_bedtime"))
        assertTrue(ids.contains("social_jetlag"))
        assertTrue(ids.contains("low_deep_sleep"))
        assertTrue(ids.contains("low_rem_sleep"))
        assertTrue(ids.contains("long_latency"))
        assertTrue(ids.contains("fragmented_sleep"))
        assertTrue(ids.contains("elevated_rhr"))
        assertTrue(ids.contains("suppressed_hrv"))
        assertTrue(ids.contains("low_spo2"))
        assertEquals(10, report.weakPoints.size)

        // Verify sort order: CRITICAL -> MODERATE -> MILD, then descending impactScore
        for (i in 1 until report.weakPoints.size) {
            val prev = report.weakPoints[i - 1]
            val curr = report.weakPoints[i]
            assertTrue(
                "Weak points out of order at $i: $prev vs $curr",
                prev.severity.ordinal < curr.severity.ordinal ||
                    (prev.severity == curr.severity && prev.impactScore >= curr.impactScore)
            )
        }

        // Verify weakest & strongest pillars are consistent with pillar list
        assertEquals(report.pillars.minByOrNull { it.score }, report.weakestPillar)
        assertEquals(report.pillars.maxByOrNull { it.score }, report.strongestPillar)
        assertEquals("Sleep Debt & Timing Need Attention", report.verdictTitle)
        assertTrue(abs(report.avgAwakeningsPerNight - 5.33f) < 0.2f)
    }

    @Test
    fun socialJetlagDetectsNegativeEarlierWeekendShift() {
        // Mon-Thu nights (wake Tue-Fri): 01:00 -> 09:00 (midpoint 05:00 = 29.0f)
        // Fri-Sat nights (wake Sat-Sun): 22:00 -> 06:00 (midpoint 02:00 = 26.0f)
        // Social jetlag = (26.0 - 29.0) * 60 = -180 minutes
        val monday = LocalDate.of(2026, 11, 16)
        val sessions = listOf(
            buildOvernightSession(monday.plusDays(1), 1, 0, sleepDurationMinutes = 480, inBedMinutes = 480),
            buildOvernightSession(monday.plusDays(2), 1, 0, sleepDurationMinutes = 480, inBedMinutes = 480),
            buildOvernightSession(monday.plusDays(3), 1, 0, sleepDurationMinutes = 480, inBedMinutes = 480),
            buildOvernightSession(monday.plusDays(4), 1, 0, sleepDurationMinutes = 480, inBedMinutes = 480),
            // Friday night -> wakes Saturday morning
            buildOvernightSession(monday.plusDays(4), 22, 0, sleepDurationMinutes = 480, inBedMinutes = 480),
            // Saturday night -> wakes Sunday morning
            buildOvernightSession(monday.plusDays(5), 22, 0, sleepDurationMinutes = 480, inBedMinutes = 480)
        )

        val report = SleepInsightsEngine.analyze(sessions, zone = utc)

        assertTrue(report.socialJetlag.hasEnoughData)
        assertEquals(-180, report.socialJetlag.socialJetlagMinutes)
        val jetlagWeakPoint = report.weakPoints.find { it.id == "social_jetlag" }
        assertNotNull(jetlagWeakPoint)
        assertEquals("-180m shift", jetlagWeakPoint!!.metricDelta)
        assertTrue(jetlagWeakPoint.explanation.contains("earlier"))
    }

    @Test
    fun postMidnightBedtimeAttributesDayLabelToPreviousEveningNight() {
        // Going to bed at 01:15 AM on Tuesday 2026-11-17 belongs to Monday night ("Mon")
        val tuesdayEarlyMorning = LocalDate.of(2026, 11, 17)
        val session = buildOvernightSession(
            bedtimeDate = tuesdayEarlyMorning,
            bedtimeHour = 1,
            bedtimeMinute = 15,
            sleepDurationMinutes = 420,
            inBedMinutes = 435
        )

        val report = SleepInsightsEngine.analyze(listOf(session), zone = utc)

        assertEquals(1, report.schedulePoints.size)
        assertEquals("Mon", report.schedulePoints.first().dayLabel)
        assertEquals(1, report.debtSummary.dailyEntries.size)
        assertEquals("Mon", report.debtSummary.dailyEntries.first().dayLabel)
    }
}
