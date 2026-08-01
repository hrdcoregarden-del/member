package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.components.PairDeviceDialog
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TrackViewTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }

                // Request camera & audio permissions on launch
                val permissionsLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { /* Permissions result handled */ }

                LaunchedEffect(Unit) {
                    val permissionsNeeded = mutableListOf<String>()
                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        permissionsNeeded.add(Manifest.permission.CAMERA)
                    }
                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                        permissionsNeeded.add(Manifest.permission.RECORD_AUDIO)
                    }
                    if (permissionsNeeded.isNotEmpty()) {
                        permissionsLauncher.launch(permissionsNeeded.toTypedArray())
                    }
                }

                // Show Snackbar if message updated
                LaunchedEffect(uiState.snackbarMessage) {
                    uiState.snackbarMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearSnackbar()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = DarkBackground,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (!uiState.isLockScreenVisible) {
                            MainTopAppBar(
                                isDeviceLocked = uiState.isDeviceLocked,
                                onToggleLock = { viewModel.toggleDeviceLock() }
                            )
                        }
                    },
                    bottomBar = {
                        if (!uiState.isLockScreenVisible) {
                            MainBottomNavigation(
                                selectedTab = uiState.selectedTab,
                                onTabSelected = { viewModel.setSelectedTab(it) },
                                isDeviceLocked = uiState.isDeviceLocked
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (uiState.isLockScreenVisible) {
                            // DEVICE LOCK OVERLAY SCREEN
                            LockOverlayScreen(
                                pinInput = uiState.pinInput,
                                pinError = uiState.pinError,
                                onAddDigit = { viewModel.addPinDigit(it) },
                                onRemoveDigit = { viewModel.removePinDigit() },
                                onUnlockWithPin = { viewModel.unlockDeviceWithPin(it) },
                                onDisableLock = { viewModel.toggleDeviceLock() },
                                modifier = Modifier.testTag("lock_overlay_screen")
                            )
                        } else {
                            // MAIN TAB CONTENT
                            when (uiState.selectedTab) {
                                0 -> DevicesScreen(
                                    localDevice = uiState.localDevice,
                                    devices = uiState.devices,
                                    isDeviceLocked = uiState.isDeviceLocked,
                                    onToggleLocalLock = { viewModel.toggleDeviceLock() },
                                    onSelectDeviceForMonitoring = { viewModel.selectDeviceForMonitoring(it) },
                                    onToggleRemoteLock = { viewModel.toggleRemoteLock(it) },
                                    onOpenPairingDialog = { viewModel.setPairingDialogOpen(true) },
                                    modifier = Modifier.testTag("devices_tab")
                                )

                                1 -> SurveillanceScreen(
                                    devices = uiState.devices,
                                    selectedDevice = uiState.selectedMonitoringDevice,
                                    isRecording = uiState.isRecording,
                                    recordingTimeSeconds = uiState.recordingDurationSeconds,
                                    isFlashOn = uiState.isFlashOn,
                                    isFrontCamera = uiState.isFrontCamera,
                                    isTwoWayTalkActive = uiState.isTwoWayTalkActive,
                                    isSirenActive = uiState.isSirenActive,
                                    motionDetectionEnabled = uiState.motionDetectionEnabled,
                                    motionAlert = uiState.motionDetectedAlert,
                                    onSelectDevice = { viewModel.selectDeviceForMonitoring(it) },
                                    onToggleFlash = { viewModel.toggleFlash() },
                                    onToggleFrontCamera = { viewModel.toggleFrontCamera() },
                                    onToggleTwoWayTalk = { viewModel.toggleTwoWayTalk() },
                                    onCaptureSnapshot = { viewModel.capturePhotoSnapshot() },
                                    onToggleRecording = { viewModel.toggleVideoRecording() },
                                    onTriggerSiren = { viewModel.triggerSirenAlarm() },
                                    onToggleMotionDetection = { viewModel.toggleMotionDetection() },
                                    modifier = Modifier.testTag("surveillance_tab")
                                )

                                2 -> GalleryScreen(
                                    mediaItems = uiState.mediaItems,
                                    selectedFilter = uiState.selectedMediaFilter,
                                    selectedDetailItem = uiState.selectedMediaDetail,
                                    onSelectFilter = { viewModel.setMediaFilter(it) },
                                    onSelectItem = { viewModel.setSelectedMediaDetail(it) },
                                    onDeleteMedia = { viewModel.deleteMediaItem(it) },
                                    onTakeNewSnapshot = {
                                        viewModel.setSelectedTab(1)
                                        viewModel.capturePhotoSnapshot()
                                    },
                                    modifier = Modifier.testTag("gallery_tab")
                                )

                                3 -> LocationLogsScreen(
                                    devices = uiState.devices,
                                    eventLogs = uiState.eventLogs,
                                    modifier = Modifier.testTag("location_logs_tab")
                                )
                            }
                        }

                        // PAIRING DIALOG
                        if (uiState.isPairingDialogOpen) {
                            PairDeviceDialog(
                                onDismiss = { viewModel.setPairingDialogOpen(false) },
                                onPairDevice = { name, code -> viewModel.pairNewDevice(name, code) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopAppBar(
    isDeviceLocked: Boolean,
    onToggleLock: () -> Unit
) {
    Surface(
        color = DarkSurface,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .windowInsetsPadding(WindowInsets.statusBars),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = CyanPrimaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "TrackView Security",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Koneksi P2P • Tanpa Login",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            // Prominent Device Lock Button
            Button(
                onClick = onToggleLock,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDeviceLocked) AlertRed else DarkSurfaceVariant
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("btn_top_lock_toggle")
            ) {
                Icon(
                    imageVector = if (isDeviceLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                    contentDescription = "Fitur Kunci Perangkat",
                    tint = if (isDeviceLocked) Color.White else AmberWarning,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isDeviceLocked) "Kunci ON" else "Kunci Perangkat",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isDeviceLocked) Color.White else AmberWarning
                )
            }
        }
    }
}

@Composable
fun MainBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    isDeviceLocked: Boolean
) {
    NavigationBar(
        containerColor = DarkSurfaceVariant,
        tonalElevation = 4.dp,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("bottom_nav_bar")
    ) {
        val navItems = listOf(
            Triple(0, "Perangkat", Icons.Default.DevicesOther),
            Triple(1, "Kamera", Icons.Default.Videocam),
            Triple(2, "Galeri", Icons.Default.PhotoLibrary),
            Triple(3, "Peta & Log", Icons.Default.Map)
        )

        for ((index, label, icon) in navItems) {
            val isSelected = selectedTab == index
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) CyanPrimary else TextSecondary
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (isSelected) CyanPrimary else TextSecondary
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = CyanPrimaryContainer
                ),
                modifier = Modifier.testTag("nav_item_$index")
            )
        }
    }
}
