package com.randallengineering.sleepasringconn.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.randallengineering.sleepasringconn.MainActivity
import com.randallengineering.sleepasringconn.R


class AlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "AlarmReceiver"
        private const val BEDTIME_CHANNEL_ID = "smart_alarm_bedtime_channel"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        val label = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Smart Alarm"
        val triggerMillis = intent.getLongExtra(AlarmScheduler.EXTRA_TRIGGER_MILLIS, System.currentTimeMillis())
        val originalDeadlineMillis = intent.getLongExtra(AlarmScheduler.EXTRA_ORIGINAL_DEADLINE_MILLIS, triggerMillis)
        val windowStartMillis = intent.getLongExtra(AlarmScheduler.EXTRA_WINDOW_START_MILLIS, triggerMillis)
        val ringtoneUri = intent.getStringExtra(AlarmScheduler.EXTRA_RINGTONE_URI)
        val vibrationPattern = intent.getStringExtra(AlarmScheduler.EXTRA_VIBRATION_PATTERN)
            ?: VibrationPattern.GENTLE_PULSE.name
        val gentleFadeSeconds = intent.getIntExtra(AlarmScheduler.EXTRA_GENTLE_FADE_SECONDS, 60)
        val snoozeMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 9)
        val snoozeCount = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, 0)
        val maxSnoozes = intent.getIntExtra(AlarmScheduler.EXTRA_MAX_SNOOZES, 3)
        val isSnooze = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_SNOOZE, false)
        val wakeReason = intent.getStringExtra(AlarmScheduler.EXTRA_WAKE_REASON)
        val minutesEarly = intent.getIntExtra(AlarmScheduler.EXTRA_MINUTES_EARLY, 0)

        when (action) {
            AlarmScheduler.ACTION_SMART_WINDOW_START -> {
                if (alarmId < 0) return
                val serviceIntent = AlarmRingingService.buildSmartWindowIntent(
                    context = context,
                    alarmId = alarmId,
                    label = label,
                    windowStartMillis = windowStartMillis,
                    deadlineMillis = triggerMillis,
                    ringtoneUri = ringtoneUri,
                    vibrationPattern = vibrationPattern,
                    gentleFadeSeconds = gentleFadeSeconds,
                    snoozeMinutes = snoozeMinutes,
                    maxSnoozes = maxSnoozes
                )
                startForegroundCompat(context, serviceIntent)
            }

            AlarmScheduler.ACTION_ALARM_TRIGGER -> {
                if (alarmId < 0) return
                val serviceIntent = AlarmRingingService.buildTriggerRingingIntent(
                    context = context,
                    alarmId = alarmId,
                    label = label,
                    deadlineMillis = triggerMillis,
                    ringtoneUri = ringtoneUri,
                    vibrationPattern = vibrationPattern,
                    gentleFadeSeconds = gentleFadeSeconds,
                    snoozeMinutes = snoozeMinutes,
                    snoozeCount = snoozeCount,
                    maxSnoozes = maxSnoozes,
                    isSnooze = isSnooze,
                    wakeReason = wakeReason ?: if (isSnooze) "Snoozed (${snoozeMinutes}m)" else "Scheduled wake time",
                    minutesEarly = minutesEarly,
                    originalDeadlineMillis = originalDeadlineMillis
                )
                startForegroundCompat(context, serviceIntent)
            }

            AlarmScheduler.ACTION_BEDTIME_REMINDER -> {
                val reminderMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_BEDTIME_REMINDER_MINUTES, 30)
                postBedtimeNotification(context, alarmId, label, reminderMinutes)
            }

            AlarmScheduler.ACTION_SNOOZE -> {
                if (AlarmRingingService.activeAlarmState.value == null) {
                    context.getSystemService(NotificationManager::class.java)
                        ?.cancel(AlarmRingingService.NOTIFICATION_ID)
                    return
                }
                val serviceIntent = AlarmRingingService.buildSnoozeIntent(context, alarmId)
                startServiceIfPossible(context, serviceIntent)
            }

            AlarmScheduler.ACTION_DISMISS -> {
                if (AlarmRingingService.activeAlarmState.value == null) {
                    context.getSystemService(NotificationManager::class.java)
                        ?.cancel(AlarmRingingService.NOTIFICATION_ID)
                    return
                }
                val serviceIntent = AlarmRingingService.buildDismissIntent(context, alarmId)
                startServiceIfPossible(context, serviceIntent)
            }
        }
    }

    private fun startForegroundCompat(context: Context, intent: Intent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start AlarmRingingService", e)
        }
    }

    private fun startServiceIfPossible(context: Context, intent: Intent) {
        try {
            context.startService(intent)
        } catch (e: Exception) {
            Log.w(TAG, "Direct startService failed for alarm action; cancelling notification", e)
            context.getSystemService(NotificationManager::class.java)
                ?.cancel(AlarmRingingService.NOTIFICATION_ID)
        }
    }

    private fun postBedtimeNotification(
        context: Context,
        alarmId: Long,
        label: String,
        reminderMinutes: Int
    ) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                BEDTIME_CHANNEL_ID,
                "Bedtime Wind-Down Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Gentle reminders to wind down before sleep"
            }
            manager.createNotificationChannel(channel)
        }

        val openAppIntent = PendingIntent.getActivity(
            context,
            alarmId.toInt().coerceAtLeast(1) + 5000,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, BEDTIME_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sleep_ring)
            .setContentTitle("Time to wind down for \"$label\"")
            .setContentText("Your ideal bedtime is in about $reminderMinutes min for a full night's rest.")
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        manager.notify(3000 + (alarmId and 0x0FFF).toInt(), notification)
    }
}

