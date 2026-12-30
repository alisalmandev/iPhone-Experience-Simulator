package com.iphonesimulator.ios26.ui.system

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.AppId
import com.iphonesimulator.ios26.data.LockClockStyle
import com.iphonesimulator.ios26.data.ScreenMode
import com.iphonesimulator.ios26.data.fromHex
import com.iphonesimulator.ios26.state.FaceIdPhase
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosAppIcon
import com.iphonesimulator.ios26.ui.theme.IosColors
import com.iphonesimulator.ios26.ui.theme.LiquidGlassSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AlwaysOnDisplayScreen(state: SimulatorState) {
    val dateStr = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(state.currentTimeMs))
    val timeStr = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(state.currentTimeMs))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .clickable { state.screenMode = ScreenMode.LOCK_SCREEN }
            .padding(top = 84.dp, bottom = 42.dp, start = 24.dp, end = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = dateStr,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = timeStr,
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 82.sp,
                    fontWeight = FontWeight.Thin
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AodWidgetChip(Icons.Rounded.WbSunny, "21°")
                    AodWidgetChip(Icons.Rounded.BatteryChargingFull, "84%")
                    AodWidgetChip(Icons.Rounded.Notifications, "${state.notifications.size}")
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Always-On Display • Tap to wake",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun AodWidgetChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(14.dp))
        Text(label, color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp)
    }
}

@Composable
fun LockScreen(state: SimulatorState) {
    val dateStr = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(state.currentTimeMs))
    val timeStr = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(state.currentTimeMs))
    val clockColor = Color.fromHex(state.settings.lockClockColorHex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -28f) {
                        state.triggerFaceIdUnlock()
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp, bottom = 26.dp, start = 20.dp, end = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Lock / Face ID icon
            Icon(
                imageVector = when (state.faceIdPhase) {
                    FaceIdPhase.SCANNING -> Icons.Rounded.Face
                    FaceIdPhase.SUCCESS -> Icons.Rounded.LockOpen
                    else -> Icons.Rounded.Lock
                },
                contentDescription = "Lock",
                tint = if (state.faceIdPhase == FaceIdPhase.SUCCESS) IosColors.Green else Color.White,
                modifier = Modifier
                    .size(26.dp)
                    .clickable { state.triggerFaceIdUnlock() }
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = dateStr,
                color = clockColor.copy(alpha = 0.9f),
                fontSize = 19.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = timeStr,
                color = when (state.settings.lockClockStyle) {
                    LockClockStyle.LIQUID_GLASS -> clockColor.copy(alpha = 0.88f)
                    else -> clockColor
                },
                fontSize = 84.sp,
                fontWeight = when (state.settings.lockClockStyle) {
                    LockClockStyle.LIQUID_GLASS -> FontWeight.SemiBold
                    LockClockStyle.CLASSIC_ROUND -> FontWeight.Normal
                    LockClockStyle.EDITORIAL_SERIF -> FontWeight.Light
                    LockClockStyle.BOLD_MODERN -> FontWeight.ExtraBold
                },
                fontFamily = when (state.settings.lockClockStyle) {
                    LockClockStyle.EDITORIAL_SERIF -> FontFamily.Serif
                    else -> FontFamily.SansSerif
                },
                lineHeight = 86.sp
            )

            Spacer(Modifier.height(12.dp))

            // Lock Screen Widgets Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                val city = state.weatherCities[state.selectedWeatherCityIndex]
                LockWidgetPill(Icons.Rounded.WbSunny, "${city.tempC}° ${city.name}") {
                    state.triggerFaceIdUnlock()
                }
                LockWidgetPill(Icons.Rounded.BatteryChargingFull, "84%") {
                    state.triggerFaceIdUnlock()
                }
                LockWidgetPill(Icons.Rounded.Event, "${state.events.size} Events") {
                    state.triggerFaceIdUnlock()
                }
            }

            Spacer(Modifier.height(18.dp))

            // Notifications Stack
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.notifications, key = { it.id }) { notif ->
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                state.clearNotification(notif.id)
                                state.openApp(notif.appId)
                            },
                        isDark = true,
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IosAppIcon(appId = notif.appId, size = 38.dp, onClick = {
                                state.clearNotification(notif.id)
                                state.openApp(notif.appId)
                            })
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(notif.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(notif.timeLabel, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                                }
                                Text(notif.body, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, maxLines = 2)
                            }
                            IconButtonClear { state.clearNotification(notif.id) }
                        }
                    }
                }
            }

            // Bottom Quick Actions: Flashlight, Unlock / Passcode, Camera
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .size(50.dp)
                        .clickable {
                            state.updateSettings { it.copy(flashlightOn = !it.flashlightOn) }
                        },
                    isDark = !state.settings.flashlightOn,
                    shape = CircleShape
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.FlashlightOn,
                            "Flashlight",
                            tint = if (state.settings.flashlightOn) IosColors.Yellow else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { state.triggerFaceIdUnlock() }
                ) {
                    Text(
                        text = if (state.settings.faceIdEnabled) "Tap or swipe up for Face ID" else "Tap to enter passcode",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Use Passcode",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable { state.showPasscodePad = true }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                LiquidGlassSurface(
                    modifier = Modifier
                        .size(50.dp)
                        .clickable { state.openApp(AppId.CAMERA) },
                    isDark = true,
                    shape = CircleShape
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PhotoCamera, "Camera", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }

        // Passcode Overlay
        AnimatedVisibility(
            visible = state.showPasscodePad,
            enter = fadeIn() + slideInVertically { it / 3 },
            exit = fadeOut() + slideOutVertically { it / 3 }
        ) {
            PasscodePadOverlay(state)
        }
    }
}

@Composable
private fun IconButtonClear(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.15f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.Close, null, tint = Color.White, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun LockWidgetPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        modifier = Modifier.clickable(onClick = onClick),
        isDark = true,
        shape = CircleShape,
        tintAlpha = 0.18f
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(14.dp))
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun PasscodePadOverlay(state: SimulatorState) {
    var entered by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.80f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.size(28.dp))
            Text("Enter Passcode", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
            Text(
                text = errorMsg ?: "Default passcode: ${state.settings.passcode}",
                color = if (errorMsg != null) IosColors.Red else Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp
            )

            // 4 Dots
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (idx < entered.length) Color.White else Color.Transparent)
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "⌫")
            )
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    row.forEach { key ->
                        if (key.isEmpty()) {
                            Spacer(Modifier.size(72.dp))
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .clickable {
                                        state.playKeyClick()
                                        if (key == "⌫") {
                                            if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                            errorMsg = null
                                        } else {
                                            entered += key
                                            errorMsg = null
                                            if (entered.length == 4) {
                                                if (!state.unlockWithPasscode(entered)) {
                                                    errorMsg = "Incorrect Passcode"
                                                    entered = ""
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(key, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Light)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "Cancel",
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { state.showPasscodePad = false }
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }
    }
}
