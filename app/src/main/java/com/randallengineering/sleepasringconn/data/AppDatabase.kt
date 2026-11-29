package com.randallengineering.sleepasringconn.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EpochDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(epochs: List<EpochEntity>): List<Long>

    @Query("SELECT * FROM epoch_records ORDER BY timestampMillis DESC LIMIT :limit")
    fun getRecentEpochs(limit: Int = 100): Flow<List<EpochEntity>>

    @Query("SELECT * FROM epoch_records ORDER BY timestampMillis DESC LIMIT :limit")
    suspend fun getRecentEpochsList(limit: Int = 100): List<EpochEntity>

    @Query("SELECT * FROM epoch_records WHERE timestampMillis BETWEEN :start AND :end ORDER BY timestampMillis ASC")
    suspend fun getEpochsBetween(start: Long, end: Long): List<EpochEntity>

    @Query("SELECT * FROM epoch_records WHERE timestampMillis >= :since ORDER BY timestampMillis ASC")
    suspend fun getEpochsSince(since: Long): List<EpochEntity>

    @Query("SELECT * FROM epoch_records WHERE timestampMillis >= :since ORDER BY timestampMillis ASC")
    fun getEpochsSinceFlow(since: Long): Flow<List<EpochEntity>>

    @Query("SELECT * FROM epoch_records WHERE timestampMillis BETWEEN :start AND :end ORDER BY timestampMillis ASC")
    fun getEpochsBetweenFlow(start: Long, end: Long): Flow<List<EpochEntity>>

    @Query("SELECT * FROM epoch_records WHERE isSyncedToHealthConnect = 0 ORDER BY timestampMillis ASC LIMIT 500")
    suspend fun getUnsyncedEpochs(): List<EpochEntity>

    @Query("UPDATE epoch_records SET isSyncedToHealthConnect = 1 WHERE counter IN (:counters)")
    suspend fun markSynced(counters: List<Long>)

    @Query("SELECT * FROM epoch_records ORDER BY timestampMillis DESC LIMIT 1")
    suspend fun getLatestEpoch(): EpochEntity?

    @Query("SELECT MIN(timestampMillis) FROM epoch_records")
    suspend fun getEarliestTimestamp(): Long?

    @Query("SELECT COUNT(*) FROM epoch_records")
    fun getCount(): Flow<Int>
}

@Dao
interface DeviceStatusDao {
    @Insert
    suspend fun insert(status: DeviceStatusEntity): Long

    @Query("SELECT * FROM device_status_logs ORDER BY timestampMillis DESC LIMIT 1")
    fun getLatestStatus(): Flow<DeviceStatusEntity?>

    @Query("SELECT * FROM device_status_logs ORDER BY timestampMillis DESC LIMIT :limit")
    fun getRecentStatusLogs(limit: Int = 50): Flow<List<DeviceStatusEntity>>

    @Query("SELECT * FROM device_status_logs ORDER BY timestampMillis DESC LIMIT :limit")
    suspend fun getRecentStatusLogsList(limit: Int = 50): List<DeviceStatusEntity>

    @Query("SELECT * FROM device_status_logs WHERE timestampMillis >= :since ORDER BY timestampMillis ASC")
    suspend fun getStatusLogsSince(since: Long): List<DeviceStatusEntity>

    @Query("SELECT * FROM device_status_logs WHERE timestampMillis >= :since ORDER BY timestampMillis ASC")
    fun getStatusLogsSinceFlow(since: Long): Flow<List<DeviceStatusEntity>>

    @Query("SELECT * FROM device_status_logs WHERE timestampMillis BETWEEN :start AND :end ORDER BY timestampMillis ASC")
    suspend fun getStatusLogsBetween(start: Long, end: Long): List<DeviceStatusEntity>
}

@Dao
interface SleepSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SleepSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<SleepSessionEntity>)

    @Transaction
    suspend fun replaceAllSessions(sessions: List<SleepSessionEntity>) {
        deleteAll()
        insertAll(sessions)
    }

    @Query("SELECT * FROM sleep_sessions ORDER BY startTimeMillis DESC")
    fun getAllSessions(): Flow<List<SleepSessionEntity>>

    @Query("SELECT * FROM sleep_sessions ORDER BY startTimeMillis DESC LIMIT 1")
    fun getLatestSession(): Flow<SleepSessionEntity?>

    @Query("SELECT * FROM sleep_sessions WHERE isSyncedToHealthConnect = 0")
    suspend fun getUnsyncedSessions(): List<SleepSessionEntity>

    @Query("UPDATE sleep_sessions SET isSyncedToHealthConnect = 1 WHERE startTimeMillis = :startTime")
    suspend fun markSynced(startTime: Long)

    @Query("DELETE FROM sleep_sessions WHERE startTimeMillis = :startTime")
    suspend fun deleteByStartTime(startTime: Long)

    @Query("DELETE FROM sleep_sessions")
    suspend fun deleteAll()
}

@Dao
interface SmartAlarmDao {
    @Query("SELECT * FROM smart_alarms ORDER BY hour ASC, minute ASC, id ASC")
    fun getAllAlarms(): Flow<List<SmartAlarmEntity>>

    @Query("SELECT * FROM smart_alarms ORDER BY hour ASC, minute ASC, id ASC")
    suspend fun getAllAlarmsList(): List<SmartAlarmEntity>

    @Query("SELECT * FROM smart_alarms WHERE isEnabled = 1 ORDER BY hour ASC, minute ASC, id ASC")
    suspend fun getEnabledAlarms(): List<SmartAlarmEntity>

    @Query("SELECT * FROM smart_alarms WHERE id = :id")
    suspend fun getById(id: Long): SmartAlarmEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alarm: SmartAlarmEntity): Long

    @Update
    suspend fun update(alarm: SmartAlarmEntity)

    @Query("DELETE FROM smart_alarms WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE smart_alarms SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE smart_alarms SET skipNextEpochMillis = :skipMillis WHERE id = :id")
    suspend fun setSkipNext(id: Long, skipMillis: Long?)
}

@Database(
    entities = [
        EpochEntity::class,
        DeviceStatusEntity::class,
        SleepSessionEntity::class,
        SmartAlarmEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun epochDao(): EpochDao
    abstract fun deviceStatusDao(): DeviceStatusDao
    abstract fun sleepSessionDao(): SleepSessionDao
    abstract fun smartAlarmDao(): SmartAlarmDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN isNap INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN isUserEdited INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE sleep_sessions ADD COLUMN sessionLabel TEXT NOT NULL DEFAULT 'Overnight Sleep'")
            }
        }

        val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_epoch_records_timestampMillis ON epoch_records(timestampMillis)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_epoch_records_isSyncedToHealthConnect ON epoch_records(isSyncedToHealthConnect)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_device_status_logs_timestampMillis ON device_status_logs(timestampMillis)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_sleep_sessions_isSyncedToHealthConnect ON sleep_sessions(isSyncedToHealthConnect)")
            }
        }

        val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `smart_alarms` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `label` TEXT NOT NULL,
                        `hour` INTEGER NOT NULL,
                        `minute` INTEGER NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `scheduleMode` TEXT NOT NULL,
                        `repeatDaysMask` INTEGER NOT NULL,
                        `specificDateEpochDay` INTEGER,
                        `targetSleepMinutes` INTEGER NOT NULL,
                        `smartWakeWindowMinutes` INTEGER NOT NULL,
                        `gentleFadeSeconds` INTEGER NOT NULL,
                        `vibrationPattern` TEXT NOT NULL,
                        `ringtoneUri` TEXT,
                        `snoozeMinutes` INTEGER NOT NULL,
                        `maxSnoozes` INTEGER NOT NULL,
                        `bedtimeReminderMinutesBefore` INTEGER NOT NULL,
                        `skipNextEpochMillis` INTEGER,
                        `scheduledTriggerMillis` INTEGER,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_smart_alarms_isEnabled` ON `smart_alarms` (`isEnabled`)")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sleep_as_ringconn.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

