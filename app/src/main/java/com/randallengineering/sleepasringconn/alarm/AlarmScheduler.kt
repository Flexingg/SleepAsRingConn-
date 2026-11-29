package com.randallengineering.sleepasringconn.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.randallengineering.sleepasringconn.MainActivity
import com.randallengineering.sleepasringconn.data.AppDatabase
import com.randallengineering.sleepasringconn.data.SmartAlarmEntity
import com.randallengineering.sleepasringconn.data.SleepDetectionPreferences
import com.randallengineering.sleepasringconn.goals.GoalPreferences
import com.randallengineering.sleepasringconn.goals.GoalType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object AlarmScheduler {

    private const val TAG = "AlarmScheduler"
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    const val ACTION_SMART_WINDOW_START = "com.randallengineering.sleepasringconn.alarm.ACTION_SMART_WINDOW_START"
    const val ACTION_ALARM_TRIGGER = "com.randallengineering.sleepasringconn.alarm.ACTION_ALARM_TRIGGER"
    const val ACTION_BEDTIME_REMINDER = "com.randallengineering.sleepasringconn.alarm.ACTION_BEDTIME_REMINDER"
    const val ACTION_SNOOZE = "com.randallengineering.sleepasringconn.alarm.ACTION_SNOOZE"
    const val ACTION_DISMISS = "com.randallengineering.sleepasringconn.alarm.ACTION_DISMISS"

    const val EXTRA_ALARM_ID = "extra_alarm_id"
    const val EXTRA_ALARM_LABEL = "extra_alarm_label"
    const val EXTRA_TRIGGER_MILLIS = "extra_trigger_millis"
    const val EXTRA_ORIGINAL_DEADLINE_MILLIS = "extra_original_deadline_millis"
    const val EXTRA_WINDOW_START_MILLIS = "extra_window_start_millis"
    const val EXTRA_RINGTONE_URI = "extra_ringtone_uri"
    const val EXTRA_VIBRATION_PATTERN = "extra_vibration_pattern"
    const val EXTRA_GENTLE_FADE_SECONDS = "extra_gentle_fade_seconds"
    const val EXTRA_SNOOZE_MINUTES = "extra_snooze_minutes"
    const val EXTRA_SNOOZE_COUNT = "extra_snooze_count"
    const val EXTRA_MAX_SNOOZES = "extra_max_snoozes"
    const val EXTRA_IS_SNOOZE = "extra_is_snooze"
    const val EXTRA_WAKE_REASON = "extra_wake_reason"
    const val EXTRA_MINUTES_EARLY = "extra_minutes_early"
    const val EXTRA_BEDTIME_REMINDER_MINUTES = "extra_bedtime_reminder_minutes"

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun schedule(
        context: Context,
        alarm: SmartAlarmEntity,
        nowMillis: Long = System.currentTimeMillis(),
        allowImmediateForegroundStart: Boolean = true
    ) {
        val appContext = context.applicationContext
        cancel(appContext, alarm.id)
        if (!alarm.isEnabled) return

        val manualSleepStart = SleepDetectionPreferences.refreshManualStart(appContext)
        val triggerMillis = AlarmTimeCalculator.computeNextTriggerMillis(
            alarm = alarm,
            nowMillis = nowMillis,
            manualSleepStartMillis = manualSleepStart
        ) ?: return
        val windowStartMillis = AlarmTimeCalculator.computeSmartWindowStartMillis(alarm, triggerMillis)
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val triggerPending = buildReceiverPendingIntent(
            context = appContext,
            action = ACTION_ALARM_TRIGGER,
            requestCode = requestCodeTrigger(alarm.id),
            alarm = alarm,
            triggerMillis = triggerMillis,
            windowStartMillis = windowStartMillis
        )

        scheduleExactOrFallback(
            context = appContext,
            alarmManager = alarmManager,
            triggerMillis = triggerMillis,
            pendingIntent = triggerPending,
            alarmId = alarm.id
        )

        if (windowStartMillis != null) {
            if (windowStartMillis > nowMillis) {
                val windowPending = buildReceiverPendingIntent(
                    context = appContext,
                    action = ACTION_SMART_WINDOW_START,
                    requestCode = requestCodeSmartWindow(alarm.id),
                    alarm = alarm,
                    triggerMillis = triggerMillis,
                    windowStartMillis = windowStartMillis
                )
                scheduleWindowStart(alarmManager, windowStartMillis, windowPending, appContext)
            } else if (allowImmediateForegroundStart) {
                // Already inside the smart wake window: start ring monitoring immediately.
                val startIntent = AlarmRingingService.buildSmartWindowIntent(
                    context = appContext,
                    alarmId = alarm.id,
                    label = alarm.label,
                    windowStartMillis = windowStartMillis,
                    deadlineMillis = triggerMillis,
                    ringtoneUri = alarm.ringtoneUri,
                    vibrationPattern = alarm.vibrationPattern,
                    gentleFadeSeconds = alarm.gentleFadeSeconds,
                    snoozeMinutes = alarm.snoozeMinutes,
                    maxSnoozes = alarm.maxSnoozes
                )
                startForegroundCompat(appContext, startIntent)
            } else {
                // Background / boot reschedule: schedule a near-immediate broadcast instead of direct FGS start.
                val windowPending = buildReceiverPendingIntent(
                    context = appContext,
                    action = ACTION_SMART_WINDOW_START,
                    requestCode = requestCodeSmartWindow(alarm.id),
                    alarm = alarm,
                    triggerMillis = triggerMillis,
                    windowStartMillis = windowStartMillis
                )
                scheduleWindowStart(alarmManager, nowMillis + 3_000L, windowPending, appContext)
            }
        }

        val targetSleepHours = try {
            GoalPreferences.getTarget(appContext, GoalType.SLEEP_DURATION)
        } catch (_: Exception) {
            8f
        }
        val bedtimeReminderMillis = AlarmTimeCalculator.computeBedtimeReminderMillis(
            alarm = alarm,
            triggerMillis = triggerMillis,
            targetSleepHours = targetSleepHours
        )
        if (bedtimeReminderMillis != null && bedtimeReminderMillis > nowMillis) {
            val reminderPending = buildReceiverPendingIntent(
                context = appContext,
                action = ACTION_BEDTIME_REMINDER,
                requestCode = requestCodeBedtime(alarm.id),
                alarm = alarm,
                triggerMillis = triggerMillis,
                windowStartMillis = windowStartMillis
            )
            try {
                alarmManager.setWindow(
                    AlarmManager.RTC_WAKEUP,
                    bedtimeReminderMillis,
                    10 * 60_000L,
                    reminderPending
                )
            } catch (e: SecurityException) {
                Log.w(TAG, "Unable to schedule bedtime reminder window", e)
            }
        }
    }

    fun cancel(context: Context, alarmId: Long) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val actionsAndCodes = listOf(
            ACTION_ALARM_TRIGGER to requestCodeTrigger(alarmId),
            ACTION_SMART_WINDOW_START to requestCodeSmartWindow(alarmId),
            ACTION_BEDTIME_REMINDER to requestCodeBedtime(alarmId),
            ACTION_ALARM_TRIGGER to requestCodeSnooze(alarmId)
        )
        for ((action, reqCode) in actionsAndCodes) {
            val intent = Intent(appContext, AlarmReceiver::class.java).apply {
                this.action = action
            }
            val existing = PendingIntent.getBroadcast(
                appContext,
                reqCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (existing != null) {
                alarmManager.cancel(existing)
                existing.cancel()
            }
        }
    }

    fun scheduleSnooze(
        context: Context,
        alarmId: Long,
        label: String,
        snoozeMinutes: Int,
        snoozeCount: Int,
        maxSnoozes: Int,
        ringtoneUri: String?,
        vibrationPattern: String,
        gentleFadeSeconds: Int,
        originalDeadlineMillis: Long = System.currentTimeMillis()
    ) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val snoozeTriggerMillis = System.currentTimeMillis() + snoozeMinutes.coerceAtLeast(1) * 60_000L

        val intent = Intent(appContext, AlarmReceiver::class.java).apply {
            action = ACTION_ALARM_TRIGGER
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_ALARM_LABEL, label)
            putExtra(EXTRA_TRIGGER_MILLIS, snoozeTriggerMillis)
            putExtra(EXTRA_ORIGINAL_DEADLINE_MILLIS, originalDeadlineMillis)
            putExtra(EXTRA_RINGTONE_URI, ringtoneUri)
            putExtra(EXTRA_VIBRATION_PATTERN, vibrationPattern)
            putExtra(EXTRA_GENTLE_FADE_SECONDS, gentleFadeSeconds)
            putExtra(EXTRA_SNOOZE_MINUTES, snoozeMinutes)
            putExtra(EXTRA_SNOOZE_COUNT, snoozeCount)
            putExtra(EXTRA_MAX_SNOOZES, maxSnoozes)
            putExtra(EXTRA_IS_SNOOZE, true)
            putExtra(EXTRA_WAKE_REASON, "Snoozed (${snoozeMinutes}m)")
            putExtra(EXTRA_MINUTES_EARLY, 0)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            appContext,
            requestCodeSnooze(alarmId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        scheduleExactOrFallback(
            context = appContext,
            alarmManager = alarmManager,
            triggerMillis = snoozeTriggerMillis,
            pendingIntent = pendingIntent,
            alarmId = alarmId
        )
    }

    suspend fun rescheduleAll(
        context: Context,
        allowImmediateForegroundStart: Boolean = false
    ) {
        val appContext = context.applicationContext
        val dao = AppDatabase.getDatabase(appContext).smartAlarmDao()
        val nowMillis = System.currentTimeMillis()
        val manualSleepStart = SleepDetectionPreferences.refreshManualStart(appContext)
        val enabled = dao.getEnabledAlarms()
        for (rawAlarm in enabled) {
            val mode = AlarmScheduleMode.fromName(rawAlarm.scheduleMode)

            // Disable expired one-shot countdowns (QUICK_NAP / SLEEP_DURATION) instead of resurrecting them on reboot.
            if ((mode == AlarmScheduleMode.QUICK_NAP || mode == AlarmScheduleMode.SLEEP_DURATION) &&
                rawAlarm.scheduledTriggerMillis != null &&
                rawAlarm.scheduledTriggerMillis <= nowMillis
            ) {
                dao.update(
                    rawAlarm.copy(
                        isEnabled = false,
                        skipNextEpochMillis = null,
                        scheduledTriggerMillis = null
                    )
                )
                cancel(appContext, rawAlarm.id)
                continue
            }

            // Clear expired skipNextEpochMillis markers.
            val alarm = if (rawAlarm.skipNextEpochMillis != null &&
                rawAlarm.skipNextEpochMillis + AlarmTimeCalculator.SKIP_TOLERANCE_MS < nowMillis
            ) {
                rawAlarm.copy(skipNextEpochMillis = null).also { dao.update(it) }
            } else {
                rawAlarm
            }

            val next = AlarmTimeCalculator.computeNextTriggerMillis(
                alarm = alarm,
                nowMillis = nowMillis,
                manualSleepStartMillis = manualSleepStart
            )
            if (next == null) {
                if (mode == AlarmScheduleMode.SPECIFIC_DATE ||
                    (mode == AlarmScheduleMode.FIXED_TIME && alarm.repeatDaysMask == 0 && alarm.skipNextEpochMillis == null)
                ) {
                    dao.setEnabled(alarm.id, false)
                }
            } else {
                schedule(
                    context = appContext,
                    alarm = alarm,
                    nowMillis = nowMillis,
                    allowImmediateForegroundStart = allowImmediateForegroundStart
                )
            }
        }
    }

    fun rescheduleAllAsync(
        context: Context,
        allowImmediateForegroundStart: Boolean = false
    ) {
        val appContext = context.applicationContext
        scope.launch {
            try {
                rescheduleAll(appContext, allowImmediateForegroundStart = allowImmediateForegroundStart)
            } catch (e: Exception) {
                Log.e(TAG, "rescheduleAllAsync failed", e)
            }
        }
    }

    private fun scheduleExactOrFallback(
        context: Context,
        alarmManager: AlarmManager,
        triggerMillis: Long,
        pendingIntent: PendingIntent,
        alarmId: Long
    ) {
        if (canScheduleExactAlarms(context)) {
            try {
                val showIntent = PendingIntent.getActivity(
                    context,
                    requestCodeShow(alarmId),
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerMillis, showIntent),
                    pendingIntent
                )
                return
            } catch (e: SecurityException) {
                Log.w(TAG, "Exact alarm permission rejected despite check; falling back", e)
            }
        }
        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        } catch (e: SecurityException) {
            Log.e(TAG, "Fallback alarm scheduling failed", e)
        }
    }

    private fun scheduleWindowStart(
        alarmManager: AlarmManager,
        windowStartMillis: Long,
        pendingIntent: PendingIntent,
        context: Context
    ) {
        if (canScheduleExactAlarms(context)) {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, windowStartMillis, pendingIntent)
                return
            } catch (e: SecurityException) {
                Log.w(TAG, "Exact smart-window scheduling rejected; falling back", e)
            }
        }
        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, windowStartMillis, pendingIntent)
        } catch (e: SecurityException) {
            Log.e(TAG, "Fallback smart-window scheduling failed", e)
        }
    }

    private fun buildReceiverPendingIntent(
        context: Context,
        action: String,
        requestCode: Int,
        alarm: SmartAlarmEntity,
        triggerMillis: Long,
        windowStartMillis: Long?
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_ALARM_ID, alarm.id)
            putExtra(EXTRA_ALARM_LABEL, alarm.label)
            putExtra(EXTRA_TRIGGER_MILLIS, triggerMillis)
            windowStartMillis?.let { putExtra(EXTRA_WINDOW_START_MILLIS, it) }
            putExtra(EXTRA_RINGTONE_URI, alarm.ringtoneUri)
            putExtra(EXTRA_VIBRATION_PATTERN, alarm.vibrationPattern)
            putExtra(EXTRA_GENTLE_FADE_SECONDS, alarm.gentleFadeSeconds)
            putExtra(EXTRA_SNOOZE_MINUTES, alarm.snoozeMinutes)
            putExtra(EXTRA_SNOOZE_COUNT, 0)
            putExtra(EXTRA_MAX_SNOOZES, alarm.maxSnoozes)
            putExtra(EXTRA_BEDTIME_REMINDER_MINUTES, alarm.bedtimeReminderMinutesBefore)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun startForegroundCompat(context: Context, intent: Intent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start AlarmRingingService from scheduler", e)
        }
    }

    private fun baseCode(alarmId: Long): Int = ((alarmId and 0x07FF_FFFFL).toInt()) * 10
    private fun requestCodeTrigger(alarmId: Long): Int = baseCode(alarmId) + 1
    private fun requestCodeSmartWindow(alarmId: Long): Int = baseCode(alarmId) + 2
    private fun requestCodeBedtime(alarmId: Long): Int = baseCode(alarmId) + 3
    private fun requestCodeSnooze(alarmId: Long): Int = baseCode(alarmId) + 4
    private fun requestCodeShow(alarmId: Long): Int = baseCode(alarmId) + 5
}
