package com.example.ui.components

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.AlertRed
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SurveillanceCameraFeed(
    deviceName: String,
    isLocalDevice: Boolean,
    isTargetLocked: Boolean,
    isRecording: Boolean,
    recordingTimeSeconds: Int,
    isFrontCamera: Boolean,
    isFlashOn: Boolean,
    motionAlert: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B12))
    ) {
        if (isTargetLocked) {
            // Locked Target Device Overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = AlertRed.copy(alpha = 0.2f),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AlertRed)),
                    modifier = Modifier.size(88.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Terkunci",
                            tint = AlertRed,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "AKSES DIBATASI / TERKUNCI",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = AlertRed
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Perangkat '$deviceName' diaktifkan dalam Mode Kunci Keamanan oleh pemiliknya. Tidak dapat memantau video atau mikrofon.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else if (isLocalDevice) {
            // Try embedding real CameraX preview for local device
            LocalCameraXView(isFrontCamera = isFrontCamera, isFlashOn = isFlashOn)
            // Overlay HUD
            SurveillanceHudOverlay(
                deviceName = deviceName,
                isRecording = isRecording,
                recordingTimeSeconds = recordingTimeSeconds,
                motionAlert = motionAlert
            )
        } else {
            // Remote Device Simulated Live Feed Grid
            SimulatedRemoteCameraFeed(deviceName = deviceName, motionAlert = motionAlert)
            // Overlay HUD
            SurveillanceHudOverlay(
                deviceName = deviceName,
                isRecording = isRecording,
                recordingTimeSeconds = recordingTimeSeconds,
                motionAlert = motionAlert
            )
        }
    }
}

@Composable
fun LocalCameraXView(
    isFrontCamera: Boolean,
    isFlashOn: Boolean
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    var hasCameraPermission by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        hasCameraPermission = ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    if (hasCameraPermission) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val executor = ContextCompat.getMainExecutor(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val cameraSelector = if (isFrontCamera) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }

                    try {
                        cameraProvider.unbindAll()
                        val camera = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview
                        )
                        if (camera.cameraInfo.hasFlashUnit()) {
                            camera.cameraControl.enableTorch(isFlashOn)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, executor)
                previewView
            },
            update = { previewView ->
                // Handle updates if needed
            },
            modifier = Modifier.fillMaxSize()
        )
    } else {
        // Fallback UI if camera permission not granted yet
        SimulatedRemoteCameraFeed(deviceName = "Kamera Lokal (Izin Kamera Diperlukan)", motionAlert = false)
    }
}

@Composable
fun SimulatedRemoteCameraFeed(
    deviceName: String,
    motionAlert: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "feed_anim")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_line"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ) {
        // Simulated Grid and Canvas HUD
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Background Grid Lines
            val gridCols = 6
            val gridRows = 8
            val colStep = width / gridCols
            val rowStep = height / gridRows

            for (i in 0..gridCols) {
                drawLine(
                    color = Color(0x1A00E5FF),
                    start = Offset(i * colStep, 0f),
                    end = Offset(i * colStep, height),
                    strokeWidth = 1f
                )
            }
            for (j in 0..gridRows) {
                drawLine(
                    color = Color(0x1A00E5FF),
                    start = Offset(0f, j * rowStep),
                    end = Offset(width, j * rowStep),
                    strokeWidth = 1f
                )
            }

            // Target Crosshair
            val centerX = width / 2
            val centerY = height / 2
            drawCircle(
                color = if (motionAlert) AlertRed else CyanPrimary,
                radius = 60f,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2f)
            )
            drawLine(
                color = if (motionAlert) AlertRed else CyanPrimary,
                start = Offset(centerX - 90f, centerY),
                end = Offset(centerX + 90f, centerY),
                strokeWidth = 2f
            )
            drawLine(
                color = if (motionAlert) AlertRed else CyanPrimary,
                start = Offset(centerX, centerY - 90f),
                end = Offset(centerX, centerY + 90f),
                strokeWidth = 2f
            )

            // Scanning Horizontal Line
            val lineY = scanLineY * height
            drawLine(
                color = Color(0x6600E5FF),
                start = Offset(0f, lineY),
                end = Offset(width, lineY),
                strokeWidth = 3f
            )

            // Motion Alert Box if detected
            if (motionAlert) {
                drawRect(
                    color = AlertRed,
                    topLeft = Offset(width * 0.25f, height * 0.35f),
                    size = Size(width * 0.5f, height * 0.3f),
                    style = Stroke(width = 4f)
                )
            }
        }

        // Room Label Graphic in center bottom
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Videocam,
                contentDescription = null,
                tint = if (motionAlert) AlertRed else CyanPrimary.copy(alpha = 0.8f),
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Text(
                    text = "LIVE STREAM: $deviceName",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun SurveillanceHudOverlay(
    deviceName: String,
    isRecording: Boolean,
    recordingTimeSeconds: Int,
    motionAlert: Boolean
) {
    var currentTimeString by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeString = SimpleDateFormat("HH:mm:ss - dd/MM/yyyy", Locale.getDefault()).format(Date())
            kotlinx.coroutines.delay(1000)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top HUD Info Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Live Status Indicator
            Surface(
                color = Color.Black.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isRecording) AlertRed else SuccessGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRecording) "REC HD" else "LIVE 1080P",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            // Timestamp HUD
            Surface(
                color = Color.Black.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = currentTimeString,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = CyanPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Recording Time Counter if recording
        if (isRecording) {
            val minutes = recordingTimeSeconds / 60
            val seconds = recordingTimeSeconds % 60
            val timeText = String.format("%02d:%02d", minutes, seconds)

            Surface(
                color = AlertRed,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 44.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FiberManualRecord,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "REKAP VIDEO $timeText",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }

        // Motion Detection Alert Warning Banner
        AnimatedVisibility(
            visible = motionAlert,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        ) {
            Surface(
                color = AlertRed,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GERAKAN TERDETEKSI PADA KAMERA!",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}
