package com.iphonesimulator.ios26.ui.system

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.AppId
import com.iphonesimulator.ios26.data.FocusMode
import com.iphonesimulator.ios26.data.fromHex
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosAppIcon
import com.iphonesimulator.ios26.ui.theme.IosColors
import com.iphonesimulator.ios26.ui.theme.LiquidGlassSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ControlCenterOverlay(state: SimulatorState) {
    val s = state.settings
    val track = state.musicTracks[state.currentTrackIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { state.showControlCenter = false }
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -24f) state.showControlCenter = false
                }
            }
            .padding(top = 56.dp, start = 16.dp, end = 16.dp, bottom = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar with Lock / AOD / Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Control Center",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidGlassSurface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { state.lockDevice(toAlwaysOn = true) },
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.PowerSettingsNew, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("Lock / AOD", color = Color.White, fontSize = 12.sp)
                        }
                    }
                    LiquidGlassSurface(
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { state.showControlCenter = false },
                        shape = CircleShape
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Row 1: Connectivity Cluster + Media Player
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Connectivity 2x3 Grid
                LiquidGlassSurface(
                    modifier = Modifier
                        .weight(1f)
                        .height(172.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CcCircleToggle(
                                icon = Icons.Rounded.AirplanemodeActive,
                                active = s.airplaneMode,
                                activeColor = IosColors.Orange
                            ) {
                                state.updateSettings {
                                    val next = !it.airplaneMode
                                    it.copy(
                                        airplaneMode = next,
                                        wifiEnabled = if (next) false else it.wifiEnabled,
                                        cellularEnabled = if (next) false else true
                                    )
                                }
                            }
                            CcCircleToggle(
                                icon = Icons.Rounded.CellTower,
                                active = s.cellularEnabled && !s.airplaneMode,
                                activeColor = IosColors.Green
                            ) {
                                state.updateSettings { it.copy(cellularEnabled = !it.cellularEnabled, airplaneMode = false) }
                            }
                            CcCircleToggle(
                                icon = Icons.Rounded.Wifi,
                                active = s.wifiEnabled && !s.airplaneMode,
                                activeColor = IosColors.Blue
                            ) {
                                state.updateSettings { it.copy(wifiEnabled = !it.wifiEnabled, airplaneMode = false) }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CcCircleToggle(
                                icon = Icons.Rounded.Bluetooth,
                                active = s.bluetoothEnabled,
                                activeColor = IosColors.Blue
                            ) {
                                state.updateSettings { it.copy(bluetoothEnabled = !it.bluetoothEnabled) }
                            }
                            CcCircleToggle(
                                icon = Icons.Rounded.Sensors,
                                active = s.airdropEnabled,
                                activeColor = IosColors.Blue
                            ) {
                                state.updateSettings { it.copy(airdropEnabled = !it.airdropEnabled) }
                            }
                            CcCircleToggle(
                                icon = Icons.Rounded.WifiTethering,
                                active = s.hotspotEnabled,
                                activeColor = IosColors.Green
                            ) {
                                state.updateSettings { it.copy(hotspotEnabled = !it.hotspotEnabled) }
                            }
                        }
                    }
                }

                // Media Module
                LiquidGlassSurface(
                    modifier = Modifier
                        .weight(1f)
                        .height(172.dp)
                        .clickable {
                            state.showControlCenter = false
                            state.openApp(AppId.MUSIC)
                        },
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.linearGradient(track.coverColors.map { Color.fromHex(it) })),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(track.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.artist, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, maxLines = 1)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(26.dp).clickable { state.prevTrack() })
                            Icon(
                                if (state.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp).clickable { state.toggleMusic() }
                            )
                            Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(26.dp).clickable { state.nextTrack() })
                        }
                    }
                }
            }

            // Row 2: Brightness & Volume Sliders + Quick Toggles
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BrightnessHigh, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Slider(
                            value = s.brightness,
                            onValueChange = { v -> state.updateSettings { it.copy(brightness = v) } },
                            valueRange = 0.25f..1f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color.White,
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                            )
                        )
                        Text("${(s.brightness * 100).toInt()}%", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, modifier = Modifier.width(38.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeUp, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Slider(
                            value = s.volume,
                            onValueChange = { v -> state.updateSettings { it.copy(volume = v) } },
                            valueRange = 0f..1f,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = IosColors.Blue,
                                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                            )
                        )
                        Text("${(s.volume * 100).toInt()}%", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, modifier = Modifier.width(38.dp))
                    }
                }
            }

            // Row 3: Focus Mode Pill + Dark Mode + Rotation Lock + Low Power
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .weight(1.4f)
                        .height(68.dp)
                        .clickable {
                            val all = FocusMode.entries
                            val next = all[(all.indexOf(s.focusMode) + 1) % all.size]
                            state.updateSettings { it.copy(focusMode = next) }
                        },
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (s.focusMode != FocusMode.NONE) IosColors.Indigo else Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Bedtime, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text("Focus", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(s.focusMode.label, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                        }
                    }
                }

                CcTileButton(
                    icon = if (s.isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    label = if (s.isDarkMode) "Dark" else "Light",
                    active = s.isDarkMode,
                    activeColor = IosColors.Indigo,
                    modifier = Modifier.weight(1f)
                ) {
                    state.updateSettings { it.copy(isDarkMode = !it.isDarkMode) }
                }
            }

            // Row 4: Action Tiles (Flashlight, Timer, Calculator, Camera, Screen Rec, Low Power)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CcSquareTile(Icons.Rounded.FlashlightOn, s.flashlightOn, IosColors.Yellow, Modifier.weight(1f)) {
                    state.updateSettings { it.copy(flashlightOn = !it.flashlightOn) }
                }
                CcSquareTile(Icons.Rounded.Timer, state.timerRunning, IosColors.Orange, Modifier.weight(1f)) {
                    state.showControlCenter = false
                    state.openApp(AppId.CLOCK)
                }
                CcSquareTile(Icons.Rounded.Calculate, false, IosColors.Orange, Modifier.weight(1f)) {
                    state.showControlCenter = false
                    state.openApp(AppId.CALCULATOR)
                }
                CcSquareTile(Icons.Rounded.PhotoCamera, false, IosColors.Blue, Modifier.weight(1f)) {
                    state.showControlCenter = false
                    state.openApp(AppId.CAMERA)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CcSquareTile(Icons.Rounded.FiberManualRecord, s.screenRecording, IosColors.Red, Modifier.weight(1f)) {
                    state.updateSettings { it.copy(screenRecording = !it.screenRecording) }
                }
                CcSquareTile(Icons.Rounded.BatterySaver, s.lowPowerMode, IosColors.Yellow, Modifier.weight(1f)) {
                    state.updateSettings { it.copy(lowPowerMode = !it.lowPowerMode) }
                }
                CcSquareTile(Icons.Rounded.ScreenLockRotation, s.orientationLocked, IosColors.Red, Modifier.weight(1f)) {
                    state.updateSettings { it.copy(orientationLocked = !it.orientationLocked) }
                }
                CcSquareTile(Icons.Rounded.Settings, false, IosColors.Blue, Modifier.weight(1f)) {
                    state.showControlCenter = false
                    state.openApp(AppId.SETTINGS)
                }
            }
        }
    }
}

@Composable
private fun CcCircleToggle(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun CcTileButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        modifier = modifier
            .height(68.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = if (active) activeColor else Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(2.dp))
            Text(label, color = Color.White, fontSize = 11.sp)
        }
    }
}

@Composable
private fun CcSquareTile(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        modifier = modifier
            .height(64.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (active) activeColor.copy(alpha = 0.35f) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = if (active) activeColor else Color.White, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
fun NotificationCenterOverlay(state: SimulatorState) {
    val timeStr = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(state.currentTimeMs))
    val dateStr = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date(state.currentTimeMs))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.60f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { state.showNotificationCenter = false }
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -24f) state.showNotificationCenter = false
                }
            }
            .padding(top = 60.dp, start = 16.dp, end = 16.dp, bottom = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(dateStr, color = Color.White.copy(alpha = 0.85f), fontSize = 16.sp)
            Text(timeStr, color = Color.White, fontSize = 62.sp, fontWeight = FontWeight.Light)

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notification Center", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "+ Simulate",
                        color = IosColors.Blue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                state.pushNotification(
                                    AppId.MESSAGES,
                                    "iOS 26 Simulator",
                                    "New simulated notification arrived cleanly!"
                                )
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                    if (state.notifications.isNotEmpty()) {
                        Text(
                            text = "Clear All",
                            color = Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable { state.clearAllNotifications() }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (state.notifications.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text("No Older Notifications", color = Color.White.copy(alpha = 0.6f), fontSize = 16.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.notifications, key = { it.id }) { n ->
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    state.clearNotification(n.id)
                                    state.showNotificationCenter = false
                                    state.openApp(n.appId)
                                },
                            shape = RoundedCornerShape(22.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IosAppIcon(appId = n.appId, size = 38.dp, onClick = {
                                    state.clearNotification(n.id)
                                    state.showNotificationCenter = false
                                    state.openApp(n.appId)
                                })
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(n.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Text(n.timeLabel, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                                    }
                                    Text(n.body, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                                }
                                Icon(
                                    Icons.Rounded.Close,
                                    null,
                                    tint = Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { state.clearNotification(n.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
