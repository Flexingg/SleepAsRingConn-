package com.randallengineering.sleepasringconn

import com.randallengineering.sleepasringconn.alarm.AlarmScheduleMode
import com.randallengineering.sleepasringconn.alarm.AlarmTimeCalculator
import com.randallengineering.sleepasringconn.data.SmartAlarmEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class AlarmTimeCalculatorTest {

    private val utcZone: ZoneId = ZoneId.of("UTC")

    private fun millisUtc(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return LocalDateTime.of(year, month, day, hour, minute)
            .atZone(utcZone)
            .toInstant()
            .toEpochMilli()
    }

    @Test
    fun fixedTimeOneTimeTodayAndTomorrow() {
        val alarm = SmartAlarmEntity(
            hour = 7,
            minute = 30,
            scheduleMode = AlarmScheduleMode.FIXED_TIME.name,
            repeatDaysMask = 0
        )

        val beforeAlarm = millisUtc(2026, 6, 1, 6, 15)
        val expectedToday = millisUtc(2026, 6, 1, 7, 30)
        assertEquals(expectedToday, AlarmTimeCalculator.computeNextTriggerMillis(alarm, beforeAlarm, utcZone))

        val afterAlarm = millisUtc(2026, 6, 1, 8, 0)
        val expectedTomorrow = millisUtc(2026, 6, 2, 7, 30)
        assertEquals(expectedTomorrow, AlarmTimeCalculator.computeNextTriggerMillis(alarm, afterAlarm, utcZone))
    }

    @Test
    fun fixedTimeWeekdaysSkipsWeekend() {
        // 2026-06-05 is Friday; 2026-06-08 is Monday
        val alarm = SmartAlarmEntity(
            hour = 7,
            minute = 0,
            scheduleMode = AlarmScheduleMode.FIXED_TIME.name,
            repeatDaysMask = AlarmTimeCalculator.WEEKDAYS
        )

        val fridayEvening = millisUtc(2026, 6, 5, 22, 0)
        val expectedMonday = millisUtc(2026, 6, 8, 7, 0)
        assertEquals(expectedMonday, AlarmTimeCalculator.computeNextTriggerMillis(alarm, fridayEvening, utcZone))
    }

    @Test
    fun fixedTimeRepeatingSkipsNextOccurrenceAndAdvancesToFollowing() {
        // 2026-06-01 is Monday, 2026-06-02 is Tuesday
        val mondayTrigger = millisUtc(2026, 6, 1, 7, 0)
        val tuesdayTrigger = millisUtc(2026, 6, 2, 7, 0)

        val alarm = SmartAlarmEntity(
            hour = 7,
            minute = 0,
            scheduleMode = AlarmScheduleMode.FIXED_TIME.name,
            repeatDaysMask = AlarmTimeCalculator.WEEKDAYS,
            skipNextEpochMillis = mondayTrigger
        )

        val sundayNight = millisUtc(2026, 5, 31, 22, 0)
        assertEquals(tuesdayTrigger, AlarmTimeCalculator.computeNextTriggerMillis(alarm, sundayNight, utcZone))
    }

    @Test
    fun fixedTimeDstSpringForwardDoesNotDriftOrFail() {
        val nyZone = ZoneId.of("America/New_York")
        // 2026-03-08 is US DST spring-forward (2:00 AM jumps to 3:00 AM)
        val beforeDstNight = LocalDateTime.of(2026, 3, 7, 23, 0).atZone(nyZone).toInstant().toEpochMilli()
        val expectedMorning = LocalDateTime.of(2026, 3, 8, 7, 0).atZone(nyZone).toInstant().toEpochMilli()

        val alarm = SmartAlarmEntity(
            hour = 7,
            minute = 0,
            scheduleMode = AlarmScheduleMode.FIXED_TIME.name,
            repeatDaysMask = AlarmTimeCalculator.EVERY_DAY
        )

        assertEquals(expectedMorning, AlarmTimeCalculator.computeNextTriggerMillis(alarm, beforeDstNight, nyZone))
    }

    @Test
    fun specificDateFutureAndPast() {
        val futureDate = LocalDate.of(2026, 12, 4)
        val alarm = SmartAlarmEntity(
            hour = 6,
            minute = 45,
            scheduleMode = AlarmScheduleMode.SPECIFIC_DATE.name,
            specificDateEpochDay = futureDate.toEpochDay()
        )

        val dayBefore = millisUtc(2026, 12, 3, 21, 0)
        val expected = millisUtc(2026, 12, 4, 6, 45)
        assertEquals(expected, AlarmTimeCalculator.computeNextTriggerMillis(alarm, dayBefore, utcZone))

        val dayAfter = millisUtc(2026, 12, 4, 7, 0)
        assertNull(AlarmTimeCalculator.computeNextTriggerMillis(alarm, dayAfter, utcZone))
    }

    @Test
    fun sleepDurationUsesPersistedOrManualSleepStartOrOnsetBuffer() {
        val now = millisUtc(2026, 6, 1, 23, 0)
        val persistedTrigger = now + 450 * 60_000L

        val withPersisted = SmartAlarmEntity(
            scheduleMode = AlarmScheduleMode.SLEEP_DURATION.name,
            targetSleepMinutes = 450,
            scheduledTriggerMillis = persistedTrigger
        )
        assertEquals(persistedTrigger, AlarmTimeCalculator.computeNextTriggerMillis(withPersisted, now, utcZone))

        val sleepStart = now - 30 * 60_000L
        val withManualStart = SmartAlarmEntity(
            scheduleMode = AlarmScheduleMode.SLEEP_DURATION.name,
            targetSleepMinutes = 450
        )
        assertEquals(
            sleepStart + 450 * 60_000L,
            AlarmTimeCalculator.computeNextTriggerMillis(withManualStart, now, utcZone, manualSleepStartMillis = sleepStart)
        )

        val unstarted = SmartAlarmEntity(
            scheduleMode = AlarmScheduleMode.SLEEP_DURATION.name,
            targetSleepMinutes = 450
        )
        assertEquals(
            now + (450 + 15) * 60_000L,
            AlarmTimeCalculator.computeNextTriggerMillis(unstarted, now, utcZone)
        )
    }

    @Test
    fun quickNapUsesPersistedOrTargetMinutes() {
        val now = millisUtc(2026, 6, 1, 14, 0)
        val nap = SmartAlarmEntity(
            scheduleMode = AlarmScheduleMode.QUICK_NAP.name,
            targetSleepMinutes = 20
        )
        assertEquals(now + 20 * 60_000L, AlarmTimeCalculator.computeNextTriggerMillis(nap, now, utcZone))

        val armedNap = nap.copy(scheduledTriggerMillis = now + 12 * 60_000L)
        assertEquals(now + 12 * 60_000L, AlarmTimeCalculator.computeNextTriggerMillis(armedNap, now, utcZone))
    }

    @Test
    fun smartWindowAndBedtimeReminderCalculations() {
        val trigger = millisUtc(2026, 6, 2, 7, 0)
        val alarm = SmartAlarmEntity(
            scheduleMode = AlarmScheduleMode.FIXED_TIME.name,
            smartWakeWindowMinutes = 20,
            bedtimeReminderMinutesBefore = 30
        )

        val windowStart = AlarmTimeCalculator.computeSmartWindowStartMillis(alarm, trigger)
        assertEquals(trigger - 20 * 60_000L, windowStart)

        val reminder = AlarmTimeCalculator.computeBedtimeReminderMillis(alarm, trigger, targetSleepHours = 8f)
        // 7:00 AM - 8h = 11:00 PM prev day - 30m = 10:30 PM prev day
        assertNotNull(reminder)
        assertEquals(millisUtc(2026, 6, 1, 22, 30), reminder)

        val noWindowAlarm = alarm.copy(smartWakeWindowMinutes = 0, bedtimeReminderMinutesBefore = 0)
        assertNull(AlarmTimeCalculator.computeSmartWindowStartMillis(noWindowAlarm, trigger))
        assertNull(AlarmTimeCalculator.computeBedtimeReminderMillis(noWindowAlarm, trigger))
    }

    @Test
    fun countdownAndRepeatSummaryFormatting() {
        val now = 1_700_000_000_000L
        assertEquals("< 1m", AlarmTimeCalculator.formatCountdown(now + 30_000L, now))
        assertEquals("45m", AlarmTimeCalculator.formatCountdown(now + 45 * 60_000L, now))
        assertEquals("7h 24m", AlarmTimeCalculator.formatCountdown(now + (7 * 60 + 24) * 60_000L, now))

        assertEquals(
            "Weekdays",
            AlarmTimeCalculator.formatRepeatSummary(
                SmartAlarmEntity(repeatDaysMask = AlarmTimeCalculator.WEEKDAYS)
            )
        )
        assertEquals(
            "Weekends",
            AlarmTimeCalculator.formatRepeatSummary(
                SmartAlarmEntity(repeatDaysMask = AlarmTimeCalculator.WEEKENDS)
            )
        )
        assertEquals(
            "Every day",
            AlarmTimeCalculator.formatRepeatSummary(
                SmartAlarmEntity(repeatDaysMask = AlarmTimeCalculator.EVERY_DAY)
            )
        )
        assertEquals(
            "Mon, Wed, Fri",
            AlarmTimeCalculator.formatRepeatSummary(
                SmartAlarmEntity(
                    repeatDaysMask = AlarmTimeCalculator.DAY_MON or
                        AlarmTimeCalculator.DAY_WED or
                        AlarmTimeCalculator.DAY_FRI
                )
            )
        )
        assertEquals(
            "Once",
            AlarmTimeCalculator.formatRepeatSummary(SmartAlarmEntity(repeatDaysMask = 0))
        )
        assertEquals(
            "Dec 4",
            AlarmTimeCalculator.formatRepeatSummary(
                SmartAlarmEntity(
                    scheduleMode = AlarmScheduleMode.SPECIFIC_DATE.name,
                    specificDateEpochDay = LocalDate.of(2026, 12, 4).toEpochDay()
                )
            )
        )
        assertEquals(
            "After 7h 30m (5 cycles)",
            AlarmTimeCalculator.formatRepeatSummary(
                SmartAlarmEntity(
                    scheduleMode = AlarmScheduleMode.SLEEP_DURATION.name,
                    targetSleepMinutes = 450
                )
            )
        )
        assertEquals(
            "20m Power Nap",
            AlarmTimeCalculator.formatRepeatSummary(
                SmartAlarmEntity(
                    scheduleMode = AlarmScheduleMode.QUICK_NAP.name,
                    targetSleepMinutes = 20
                )
            )
        )
    }

    @Test
    fun repeatingAlarmCrossesMidnightAndPostEarlyDismissAdvancesToNextOccurrence() {
        val alarm = SmartAlarmEntity(
            hour = 7,
            minute = 0,
            scheduleMode = AlarmScheduleMode.FIXED_TIME.name,
            repeatDaysMask = AlarmTimeCalculator.EVERY_DAY,
            smartWakeWindowMinutes = 20
        )

        // 11:30 PM on Monday -> next trigger is 7:00 AM Tuesday
        val mondayLateNight = millisUtc(2026, 6, 1, 23, 30)
        val tuesdayMorning = millisUtc(2026, 6, 2, 7, 0)
        assertEquals(tuesdayMorning, AlarmTimeCalculator.computeNextTriggerMillis(alarm, mondayLateNight, utcZone))

        // User wakes early at 6:48 AM Tuesday (inside smart window) and dismisses;
        // passing maxOf(now, deadline + 60_000L) must schedule Wednesday 7:00 AM, not Tuesday 7:00 AM again.
        val earlyDismissTime = millisUtc(2026, 6, 2, 6, 48)
        val rescheduleNow = maxOf(earlyDismissTime, tuesdayMorning + 60_000L)
        val wednesdayMorning = millisUtc(2026, 6, 3, 7, 0)
        assertEquals(wednesdayMorning, AlarmTimeCalculator.computeNextTriggerMillis(alarm, rescheduleNow, utcZone))
    }

    @Test
    fun shortQuickNapAndSleepDurationClampSmartWindow() {
        val trigger = millisUtc(2026, 6, 1, 15, 0)

        val powerNap20m = SmartAlarmEntity(
            scheduleMode = AlarmScheduleMode.QUICK_NAP.name,
            targetSleepMinutes = 20,
            smartWakeWindowMinutes = 20
        )
        assertNull(AlarmTimeCalculator.computeSmartWindowStartMillis(powerNap20m, trigger))

        val rechargeNap45m = SmartAlarmEntity(
            scheduleMode = AlarmScheduleMode.QUICK_NAP.name,
            targetSleepMinutes = 45,
            smartWakeWindowMinutes = 25
        )
        // Clamped to 45 / 3 = 15 minutes
        assertEquals(
            trigger - 15 * 60_000L,
            AlarmTimeCalculator.computeSmartWindowStartMillis(rechargeNap45m, trigger)
        )

        val shortDuration25m = SmartAlarmEntity(
            scheduleMode = AlarmScheduleMode.SLEEP_DURATION.name,
            targetSleepMinutes = 25,
            smartWakeWindowMinutes = 15
        )
        assertNull(AlarmTimeCalculator.computeSmartWindowStartMillis(shortDuration25m, trigger))

        val cycle90m = SmartAlarmEntity(
            scheduleMode = AlarmScheduleMode.SLEEP_DURATION.name,
            targetSleepMinutes = 90,
            smartWakeWindowMinutes = 20
        )
        // min(20, 90 / 3 = 30) = 20 minutes
        assertEquals(
            trigger - 20 * 60_000L,
            AlarmTimeCalculator.computeSmartWindowStartMillis(cycle90m, trigger)
        )
    }

    @Test
    fun isNextOccurrenceSkippedDetectsCurrentAndExpiredSkipMarkers() {
        val mondayMorning = millisUtc(2026, 6, 1, 7, 0)
        val sundayNight = millisUtc(2026, 5, 31, 22, 0)
        val tuesdayNight = millisUtc(2026, 6, 2, 22, 0)

        val alarm = SmartAlarmEntity(
            hour = 7,
            minute = 0,
            scheduleMode = AlarmScheduleMode.FIXED_TIME.name,
            repeatDaysMask = AlarmTimeCalculator.EVERY_DAY,
            skipNextEpochMillis = mondayMorning
        )

        assertTrue(AlarmTimeCalculator.isNextOccurrenceSkipped(alarm, sundayNight, utcZone))
        // After Monday has passed, next occurrence is Wednesday 7:00 AM, so Monday's skip marker no longer applies
        assertFalse(AlarmTimeCalculator.isNextOccurrenceSkipped(alarm, tuesdayNight, utcZone))
    }
}
