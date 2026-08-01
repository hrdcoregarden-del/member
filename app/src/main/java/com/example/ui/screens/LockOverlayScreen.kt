package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun LockOverlayScreen(
    pinInput: String,
    pinError: String?,
    onAddDigit: (String) -> Unit,
    onRemoveDigit: () -> Unit,
    onUnlockWithPin: (String) -> Unit,
    onDisableLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Top Lock Shield Indicator Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = AlertRed.copy(alpha = 0.15f),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AlertRed)),
                modifier = Modifier.size(96.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Fitur Kunci Keamanan",
                        tint = AlertRed,
                        modifier = Modifier.size(52.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "PERANGKAT TERKUNCI",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                ),
                color = AlertRed
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Mode Keamanan Aktif. Perangkat lain tidak dapat memantau kamera, audio, lokasi, atau mengakses galeri media Anda.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // PIN Input Dots Indicator
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Masukkan 4-Digit PIN Master untuk Buka Kunci",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = CyanPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 4) {
                    val isFilled = i < pinInput.length
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (isFilled) CyanPrimary else Color.Transparent)
                            .border(2.dp, if (isFilled) CyanPrimary else AccentBorder, CircleShape)
                    )
                }
            }

            // Error Text if any
            AnimatedVisibility(visible = pinError != null) {
                Text(
                    text = pinError ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = AlertRed,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        // Keypad Grid (1-9, Backspace, 0, Unlock)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val buttons = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("DEL", "0", "OK")
            )

            for (row in buttons) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (btn in row) {
                        KeypadButton(
                            text = btn,
                            onClick = {
                                when (btn) {
                                    "DEL" -> onRemoveDigit()
                                    "OK" -> onUnlockWithPin(pinInput)
                                    else -> onAddDigit(btn)
                                }
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun KeypadButton(
    text: String,
    onClick: () -> Unit
) {
    val isSpecial = text == "DEL" || text == "OK"
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (text == "OK") CyanPrimary else if (text == "DEL") AlertRedContainer.copy(alpha = 0.3f) else DarkSurfaceVariant,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (text == "OK") CyanPrimary else if (text == "DEL") AlertRed else AccentBorder
            )
        ),
        modifier = Modifier
            .size(72.dp)
            .testTag("keypad_btn_$text")
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (text == "DEL") {
                Icon(
                    imageVector = Icons.Default.Backspace,
                    contentDescription = "Hapus",
                    tint = AlertRed,
                    modifier = Modifier.size(24.dp)
                )
            } else if (text == "OK") {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Buka Kunci",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    color = TextPrimary
                )
            }
        }
    }
}
