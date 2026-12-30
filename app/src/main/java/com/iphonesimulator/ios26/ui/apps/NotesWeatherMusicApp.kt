package com.iphonesimulator.ios26.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.ChecklistRow
import com.iphonesimulator.ios26.data.NoteItem
import com.iphonesimulator.ios26.data.fromHex
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosColors
import com.iphonesimulator.ios26.ui.theme.LiquidGlassSurface
import java.util.UUID

@Composable
fun NotesApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var editingNoteId by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }

    val activeNote = state.notes.find { it.id == editingNoteId }

    if (activeNote != null) {
        var title by remember(activeNote.id) { mutableStateOf(activeNote.title) }
        var body by remember(activeNote.id) { mutableStateOf(activeNote.body) }
        var newCheckItem by remember { mutableStateOf("") }

        fun saveCurrent() {
            val idx = state.notes.indexOfFirst { it.id == activeNote.id }
            if (idx != -1) {
                state.notes[idx] = state.notes[idx].copy(
                    title = title.ifBlank { "Untitled Note" },
                    body = body,
                    updatedAtMs = System.currentTimeMillis()
                )
                state.saveNotesState()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(IosColors.bgPrimary(isDark))
        ) {
            IosAppHeader(
                title = "Note",
                isDark = isDark,
                backLabel = "Notes",
                onBack = {
                    saveCurrent()
                    editingNoteId = null
                },
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (activeNote.isPinned) Icons.Rounded.PushPin else Icons.Rounded.OutlinedFlag,
                            "Pin",
                            tint = IosColors.Orange,
                            modifier = Modifier.size(22.dp).clickable {
                                val idx = state.notes.indexOfFirst { it.id == activeNote.id }
                                if (idx != -1) {
                                    state.notes[idx] = state.notes[idx].copy(isPinned = !activeNote.isPinned)
                                    state.saveNotesState()
                                }
                            }
                        )
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            "Delete",
                            tint = IosColors.Red,
                            modifier = Modifier.size(22.dp).clickable {
                                state.notes.removeAll { it.id == activeNote.id }
                                state.saveNotesState()
                                editingNoteId = null
                            }
                        )
                        Text(
                            "Done",
                            color = IosColors.Orange,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                saveCurrent()
                                editingNoteId = null
                            }
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Write your note...") },
                    minLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.settings.useCustomIosKeyboard) {
                    TextButton(onClick = {
                        state.openIosKeyboard(
                            initialText = body,
                            placeholder = "Note text",
                            onTextChange = { body = it },
                            onSubmit = { saveCurrent() }
                        )
                    }) {
                        Icon(Icons.Rounded.Keyboard, null, tint = IosColors.Orange)
                        Spacer(Modifier.width(6.dp))
                        Text("Type with iOS Keyboard", color = IosColors.Orange)
                    }
                }

                Text("Checklist", color = IosColors.textSecondary(isDark), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                activeNote.checklist.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val idx = state.notes.indexOfFirst { it.id == activeNote.id }
                                if (idx != -1) {
                                    val upd = state.notes[idx].checklist.map {
                                        if (it.id == row.id) it.copy(checked = !it.checked) else it
                                    }
                                    state.notes[idx] = state.notes[idx].copy(checklist = upd)
                                    state.saveNotesState()
                                }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (row.checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            null,
                            tint = if (row.checked) IosColors.Orange else IosColors.textSecondary(isDark)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            row.text,
                            color = IosColors.textPrimary(isDark),
                            textDecoration = if (row.checked) TextDecoration.LineThrough else TextDecoration.None
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newCheckItem,
                        onValueChange = { newCheckItem = it },
                        placeholder = { Text("Add checklist item") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (newCheckItem.isNotBlank()) {
                            val idx = state.notes.indexOfFirst { it.id == activeNote.id }
                            if (idx != -1) {
                                val upd = state.notes[idx].checklist + ChecklistRow(UUID.randomUUID().toString(), newCheckItem.trim(), false)
                                state.notes[idx] = state.notes[idx].copy(checklist = upd)
                                state.saveNotesState()
                                newCheckItem = ""
                            }
                        }
                    }) {
                        Icon(Icons.Rounded.AddCircle, null, tint = IosColors.Orange)
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IosColors.bgPrimary(isDark))
    ) {
        IosAppHeader(
            title = "Notes",
            isDark = isDark,
            trailing = {
                Icon(
                    Icons.Rounded.EditNote,
                    "New Note",
                    tint = IosColors.Orange,
                    modifier = Modifier.size(28.dp).clickable {
                        val n = NoteItem(UUID.randomUUID().toString(), "New Note", "")
                        state.notes.add(0, n)
                        state.saveNotesState()
                        editingNoteId = n.id
                    }
                )
            }
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search Notes") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        val filtered = state.notes
            .filter { search.isBlank() || it.title.contains(search, true) || it.body.contains(search, true) }
            .sortedByDescending { it.isPinned }

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
        ) {
            items(filtered, key = { it.id }) { note ->
                IosGroupedCard(isDark) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editingNoteId = note.id }
                            .padding(14.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(note.title, color = IosColors.textPrimary(isDark), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            if (note.isPinned) {
                                Icon(Icons.Rounded.PushPin, null, tint = IosColors.Orange, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            note.body.ifBlank { "${note.checklist.size} checklist items" },
                            color = IosColors.textSecondary(isDark),
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherApp(state: SimulatorState) {
    val city = state.weatherCities[state.selectedWeatherCityIndex]
    val skyColors = when (city.condition) {
        "Rain" -> listOf(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF475569))
        "Windy" -> listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF3B82F6))
        "Partly Cloudy" -> listOf(Color(0xFF1D4ED8), Color(0xFF3B82F6), Color(0xFF93C5FD))
        else -> listOf(Color(0xFF0284C7), Color(0xFF0EA5E9), Color(0xFF38BDF8))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(skyColors))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 56.dp, start = 16.dp, end = 16.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // City Selector Pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.weatherCities.size) { idx ->
                    val c = state.weatherCities[idx]
                    Text(
                        text = c.name,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (idx == state.selectedWeatherCityIndex) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (idx == state.selectedWeatherCityIndex) Color.White.copy(alpha = 0.28f)
                                else Color.White.copy(alpha = 0.12f)
                            )
                            .clickable { state.selectedWeatherCityIndex = idx }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Text(city.name, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Normal)
            Text("${city.tempC}°", color = Color.White, fontSize = 84.sp, fontWeight = FontWeight.Thin)
            Text(city.condition, color = Color.White.copy(alpha = 0.9f), fontSize = 18.sp)
            Text("H:${city.highC}°  L:${city.lowC}°", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)

            // Hourly Forecast
            LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), tintAlpha = 0.18f) {
                Column(Modifier.padding(14.dp)) {
                    Text("HOURLY FORECAST", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        val hours = listOf("Now", "4PM", "5PM", "6PM", "7PM", "8PM", "9PM", "10PM")
                        items(hours.size) { i ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(hours[i], color = Color.White, fontSize = 12.sp)
                                Icon(
                                    if (i > 3) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny,
                                    null,
                                    tint = if (i > 3) Color.White else IosColors.Yellow,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text("${city.tempC - (i / 2)}°", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // 10-Day Forecast
            LiquidGlassSurface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), tintAlpha = 0.18f) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("10-DAY FORECAST", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    val days = listOf("Today", "Thu", "Fri", "Sat", "Sun", "Mon", "Tue")
                    days.forEachIndexed { idx, d ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(d, color = Color.White, fontSize = 15.sp, modifier = Modifier.width(58.dp))
                            Icon(Icons.Rounded.WbSunny, null, tint = IosColors.Yellow, modifier = Modifier.size(18.dp))
                            Text("${city.lowC + (idx % 3)}°", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                            Box(
                                modifier = Modifier
                                    .width(96.dp)
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(IosColors.Teal, IosColors.Yellow, IosColors.Orange)))
                            )
                            Text("${city.highC - (idx % 2)}°", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Metrics Grid
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WeatherMetricCard("UV INDEX", "${city.uvIndex}", "Moderate", Modifier.weight(1f))
                WeatherMetricCard("HUMIDITY", "${city.humidity}%", "Dew point 11°", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                WeatherMetricCard("WIND", "${city.windKmh} km/h", "Breeze", Modifier.weight(1f))
                WeatherMetricCard("AIR QUALITY", "${city.aqi}", "Good", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun WeatherMetricCard(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    LiquidGlassSurface(modifier = modifier.height(106.dp), shape = RoundedCornerShape(22.dp), tintAlpha = 0.18f) {
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }
    }
}

@Composable
fun MusicApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var showFullPlayer by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }
    val track = state.musicTracks[state.currentTrackIndex]

    if (showFullPlayer) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(track.coverColors.map { Color.fromHex(it) } + Color(0xFF09090B)))
                .padding(top = 54.dp, start = 24.dp, end = 24.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Icon(Icons.Rounded.KeyboardArrowDown, "Minimize", tint = Color.White, modifier = Modifier.size(32.dp).clickable { showFullPlayer = false })
                Text("Now Playing", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Icon(
                    Icons.Rounded.Lyrics,
                    "Lyrics",
                    tint = if (showLyrics) IosColors.Yellow else Color.White,
                    modifier = Modifier.size(24.dp).clickable { showLyrics = !showLyrics }
                )
            }

            if (showLyrics) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(track.lyrics) { line ->
                        Text(line, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(250.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(track.coverColors.map { Color.fromHex(it) })),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MusicNote, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(88.dp))
                }
            }

            Column(Modifier.fillMaxWidth()) {
                Text(track.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("${track.artist} — ${track.album}", color = Color.White.copy(alpha = 0.75f), fontSize = 16.sp)
                Spacer(Modifier.height(10.dp))
                Slider(
                    value = state.musicProgressSec.toFloat(),
                    onValueChange = { state.musicProgressSec = it.toInt() },
                    valueRange = 0f..track.durationSec.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(String.format("%d:%02d", state.musicProgressSec / 60, state.musicProgressSec % 60), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    Text(String.format("%d:%02d", track.durationSec / 60, track.durationSec % 60), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Shuffle,
                    null,
                    tint = if (state.musicShuffle) IosColors.Pink else Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp).clickable { state.musicShuffle = !state.musicShuffle }
                )
                Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(42.dp).clickable { state.prevTrack() })
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { state.toggleMusic() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (state.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        null,
                        tint = Color.Black,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(42.dp).clickable { state.nextTrack() })
                Icon(
                    Icons.Rounded.Repeat,
                    null,
                    tint = if (state.musicRepeat) IosColors.Pink else Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp).clickable { state.musicRepeat = !state.musicRepeat }
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IosColors.bgPrimary(isDark))
    ) {
        IosAppHeader(title = "Music", isDark = isDark)

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                Text("Top Picks • Spatial Audio", color = IosColors.textSecondary(isDark), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            items(state.musicTracks.size) { idx ->
                val t = state.musicTracks[idx]
                val isCurrent = idx == state.currentTrackIndex
                IosGroupedCard(isDark) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                state.currentTrackIndex = idx
                                state.musicProgressSec = 0
                                state.isMusicPlaying = true
                                showFullPlayer = true
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(t.coverColors.map { Color.fromHex(it) })),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MusicNote, null, tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t.title, color = if (isCurrent) IosColors.Pink else IosColors.textPrimary(isDark), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text("${t.artist} • ${t.genre}", color = IosColors.textSecondary(isDark), fontSize = 13.sp)
                        }
                        Icon(
                            if (isCurrent && state.isMusicPlaying) Icons.Rounded.Equalizer else Icons.Rounded.PlayArrow,
                            null,
                            tint = IosColors.Pink
                        )
                    }
                }
            }
        }

        // Mini Player
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(IosColors.bgSecondary(isDark))
                .clickable { showFullPlayer = true }
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 26.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.linearGradient(track.coverColors.map { Color.fromHex(it) }))
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(track.title, color = IosColors.textPrimary(isDark), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(track.artist, color = IosColors.textSecondary(isDark), fontSize = 12.sp)
            }
            Icon(
                if (state.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                null,
                tint = IosColors.textPrimary(isDark),
                modifier = Modifier.size(28.dp).clickable { state.toggleMusic() }
            )
            Spacer(Modifier.width(12.dp))
            Icon(Icons.Rounded.SkipNext, null, tint = IosColors.textPrimary(isDark), modifier = Modifier.size(28.dp).clickable { state.nextTrack() })
        }
    }
}
