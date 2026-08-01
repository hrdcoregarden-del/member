package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val deviceId: String,
    val name: String,
    val type: String, // e.g., "HP Utama", "Kamera Depan", "Kamera Ruang Tamu", "Tablet Monitor"
    val isLocal: Boolean = false,
    val isOnline: Boolean = true,
    val isLocked: Boolean = false,
    val batteryLevel: Int = 85,
    val isCharging: Boolean = false,
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val locationName: String = "Jakarta Pusat, Indonesia",
    val lastActiveTimestamp: Long = System.currentTimeMillis(),
    val pinCode: String = "1234"
)

@Entity(tableName = "media_items")
data class MediaItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // "PHOTO", "VIDEO", "MOTION_CLIP"
    val fileUri: String,
    val thumbnailUri: String? = null,
    val durationSeconds: Int = 0,
    val sizeBytes: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val sourceDeviceId: String = "LOCAL_DEV",
    val sourceDeviceName: String = "Perangkat Ini"
)

@Entity(tableName = "event_logs")
data class EventLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val eventType: String, // "MOTION_DETECTED", "SOUND_ALERT", "DEVICE_LOCKED", "DEVICE_UNLOCKED", "SIREN_TRIGGERED", "ACCESS_DENIED"
    val deviceId: String,
    val deviceName: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "security_settings")
data class SecuritySettingsEntity(
    @PrimaryKey val id: Int = 1,
    val isDeviceLocked: Boolean = false,
    val masterPin: String = "1234",
    val autoLockOnBackground: Boolean = false,
    val motionDetectionEnabled: Boolean = true,
    val sirenType: String = "POLICE_SIREN",
    val galleryAccessRestrictedWhenLocked: Boolean = true
)
