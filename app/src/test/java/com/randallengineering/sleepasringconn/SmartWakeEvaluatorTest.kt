package com.randallengineering.sleepasringconn

import com.randallengineering.sleepasringconn.alarm.SmartWakeEvaluator
import com.randallengineering.sleepasringconn.data.EpochEntity
import com.randallengineering.sleepasringconn.protocol.RingProtocol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartWakeEvaluatorTest {

    private fun buildRaw23Bytes(
        timestampMillis: Long,
        hr: Int,
        motionBins: List<Int>
    ): ByteArray {
        val raw = ByteArray(23)
        val counter = (timestampMillis / 1000L) - RingProtocol.SYNC_EPOCH
        raw[0] = ((counter ushr 24) and 0xFF).toByte()
        raw[1] = ((counter ushr 16) and 0xFF).toByte()
        raw[2] = ((counter ushr 8) and 0xFF).toByte()
        raw[3] = (counter and 0xFF).toByte()
        raw[4] = hr.toByte()
        raw[5] = 45.toByte() // HRV
        raw[6] = 9.toByte() // confidence
        raw[7] = (15 * 8).toByte() // respiratory rate
        raw[8] = 98.toByte() // SpO2
        raw[9] = 0x0A.toByte()
        for (i in 0 until 5) {
            raw[10 + i] = (motionBins.getOrElse(i) { 1 }).toByte()
        }
        return raw
    }

    private fun epoch(
        timestampMillis: Long,
        hr: Int,
        motionBins: List<Int> = listOf(1, 1, 1, 1, 1),
        layout: String = "SLEEP_VITALS"
    ): EpochEntity {
        val raw = buildRaw23Bytes(timestampMillis, hr, motionBins)
        return EpochEntity(
            counter = timestampMillis / 1000L,
            timestampMillis = timestampMillis,
            channel = 2,
            layout = layout,
            heartRate = hr,
            hrvRmssd = 45,
            confidence = 9,
            respiratoryRate = 15.0,
            spo2Percent = 98,
            rawBytes = raw
        )
    }

    @Test
    fun beforeWindowNeverWakesEvenWithMovement() {
        val windowStart = 1_780_000_000_000L
        val deadline = windowStart + 20 * 60_000L
        val now = windowStart - 60_000L

        val decision = SmartWakeEvaluator.evaluate(
            nowMillis = now,
            windowStartMillis = windowStart,
            deadlineMillis = deadline,
            recentEpochs = listOf(epoch(now, hr = 80, motionBins = listOf(1, 1, 10, 12, 1))),
            currentMotionMagnitude = 0.8f
        )

        assertFalse(decision.shouldWakeNow)
    }

    @Test
    fun atOrAfterDeadlineAlwaysWakes() {
        val windowStart = 1_780_000_000_000L
        val deadline = windowStart + 20 * 60_000L

        val decision = SmartWakeEvaluator.evaluate(
            nowMillis = deadline,
            windowStartMillis = windowStart,
            deadlineMillis = deadline,
            recentEpochs = emptyList(),
            currentMotionMagnitude = 0f
        )

        assertTrue(decision.shouldWakeNow)
        assertEquals("Scheduled wake time", decision.reason)
        assertEquals(0, decision.minutesEarly)
    }

    @Test
    fun triggersOnLiveMovementInsideWindow() {
        val windowStart = 1_780_000_000_000L
        val deadline = windowStart + 20 * 60_000L
        val now = windowStart + 9 * 60_000L

        val decision = SmartWakeEvaluator.evaluate(
            nowMillis = now,
            windowStartMillis = windowStart,
            deadlineMillis = deadline,
            recentEpochs = emptyList(),
            currentMotionMagnitude = 0.35f
        )

        assertTrue(decision.shouldWakeNow)
        assertEquals("Movement detected in wake window", decision.reason)
        assertEquals(11, decision.minutesEarly)
    }

    @Test
    fun triggersOnLightSleepMotionInRecentEpoch() {
        val windowStart = 1_780_000_000_000L
        val deadline = windowStart + 20 * 60_000L
        val now = windowStart + 8 * 60_000L

        val epochs = listOf(
            epoch(now - 35 * 60_000L, hr = 54, motionBins = listOf(1, 1, 1, 1, 1)),
            epoch(now - 25 * 60_000L, hr = 54, motionBins = listOf(1, 1, 1, 1, 1)),
            epoch(now - 15 * 60_000L, hr = 55, motionBins = listOf(1, 1, 1, 1, 1)),
            epoch(now - 5 * 60_000L, hr = 55, motionBins = listOf(1, 1, 1, 1, 1)),
            epoch(now - 2 * 60_000L, hr = 57, motionBins = listOf(1, 1, 6, 4, 1))
        )

        val decision = SmartWakeEvaluator.evaluate(
            nowMillis = now,
            windowStartMillis = windowStart,
            deadlineMillis = deadline,
            recentEpochs = epochs,
            currentMotionMagnitude = 0.05f
        )

        assertTrue(decision.shouldWakeNow)
        assertEquals("Woke you in Light Sleep", decision.reason)
        assertEquals(12, decision.minutesEarly)
    }

    @Test
    fun triggersOnHeartRateRiseAboveBaselineMedian() {
        val windowStart = 1_780_000_000_000L
        val deadline = windowStart + 20 * 60_000L
        val now = windowStart + 6 * 60_000L

        val epochs = listOf(
            epoch(now - 35 * 60_000L, hr = 52),
            epoch(now - 25 * 60_000L, hr = 53),
            epoch(now - 18 * 60_000L, hr = 52),
            epoch(now - 12 * 60_000L, hr = 54),
            epoch(now - 2 * 60_000L, hr = 61)
        )

        val decision = SmartWakeEvaluator.evaluate(
            nowMillis = now,
            windowStartMillis = windowStart,
            deadlineMillis = deadline,
            recentEpochs = epochs,
            currentMotionMagnitude = 0.0f
        )

        assertTrue(decision.shouldWakeNow)
        assertEquals("Woke you in Light Sleep", decision.reason)
        assertEquals(14, decision.minutesEarly)
    }

    @Test
    fun waitsDuringDeepStillnessInFirstThreeQuartersOfWindow() {
        val windowStart = 1_780_000_000_000L
        val deadline = windowStart + 20 * 60_000L
        val now = windowStart + 10 * 60_000L

        val epochs = listOf(
            epoch(now - 30 * 60_000L, hr = 52),
            epoch(now - 20 * 60_000L, hr = 53),
            epoch(now - 12 * 60_000L, hr = 52),
            epoch(now - 3 * 60_000L, hr = 52)
        )

        val decision = SmartWakeEvaluator.evaluate(
            nowMillis = now,
            windowStartMillis = windowStart,
            deadlineMillis = deadline,
            recentEpochs = epochs,
            currentMotionMagnitude = 0.02f
        )

        assertFalse(decision.shouldWakeNow)
    }

    @Test
    fun triggersOptimalLightSleepInFinalQuarterWhenNotDeeplyStill() {
        val windowStart = 1_780_000_000_000L
        val deadline = windowStart + 20 * 60_000L
        val now = windowStart + 16 * 60_000L // 80% through window

        val epochs = listOf(
            epoch(now - 30 * 60_000L, hr = 50),
            epoch(now - 20 * 60_000L, hr = 51),
            epoch(now - 12 * 60_000L, hr = 52),
            epoch(now - 2 * 60_000L, hr = 54) // >= floor (50) + 3, < median (51) + 6
        )

        val decision = SmartWakeEvaluator.evaluate(
            nowMillis = now,
            windowStartMillis = windowStart,
            deadlineMillis = deadline,
            recentEpochs = epochs,
            currentMotionMagnitude = 0.0f
        )

        assertTrue(decision.shouldWakeNow)
        assertEquals("Optimal light-sleep phase", decision.reason)
        assertEquals(4, decision.minutesEarly)
    }

    @Test
    fun filtersOutIdleEpochsBeforeEvaluating() {
        val windowStart = 1_780_000_000_000L
        val deadline = windowStart + 20 * 60_000L
        val now = windowStart + 8 * 60_000L

        val epochs = listOf(
            epoch(now - 30 * 60_000L, hr = 54),
            epoch(now - 20 * 60_000L, hr = 54),
            // IDLE epoch inside the last 10m with noisy motion/HR should be ignored
            epoch(now - 2 * 60_000L, hr = 95, motionBins = listOf(10, 12, 14, 10, 10), layout = "IDLE")
        )

        val decision = SmartWakeEvaluator.evaluate(
            nowMillis = now,
            windowStartMillis = windowStart,
            deadlineMillis = deadline,
            recentEpochs = epochs,
            currentMotionMagnitude = 0.0f
        )

        assertFalse(decision.shouldWakeNow)
        assertEquals("Waiting for recent ring epochs", decision.reason)
    }

    @Test
    fun singleStillEpochWaitsCleanlyWithoutBaseline() {
        val windowStart = 1_780_000_000_000L
        val deadline = windowStart + 20 * 60_000L
        val now = windowStart + 18 * 60_000L // late in window, but only 1 still epoch and no baseline

        val epochs = listOf(
            epoch(now - 2 * 60_000L, hr = 55, motionBins = listOf(1, 1, 1, 1, 1))
        )

        val decision = SmartWakeEvaluator.evaluate(
            nowMillis = now,
            windowStartMillis = windowStart,
            deadlineMillis = deadline,
            recentEpochs = epochs,
            currentMotionMagnitude = 0.0f
        )

        assertFalse(decision.shouldWakeNow)
        assertEquals("Waiting for lighter sleep phase", decision.reason)
    }
}
