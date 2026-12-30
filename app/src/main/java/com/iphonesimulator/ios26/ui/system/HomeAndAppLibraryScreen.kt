package com.iphonesimulator.ios26.ui.system

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.AppId
import com.iphonesimulator.ios26.data.fromHex
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosAppIcon
import com.iphonesimulator.ios26.ui.theme.IosColors
import com.iphonesimulator.ios26.ui.theme.LiquidGlassSurface
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(state: SimulatorState) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val unreadMessages = state.chatThreads.sumOf { it.unreadCount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 56.dp, bottom = 18.dp)
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount > 32f) {
                        state.showSpotlight = true
                    }
                }
            }
    ) {
        if (state.homeEditMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Edit Home Screen", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(
                    text = "Done",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f))
                        .clickable { state.homeEditMode = false }
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> HomePageOne(state, unreadMessages)
                1 -> HomePageTwo(state)
                else -> AppLibraryPage(state)
            }
        }

        // Page Dots + Search Pill (hidden on App Library page)
        if (pagerState.currentPage < 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { state.showSpotlight = true },
                    shape = CircleShape,
                    tintAlpha = 0.22f
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Search, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Text("Search", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Spacer(Modifier.width(12.dp))
                repeat(3) { idx ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(if (pagerState.currentPage == idx) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == idx) Color.White
                                else Color.White.copy(alpha = 0.35f)
                            )
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                    )
                }
            }

            // Persistent Dock
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(32.dp),
                tintAlpha = 0.28f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dockApps = listOf(AppId.PHONE, AppId.SAFARI, AppId.MESSAGES, AppId.MUSIC)
                    dockApps.forEach { app ->
                        IosAppIcon(
                            appId = app,
                            size = 58.dp,
                            badgeCount = if (app == AppId.MESSAGES) unreadMessages else 0,
                            jiggle = state.homeEditMode,
                            onClick = { state.openApp(app) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePageOne(state: SimulatorState, unreadMessages: Int) {
    val city = state.weatherCities[state.selectedWeatherCityIndex]
    val todayEvents = state.events.filter { it.dayOfMonth == 30 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Widgets Row: Weather + Calendar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Weather Widget
            LiquidGlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .height(148.dp)
                    .clickable { state.openApp(AppId.WEATHER) },
                shape = RoundedCornerShape(26.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xAA0A84FF), Color(0xAA1C2541))
                            )
                        )
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(city.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Icon(Icons.Rounded.WbSunny, null, tint = IosColors.Yellow, modifier = Modifier.size(18.dp))
                        }
                        Text("${city.tempC}°", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Light)
                        Column {
                            Text(city.condition, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text("H:${city.highC}°  L:${city.lowC}°", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                        }
                    }
                }
            }

            // Calendar Widget
            LiquidGlassSurface(
                modifier = Modifier
                    .weight(1f)
                    .height(148.dp)
                    .clickable { state.openApp(AppId.CALENDAR) },
                isDark = state.settings.isDarkMode,
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("WEDNESDAY", color = IosColors.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("30", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Light)
                    }
                    if (todayEvents.isEmpty()) {
                        Text("No more events today", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            todayEvents.take(2).forEach { ev ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(18.dp)
                                            .clip(CircleShape)
                                            .background(Color.fromHex(ev.colorHex))
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Column {
                                        Text(ev.title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(ev.startTime, color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // App Icons Grid (2 rows x 4 cols)
        val page1Apps = listOf(
            AppId.CAMERA, AppId.PHOTOS, AppId.CLOCK, AppId.NOTES,
            AppId.WEATHER, AppId.FILES, AppId.CALENDAR, AppId.APP_STORE
        )
        AppGridRows(page1Apps, state, unreadMessages)
    }
}

@Composable
private fun HomePageTwo(state: SimulatorState) {
    val track = state.musicTracks[state.currentTrackIndex]
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Music Wide Widget
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clickable { state.openApp(AppId.MUSIC) },
            shape = RoundedCornerShape(26.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(track.coverColors.map { Color.fromHex(it) })),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("NOW PLAYING", color = IosColors.Pink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(track.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text("${track.artist} • ${track.album}", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 1)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White, modifier = Modifier.size(24.dp).clickable { state.prevTrack() })
                        Icon(
                            if (state.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp).clickable { state.toggleMusic() }
                        )
                        Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(24.dp).clickable { state.nextTrack() })
                    }
                }
            }
        }

        val page2Apps = listOf(AppId.SETTINGS, AppId.CALCULATOR)
        AppGridRows(page2Apps, state, 0)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppGridRows(apps: List<AppId>, state: SimulatorState, unreadMessages: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        apps.chunked(4).forEach { rowApps ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                rowApps.forEach { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .combinedClickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { state.openApp(app) },
                                onLongClick = { state.homeEditMode = !state.homeEditMode }
                            )
                    ) {
                        IosAppIcon(
                            appId = app,
                            size = 60.dp,
                            badgeCount = if (app == AppId.MESSAGES) unreadMessages else 0,
                            jiggle = state.homeEditMode,
                            onClick = { state.openApp(app) }
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = app.title,
                            color = Color.White,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                repeat(4 - rowApps.size) {
                    Spacer(Modifier.width(72.dp))
                }
            }
        }
    }
}

@Composable
private fun AppLibraryPage(state: SimulatorState) {
    var query by remember { mutableStateOf("") }
    val grouped = remember { AppId.entries.groupBy { it.category } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "App Library",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("App Library", color = Color.White.copy(alpha = 0.6f)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.7f)) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.16f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.14f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.White.copy(alpha = 0.3f),
                unfocusedBorderColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        if (query.isNotBlank()) {
            val filtered = AppId.entries.filter { it.title.contains(query, ignoreCase = true) }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable { state.openApp(app) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IosAppIcon(appId = app, size = 44.dp, onClick = { state.openApp(app) })
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(app.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text(app.category, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(grouped.entries.toList()) { (category, apps) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f),
                            shape = RoundedCornerShape(26.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                apps.take(4).chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        pair.forEach { app ->
                                            IosAppIcon(appId = app, size = 54.dp, onClick = { state.openApp(app) })
                                        }
                                        if (pair.size == 1) Spacer(Modifier.size(54.dp))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = category,
                            color = Color.White,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SpotlightSearchOverlay(state: SimulatorState) {
    var query by remember { mutableStateOf("") }
    val matchingApps = AppId.entries.filter {
        query.isBlank() || it.title.contains(query, ignoreCase = true)
    }
    val matchingNotes = state.notes.filter {
        query.isNotBlank() && (it.title.contains(query, ignoreCase = true) || it.body.contains(query, ignoreCase = true))
    }
    val matchingContacts = state.contacts.filter {
        query.isNotBlank() && it.name.contains(query, ignoreCase = true)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { state.showSpotlight = false }
            .padding(top = 64.dp, start = 16.dp, end = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search Apps, Notes, Contacts, Web", color = Color.White.copy(alpha = 0.65f)) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color.White) },
                trailingIcon = {
                    Icon(
                        Icons.Rounded.Close,
                        null,
                        tint = Color.White,
                        modifier = Modifier.clickable { state.showSpotlight = false }
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.22f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.18f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color.White.copy(alpha = 0.4f),
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text(
                        text = if (query.isBlank()) "Siri Suggestions" else "Applications",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(matchingApps.take(6)) { app ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    state.showSpotlight = false
                                    state.openApp(app)
                                }
                            ) {
                                IosAppIcon(appId = app, size = 54.dp, onClick = {
                                    state.showSpotlight = false
                                    state.openApp(app)
                                })
                                Spacer(Modifier.height(4.dp))
                                Text(app.title, color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }

                if (matchingNotes.isNotEmpty()) {
                    item {
                        Text("Notes", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    items(matchingNotes) { note ->
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    state.showSpotlight = false
                                    state.openApp(AppId.NOTES)
                                },
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(note.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(note.body, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                }

                if (matchingContacts.isNotEmpty()) {
                    item {
                        Text("Contacts", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    items(matchingContacts) { c ->
                        LiquidGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    state.showSpotlight = false
                                    state.openApp(AppId.PHONE)
                                },
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Person, null, tint = IosColors.Blue)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(c.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text(c.phone, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppSwitcherScreen(state: SimulatorState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { state.goHome() }
            .padding(top = 64.dp, bottom = 36.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("App Switcher", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                if (state.recentApps.isNotEmpty()) {
                    Text(
                        text = "Close All",
                        color = IosColors.Red,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                state.recentApps.clear()
                                state.goHome()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (state.recentApps.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No Recent Apps", color = Color.White.copy(alpha = 0.7f), fontSize = 18.sp)
                }
            } else {
                LazyRow(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(state.recentApps, key = { it.name }) { app ->
                        LiquidGlassSurface(
                            modifier = Modifier
                                .width(235.dp)
                                .fillMaxHeight(0.82f)
                                .pointerInput(app) {
                                    detectVerticalDragGestures { _, dragAmount ->
                                        if (dragAmount < -30f) state.closeRecentApp(app)
                                    }
                                }
                                .clickable { state.openApp(app) },
                            shape = RoundedCornerShape(32.dp),
                            tintAlpha = 0.25f
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IosAppIcon(appId = app, size = 30.dp, onClick = { state.openApp(app) })
                                        Spacer(Modifier.width(8.dp))
                                        Text(app.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .clickable { state.closeRecentApp(app) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Close, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(vertical = 18.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(Color.White.copy(alpha = 0.08f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    IosAppIcon(appId = app, size = 84.dp, onClick = { state.openApp(app) })
                                }

                                Text(
                                    text = "Tap to resume • Swipe up to close",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeIndicatorBar(
    state: SimulatorState,
    lightContent: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 6.dp, top = 4.dp)
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -18f) {
                        state.goHome()
                    }
                }
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Subtle App Switcher quick pill on left of home bar when inside an app
        if (state.activeApp != null) {
            Icon(
                imageVector = Icons.Rounded.ViewCarousel,
                contentDescription = "App Switcher",
                tint = (if (lightContent) Color.White else Color.Black).copy(alpha = 0.45f),
                modifier = Modifier
                    .size(18.dp)
                    .clickable { state.openAppSwitcher() }
            )
            Spacer(Modifier.width(12.dp))
        }

        Box(
            modifier = Modifier
                .width(136.dp)
                .height(5.dp)
                .clip(CircleShape)
                .background((if (lightContent) Color.White else Color.Black).copy(alpha = 0.72f))
                .clickable { state.goHome() }
        )

        if (state.activeApp != null) {
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Lock",
                tint = (if (lightContent) Color.White else Color.Black).copy(alpha = 0.45f),
                modifier = Modifier
                    .size(16.dp)
                    .clickable { state.lockDevice(toAlwaysOn = false) }
            )
        }
    }
}
