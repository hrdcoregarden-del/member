package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query("SELECT * FROM devices ORDER BY isLocal DESC, name ASC")
    fun getAllDevices(): Flow<List<DeviceEntity>>

    @Query("SELECT * FROM devices WHERE deviceId = :deviceId LIMIT 1")
    suspend fun getDeviceById(deviceId: String): DeviceEntity?

    @Query("SELECT * FROM devices WHERE isLocal = 1 LIMIT 1")
    fun getLocalDevice(): Flow<DeviceEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: DeviceEntity)

    @Query("UPDATE devices SET isLocked = :isLocked WHERE deviceId = :deviceId")
    suspend fun updateDeviceLockState(deviceId: String, isLocked: Boolean)

    @Query("UPDATE devices SET batteryLevel = :battery, isCharging = :charging, lastActiveTimestamp = :timestamp WHERE deviceId = :deviceId")
    suspend fun updateDeviceStatus(deviceId: String, battery: Int, charging: Boolean, timestamp: Long)

    @Delete
    suspend fun deleteDevice(device: DeviceEntity)
}

@Dao
interface MediaDao {
    @Query("SELECT * FROM media_items ORDER BY timestamp DESC")
    fun getAllMedia(): Flow<List<MediaItemEntity>>

    @Query("SELECT * FROM media_items WHERE type = :type ORDER BY timestamp DESC")
    fun getMediaByType(type: String): Flow<List<MediaItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: MediaItemEntity): Long

    @Delete
    suspend fun deleteMedia(media: MediaItemEntity)

    @Query("DELETE FROM media_items WHERE id = :id")
    suspend fun deleteMediaById(id: Long)
}

@Dao
interface EventLogDao {
    @Query("SELECT * FROM event_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllLogs(): Flow<List<EventLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: EventLogEntity)

    @Query("DELETE FROM event_logs")
    suspend fun clearAllLogs()
}

@Dao
interface SecuritySettingsDao {
    @Query("SELECT * FROM security_settings WHERE id = 1 LIMIT 1")
    fun getSettingsFlow(): Flow<SecuritySettingsEntity?>

    @Query("SELECT * FROM security_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): SecuritySettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: SecuritySettingsEntity)

    @Query("UPDATE security_settings SET isDeviceLocked = :isLocked WHERE id = 1")
    suspend fun setDeviceLocked(isLocked: Boolean)

    @Query("UPDATE security_settings SET masterPin = :pin WHERE id = 1")
    suspend fun setMasterPin(pin: String)
}
