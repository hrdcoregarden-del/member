package com.example.data.repository

import com.example.data.db.*
import kotlinx.coroutines.flow.Flow

class TrackRepository(private val db: TrackViewDatabase) {

    val allDevices: Flow<List<DeviceEntity>> = db.deviceDao().getAllDevices()
    val localDevice: Flow<DeviceEntity?> = db.deviceDao().getLocalDevice()
    val allMedia: Flow<List<MediaItemEntity>> = db.mediaDao().getAllMedia()
    val allLogs: Flow<List<EventLogEntity>> = db.eventLogDao().getAllLogs()
    val securitySettings: Flow<SecuritySettingsEntity?> = db.securitySettingsDao().getSettingsFlow()

    suspend fun getSecuritySettings(): SecuritySettingsEntity {
        return db.securitySettingsDao().getSettings() ?: SecuritySettingsEntity(id = 1)
    }

    suspend fun setDeviceLocked(isLocked: Boolean) {
        db.securitySettingsDao().setDeviceLocked(isLocked)
        // Also add event log
        val settings = getSecuritySettings()
        db.eventLogDao().insertLog(
            EventLogEntity(
                title = if (isLocked) "Perangkat Terkunci" else "Perangkat Dibuka",
                description = if (isLocked) "Kunci Keamanan diaktifkan. Perangkat lain tidak dapat mengakses kamera / galeri."
                else "Fitur Kunci Keamanan dinonaktifkan.",
                eventType = if (isLocked) "DEVICE_LOCKED" else "DEVICE_UNLOCKED",
                deviceId = "LOCAL_HOST",
                deviceName = "Perangkat Ini"
            )
        )
    }

    suspend fun setMasterPin(pin: String) {
        db.securitySettingsDao().setMasterPin(pin)
    }

    suspend fun addPairDevice(name: String, pairCode: String, type: String = "HP Remote") {
        val deviceId = "TRK-${pairCode.take(4).uppercase()}-REMOTE"
        val newDevice = DeviceEntity(
            deviceId = deviceId,
            name = name,
            type = type,
            isLocal = false,
            isOnline = true,
            isLocked = false,
            batteryLevel = (50..99).random(),
            isCharging = false,
            latitude = -6.2088 + (Math.random() - 0.5) * 0.01,
            longitude = 106.8456 + (Math.random() - 0.5) * 0.01,
            locationName = "Lokasi Paired Device"
        )
        db.deviceDao().insertDevice(newDevice)
        db.eventLogDao().insertLog(
            EventLogEntity(
                title = "Perangkat Baru Terhubung",
                description = "Berhasil menghubungkan $name ($deviceId) via Kode Pasang $pairCode.",
                eventType = "DEVICE_PAIRED",
                deviceId = deviceId,
                deviceName = name
            )
        )
    }

    suspend fun toggleRemoteDeviceLock(deviceId: String, currentLockState: Boolean) {
        val target = db.deviceDao().getDeviceById(deviceId) ?: return
        val newLockState = !currentLockState
        db.deviceDao().updateDeviceLockState(deviceId, newLockState)
        db.eventLogDao().insertLog(
            EventLogEntity(
                title = if (newLockState) "Kunci Remote Diaktifkan" else "Kunci Remote Dibuka",
                description = "Status kunci pada ${target.name} diubah menjadi ${if (newLockState) "TERKUNCI" else "DIBUKA"}.",
                eventType = if (newLockState) "DEVICE_LOCKED" else "DEVICE_UNLOCKED",
                deviceId = target.deviceId,
                deviceName = target.name
            )
        )
    }

    suspend fun deleteDevice(device: DeviceEntity) {
        db.deviceDao().deleteDevice(device)
    }

    suspend fun saveCapturedMedia(
        title: String,
        type: String, // "PHOTO" or "VIDEO"
        uri: String,
        durationSeconds: Int = 0,
        sizeBytes: Long = 1500000L,
        sourceDeviceName: String = "Perangkat Ini"
    ): Long {
        val id = db.mediaDao().insertMedia(
            MediaItemEntity(
                title = title,
                type = type,
                fileUri = uri,
                durationSeconds = durationSeconds,
                sizeBytes = sizeBytes,
                sourceDeviceName = sourceDeviceName
            )
        )
        db.eventLogDao().insertLog(
            EventLogEntity(
                title = "Media Disimpan di Galeri",
                description = "$type baru ($title) disimpan dari $sourceDeviceName.",
                eventType = "MEDIA_SAVED",
                deviceId = "LOCAL",
                deviceName = sourceDeviceName
            )
        )
        return id
    }

    suspend fun deleteMedia(mediaItem: MediaItemEntity) {
        db.mediaDao().deleteMedia(mediaItem)
    }

    suspend fun logEvent(title: String, description: String, eventType: String, deviceName: String = "Perangkat Ini") {
        db.eventLogDao().insertLog(
            EventLogEntity(
                title = title,
                description = description,
                eventType = eventType,
                deviceId = "LOCAL",
                deviceName = deviceName
            )
        )
    }
}
