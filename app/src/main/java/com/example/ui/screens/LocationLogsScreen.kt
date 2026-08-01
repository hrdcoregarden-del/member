package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.DeviceEntity
import com.example.data.db.EventLogEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LocationLogsScreen(
    devices: List<DeviceEntity>,
    eventLogs: List<EventLogEntity>,
    modifier: Modifier = Modifier
) {
    val activeDevice = devices.firstOrNull() ?: DeviceEntity("LOCAL", "Perangkat Ini", "HP")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
        ) {
            // Header
            item {
                Text(
                    text = "PELAKASAN LOKASI & RIWAYAT EVENT",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = CyanPrimary
                )
                Text(
                    text = "GPS Map & Security Timeline",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }

            // GPS Map Track Preview Card
            item {
                GpsMapCard(device = activeDevice)
            }

            // Timeline Logs Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Log Aktivitas Keamanan (${eventLogs.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "Realtime Feed",
                        style = MaterialTheme.typography.labelSmall,
                        color = SuccessGreen
                    )
                }
            }

            // Event Logs Feed
            if (eventLogs.isEmpty()) {
                item {
                    EmptyLogsCard()
                }
            } else {
                items(eventLogs, key = { it.id }) { log ->
                    EventLogItemCard(log = log)
                }
            }
        }
    }
}

@Composable
fun GpsMapCard(device: DeviceEntity) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DarkSurface,
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AccentBorder))
    ) {
        Column {
            // Map Canvas Simulation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(SleekDarkCard),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Grid Roads
                    drawLine(Color(0x33005AC1), Offset(w * 0.2f, 0f), Offset(w * 0.2f, h), 4f)
                    drawLine(Color(0x33005AC1), Offset(w * 0.7f, 0f), Offset(w * 0.7f, h), 6f)
                    drawLine(Color(0x33005AC1), Offset(0f, h * 0.4f), Offset(w, h * 0.4f), 5f)
                    drawLine(Color(0x33005AC1), Offset(0f, h * 0.8f), Offset(w, h * 0.8f), 4f)

                    // Target Location Pin Pulse
                    drawCircle(CyanPrimary.copy(alpha = 0.3f), radius = 50f, center = Offset(w * 0.5f, h * 0.45f))
                    drawCircle(CyanPrimary, radius = 12f, center = Offset(w * 0.5f, h * 0.45f))
                    drawCircle(Color.White, radius = 5f, center = Offset(w * 0.5f, h * 0.45f))
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "GPS SATELLITE ONLINE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            // Telemetry Coordinates
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = device.locationName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = null,
                        tint = CyanPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Lat: ${device.latitude} | Lng: ${device.longitude}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Akurasi: 4 meter",
                        style = MaterialTheme.typography.labelSmall,
                        color = SuccessGreen
                    )
                }
            }
        }
    }
}

@Composable
fun EventLogItemCard(log: EventLogEntity) {
    val isAlert = log.eventType == "ACCESS_DENIED" || log.eventType == "MOTION_DETECTED" || log.eventType == "SIREN_TRIGGERED"
    val formattedTime = remember(log.timestamp) {
        SimpleDateFormat("HH:mm:ss - dd/MM/yyyy", Locale.getDefault()).format(Date(log.timestamp))
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (isAlert) AlertRed.copy(alpha = 0.6f) else AccentBorder
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = if (isAlert) AlertRedContainer else CyanPrimaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when (log.eventType) {
                            "MOTION_DETECTED" -> Icons.Default.DirectionsRun
                            "DEVICE_LOCKED" -> Icons.Default.Lock
                            "DEVICE_UNLOCKED" -> Icons.Default.LockOpen
                            "ACCESS_DENIED" -> Icons.Default.Block
                            "SIREN_TRIGGERED" -> Icons.Default.Campaign
                            else -> Icons.Default.Notifications
                        },
                        contentDescription = null,
                        tint = if (isAlert) AlertRed else CyanPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = log.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isAlert) AlertRed else TextPrimary
                    )
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = log.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun EmptyLogsCard() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AccentBorder)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Belum Ada Riwayat Aktivitas", color = TextSecondary)
        }
    }
}
