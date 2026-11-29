package com.randallengineering.sleepasringconn.alarm

import com.randallengineering.sleepasringconn.data.SmartAlarmEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object AlarmTimeCalculator {

    const val DAY_SUN = 1 shl 0
    const val DAY_MON = 1 shl 1
    const val DAY_TUE = 1 shl 2
    const val DAY_WED = 1 shl 3
    const val DAY_THU = 1 shl 4
    const val DAY_FRI = 1 shl 5
    const val DAY_SAT = 1 shl 6

    const val WEEKDAYS = DAY_MON or DAY_TUE or DAY_WED or DAY_THU or DAY_FRI
    const val WEEKENDS = DAY_SUN or DAY_SAT
    const val EVERY_DAY = DAY_SUN or DAY_MON or DAY_TUE or DAY_WED or DAY_THU or DAY_FRI or DAY_SAT

    const val SKIP_TOLERANCE_MS = 12L * 3_600_000L
    private const val SLEEP_ONSET_BUFFER_MINUTES = 15

    fun dayBitFor(dayOfWeek: DayOfWeek): Int = when (dayOfWeek) {
        DayOfWeek.SUNDAY -> DAY_SUN
        DayOfWeek.MONDAY -> DAY_MON
        DayOfWeek.TUESDAY -> DAY_TUE
        DayOfWeek.WEDNESDAY -> DAY_WED
        DayOfWeek.THURSDAY -> DAY_THU
        DayOfWeek.FRIDAY -> DAY_FRI
        DayOfWeek.SATURDAY -> DAY_SAT
    }

    fun computeNextTriggerMillis(
        alarm: SmartAlarmEntity,
        nowMillis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
        manualSleepStartMillis: Long? = null
    ): Long? {
        return when (AlarmScheduleMode.fromName(alarm.scheduleMode)) {
            AlarmScheduleMode.FIXED_TIME -> computeFixedTimeTrigger(alarm, nowMillis, zone)
            AlarmScheduleMode.SPECIFIC_DATE -> computeSpecificDateTrigger(alarm, nowMillis, zone)
            AlarmScheduleMode.SLEEP_DURATION -> computeSleepDurationTrigger(alarm, nowMillis, manualSleepStartMillis)
            AlarmScheduleMode.QUICK_NAP -> computeQuickNapTrigger(alarm, nowMillis)
        }
    }

    private fun computeFixedTimeTrigger(
        alarm: SmartAlarmEntity,
        nowMillis: Long,
        zone: ZoneId
    ): Long? {
        val nowZdt = Instant.ofEpochMilli(nowMillis).atZone(zone)
        val targetTime = LocalTime.of(alarm.hour.coerceIn(0, 23), alarm.minute.coerceIn(0, 59))
        val mask = alarm.repeatDaysMask and EVERY_DAY

        if (mask == 0) {
            var candidateDate = nowZdt.toLocalDate()
            var candidateMillis = ZonedDateTime.of(candidateDate, targetTime, zone).toInstant().toEpochMilli()
            if (candidateMillis <= nowMillis) {
                candidateDate = candidateDate.plusDays(1)
                candidateMillis = ZonedDateTime.of(candidateDate, targetTime, zone).toInstant().toEpochMilli()
            }
            if (isSkipped(candidateMillis, alarm.skipNextEpochMillis)) {
                return null
            }
            return candidateMillis
        }

        for (dayOffset in 0L..14L) {
            val date = nowZdt.toLocalDate().plusDays(dayOffset)
            if ((mask and dayBitFor(date.dayOfWeek)) != 0) {
                val candidateMillis = ZonedDateTime.of(date, targetTime, zone).toInstant().toEpochMilli()
                if (candidateMillis > nowMillis) {
                    if (isSkipped(candidateMillis, alarm.skipNextEpochMillis)) {
                        continue
                    }
                    return candidateMillis
                }
            }
        }
        return null
    }

    private fun computeSpecificDateTrigger(
        alarm: SmartAlarmEntity,
        nowMillis: Long,
        zone: ZoneId
    ): Long? {
        val epochDay = alarm.specificDateEpochDay ?: return null
        val date = LocalDate.ofEpochDay(epochDay)
        val targetTime = LocalTime.of(alarm.hour.coerceIn(0, 23), alarm.minute.coerceIn(0, 59))
        val triggerMillis = ZonedDateTime.of(date, targetTime, zone).toInstant().toEpochMilli()
        if (triggerMillis <= nowMillis) return null
        if (isSkipped(triggerMillis, alarm.skipNextEpochMillis)) return null
        return triggerMillis
    }

    private fun computeSleepDurationTrigger(
        alarm: SmartAlarmEntity,
        nowMillis: Long,
        manualSleepStartMillis: Long?
    ): Long {
        val scheduled = alarm.scheduledTriggerMillis
        if (scheduled != null && scheduled > nowMillis) {
            return scheduled
        }
        if (manualSleepStartMillis != null) {
            val fromSleepStart = manualSleepStartMillis + alarm.targetSleepMinutes.coerceAtLeast(1) * 60_000L
            if (fromSleepStart > nowMillis) {
                return fromSleepStart
            }
        }
        return nowMillis + (alarm.targetSleepMinutes.coerceAtLeast(1) + SLEEP_ONSET_BUFFER_MINUTES) * 60_000L
    }

    private fun computeQuickNapTrigger(
        alarm: SmartAlarmEntity,
        nowMillis: Long
    ): Long {
        val scheduled = alarm.scheduledTriggerMillis
        if (scheduled != null && scheduled > nowMillis) {
            return scheduled
        }
        return nowMillis + alarm.targetSleepMinutes.coerceAtLeast(1) * 60_000L
    }

    private fun isSkipped(candidateMillis: Long, skipNextEpochMillis: Long?): Boolean {
        if (skipNextEpochMillis == null) return false
        return abs(candidateMillis - skipNextEpochMillis) <= SKIP_TOLERANCE_MS
    }

    fun isNextOccurrenceSkipped(
        alarm: SmartAlarmEntity,
        nowMillis: Long,
        zone: ZoneId = ZoneId.systemDefault()
    ): Boolean {
        val skipMillis = alarm.skipNextEpochMillis ?: return false
        val unskipped = computeNextTriggerMillis(alarm.copy(skipNextEpochMillis = null), nowMillis, zone)
            ?: return false
        return isSkipped(unskipped, skipMillis)
    }

    fun computeSmartWindowStartMillis(alarm: SmartAlarmEntity, triggerMillis: Long): Long? {
        if (alarm.smartWakeWindowMinutes <= 0) return null
        val mode = AlarmScheduleMode.fromName(alarm.scheduleMode)
        val effectiveWindowMinutes = if (mode == AlarmScheduleMode.QUICK_NAP || mode == AlarmScheduleMode.SLEEP_DURATION) {
            if (alarm.targetSleepMinutes < 30) return null
            minOf(alarm.smartWakeWindowMinutes, alarm.targetSleepMinutes / 3)
        } else {
            alarm.smartWakeWindowMinutes
        }
        if (effectiveWindowMinutes <= 0) return null
        return triggerMillis - effectiveWindowMinutes * 60_000L
    }

    fun computeBedtimeReminderMillis(
        alarm: SmartAlarmEntity,
        triggerMillis: Long,
        targetSleepHours: Float = 8f
    ): Long? {
        if (alarm.bedtimeReminderMinutesBefore <= 0) return null
        val mode = AlarmScheduleMode.fromName(alarm.scheduleMode)
        if (mode == AlarmScheduleMode.QUICK_NAP || mode == AlarmScheduleMode.SLEEP_DURATION) {
            return null
        }
        val sleepDurationMillis = (targetSleepHours.coerceAtLeast(1f) * 3_600_000.0).roundToLong()
        val idealBedtimeMillis = triggerMillis - sleepDurationMillis
        return idealBedtimeMillis - alarm.bedtimeReminderMinutesBefore * 60_000L
    }

    fun formatCountdown(targetMillis: Long, nowMillis: Long): String {
        val diffMillis = targetMillis - nowMillis
        if (diffMillis < 60_000L) return "< 1m"
        val totalMinutes = diffMillis / 60_000L
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val minutes = totalMinutes % 60
        return when {
            days > 0 && hours > 0 && minutes > 0 -> "${days}d ${hours}h ${minutes}m"
            days > 0 && hours > 0 -> "${days}d ${hours}h"
            days > 0 -> "${days}d"
            hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
            hours > 0 -> "${hours}h"
            else -> "${minutes}m"
        }
    }

    fun formatRepeatSummary(alarm: SmartAlarmEntity): String {
        return when (AlarmScheduleMode.fromName(alarm.scheduleMode)) {
            AlarmScheduleMode.QUICK_NAP -> when (alarm.targetSleepMinutes) {
                20 -> "20m Power Nap"
                45 -> "45m Recharge Nap"
                90 -> "90m Full Cycle Nap"
                else -> "${alarm.targetSleepMinutes}m Nap"
            }
            AlarmScheduleMode.SLEEP_DURATION -> {
                val mins = alarm.targetSleepMinutes.coerceAtLeast(1)
                val h = mins / 60
                val m = mins % 60
                val durationText = when {
                    h > 0 && m > 0 -> "${h}h ${m}m"
                    h > 0 -> "${h}h"
                    else -> "${m}m"
                }
                if (mins >= 90 && mins % 90 == 0) {
                    val cycles = mins / 90
                    "After $durationText ($cycles ${if (cycles == 1) "cycle" else "cycles"})"
                } else {
                    "After $durationText"
                }
            }
            AlarmScheduleMode.SPECIFIC_DATE -> {
                val epochDay = alarm.specificDateEpochDay ?: return "Specific date"
                LocalDate.ofEpochDay(epochDay)
                    .format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
            }
            AlarmScheduleMode.FIXED_TIME -> {
                val mask = alarm.repeatDaysMask and EVERY_DAY
                when (mask) {
                    0 -> "Once"
                    EVERY_DAY -> "Every day"
                    WEEKDAYS -> "Weekdays"
                    WEEKENDS -> "Weekends"
                    else -> {
                        val orderedDays = listOf(
                            DAY_MON to "Mon",
                            DAY_TUE to "Tue",
                            DAY_WED to "Wed",
                            DAY_THU to "Thu",
                            DAY_FRI to "Fri",
                            DAY_SAT to "Sat",
                            DAY_SUN to "Sun"
                        )
                        orderedDays
                            .filter { (bit, _) -> (mask and bit) != 0 }
                            .joinToString(", ") { (_, label) -> label }
                    }
                }
            }
        }
    }
}
