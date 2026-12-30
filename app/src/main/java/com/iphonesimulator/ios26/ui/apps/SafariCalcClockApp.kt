package com.iphonesimulator.ios26.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBackIos
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.AlarmItem
import com.iphonesimulator.ios26.data.SafariTab
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosColors
import com.iphonesimulator.ios26.ui.theme.IosToggle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

@Composable
fun SafariApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var showTabGrid by remember { mutableStateOf(false) }
    val activeTab = state.safariTabs.getOrElse(state.activeSafariTabIndex) {
        state.safariTabs.first()
    }
    var addressText by remember(activeTab.id, activeTab.url) { mutableStateOf(activeTab.url) }
    val bookmarks = remember {
        listOf(
            "Apple iOS 26" to "https://apple.com/ios-26",
            "Liquid Glass" to "https://developer.apple.com/design",
            "iPhone Guide" to "https://support.apple.com/iphone",
            "Tech Daily" to "https://news.ycombinator.com"
        )
    }

    fun navigateTo(urlOrQuery: String) {
        val clean = if (urlOrQuery.contains(".")) {
            if (urlOrQuery.startsWith("http")) urlOrQuery else "https://$urlOrQuery"
        } else {
            "https://search.apple.com/?q=${urlOrQuery.trim()}"
        }
        val idx = state.activeSafariTabIndex.coerceIn(0, state.safariTabs.lastIndex)
        state.safariTabs[idx] = state.safariTabs[idx].copy(
            url = clean,
            title = clean.removePrefix("https://").substringBefore("/")
        )
        addressText = clean
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IosColors.bgPrimary(isDark))
            .padding(top = 50.dp)
    ) {
        if (showTabGrid) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tabs (${state.safariTabs.size})", color = IosColors.textPrimary(isDark), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(
                        Icons.Rounded.Add,
                        "New Tab",
                        tint = IosColors.Blue,
                        modifier = Modifier.size(26.dp).clickable {
                            state.safariTabs.add(SafariTab(UUID.randomUUID().toString(), "Start Page", "about:start"))
                            state.activeSafariTabIndex = state.safariTabs.lastIndex
                            showTabGrid = false
                        }
                    )
                    Text(
                        "Done",
                        color = IosColors.Blue,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { showTabGrid = false }
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f).padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.safariTabs.size) { idx ->
                    val tab = state.safariTabs[idx]
                    Column(
                        modifier = Modifier
                            .height(180.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(IosColors.bgSecondary(isDark))
                            .clickable {
                                state.activeSafariTabIndex = idx
                                showTabGrid = false
                            }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tab.title, color = IosColors.textPrimary(isDark), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
                            if (state.safariTabs.size > 1) {
                                Icon(
                                    Icons.Rounded.Close,
                                    null,
                                    tint = IosColors.textSecondary(isDark),
                                    modifier = Modifier.size(18.dp).clickable {
                                        state.safariTabs.removeAt(idx)
                                        state.activeSafariTabIndex = state.activeSafariTabIndex.coerceAtMost(state.safariTabs.lastIndex)
                                    }
                                )
                            }
                        }
                        Text(tab.url, color = IosColors.textSecondary(isDark), fontSize = 11.sp, maxLines = 2)
                        Text("Tap to open", color = IosColors.Blue, fontSize = 11.sp)
                    }
                }
            }
            return
        }

        // Web Content Area
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (activeTab.url == "about:start") {
                Text("Favorites", color = IosColors.textPrimary(isDark), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    bookmarks.forEach { (title, url) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(IosColors.bgSecondary(isDark))
                                .clickable { navigateTo(url) }
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.Public, null, tint = IosColors.Blue, modifier = Modifier.size(26.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(title, color = IosColors.textPrimary(isDark), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            } else {
                // Simulated Rich Web Page
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0B132B), Color(0xFF1E3A8A), Color(0xFF0EA5E9))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(activeTab.url, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                        Text(
                            text = when {
                                "ios-26" in activeTab.url -> "iOS 26 • Liquid Glass"
                                "developer" in activeTab.url -> "Apple Design Resources"
                                "search" in activeTab.url -> "Search: ${activeTab.url.substringAfter("q=")}"
                                else -> activeTab.title
                            },
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Experience translucent surfaces, specular depth, Dynamic Island live activities, and fluid 60 FPS spring physics.",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 14.sp
                        )
                    }
                }

                Text("Quick Links", color = IosColors.textSecondary(isDark), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                IosGroupedCard(isDark) {
                    bookmarks.forEachIndexed { idx, (title, url) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navigateTo(url) }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(title, color = IosColors.textPrimary(isDark), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(url, color = IosColors.textSecondary(isDark), fontSize = 12.sp)
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, null, tint = IosColors.textSecondary(isDark), modifier = Modifier.size(14.dp))
                        }
                        if (idx < bookmarks.lastIndex) IosDivider(isDark)
                    }
                }
            }
        }

        // Bottom Safari Address + Toolbar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(IosColors.bgSecondary(isDark))
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .padding(bottom = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = addressText,
                    onValueChange = { addressText = it },
                    placeholder = { Text("Search or enter website") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { navigateTo(addressText) }) {
                    Icon(Icons.Rounded.ArrowCircleRight, "Go", tint = IosColors.Blue)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBackIos, "Back", tint = IosColors.Blue, modifier = Modifier.size(20.dp).clickable { navigateTo("about:start") })
                Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, "Forward", tint = IosColors.textSecondary(isDark), modifier = Modifier.size(20.dp))
                Icon(Icons.Rounded.IosShare, "Share", tint = IosColors.Blue, modifier = Modifier.size(22.dp).clickable { state.showToast("Page link copied") })
                Icon(Icons.Rounded.MenuBook, "Bookmarks", tint = IosColors.Blue, modifier = Modifier.size(22.dp).clickable { navigateTo("about:start") })
                Icon(Icons.Rounded.FilterNone, "Tabs", tint = IosColors.Blue, modifier = Modifier.size(22.dp).clickable { showTabGrid = true })
            }
        }
    }
}

@Composable
fun CalculatorApp(state: SimulatorState) {
    var display by remember { mutableStateOf("0") }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNext by remember { mutableStateOf(false) }
    var scientific by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<String>() }
    var showHistory by remember { mutableStateOf(false) }

    fun formatNum(v: Double): String {
        return if (v % 1.0 == 0.0 && v in -1e12..1e12) v.toLong().toString()
        else String.format(Locale.US, "%.6f", v).trimEnd('0').trimEnd('.')
    }

    fun evaluate(op: String, a: Double, b: Double): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun onTap(key: String) {
        state.playKeyClick()
        when (key) {
            "AC" -> {
                display = "0"; storedValue = null; pendingOp = null; resetOnNext = false
            }
            "⌫" -> {
                display = if (display.length <= 1) "0" else display.dropLast(1)
            }
            "+/-" -> {
                val v = display.toDoubleOrNull() ?: 0.0
                display = formatNum(-v)
            }
            "%" -> {
                val v = display.toDoubleOrNull() ?: 0.0
                display = formatNum(v / 100.0)
            }
            "sin", "cos", "tan", "√", "ln" -> {
                val v = display.toDoubleOrNull() ?: 0.0
                val res = when (key) {
                    "sin" -> sin(Math.toRadians(v))
                    "cos" -> cos(Math.toRadians(v))
                    "tan" -> tan(Math.toRadians(v))
                    "√" -> sqrt(v)
                    else -> ln(v)
                }
                display = if (res.isNaN()) "Error" else formatNum(res)
                resetOnNext = true
            }
            "+", "-", "×", "÷" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                if (storedValue != null && pendingOp != null && !resetOnNext) {
                    val res = evaluate(pendingOp!!, storedValue!!, cur)
                    storedValue = res
                    display = if (res.isNaN()) "Error" else formatNum(res)
                } else {
                    storedValue = cur
                }
                pendingOp = key
                resetOnNext = true
            }
            "=" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                if (storedValue != null && pendingOp != null) {
                    val res = evaluate(pendingOp!!, storedValue!!, cur)
                    val line = "${formatNum(storedValue!!)} $pendingOp ${formatNum(cur)} = ${if (res.isNaN()) "Error" else formatNum(res)}"
                    history.add(0, line)
                    display = if (res.isNaN()) "Error" else formatNum(res)
                    storedValue = null
                    pendingOp = null
                    resetOnNext = true
                }
            }
            "." -> {
                if (resetOnNext) {
                    display = "0."
                    resetOnNext = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                display = if (display == "0" || resetOnNext) {
                    resetOnNext = false
                    key
                } else {
                    (display + key).take(12)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(top = 54.dp, start = 14.dp, end = 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { showHistory = !showHistory }) {
                Icon(Icons.Rounded.History, "History", tint = Color.White)
            }
            Text(
                text = if (scientific) "Scientific" else "Basic",
                color = IosColors.Orange,
                fontSize = 14.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF2C2C2E))
                    .clickable { scientific = !scientific }
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        if (showHistory) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                items(history) { h ->
                    Text(h, color = Color.White.copy(alpha = 0.8f), fontSize = 18.sp, modifier = Modifier.padding(vertical = 6.dp))
                }
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        Text(
            text = display,
            color = Color.White,
            fontSize = if (display.length > 8) 46.sp else 66.sp,
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp)
        )

        if (scientific) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("sin", "cos", "tan", "√", "ln").forEach { fn ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2C2C2E))
                            .clickable { onTap(fn) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(fn, color = Color.White, fontSize = 15.sp)
                    }
                }
            }
        }

        val rows = listOf(
            listOf("⌫", "AC", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("+/-", "0", ".", "=")
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { key ->
                        val bg = when (key) {
                            "÷", "×", "-", "+", "=" -> if (pendingOp == key) Color.White else IosColors.Orange
                            "⌫", "AC", "%" -> Color(0xFFA5A5A5)
                            else -> Color(0xFF333333)
                        }
                        val fg = when (key) {
                            "⌫", "AC", "%" -> Color.Black
                            "÷", "×", "-", "+" -> if (pendingOp == key) IosColors.Orange else Color.White
                            else -> Color.White
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.12f)
                                .clip(CircleShape)
                                .background(bg)
                                .clickable { onTap(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(key, color = fg, fontSize = 26.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClockApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var tab by remember { mutableStateOf("World Clock") }
    var showAddAlarm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IosColors.bgPrimary(isDark))
    ) {
        IosAppHeader(
            title = tab,
            isDark = isDark,
            trailing = if (tab == "Alarms") {
                {
                    Icon(
                        Icons.Rounded.Add,
                        "Add Alarm",
                        tint = IosColors.Orange,
                        modifier = Modifier.size(28.dp).clickable { showAddAlarm = true }
                    )
                }
            } else null
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (tab) {
                "World Clock" -> {
                    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        items(state.worldClocks, key = { it.id }) { wc ->
                            val tz = TimeZone.getTimeZone("GMT${if (wc.offsetHoursFromUtc >= 0) "+" else ""}${wc.offsetHoursFromUtc}")
                            val sdf = SimpleDateFormat("h:mm a", Locale.getDefault()).apply { timeZone = tz }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Today • UTC${if (wc.offsetHoursFromUtc >= 0) "+" else ""}${wc.offsetHoursFromUtc}", color = IosColors.textSecondary(isDark), fontSize = 12.sp)
                                    Text(wc.city, color = IosColors.textPrimary(isDark), fontSize = 22.sp, fontWeight = FontWeight.Medium)
                                }
                                Text(sdf.format(Date(state.currentTimeMs)), color = IosColors.textPrimary(isDark), fontSize = 28.sp, fontWeight = FontWeight.Light)
                            }
                            IosDivider(isDark)
                        }
                    }
                }

                "Alarms" -> {
                    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        items(state.alarms, key = { it.id }) { alarm ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        String.format("%02d:%02d", alarm.hour, alarm.minute),
                                        color = if (alarm.enabled) IosColors.textPrimary(isDark) else IosColors.textSecondary(isDark),
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Light
                                    )
                                    Text("${alarm.label} • ${alarm.repeatDays}", color = IosColors.textSecondary(isDark), fontSize = 13.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    IosToggle(checked = alarm.enabled, onCheckedChange = { en ->
                                        val idx = state.alarms.indexOfFirst { it.id == alarm.id }
                                        if (idx != -1) {
                                            state.alarms[idx] = alarm.copy(enabled = en)
                                            state.saveAlarmsState()
                                        }
                                    })
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        null,
                                        tint = IosColors.Red,
                                        modifier = Modifier.size(20.dp).clickable {
                                            state.alarms.removeAll { it.id == alarm.id }
                                            state.saveAlarmsState()
                                        }
                                    )
                                }
                            }
                            IosDivider(isDark)
                        }
                    }
                }

                "Stopwatch" -> {
                    val ms = state.stopwatchElapsedMs
                    val mins = (ms / 60000) % 60
                    val secs = (ms / 1000) % 60
                    val centis = (ms / 10) % 100
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.height(24.dp))
                        Text(
                            text = String.format("%02d:%02d.%02d", mins, secs, centis),
                            color = IosColors.textPrimary(isDark),
                            fontSize = 58.sp,
                            fontWeight = FontWeight.Thin
                        )
                        Spacer(Modifier.height(24.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(IosColors.bgTertiary(isDark))
                                    .clickable {
                                        if (state.stopwatchRunning) state.stopwatchLaps.add(0, ms)
                                        else {
                                            state.stopwatchElapsedMs = 0L
                                            state.stopwatchLaps.clear()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (state.stopwatchRunning) "Lap" else "Reset", color = IosColors.textPrimary(isDark))
                            }
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(if (state.stopwatchRunning) IosColors.Red.copy(alpha = 0.25f) else IosColors.Green.copy(alpha = 0.25f))
                                    .clickable { state.stopwatchRunning = !state.stopwatchRunning },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (state.stopwatchRunning) "Stop" else "Start",
                                    color = if (state.stopwatchRunning) IosColors.Red else IosColors.Green,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                            items(state.stopwatchLaps.size) { idx ->
                                val lapMs = state.stopwatchLaps[idx]
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Lap ${state.stopwatchLaps.size - idx}", color = IosColors.textSecondary(isDark))
                                    Text(
                                        String.format("%02d:%02d.%02d", (lapMs / 60000) % 60, (lapMs / 1000) % 60, (lapMs / 10) % 100),
                                        color = IosColors.textPrimary(isDark)
                                    )
                                }
                                IosDivider(isDark)
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text(
                            text = String.format("%02d:%02d", state.timerRemainingSec / 60, state.timerRemainingSec % 60),
                            color = IosColors.Orange,
                            fontSize = 68.sp,
                            fontWeight = FontWeight.Thin
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(60 to "1m", 300 to "5m", 600 to "10m", 900 to "15m").forEach { (sec, lbl) ->
                                Text(
                                    lbl,
                                    color = Color.White,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(IosColors.bgTertiary(isDark))
                                        .clickable {
                                            state.timerRunning = false
                                            state.timerTotalSec = sec
                                            state.timerRemainingSec = sec
                                        }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(IosColors.bgTertiary(isDark))
                                    .clickable {
                                        state.timerRunning = false
                                        state.timerRemainingSec = state.timerTotalSec
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Cancel", color = IosColors.textPrimary(isDark))
                            }
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(if (state.timerRunning) IosColors.Orange.copy(alpha = 0.25f) else IosColors.Green.copy(alpha = 0.25f))
                                    .clickable { state.timerRunning = !state.timerRunning },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (state.timerRunning) "Pause" else "Start",
                                    color = if (state.timerRunning) IosColors.Orange else IosColors.Green,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(IosColors.bgSecondary(isDark))
                .padding(top = 10.dp, bottom = 26.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("World Clock", "Alarms", "Stopwatch", "Timer").forEach { t ->
                Text(
                    t,
                    color = if (tab == t) IosColors.Orange else IosColors.textSecondary(isDark),
                    fontSize = 12.sp,
                    fontWeight = if (tab == t) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.clickable { tab = t }
                )
            }
        }
    }

    if (showAddAlarm) {
        var label by remember { mutableStateOf("Alarm") }
        var hour by remember { mutableIntStateOf(7) }
        var min by remember { mutableIntStateOf(30) }
        AlertDialog(
            onDismissRequest = { showAddAlarm = false },
            title = { Text("Add Alarm") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label") })
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = { hour = (hour + 1) % 24 }) { Text("Hour: ${String.format("%02d", hour)}") }
                        Button(onClick = { min = (min + 5) % 60 }) { Text("Min: ${String.format("%02d", min)}") }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    state.alarms.add(AlarmItem(UUID.randomUUID().toString(), hour, min, label.ifBlank { "Alarm" }, true))
                    state.saveAlarmsState()
                    showAddAlarm = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddAlarm = false }) { Text("Cancel") } }
        )
    }
}
