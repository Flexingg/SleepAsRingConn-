package com.randallengineering.sleepasringconn

import android.app.Application
import com.randallengineering.sleepasringconn.alarm.AlarmScheduler
import com.randallengineering.sleepasringconn.ble.BleConnectionManager
import com.randallengineering.sleepasringconn.data.SleepDetectionPreferences

class SleepAsRingConnApp : Application() {
    override fun onCreate() {
        super.onCreate()
        BleConnectionManager.init(this)
        if (SleepDetectionPreferences.refreshManualStart(this) != null) {
            BleConnectionManager.setSleepTracking(true, owner = "manual_sleep")
        }
        AlarmScheduler.rescheduleAllAsync(this)
        if (com.randallengineering.sleepasringconn.healthconnect.HealthConnectSyncScheduler.isAutoSyncEnabled(this)) {
            com.randallengineering.sleepasringconn.healthconnect.HealthConnectSyncScheduler.schedulePeriodicSync(this)
        }
    }
}

