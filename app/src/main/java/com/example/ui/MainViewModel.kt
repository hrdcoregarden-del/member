package com.example.ui

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.*
import com.example.data.repository.TrackRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MainUiState(
    val selectedTab: Int = 0,
    val localDevice: DeviceEntity? = null,
    val devices: List<DeviceEntity> = emptyList(),
    val selectedMonitoringDevice: DeviceEntity? = null,
    val mediaItems: List<MediaItemEntity> = emptyList(),
    val selectedMediaFilter: String = "SEMUA",
    val eventLogs: List<EventLogEntity> = emptyList(),
    val securitySettings: SecuritySettingsEntity = SecuritySettingsEntity(),
    val isDeviceLocked: Boolean = false,
    val isLockScreenVisible: Boolean = false,
    val isPairingDialogOpen: Boolean = false,
    val isCameraActive: Boolean = true,
    val isRecording: Boolean = false,
    val recordingDurationSeconds: Int = 0,
    val isFlashOn: Boolean = false,
    val isFrontCamera: Boolean = false,
    val isTwoWayTalkActive: Boolean = false,
    val isSirenActive: Boolean = false,
    val motionDetectionEnabled: Boolean = true,
    val motionDetectedAlert: Boolean = false,
    val pinInput: String = "",
    val pinError: String? = null,
    val selectedMediaDetail: MediaItemEntity? = null,
    val snackbarMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TrackRepository
    private var recordingJob: Job? = null
    private var sirenJob: Job? = null

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        val database = TrackViewDatabase.getDatabase(application)
        repository = TrackRepository(database)

        // Observe Local Device
        viewModelScope.launch {
            repository.localDevice.collect { device ->
                _uiState.update { state ->
                    state.copy(
                        localDevice = device,
                        selectedMonitoringDevice = state.selectedMonitoringDevice ?: device
                    )
                }
            }
        }

        // Observe All Devices
        viewModelScope.launch {
            repository.allDevices.collect { deviceList ->
                _uiState.update { state ->
                    state.copy(devices = deviceList)
                }
            }
        }

        // Observe Media
        viewModelScope.launch {
            repository.allMedia.collect { media ->
                _uiState.update { state ->
                    state.copy(mediaItems = media)
                }
            }
        }

        // Observe Event Logs
        viewModelScope.launch {
            repository.allLogs.collect { logs ->
                _uiState.update { state ->
                    state.copy(eventLogs = logs)
                }
            }
        }

        // Observe Security Settings
        viewModelScope.launch {
            repository.securitySettings.collect { settings ->
                if (settings != null) {
                    _uiState.update { state ->
                        state.copy(
                            securitySettings = settings,
                            isDeviceLocked = settings.isDeviceLocked,
                            isLockScreenVisible = settings.isDeviceLocked,
                            motionDetectionEnabled = settings.motionDetectionEnabled
                        )
                    }
                }
            }
        }

        // Periodic motion check simulation
        startMotionSimulator()
    }

    fun setSelectedTab(index: Int) {
        // If device is locked and user tries to access restricted tabs, show lock screen
        val state = _uiState.value
        if (state.isDeviceLocked && index != 0 && state.isLockScreenVisible) {
            _uiState.update { it.copy(snackbarMessage = "Perangkat Terkunci: Masukkan PIN untuk membuka akses") }
            return
        }
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun selectDeviceForMonitoring(device: DeviceEntity) {
        _uiState.update { 
            it.copy(
                selectedMonitoringDevice = device,
                selectedTab = 1 // Switch to Camera Surveillance tab
            )
        }
        viewModelScope.launch {
            repository.logEvent(
                title = "Membuka Kamera Monitor",
                description = "Mulai memantau perangkat ${device.name}.",
                eventType = "CAMERA_ACCESS",
                deviceName = device.name
            )
        }
    }

    fun toggleDeviceLock() {
        val currentLockState = _uiState.value.isDeviceLocked
        val newLockState = !currentLockState
        viewModelScope.launch {
            repository.setDeviceLocked(newLockState)
            _uiState.update { 
                it.copy(
                    isDeviceLocked = newLockState,
                    isLockScreenVisible = newLockState,
                    pinInput = "",
                    pinError = null,
                    snackbarMessage = if (newLockState) "Fitur Kunci Diaktifkan! Perangkat lain tidak dapat mengakses kamera / galeri."
                    else "Kunci Perangkat Dibuka"
                )
            }
        }
    }

    fun unlockDeviceWithPin(enteredPin: String) {
        val masterPin = _uiState.value.securitySettings.masterPin
        if (enteredPin == masterPin) {
            viewModelScope.launch {
                repository.setDeviceLocked(false)
                _uiState.update {
                    it.copy(
                        isDeviceLocked = false,
                        isLockScreenVisible = false,
                        pinInput = "",
                        pinError = null,
                        snackbarMessage = "PIN Benar. Kunci Keamanan Dibuka."
                    )
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    pinInput = "",
                    pinError = "PIN Salah! Coba lagi (Default PIN: $masterPin)"
                )
            }
        }
    }

    fun addPinDigit(digit: String) {
        val current = _uiState.value.pinInput
        if (current.length < 6) {
            val updated = current + digit
            _uiState.update { it.copy(pinInput = updated, pinError = null) }
            if (updated.length == 4 && updated == _uiState.value.securitySettings.masterPin) {
                unlockDeviceWithPin(updated)
            }
        }
    }

    fun removePinDigit() {
        val current = _uiState.value.pinInput
        if (current.isNotEmpty()) {
            _uiState.update { it.copy(pinInput = current.dropLast(1), pinError = null) }
        }
    }

    fun pairNewDevice(name: String, pairCode: String) {
        if (name.isBlank() || pairCode.isBlank()) return
        viewModelScope.launch {
            repository.addPairDevice(name, pairCode)
            _uiState.update {
                it.copy(
                    isPairingDialogOpen = false,
                    snackbarMessage = "Perangkat '$name' berhasil dipasangkan tanpa login!"
                )
            }
        }
    }

    fun toggleRemoteLock(device: DeviceEntity) {
        viewModelScope.launch {
            repository.toggleRemoteDeviceLock(device.deviceId, device.isLocked)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (!device.isLocked) "Mengunci ${device.name} secara remote"
                    else "Membuka kunci ${device.name}"
                )
            }
        }
    }

    fun setPairingDialogOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isPairingDialogOpen = isOpen) }
    }

    fun toggleFlash() {
        _uiState.update { it.copy(isFlashOn = !it.isFlashOn) }
    }

    fun toggleFrontCamera() {
        _uiState.update { it.copy(isFrontCamera = !it.isFrontCamera) }
    }

    fun toggleTwoWayTalk() {
        val current = _uiState.value.isTwoWayTalkActive
        _uiState.update { 
            it.copy(
                isTwoWayTalkActive = !current,
                snackbarMessage = if (!current) "Mikrofon Dua Arah Aktif (Bicara)" else "Mikrofon Nonaktif"
            )
        }
    }

    fun triggerSirenAlarm() {
        val currentSiren = _uiState.value.isSirenActive
        if (!currentSiren) {
            _uiState.update { it.copy(isSirenActive = true) }
            // Play alarm sound
            sirenJob?.cancel()
            sirenJob = viewModelScope.launch {
                try {
                    val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                    var count = 0
                    while (count < 6 && _uiState.value.isSirenActive) {
                        toneGen.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 500)
                        delay(600)
                        count++
                    }
                    toneGen.release()
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    _uiState.update { it.copy(isSirenActive = false) }
                }
            }
            viewModelScope.launch {
                repository.logEvent(
                    title = "Sirine Darurat Dibunyikan",
                    description = "Sirine peringatan dipicu pada kamera monitor.",
                    eventType = "SIREN_TRIGGERED"
                )
            }
        } else {
            sirenJob?.cancel()
            _uiState.update { it.copy(isSirenActive = false) }
        }
    }

    fun capturePhotoSnapshot() {
        val targetDevice = _uiState.value.selectedMonitoringDevice
        val sourceName = targetDevice?.name ?: "Perangkat Ini"
        viewModelScope.launch {
            val title = "Snapshot ${System.currentTimeMillis() % 10000}"
            repository.saveCapturedMedia(
                title = title,
                type = "PHOTO",
                uri = "photo_captured_${System.currentTimeMillis()}",
                sourceDeviceName = sourceName
            )
            _uiState.update { it.copy(snackbarMessage = "Snapshot foto berhasil disimpan ke Galeri!") }
        }
    }

    fun toggleVideoRecording() {
        val isRecordingCurrently = _uiState.value.isRecording
        if (!isRecordingCurrently) {
            _uiState.update { it.copy(isRecording = true, recordingDurationSeconds = 0) }
            recordingJob = viewModelScope.launch {
                while (_uiState.value.isRecording) {
                    delay(1000)
                    _uiState.update { it.copy(recordingDurationSeconds = it.recordingDurationSeconds + 1) }
                }
            }
        } else {
            recordingJob?.cancel()
            val duration = _uiState.value.recordingDurationSeconds
            val targetDevice = _uiState.value.selectedMonitoringDevice
            val sourceName = targetDevice?.name ?: "Perangkat Ini"
            
            viewModelScope.launch {
                val title = "Rekaman Video ($duration dtk)"
                repository.saveCapturedMedia(
                    title = title,
                    type = "VIDEO",
                    uri = "video_captured_${System.currentTimeMillis()}",
                    durationSeconds = duration,
                    sizeBytes = duration * 350000L,
                    sourceDeviceName = sourceName
                )
                _uiState.update { 
                    it.copy(
                        isRecording = false,
                        recordingDurationSeconds = 0,
                        snackbarMessage = "Video ($duration dtk) disalin ke Galeri Rekaman!"
                    )
                }
            }
        }
    }

    fun toggleMotionDetection() {
        val current = _uiState.value.motionDetectionEnabled
        val updated = !current
        _uiState.update { it.copy(motionDetectionEnabled = updated) }
        viewModelScope.launch {
            val settings = repository.getSecuritySettings().copy(motionDetectionEnabled = updated)
            TrackViewDatabase.getDatabase(getApplication()).securitySettingsDao().insertOrUpdateSettings(settings)
        }
    }

    fun setMediaFilter(filter: String) {
        _uiState.update { it.copy(selectedMediaFilter = filter) }
    }

    fun setSelectedMediaDetail(item: MediaItemEntity?) {
        _uiState.update { it.copy(selectedMediaDetail = item) }
    }

    fun deleteMediaItem(item: MediaItemEntity) {
        viewModelScope.launch {
            repository.deleteMedia(item)
            _uiState.update { 
                it.copy(
                    selectedMediaDetail = null,
                    snackbarMessage = "Media '${item.title}' dihapus dari Galeri."
                )
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun startMotionSimulator() {
        viewModelScope.launch {
            while (true) {
                delay(25000)
                if (_uiState.value.motionDetectionEnabled && !_uiState.value.isDeviceLocked) {
                    _uiState.update { it.copy(motionDetectedAlert = true) }
                    repository.logEvent(
                        title = "Deteksi Gerakan Otomatis",
                        description = "Sensor kamera menangkap pergerakan pada sudut area pengawasan.",
                        eventType = "MOTION_DETECTED"
                    )
                    delay(5000)
                    _uiState.update { it.copy(motionDetectedAlert = false) }
                }
            }
        }
    }
}
