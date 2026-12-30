package com.iphonesimulator.ios26.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.LockClockStyle
import com.iphonesimulator.ios26.data.WallpaperCatalog
import com.iphonesimulator.ios26.data.fromHex
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosColors
import com.iphonesimulator.ios26.ui.theme.IosToggle

private enum class SettingsPage {
    MAIN, WIFI, BLUETOOTH, DISPLAY, WALLPAPER, FACE_ID, BATTERY, ABOUT
}

@Composable
fun SettingsApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var page by remember { mutableStateOf(SettingsPage.MAIN) }
    val s = state.settings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IosColors.bgPrimary(isDark))
    ) {
        IosAppHeader(
            title = when (page) {
                SettingsPage.MAIN -> "Settings"
                SettingsPage.WIFI -> "Wi-Fi"
                SettingsPage.BLUETOOTH -> "Bluetooth"
                SettingsPage.DISPLAY -> "Display & Brightness"
                SettingsPage.WALLPAPER -> "Wallpaper & Lock"
                SettingsPage.FACE_ID -> "Face ID & Passcode"
                SettingsPage.BATTERY -> "Battery"
                SettingsPage.ABOUT -> "About"
            },
            isDark = isDark,
            backLabel = if (page == SettingsPage.MAIN) null else "Settings",
            onBack = if (page == SettingsPage.MAIN) null else ({ page = SettingsPage.MAIN })
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (page) {
                SettingsPage.MAIN -> {
                    item {
                        IosGroupedCard(isDark) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(IosColors.Blue, IosColors.Teal))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("AS", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Apple Account", color = IosColors.textPrimary(isDark), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Apple ID, iCloud+, Media & Purchases", color = IosColors.textSecondary(isDark), fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    item {
                        IosGroupedCard(isDark) {
                            SettingsToggleRow(Icons.Rounded.AirplanemodeActive, IosColors.Orange, "Airplane Mode", s.airplaneMode, isDark) { v ->
                                state.updateSettings { it.copy(airplaneMode = v, wifiEnabled = if (v) false else it.wifiEnabled) }
                            }
                            IosDivider(isDark)
                            SettingsNavRow(Icons.Rounded.Wifi, IosColors.Blue, "Wi-Fi", if (s.wifiEnabled) s.connectedWifiName else "Off", isDark) {
                                page = SettingsPage.WIFI
                            }
                            IosDivider(isDark)
                            SettingsNavRow(Icons.Rounded.Bluetooth, IosColors.Blue, "Bluetooth", if (s.bluetoothEnabled) "On" else "Off", isDark) {
                                page = SettingsPage.BLUETOOTH
                            }
                            IosDivider(isDark)
                            SettingsToggleRow(Icons.Rounded.CellTower, IosColors.Green, "Cellular Data", s.cellularEnabled, isDark) { v ->
                                state.updateSettings { it.copy(cellularEnabled = v) }
                            }
                        }
                    }

                    item {
                        IosGroupedCard(isDark) {
                            SettingsNavRow(Icons.Rounded.Brightness6, IosColors.Blue, "Display & Brightness", if (s.isDarkMode) "Dark" else "Light", isDark) {
                                page = SettingsPage.DISPLAY
                            }
                            IosDivider(isDark)
                            SettingsNavRow(Icons.Rounded.Wallpaper, IosColors.Teal, "Wallpaper & Lock Screen", WallpaperCatalog.byId(s.wallpaperId).name, isDark) {
                                page = SettingsPage.WALLPAPER
                            }
                            IosDivider(isDark)
                            SettingsNavRow(Icons.Rounded.Face, IosColors.Green, "Face ID & Passcode", if (s.faceIdEnabled) "Active" else "Off", isDark) {
                                page = SettingsPage.FACE_ID
                            }
                            IosDivider(isDark)
                            SettingsNavRow(Icons.Rounded.BatteryChargingFull, IosColors.Green, "Battery", if (s.lowPowerMode) "Low Power" else "84%", isDark) {
                                page = SettingsPage.BATTERY
                            }
                        }
                    }

                    item {
                        IosGroupedCard(isDark) {
                            SettingsToggleRow(Icons.Rounded.Keyboard, IosColors.Indigo, "iOS Style Keyboard", s.useCustomIosKeyboard, isDark) { v ->
                                state.updateSettings { it.copy(useCustomIosKeyboard = v) }
                            }
                            IosDivider(isDark)
                            SettingsToggleRow(Icons.Rounded.Vibration, IosColors.Pink, "Sounds & Key Clicks", s.hapticsEnabled, isDark) { v ->
                                state.updateSettings { it.copy(hapticsEnabled = v) }
                            }
                            IosDivider(isDark)
                            SettingsNavRow(Icons.Rounded.Info, Color(0xFF8E8E93), "General • About", "iOS 26 Sim", isDark) {
                                page = SettingsPage.ABOUT
                            }
                        }
                    }
                }

                SettingsPage.WIFI -> {
                    item {
                        IosGroupedCard(isDark) {
                            SettingsToggleRow(Icons.Rounded.Wifi, IosColors.Blue, "Wi-Fi", s.wifiEnabled, isDark) { v ->
                                state.updateSettings { it.copy(wifiEnabled = v, airplaneMode = false) }
                            }
                        }
                    }
                    if (s.wifiEnabled) {
                        item {
                            Text("MY NETWORKS", color = IosColors.textSecondary(isDark), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            val networks = listOf("Apple-5G-Home", "Cupertino-Guest", "Cafe-Fiber-6E", "iPhone Hotspot")
                            IosGroupedCard(isDark) {
                                networks.forEachIndexed { idx, net ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { state.updateSettings { it.copy(connectedWifiName = net) } }
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            if (net == s.connectedWifiName) Icons.Rounded.Check else Icons.Rounded.Wifi,
                                            null,
                                            tint = if (net == s.connectedWifiName) IosColors.Blue else IosColors.textSecondary(isDark),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Text(net, color = IosColors.textPrimary(isDark), fontSize = 16.sp, modifier = Modifier.weight(1f))
                                        Icon(Icons.Rounded.Lock, null, tint = IosColors.textSecondary(isDark), modifier = Modifier.size(16.dp))
                                    }
                                    if (idx < networks.lastIndex) IosDivider(isDark)
                                }
                            }
                        }
                    }
                }

                SettingsPage.BLUETOOTH -> {
                    item {
                        IosGroupedCard(isDark) {
                            SettingsToggleRow(Icons.Rounded.Bluetooth, IosColors.Blue, "Bluetooth", s.bluetoothEnabled, isDark) { v ->
                                state.updateSettings { it.copy(bluetoothEnabled = v) }
                            }
                        }
                    }
                    if (s.bluetoothEnabled) {
                        item {
                            val devices = listOf("AirPods Pro (2nd Gen)" to "Connected", "Apple Watch Ultra" to "Connected", "MacBook Pro" to "Not Connected")
                            IosGroupedCard(isDark) {
                                devices.forEachIndexed { idx, (dev, status) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(dev, color = IosColors.textPrimary(isDark), fontSize = 16.sp)
                                        Text(status, color = if (status == "Connected") IosColors.Blue else IosColors.textSecondary(isDark), fontSize = 14.sp)
                                    }
                                    if (idx < devices.lastIndex) IosDivider(isDark)
                                }
                            }
                        }
                    }
                }

                SettingsPage.DISPLAY -> {
                    item {
                        IosGroupedCard(isDark) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                AppearanceOption("Light", !s.isDarkMode, Color(0xFFF2F2F7), Color.Black) {
                                    state.updateSettings { it.copy(isDarkMode = false) }
                                }
                                AppearanceOption("Dark", s.isDarkMode, Color(0xFF1C1C1E), Color.White) {
                                    state.updateSettings { it.copy(isDarkMode = true) }
                                }
                            }
                        }
                    }
                    item {
                        IosGroupedCard(isDark) {
                            Column(Modifier.padding(16.dp)) {
                                Text("BRIGHTNESS", color = IosColors.textSecondary(isDark), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Slider(
                                    value = s.brightness,
                                    onValueChange = { v -> state.updateSettings { it.copy(brightness = v) } },
                                    valueRange = 0.25f..1f,
                                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = IosColors.Blue)
                                )
                            }
                            IosDivider(isDark)
                            SettingsToggleRow(Icons.Rounded.Nightlight, IosColors.Indigo, "Always-On Display", s.alwaysOnDisplay, isDark) { v ->
                                state.updateSettings { it.copy(alwaysOnDisplay = v) }
                            }
                        }
                    }
                }

                SettingsPage.WALLPAPER -> {
                    item {
                        Text("LIQUID GLASS WALLPAPERS", color = IosColors.textSecondary(isDark), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            WallpaperCatalog.presets.take(3).forEach { wp ->
                                WallpaperSwatch(wp.name, wp.colors, s.wallpaperId == wp.id, Modifier.weight(1f)) {
                                    state.updateSettings { it.copy(wallpaperId = wp.id) }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            WallpaperCatalog.presets.drop(3).forEach { wp ->
                                WallpaperSwatch(wp.name, wp.colors, s.wallpaperId == wp.id, Modifier.weight(1f)) {
                                    state.updateSettings { it.copy(wallpaperId = wp.id) }
                                }
                            }
                        }
                    }

                    item {
                        Text("LOCK SCREEN CLOCK STYLE", color = IosColors.textSecondary(isDark), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        IosGroupedCard(isDark) {
                            LockClockStyle.entries.forEachIndexed { idx, style ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { state.updateSettings { it.copy(lockClockStyle = style) } }
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(style.label, color = IosColors.textPrimary(isDark), fontSize = 16.sp)
                                    if (s.lockClockStyle == style) {
                                        Icon(Icons.Rounded.Check, null, tint = IosColors.Blue)
                                    }
                                }
                                if (idx < LockClockStyle.entries.lastIndex) IosDivider(isDark)
                            }
                        }
                    }
                }

                SettingsPage.FACE_ID -> {
                    item {
                        IosGroupedCard(isDark) {
                            SettingsToggleRow(Icons.Rounded.Face, IosColors.Green, "Face ID Unlock", s.faceIdEnabled, isDark) { v ->
                                state.updateSettings { it.copy(faceIdEnabled = v) }
                            }
                            IosDivider(isDark)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Passcode", color = IosColors.textPrimary(isDark), fontSize = 16.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("1234", "0000", "2626").forEach { pin ->
                                        Text(
                                            text = pin,
                                            color = if (s.passcode == pin) Color.White else IosColors.textSecondary(isDark),
                                            fontSize = 13.sp,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (s.passcode == pin) IosColors.Blue else IosColors.bgTertiary(isDark))
                                                .clickable {
                                                    state.updateSettings { it.copy(passcode = pin) }
                                                    state.showToast("Passcode set to $pin")
                                                }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsPage.BATTERY -> {
                    item {
                        IosGroupedCard(isDark) {
                            SettingsToggleRow(Icons.Rounded.BatterySaver, IosColors.Yellow, "Low Power Mode", s.lowPowerMode, isDark) { v ->
                                state.updateSettings { it.copy(lowPowerMode = v) }
                            }
                            IosDivider(isDark)
                            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Battery Health & Charging", color = IosColors.textPrimary(isDark), fontSize = 16.sp)
                                Text("99%", color = IosColors.Green, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                SettingsPage.ABOUT -> {
                    item {
                        IosGroupedCard(isDark) {
                            AboutRow("Name", "iPhone Experience Simulator", isDark)
                            IosDivider(isDark)
                            AboutRow("Simulated OS", "iOS 26 (Liquid Glass UI)", isDark)
                            IosDivider(isDark)
                            AboutRow("Platform", "Android Jetpack Compose", isDark)
                            IosDivider(isDark)
                            AboutRow("Storage", "18.4 GB of 256 GB Used", isDark)
                        }
                    }
                    item {
                        Text(
                            text = "Note: This app faithfully simulates the iOS user interface and workflows on Android without claiming to run the actual iOS operating system.",
                            color = IosColors.textSecondary(isDark),
                            fontSize = 13.sp
                        )
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(IosColors.Red.copy(alpha = 0.16f))
                                .clickable { state.resetAllData() }
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Reset Simulator Data", color = IosColors.Red, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    checked: Boolean,
    isDark: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(title, color = IosColors.textPrimary(isDark), fontSize = 16.sp, modifier = Modifier.weight(1f))
        IosToggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    value: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(title, color = IosColors.textPrimary(isDark), fontSize = 16.sp, modifier = Modifier.weight(1f))
        Text(value, color = IosColors.textSecondary(isDark), fontSize = 14.sp)
        Spacer(Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = IosColors.textSecondary(isDark))
    }
}

@Composable
private fun AppearanceOption(
    label: String,
    selected: Boolean,
    previewBg: Color,
    previewText: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(width = 78.dp, height = 110.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(previewBg)
                .border(2.dp, if (selected) IosColors.Blue else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("Aa", color = previewText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = if (selected) IosColors.Blue else Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun WallpaperSwatch(
    name: String,
    colors: List<Long>,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(colors.map { Color.fromHex(it) }))
                .border(2.5.dp, if (selected) IosColors.Blue else Color.Transparent, RoundedCornerShape(16.dp))
        )
        Spacer(Modifier.height(4.dp))
        Text(name, color = if (selected) IosColors.Blue else Color.Gray, fontSize = 11.sp, maxLines = 1)
    }
}

@Composable
private fun AboutRow(label: String, value: String, isDark: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = IosColors.textPrimary(isDark), fontSize = 15.sp)
        Text(value, color = IosColors.textSecondary(isDark), fontSize = 15.sp)
    }
}
