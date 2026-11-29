package com.randallengineering.sleepasringconn.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.randallengineering.sleepasringconn.R
import com.randallengineering.sleepasringconn.ble.BleConnectionManager
import com.randallengineering.sleepasringconn.data.AppDatabase
import com.randallengineering.sleepasringconn.sensor.MotionSensorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ActiveAlarmState(
    val alarmId: Long,
    val label: String,
    val isRinging: Boolean,
    val wakeReason: String,
    val minutesEarly: Int,
    val snoozeMinutes: Int,
    val snoozeCount: Int,
    val maxSnoozes: Int
)

class AlarmRingingService : Service() {

    companion object {
        private const val TAG = "AlarmRingingService"
        private const val CHANNEL_MONITOR_ID = "smart_alarm_monitor_channel"
        private const val CHANNEL_RINGING_ID = "smart_alarm_ringing_channel_v2"
        const val NOTIFICATION_ID = 2001

        const val ACTION_START_SMART_WINDOW = "com.randallengineering.sleepasringconn.alarm.ACTION_START_SMART_WINDOW"
        const val ACTION_TRIGGER_RINGING = "com.randallengineering.sleepasringconn.alarm.ACTION_TRIGGER_RINGING"
        const val ACTION_SNOOZE = "com.randallengineering.sleepasringconn.alarm.ACTION_SERVICE_SNOOZE"
        const val ACTION_DISMISS = "com.randallengineering.sleepasringconn.alarm.ACTION_SERVICE_DISMISS"

        private val _activeAlarmState = MutableStateFlow<ActiveAlarmState?>(null)
        val activeAlarmState: StateFlow<ActiveAlarmState?> = _activeAlarmState.asStateFlow()

        fun buildSmartWindowIntent(
            context: Context,
            alarmId: Long,
            label: String,
            windowStartMillis: Long,
            deadlineMillis: Long,
            ringtoneUri: String?,
            vibrationPattern: String,
            gentleFadeSeconds: Int,
            snoozeMinutes: Int,
            maxSnoozes: Int
        ): Intent = Intent(context, AlarmRingingService::class.java).apply {
            action = ACTION_START_SMART_WINDOW
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmScheduler.EXTRA_WINDOW_START_MILLIS, windowStartMillis)
            putExtra(AlarmScheduler.EXTRA_TRIGGER_MILLIS, deadlineMillis)
            putExtra(AlarmScheduler.EXTRA_ORIGINAL_DEADLINE_MILLIS, deadlineMillis)
            putExtra(AlarmScheduler.EXTRA_RINGTONE_URI, ringtoneUri)
            putExtra(AlarmScheduler.EXTRA_VIBRATION_PATTERN, vibrationPattern)
            putExtra(AlarmScheduler.EXTRA_GENTLE_FADE_SECONDS, gentleFadeSeconds)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, snoozeMinutes)
            putExtra(AlarmScheduler.EXTRA_MAX_SNOOZES, maxSnoozes)
        }

        fun buildTriggerRingingIntent(
            context: Context,
            alarmId: Long,
            label: String,
            deadlineMillis: Long,
            ringtoneUri: String?,
            vibrationPattern: String,
            gentleFadeSeconds: Int,
            snoozeMinutes: Int,
            snoozeCount: Int,
            maxSnoozes: Int,
            isSnooze: Boolean,
            wakeReason: String,
            minutesEarly: Int,
            originalDeadlineMillis: Long = deadlineMillis
        ): Intent = Intent(context, AlarmRingingService::class.java).apply {
            action = ACTION_TRIGGER_RINGING
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmScheduler.EXTRA_TRIGGER_MILLIS, deadlineMillis)
            putExtra(AlarmScheduler.EXTRA_ORIGINAL_DEADLINE_MILLIS, originalDeadlineMillis)
            putExtra(AlarmScheduler.EXTRA_RINGTONE_URI, ringtoneUri)
            putExtra(AlarmScheduler.EXTRA_VIBRATION_PATTERN, vibrationPattern)
            putExtra(AlarmScheduler.EXTRA_GENTLE_FADE_SECONDS, gentleFadeSeconds)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, snoozeMinutes)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, snoozeCount)
            putExtra(AlarmScheduler.EXTRA_MAX_SNOOZES, maxSnoozes)
            putExtra(AlarmScheduler.EXTRA_IS_SNOOZE, isSnooze)
            putExtra(AlarmScheduler.EXTRA_WAKE_REASON, wakeReason)
            putExtra(AlarmScheduler.EXTRA_MINUTES_EARLY, minutesEarly)
        }

        fun buildSnoozeIntent(context: Context, alarmId: Long): Intent =
            Intent(context, AlarmRingingService::class.java).apply {
                action = ACTION_SNOOZE
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            }

        fun buildDismissIntent(context: Context, alarmId: Long): Intent =
            Intent(context, AlarmRingingService::class.java).apply {
                action = ACTION_DISMISS
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            }
    }

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var smartWindowJob: Job? = null
    private var fadeJob: Job? = null
    private var vibrationEscalationJob: Job? = null
    private var safetyTimeoutJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var wakeLock: PowerManager.WakeLock? = null

    private var currentAlarmId: Long = -1L
    private var currentDeadlineMillis: Long = 0L
    private var currentLabel: String = "Smart Alarm"
    private var currentRingtoneUri: String? = null
    private var currentVibrationPattern: String = VibrationPattern.GENTLE_PULSE.name
    private var currentGentleFadeSeconds: Int = 60
    private var currentSnoozeMinutes: Int = 9
    private var currentSnoozeCount: Int = 0
    private var currentMaxSnoozes: Int = 3
    @Volatile
    private var dismissingAlarmId: Long? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_SMART_WINDOW -> handleStartSmartWindow(intent)
            ACTION_TRIGGER_RINGING -> handleTriggerRinging(intent)
            ACTION_SNOOZE -> handleSnooze()
            ACTION_DISMISS -> handleDismiss()
            else -> {
                if (_activeAlarmState.value == null) {
                    if (startForegroundMediaPlayback(buildMinimalShutdownNotification())) {
                        stopForeground(STOP_FOREGROUND_REMOVE)
                    }
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun handleStartSmartWindow(intent: Intent) {
        if (_activeAlarmState.value?.isRinging == true) {
            // Do not interrupt an actively ringing alarm.
            return
        }

        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        if (alarmId < 0) {
            if (_activeAlarmState.value == null) {
                if (startForegroundMediaPlayback(buildMinimalShutdownNotification())) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                }
                stopSelf()
            }
            return
        }

        dismissingAlarmId = null
        currentAlarmId = alarmId
        currentLabel = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Smart Alarm"
        val windowStartMillis = intent.getLongExtra(AlarmScheduler.EXTRA_WINDOW_START_MILLIS, System.currentTimeMillis())
        val deadlineMillis = intent.getLongExtra(AlarmScheduler.EXTRA_TRIGGER_MILLIS, System.currentTimeMillis())
        currentDeadlineMillis = deadlineMillis
        currentRingtoneUri = intent.getStringExtra(AlarmScheduler.EXTRA_RINGTONE_URI)
        currentVibrationPattern = intent.getStringExtra(AlarmScheduler.EXTRA_VIBRATION_PATTERN)
            ?: VibrationPattern.GENTLE_PULSE.name
        currentGentleFadeSeconds = intent.getIntExtra(AlarmScheduler.EXTRA_GENTLE_FADE_SECONDS, 60)
        currentSnoozeMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 9)
        currentSnoozeCount = 0
        currentMaxSnoozes = intent.getIntExtra(AlarmScheduler.EXTRA_MAX_SNOOZES, 3)

        _activeAlarmState.value = ActiveAlarmState(
            alarmId = alarmId,
            label = currentLabel,
            isRinging = false,
            wakeReason = "Monitoring light sleep",
            minutesEarly = 0,
            snoozeMinutes = currentSnoozeMinutes,
            snoozeCount = 0,
            maxSnoozes = currentMaxSnoozes
        )

        val monitoringNotification = buildMonitoringNotification(currentLabel)
        if (!startForegroundMediaPlayback(monitoringNotification)) {
            _activeAlarmState.value = null
            return
        }

        val wakeLockTimeoutMs = (deadlineMillis - System.currentTimeMillis() + 120_000L)
            .coerceIn(60_000L, 60 * 60_000L)
        acquireWakeLock(wakeLockTimeoutMs)

        smartWindowJob?.cancel()
        BleConnectionManager.setSleepTracking(true, owner = "smart_alarm")

        smartWindowJob = serviceScope.launch {
            val epochDao = AppDatabase.getDatabase(this@AlarmRingingService).epochDao()
            val motionManager = MotionSensorManager.getInstance(this@AlarmRingingService)

            while (isActive) {
                val now = System.currentTimeMillis()
                val recentEpochs = try {
                    epochDao.getEpochsSince(now - 45 * 60_000L)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to query recent epochs during smart window", e)
                    emptyList()
                }

                val decision = SmartWakeEvaluator.evaluate(
                    nowMillis = now,
                    windowStartMillis = windowStartMillis,
                    deadlineMillis = deadlineMillis,
                    recentEpochs = recentEpochs,
                    currentMotionMagnitude = motionManager.freshMagnitude(now, windowStartMillis)
                )

                if (decision.shouldWakeNow) {
                    AlarmScheduler.cancel(this@AlarmRingingService, alarmId)
                    startRinging(
                        alarmId = alarmId,
                        label = currentLabel,
                        ringtoneUri = currentRingtoneUri,
                        vibrationPattern = currentVibrationPattern,
                        gentleFadeSeconds = currentGentleFadeSeconds,
                        snoozeMinutes = currentSnoozeMinutes,
                        snoozeCount = currentSnoozeCount,
                        maxSnoozes = currentMaxSnoozes,
                        wakeReason = decision.reason,
                        minutesEarly = decision.minutesEarly
                    )
                    break
                }

                delay(minOf(30_000L, (deadlineMillis - System.currentTimeMillis()).coerceAtLeast(1_000L)))
            }
        }
    }

    private fun handleTriggerRinging(intent: Intent) {
        smartWindowJob?.cancel()
        smartWindowJob = null

        val alarmId = intent.getLongExtra(AlarmScheduler.EXTRA_ALARM_ID, -1L)
        if (alarmId < 0) {
            if (_activeAlarmState.value == null) {
                if (startForegroundMediaPlayback(buildMinimalShutdownNotification())) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                }
                stopSelf()
            }
            return
        }

        dismissingAlarmId = null
        currentAlarmId = alarmId
        val triggerMillis = intent.getLongExtra(AlarmScheduler.EXTRA_TRIGGER_MILLIS, System.currentTimeMillis())
        currentDeadlineMillis = intent.getLongExtra(AlarmScheduler.EXTRA_ORIGINAL_DEADLINE_MILLIS, triggerMillis)
        currentLabel = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Smart Alarm"
        currentRingtoneUri = intent.getStringExtra(AlarmScheduler.EXTRA_RINGTONE_URI)
        currentVibrationPattern = intent.getStringExtra(AlarmScheduler.EXTRA_VIBRATION_PATTERN)
            ?: VibrationPattern.GENTLE_PULSE.name
        currentGentleFadeSeconds = intent.getIntExtra(AlarmScheduler.EXTRA_GENTLE_FADE_SECONDS, 60)
        currentSnoozeMinutes = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MINUTES, 9)
        currentSnoozeCount = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, 0)
        currentMaxSnoozes = intent.getIntExtra(AlarmScheduler.EXTRA_MAX_SNOOZES, 3)

        val wakeReason = intent.getStringExtra(AlarmScheduler.EXTRA_WAKE_REASON) ?: "Scheduled wake time"
        val minutesEarly = intent.getIntExtra(AlarmScheduler.EXTRA_MINUTES_EARLY, 0)

        startRinging(
            alarmId = alarmId,
            label = currentLabel,
            ringtoneUri = currentRingtoneUri,
            vibrationPattern = currentVibrationPattern,
            gentleFadeSeconds = currentGentleFadeSeconds,
            snoozeMinutes = currentSnoozeMinutes,
            snoozeCount = currentSnoozeCount,
            maxSnoozes = currentMaxSnoozes,
            wakeReason = wakeReason,
            minutesEarly = minutesEarly
        )
    }

    private fun startRinging(
        alarmId: Long,
        label: String,
        ringtoneUri: String?,
        vibrationPattern: String,
        gentleFadeSeconds: Int,
        snoozeMinutes: Int,
        snoozeCount: Int,
        maxSnoozes: Int,
        wakeReason: String,
        minutesEarly: Int
    ) {
        acquireWakeLock(10 * 60_000L)
        stopAudioAndVibration()

        val state = ActiveAlarmState(
            alarmId = alarmId,
            label = label,
            isRinging = true,
            wakeReason = wakeReason,
            minutesEarly = minutesEarly,
            snoozeMinutes = snoozeMinutes,
            snoozeCount = snoozeCount,
            maxSnoozes = maxSnoozes
        )
        _activeAlarmState.value = state

        val ringingNotification = buildRingingNotification(state)
        if (!startForegroundMediaPlayback(ringingNotification)) {
            _activeAlarmState.value = null
            releaseWakeLock()
            return
        }

        startAlarmAudio(ringtoneUri, gentleFadeSeconds)
        startAlarmVibration(VibrationPattern.fromName(vibrationPattern))
        launchRingingActivity()

        safetyTimeoutJob?.cancel()
        safetyTimeoutJob = serviceScope.launch {
            delay(10 * 60_000L)
            handleDismiss()
        }
    }

    private fun handleSnooze() {
        val state = _activeAlarmState.value ?: return
        if (state.snoozeCount >= state.maxSnoozes) {
            handleDismiss()
            return
        }

        val nextSnoozeCount = state.snoozeCount + 1
        stopAudioAndVibration()
        smartWindowJob?.cancel()
        safetyTimeoutJob?.cancel()

        val originalDeadline = currentDeadlineMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
        AlarmScheduler.scheduleSnooze(
            context = this,
            alarmId = state.alarmId,
            label = state.label,
            snoozeMinutes = state.snoozeMinutes,
            snoozeCount = nextSnoozeCount,
            maxSnoozes = state.maxSnoozes,
            ringtoneUri = currentRingtoneUri,
            vibrationPattern = currentVibrationPattern,
            gentleFadeSeconds = currentGentleFadeSeconds,
            originalDeadlineMillis = originalDeadline
        )

        stopSmartAlarmSleepTracking()
        _activeAlarmState.value = null
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun handleDismiss() {
        val alarmId = _activeAlarmState.value?.alarmId ?: currentAlarmId
        if (alarmId > 0 && dismissingAlarmId == alarmId && _activeAlarmState.value == null) {
            return
        }
        if (alarmId > 0) {
            dismissingAlarmId = alarmId
        }
        val deadlineAtDismiss = currentDeadlineMillis

        stopAudioAndVibration()
        smartWindowJob?.cancel()
        safetyTimeoutJob?.cancel()
        stopSmartAlarmSleepTracking()

        _activeAlarmState.value = null
        releaseWakeLock()

        serviceScope.launch {
            try {
                if (alarmId > 0) {
                    val dao = AppDatabase.getDatabase(this@AlarmRingingService).smartAlarmDao()
                    val alarm = dao.getById(alarmId)
                    if (alarm != null) {
                        val mode = AlarmScheduleMode.fromName(alarm.scheduleMode)
                        val isOneTime = mode == AlarmScheduleMode.QUICK_NAP ||
                            mode == AlarmScheduleMode.SLEEP_DURATION ||
                            mode == AlarmScheduleMode.SPECIFIC_DATE ||
                            (mode == AlarmScheduleMode.FIXED_TIME && alarm.repeatDaysMask == 0)

                        if (isOneTime) {
                            val updated = alarm.copy(
                                isEnabled = false,
                                skipNextEpochMillis = null,
                                scheduledTriggerMillis = null
                            )
                            dao.update(updated)
                            AlarmScheduler.cancel(this@AlarmRingingService, alarmId)
                        } else {
                            val updated = alarm.copy(skipNextEpochMillis = null)
                            dao.update(updated)
                            val rescheduleBaseNow = maxOf(
                                System.currentTimeMillis(),
                                if (deadlineAtDismiss > 0L) deadlineAtDismiss + 60_000L else 0L
                            )
                            AlarmScheduler.schedule(
                                context = this@AlarmRingingService,
                                alarm = updated,
                                nowMillis = rescheduleBaseNow
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error finalizing alarm state on dismiss", e)
            } finally {
                if (dismissingAlarmId == alarmId) {
                    dismissingAlarmId = null
                }
                if (_activeAlarmState.value == null) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }
    }

    private fun stopSmartAlarmSleepTracking() {
        BleConnectionManager.setSleepTracking(false, owner = "smart_alarm")
    }

    private fun startAlarmAudio(ringtoneUriString: String?, gentleFadeSeconds: Int) {
        val candidateUris = listOfNotNull(
            ringtoneUriString?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) },
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        )

        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val alarmAudioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        if (audioManager != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val focusReq = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(alarmAudioAttributes)
                .setOnAudioFocusChangeListener { }
                .build()
            audioFocusRequest = focusReq
            try {
                audioManager.requestAudioFocus(focusReq)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to request alarm audio focus", e)
            }
        }

        var createdPlayer: MediaPlayer? = null
        for (uri in candidateUris) {
            var candidate: MediaPlayer? = null
            try {
                candidate = MediaPlayer()
                candidate.setAudioAttributes(alarmAudioAttributes)
                candidate.setDataSource(this@AlarmRingingService, uri)
                candidate.isLooping = true
                val initialVolume = if (gentleFadeSeconds > 0) 0.05f else 1.0f
                candidate.setVolume(initialVolume, initialVolume)
                candidate.setOnErrorListener { mp, what, extra ->
                    Log.e(TAG, "Alarm MediaPlayer error (what=$what, extra=$extra)")
                    try {
                        mp.release()
                    } catch (_: Exception) {
                    }
                    if (mediaPlayer === mp) {
                        mediaPlayer = null
                    }
                    true
                }
                candidate.prepare()
                candidate.start()
                createdPlayer = candidate
                break
            } catch (e: Exception) {
                Log.w(TAG, "Failed to play alarm tone $uri", e)
                try {
                    candidate?.release()
                } catch (_: Exception) {
                }
            }
        }

        mediaPlayer = createdPlayer
        fadeJob?.cancel()
        if (createdPlayer != null && gentleFadeSeconds > 0) {
            fadeJob = serviceScope.launch {
                val steps = (gentleFadeSeconds * 2).coerceAtLeast(1)
                val stepDelayMs = (gentleFadeSeconds * 1000L) / steps
                for (step in 1..steps) {
                    if (!isActive) break
                    val fraction = (step.toFloat() / steps.toFloat()).coerceIn(0.05f, 1.0f)
                    val curved = 0.05f + 0.95f * (fraction * fraction)
                    try {
                        mediaPlayer?.setVolume(curved, curved)
                    } catch (_: Exception) {
                        break
                    }
                    delay(stepDelayMs)
                }
            }
        }
    }

    private fun startAlarmVibration(pattern: VibrationPattern) {
        if (pattern == VibrationPattern.OFF) return
        val vibrator = getVibratorCompat() ?: return
        if (!vibrator.hasVibrator()) return

        vibrationEscalationJob?.cancel()
        when (pattern) {
            VibrationPattern.GENTLE_PULSE -> {
                val timings = longArrayOf(0, 350, 900, 350, 1200)
                val amplitudes = intArrayOf(0, 110, 0, 130, 0)
                vibrateWaveform(vibrator, timings, amplitudes, repeat = 0)
            }
            VibrationPattern.HEARTBEAT -> {
                val timings = longArrayOf(0, 140, 130, 220, 950)
                val amplitudes = intArrayOf(0, 140, 0, 210, 0)
                vibrateWaveform(vibrator, timings, amplitudes, repeat = 0)
            }
            VibrationPattern.ESCALATING -> {
                vibrationEscalationJob = serviceScope.launch {
                    val levels = listOf(80, 140, 200, 255)
                    for (amp in levels) {
                        if (!isActive) break
                        vibrateWaveform(
                            vibrator,
                            longArrayOf(0, 450, 550),
                            intArrayOf(0, amp, 0),
                            repeat = 0
                        )
                        delay(15_000L)
                    }
                }
            }
            VibrationPattern.OFF -> Unit
        }
    }

    @Suppress("DEPRECATION")
    private fun getVibratorCompat(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(VibratorManager::class.java)
            manager?.defaultVibrator
        } else {
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrateWaveform(
        vibrator: Vibrator,
        timings: LongArray,
        amplitudes: IntArray,
        repeat: Int
    ) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (vibrator.hasAmplitudeControl()) {
                    VibrationEffect.createWaveform(timings, amplitudes, repeat)
                } else {
                    VibrationEffect.createWaveform(timings, repeat)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val attrs = VibrationAttributes.Builder()
                        .setUsage(VibrationAttributes.USAGE_ALARM)
                        .build()
                    vibrator.vibrate(effect, attrs)
                } else {
                    val attrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                    vibrator.vibrate(effect, attrs)
                }
            } else {
                vibrator.vibrate(timings, repeat)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Vibration failed", e)
        }
    }

    private fun stopAudioAndVibration() {
        fadeJob?.cancel()
        fadeJob = null
        vibrationEscalationJob?.cancel()
        vibrationEscalationJob = null

        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { req ->
                try {
                    (getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.abandonAudioFocusRequest(req)
                } catch (_: Exception) {
                }
            }
        }
        audioFocusRequest = null

        try {
            getVibratorCompat()?.cancel()
        } catch (_: Exception) {
        }
    }

    private fun launchRingingActivity() {
        val intent = Intent(this, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Log.w(TAG, "Direct launch of AlarmRingingActivity suppressed; full-screen intent notification active", e)
        }
    }

    private fun buildMonitoringNotification(label: String): Notification {
        val dismissIntent = PendingIntent.getBroadcast(
            this,
            4001,
            Intent(this, AlarmReceiver::class.java).apply {
                action = AlarmScheduler.ACTION_DISMISS
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, currentAlarmId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_MONITOR_ID)
            .setSmallIcon(R.drawable.ic_stat_sleep_ring)
            .setContentTitle("Smart Wake Window Active")
            .setContentText("$label · Watching RingConn light-sleep signals")
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(0, "Dismiss", dismissIntent)
            .build()
    }

    private fun buildRingingNotification(state: ActiveAlarmState): Notification {
        val fullScreenIntent = PendingIntent.getActivity(
            this,
            4002,
            Intent(this, AlarmRingingActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = PendingIntent.getBroadcast(
            this,
            4003,
            Intent(this, AlarmReceiver::class.java).apply {
                action = AlarmScheduler.ACTION_DISMISS
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, state.alarmId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = PendingIntent.getBroadcast(
            this,
            4004,
            Intent(this, AlarmReceiver::class.java).apply {
                action = AlarmScheduler.ACTION_SNOOZE
                putExtra(AlarmScheduler.EXTRA_ALARM_ID, state.alarmId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subtitle = if (state.minutesEarly > 0) {
            "${state.wakeReason} · ${state.minutesEarly}m early"
        } else {
            state.wakeReason
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_RINGING_ID)
            .setSmallIcon(R.drawable.ic_stat_sleep_ring)
            .setContentTitle(state.label)
            .setContentText(subtitle)
            .setOngoing(true)
            .setAutoCancel(false)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(fullScreenIntent, true)
            .setContentIntent(fullScreenIntent)
            .addAction(0, "Dismiss", dismissIntent)

        if (state.snoozeCount < state.maxSnoozes) {
            builder.addAction(0, "Snooze ${state.snoozeMinutes}m", snoozeIntent)
        }

        return builder.build()
    }

    private fun buildMinimalShutdownNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_MONITOR_ID)
            .setSmallIcon(R.drawable.ic_stat_sleep_ring)
            .setContentTitle("Smart Alarm")
            .setContentText("Stopping alarm service")
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun startForegroundMediaPlayback(notification: Notification): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "startForeground failed for AlarmRingingService", e)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                stopSelf()
                false
            } else {
                try {
                    startForeground(NOTIFICATION_ID, notification)
                    true
                } catch (e2: Exception) {
                    Log.e(TAG, "Fallback startForeground failed", e2)
                    stopSelf()
                    false
                }
            }
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val monitorChannel = NotificationChannel(
                CHANNEL_MONITOR_ID,
                "Smart Wake Monitoring",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors RingConn light-sleep signals during your wake window"
            }
            val ringingChannel = NotificationChannel(
                CHANNEL_RINGING_ID,
                "Smart Alarm Ringing",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Full-screen smart alarm alerts"
                setSound(null, null)
                enableVibration(false)
                setBypassDnd(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(monitorChannel)
            manager.createNotificationChannel(ringingChannel)
        }
    }

    private fun acquireWakeLock(timeoutMs: Long = 10 * 60_000L) {
        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        val lock = wakeLock ?: powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "SleepAsRingConn:SmartAlarmWakeLock"
        ).apply {
            setReferenceCounted(false)
        }.also { wakeLock = it }
        lock.acquire(timeoutMs)
    }

    private fun releaseWakeLock() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (_: Exception) {
        }
        wakeLock = null
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        smartWindowJob?.cancel()
        safetyTimeoutJob?.cancel()
        stopAudioAndVibration()
        stopSmartAlarmSleepTracking()
        releaseWakeLock()
        _activeAlarmState.value = null
        serviceScope.cancel()
    }
}
