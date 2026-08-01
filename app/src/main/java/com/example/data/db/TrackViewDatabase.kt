package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DeviceEntity::class,
        MediaItemEntity::class,
        EventLogEntity::class,
        SecuritySettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TrackViewDatabase : RoomDatabase() {

    abstract fun deviceDao(): DeviceDao
    abstract fun mediaDao(): MediaDao
    abstract fun eventLogDao(): EventLogDao
    abstract fun securitySettingsDao(): SecuritySettingsDao

    companion object {
        @Volatile
        private var INSTANCE: TrackViewDatabase? = null

        fun getDatabase(context: Context): TrackViewDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TrackViewDatabase::class.java,
                    "trackview_security_db"
                )
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database)
                    }
                }
            }

            private suspend fun populateInitialData(db: TrackViewDatabase) {
                // Initialize default security settings
                db.securitySettingsDao().insertOrUpdateSettings(
                    SecuritySettingsEntity(
                        id = 1,
                        isDeviceLocked = false,
                        masterPin = "1234",
                        autoLockOnBackground = false,
                        motionDetectionEnabled = true
                    )
                )

                // Initialize Local Device
                val localDeviceId = "TRK-${(1000..9999).random()}-LOCAL"
                db.deviceDao().insertDevice(
                    DeviceEntity(
                        deviceId = localDeviceId,
                        name = "Perangkat Ini (Host)",
                        type = "Smartphone",
                        isLocal = true,
                        isOnline = true,
                        isLocked = false,
                        batteryLevel = 92,
                        isCharging = true,
                        latitude = -6.2088,
                        longitude = 106.8456,
                        locationName = "Posisi Utama (Local Device)"
                    )
                )

                // Initialize Sample Paired Remote Devices
                db.deviceDao().insertDevice(
                    DeviceEntity(
                        deviceId = "TRK-2084-REMOTE",
                        name = "Kamera Ruang Tamu",
                        type = "IP Camera",
                        isLocal = false,
                        isOnline = true,
                        isLocked = false,
                        batteryLevel = 100,
                        isCharging = true,
                        latitude = -6.2090,
                        longitude = 106.8460,
                        locationName = "Ruang Tamu Lantai 1"
                    )
                )

                db.deviceDao().insertDevice(
                    DeviceEntity(
                        deviceId = "TRK-5519-REMOTE",
                        name = "HP Pengawas Garasi",
                        type = "Smartphone Target",
                        isLocal = false,
                        isOnline = true,
                        isLocked = true, // Locked device example
                        batteryLevel = 64,
                        isCharging = false,
                        latitude = -6.2100,
                        longitude = 106.8472,
                        locationName = "Garasi Samping"
                    )
                )

                db.deviceDao().insertDevice(
                    DeviceEntity(
                        deviceId = "TRK-9812-REMOTE",
                        name = "Kamera Pintu Depan",
                        type = "CCTV HD",
                        isLocal = false,
                        isOnline = false,
                        isLocked = false,
                        batteryLevel = 15,
                        isCharging = false,
                        latitude = -6.2082,
                        longitude = 106.8450,
                        locationName = "Area Teras Depan"
                    )
                )

                // Sample Media Gallery Clips & Snapshots
                val now = System.currentTimeMillis()
                db.mediaDao().insertMedia(
                    MediaItemEntity(
                        title = "Snapshot Deteksi Gerakan #1",
                        type = "PHOTO",
                        fileUri = "sample_snapshot_1",
                        sizeBytes = 1420000,
                        timestamp = now - 3600000 * 2,
                        sourceDeviceName = "Kamera Ruang Tamu"
                    )
                )

                db.mediaDao().insertMedia(
                    MediaItemEntity(
                        title = "Rekaman CCTV Malam Hari",
                        type = "VIDEO",
                        fileUri = "sample_video_1",
                        durationSeconds = 45,
                        sizeBytes = 12500000,
                        timestamp = now - 3600000 * 5,
                        sourceDeviceName = "HP Pengawas Garasi"
                    )
                )

                db.mediaDao().insertMedia(
                    MediaItemEntity(
                        title = "Snapshot Manual Teras",
                        type = "PHOTO",
                        fileUri = "sample_snapshot_2",
                        sizeBytes = 2100000,
                        timestamp = now - 3600000 * 12,
                        sourceDeviceName = "Kamera Pintu Depan"
                    )
                )

                // Sample Logs
                db.eventLogDao().insertLog(
                    EventLogEntity(
                        title = "Deteksi Gerakan Terdeteksi",
                        description = "Pergerakan mencurigakan terdeteksi pada kamera ruang tamu.",
                        eventType = "MOTION_DETECTED",
                        deviceId = "TRK-2084-REMOTE",
                        deviceName = "Kamera Ruang Tamu",
                        timestamp = now - 1800000
                    )
                )

                db.eventLogDao().insertLog(
                    EventLogEntity(
                        title = "Akses Ditolak (Mode Kunci)",
                        description = "Permintaan streaming dari HP Pengawas Garasi diblokir karena fitur kunci aktif.",
                        eventType = "ACCESS_DENIED",
                        deviceId = "TRK-5519-REMOTE",
                        deviceName = "HP Pengawas Garasi",
                        timestamp = now - 900000
                    )
                )

                db.eventLogDao().insertLog(
                    EventLogEntity(
                        title = "Mode Kunci Ditingkatkan",
                        description = "Pengguna mengaktifkan Kunci Keamanan Perangkat Lokal.",
                        eventType = "DEVICE_LOCKED",
                        deviceId = "LOCAL_DEV",
                        deviceName = "Perangkat Ini",
                        timestamp = now - 300000
                    )
                )
            }
        }
    }
}
