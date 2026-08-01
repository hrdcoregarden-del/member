package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.DeviceEntity
import com.example.ui.components.SurveillanceCameraFeed
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveillanceScreen(
    devices: List<DeviceEntity>,
    selectedDevice: DeviceEntity?,
    isRecording: Boolean,
    recordingTimeSeconds: Int,
    isFlashOn: Boolean,
    isFrontCamera: Boolean,
    isTwoWayTalkActive: Boolean,
    isSirenActive: Boolean,
    motionDetectionEnabled: Boolean,
    motionAlert: Boolean,
    onSelectDevice: (DeviceEntity) -> Unit,
    onToggleFlash: () -> Unit,
    onToggleFrontCamera: () -> Unit,
    onToggleTwoWayTalk: () -> Unit,
    onCaptureSnapshot: () -> Unit,
    onToggleRecording: () -> Unit,
    onTriggerSiren: () -> Unit,
    onToggleMotionDetection: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDropdownExpanded by remember { mutableStateOf(false) }

    val activeDevice = selectedDevice ?: devices.firstOrNull()
    val isLocal = activeDevice?.isLocal == true
    val isLocked = activeDevice?.isLocked == true

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        topBar = {
            // Target Device Selector Header
            Surface(
                color = DarkSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "PEMANTAUAN KAMERA REMOTE",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                            color = CyanPrimary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = activeDevice?.name ?: "Perangkat Ini",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )

                            if (devices.size > 1) {
                                IconButton(
                                    onClick = { isDropdownExpanded = true },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Pilih Perangkat",
                                        tint = CyanPrimary
                                    )
                                }

                                DropdownMenu(
                                    expanded = isDropdownExpanded,
                                    onDismissRequest = { isDropdownExpanded = false },
                                    modifier = Modifier.background(DarkSurface)
                                ) {
                                    devices.forEach { dev ->
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = if (dev.isLocal) Icons.Default.Smartphone else Icons.Default.Videocam,
                                                        contentDescription = null,
                                                        tint = CyanPrimary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(text = dev.name, color = TextPrimary)
                                                }
                                            },
                                            onClick = {
                                                onSelectDevice(dev)
                                                isDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Motion Detection Switch Quick Toggle
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsRun,
                            contentDescription = "Deteksi Gerakan",
                            tint = if (motionDetectionEnabled) AmberWarning else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = motionDetectionEnabled,
                            onCheckedChange = { onToggleMotionDetection() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AmberWarning
                            ),
                            modifier = Modifier.scale(0.8f)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Live Feed Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                SurveillanceCameraFeed(
                    deviceName = activeDevice?.name ?: "Kamera",
                    isLocalDevice = isLocal,
                    isTargetLocked = isLocked,
                    isRecording = isRecording,
                    recordingTimeSeconds = recordingTimeSeconds,
                    isFrontCamera = isFrontCamera,
                    isFlashOn = isFlashOn,
                    motionAlert = motionAlert
                )
            }

            // Bottom Surveillance Control Desk
            Surface(
                color = DarkSurface,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AccentBorder)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Quick Action Row 1: Camera Flip, Flash, Walkie-talkie
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Camera Flip Button
                        SurveillanceControlButton(
                            icon = Icons.Default.FlipCameraAndroid,
                            label = if (isFrontCamera) "Depan" else "Belakang",
                            isActive = isFrontCamera,
                            activeColor = CyanPrimary,
                            onClick = onToggleFrontCamera,
                            testTag = "btn_flip_camera"
                        )

                        // Flashlight Button
                        SurveillanceControlButton(
                            icon = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            label = if (isFlashOn) "Senter ON" else "Senter OFF",
                            isActive = isFlashOn,
                            activeColor = AmberWarning,
                            onClick = onToggleFlash,
                            testTag = "btn_flash"
                        )

                        // Two-Way Audio Walkie-Talkie Button
                        SurveillanceControlButton(
                            icon = if (isTwoWayTalkActive) Icons.Default.Mic else Icons.Default.MicOff,
                            label = if (isTwoWayTalkActive) "Suara Aktif" else "Bicara",
                            isActive = isTwoWayTalkActive,
                            activeColor = SuccessGreen,
                            onClick = onToggleTwoWayTalk,
                            testTag = "btn_two_way_talk"
                        )

                        // Emergency Siren Button
                        SurveillanceControlButton(
                            icon = Icons.Default.Campaign,
                            label = if (isSirenActive) "Sirine ON" else "Sirine",
                            isActive = isSirenActive,
                            activeColor = AlertRed,
                            onClick = onTriggerSiren,
                            testTag = "btn_siren_alarm"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Action Row 2: Shutter Capture Snapshot & Video Recording Trigger
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Photo Snapshot Shutter Button
                        OutlinedButton(
                            onClick = onCaptureSnapshot,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, CyanPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkSurfaceVariant),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("btn_capture_snapshot")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Foto Snapshot",
                                tint = CyanPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Foto Snapshot", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }

                        // Video Recording Shutter Button
                        Button(
                            onClick = onToggleRecording,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRecording) AlertRed else CyanPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("btn_toggle_recording")
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.FiberManualRecord,
                                contentDescription = "Rekam Video",
                                tint = if (isRecording) Color.White else CyanOnPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isRecording) "Stop Rekam" else "Rekam Video",
                                color = if (isRecording) Color.White else CyanOnPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SurveillanceControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = if (isActive) activeColor.copy(alpha = 0.2f) else DarkSurfaceVariant,
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(
                    if (isActive) activeColor else AccentBorder
                )
            ),
            modifier = Modifier
                .size(52.dp)
                .testTag(testTag)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) activeColor else TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isActive) activeColor else TextSecondary
        )
    }
}
