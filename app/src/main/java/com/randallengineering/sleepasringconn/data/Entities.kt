package com.randallengineering.sleepasringconn.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "epoch_records",
    indices = [
        Index(value = ["timestampMillis"]),
        Index(value = ["isSyncedToHealthConnect"])
    ]
)
data class EpochEntity(
    @PrimaryKey val counter: Long,
    val timestampMillis: Long,
    val channel: Int,
    val layout: String,
    val heartRate: Int?,
    val hrvRmssd: Int?,
    val confidence: Int,
    val respiratoryRate: Double?,
    val spo2Percent: Int?,
    val rawBytes: ByteArray,
    val isSyncedToHealthConnect: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as EpochEntity
        return counter == other.counter
    }

    override fun hashCode(): Int = counter.hashCode()
}

@Entity(
    tableName = "device_status_logs",
    indices = [
        Index(value = ["timestampMillis"])
    ]
)
data class DeviceStatusEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val batteryPercent: Int,
    val stateByte: Int,
    val isOnCharger: Boolean,
    val isSportMode: Boolean,
    val quarterHourSteps: Int,
    val skinTemperatureC: Double?,
    val batteryVoltageMv: Int?,
    val caseBatteryPercent: Int?,
    val caseIsCharging: Boolean?
)

@Entity(
    tableName = "sleep_sessions",
    indices = [
        Index(value = ["isSyncedToHealthConnect"])
    ]
)
data class SleepSessionEntity(
    @PrimaryKey val startTimeMillis: Long,
    val endTimeMillis: Long,
    val totalDurationMinutes: Int,
    val awakeMinutes: Int,
    val lightMinutes: Int,
    val deepMinutes: Int,
    val remMinutes: Int,
    val avgHeartRate: Int?,
    val avgHrvRmssd: Int?,
    val avgSpo2: Int?,
    val avgRespiratoryRate: Double?,
    val sleepScore: Int,
    val isSyncedToHealthConnect: Boolean = false,
    val isNap: Boolean = false,
    val isUserEdited: Boolean = false,
    val sessionLabel: String = "Overnight Sleep"
)

@Entity(
    tableName = "smart_alarms",
    indices = [
        Index(value = ["isEnabled"])
    ]
)
data class SmartAlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String = "Morning Alarm",
    val hour: Int = 7,
    val minute: Int = 0,
    val isEnabled: Boolean = true,
    val scheduleMode: String = "FIXED_TIME",
    val repeatDaysMask: Int = 0b0111110,
    val specificDateEpochDay: Long? = null,
    val targetSleepMinutes: Int = 450,
    val smartWakeWindowMinutes: Int = 20,
    val gentleFadeSeconds: Int = 60,
    val vibrationPattern: String = "GENTLE_PULSE",
    val ringtoneUri: String? = null,
    val snoozeMinutes: Int = 9,
    val maxSnoozes: Int = 3,
    val bedtimeReminderMinutesBefore: Int = 30,
    val skipNextEpochMillis: Long? = null,
    val scheduledTriggerMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

