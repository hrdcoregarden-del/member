package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.data.db.MediaItemEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    mediaItems: List<MediaItemEntity>,
    selectedFilter: String,
    selectedDetailItem: MediaItemEntity?,
    onSelectFilter: (String) -> Unit,
    onSelectItem: (MediaItemEntity?) -> Unit,
    onDeleteMedia: (MediaItemEntity) -> Unit,
    onTakeNewSnapshot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredItems = remember(mediaItems, selectedFilter) {
        when (selectedFilter) {
            "FOTO" -> mediaItems.filter { it.type == "PHOTO" }
            "VIDEO" -> mediaItems.filter { it.type == "VIDEO" || it.type == "MOTION_CLIP" }
            else -> mediaItems
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        topBar = {
            Surface(color = DarkSurface) {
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
                                text = "GALERI REKAMAN SEKURITAS",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                color = CyanPrimary
                            )
                            Text(
                                text = "Media Vault (${mediaItems.size} File)",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }

                        IconButton(
                            onClick = onTakeNewSnapshot,
                            colors = IconButtonDefaults.iconButtonColors(containerColor = CyanPrimary),
                            modifier = Modifier.testTag("btn_add_gallery_snapshot")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = "Ambil Snapshot",
                                tint = CyanOnPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Filter Chips Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val filters = listOf("SEMUA", "FOTO", "VIDEO")
                        for (filter in filters) {
                            val isSelected = filter == selectedFilter
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectFilter(filter) },
                                shape = RoundedCornerShape(20.dp),
                                label = {
                                    Text(
                                        text = filter,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanPrimaryContainer,
                                    selectedLabelColor = CyanOnPrimaryContainer,
                                    containerColor = DarkSurfaceVariant,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("chip_filter_$filter")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (filteredItems.isEmpty()) {
                EmptyGalleryView(onTakeNewSnapshot = onTakeNewSnapshot)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredItems, key = { it.id }) { media ->
                        MediaGridCard(
                            media = media,
                            onClick = { onSelectItem(media) }
                        )
                    }
                }
            }

            // Detail Media Viewer Modal
            if (selectedDetailItem != null) {
                MediaDetailViewerDialog(
                    media = selectedDetailItem,
                    onDismiss = { onSelectItem(null) },
                    onDelete = { onDeleteMedia(selectedDetailItem) }
                )
            }
        }
    }
}

@Composable
fun MediaGridCard(
    media: MediaItemEntity,
    onClick: () -> Unit
) {
    val isVideo = media.type == "VIDEO" || media.type == "MOTION_CLIP"
    val formattedDate = remember(media.timestamp) {
        SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date(media.timestamp))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = DarkSurface,
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AccentBorder)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("media_card_${media.id}")
    ) {
        Column {
            // Media Thumbnail Visual Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .background(SleekDarkCard),
                contentAlignment = Alignment.Center
            ) {
                // Background Decorative Grid or Icon
                Icon(
                    imageVector = if (isVideo) Icons.Default.Movie else Icons.Default.Image,
                    contentDescription = null,
                    tint = if (isVideo) CyanPrimary.copy(alpha = 0.6f) else AmberWarning.copy(alpha = 0.6f),
                    modifier = Modifier.size(48.dp)
                )

                // Top Media Type Badge
                Surface(
                    color = Color.Black.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (isVideo) "VIDEO" else "FOTO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isVideo) CyanPrimary else AmberWarning,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Video Duration Badge if video
                if (isVideo && media.durationSeconds > 0) {
                    val durText = String.format("%02d:%02d", media.durationSeconds / 60, media.durationSeconds % 60)
                    Surface(
                        color = Color.Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = durText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Media Info
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = media.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${media.sourceDeviceName} • $formattedDate",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun MediaDetailViewerDialog(
    media: MediaItemEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val isVideo = media.type == "VIDEO" || media.type == "MOTION_CLIP"
    var isPlaying by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = media.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = TextSecondary)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Preview Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SleekDarkCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isVideo) Icons.Default.PlayCircleFilled else Icons.Default.InsertPhoto,
                        contentDescription = null,
                        tint = CyanPrimary,
                        modifier = Modifier
                            .size(64.dp)
                            .clickable { if (isVideo) isPlaying = !isPlaying }
                    )

                    if (isVideo && isPlaying) {
                        Surface(
                            color = AlertRed,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "MEMUTAR REKAMAN VIDEO...",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Detail Metadata Rows
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DetailRow(label = "Sumber Perangkat", value = media.sourceDeviceName)
                    DetailRow(label = "Tipe Media", value = media.type)
                    DetailRow(
                        label = "Waktu Rekam",
                        value = SimpleDateFormat("dd MMMM yyyy HH:mm:ss", Locale.getDefault()).format(Date(media.timestamp))
                    )
                    DetailRow(
                        label = "Ukuran File",
                        value = "${String.format("%.2f", media.sizeBytes / 1024.0 / 1024.0)} MB"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
            ) {
                Text(text = "Selesai", color = CyanOnPrimary)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDelete,
                border = BorderStroke(1.dp, AlertRed)
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = AlertRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Hapus", color = AlertRed)
            }
        }
    )
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
    }
}

@Composable
fun EmptyGalleryView(onTakeNewSnapshot: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.PhotoLibrary,
            contentDescription = null,
            tint = CyanPrimary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Galeri Rekaman Kosong",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Belum ada foto snapshot atau rekaman video pengawasan. Ambil snapshot atau mulai rekam pada layar kamera.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onTakeNewSnapshot,
            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
        ) {
            Text(text = "Ambil Snapshot Baru", color = CyanOnPrimary, fontWeight = FontWeight.Bold)
        }
    }
}
