package com.iphonesimulator.ios26.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.AppStoreApp
import com.iphonesimulator.ios26.data.CalendarEvent
import com.iphonesimulator.ios26.data.FileNode
import com.iphonesimulator.ios26.data.fromHex
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun FilesApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var currentFolderId by remember { mutableStateOf("root_icloud") }
    var viewingFile by remember { mutableStateOf<FileNode?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    if (viewingFile != null) {
        val file = viewingFile!!
        var content by remember(file.id) { mutableStateOf(file.content) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(IosColors.bgPrimary(isDark))
        ) {
            IosAppHeader(
                title = file.name,
                isDark = isDark,
                backLabel = "Files",
                onBack = { viewingFile = null },
                trailing = {
                    Text(
                        "Save",
                        color = IosColors.Blue,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable {
                            val idx = state.files.indexOfFirst { it.id == file.id }
                            if (idx != -1) {
                                state.files[idx] = state.files[idx].copy(content = content, modifiedLabel = "Just now")
                                state.saveFilesState()
                            }
                            state.showToast("File saved")
                            viewingFile = null
                        }
                    )
                }
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
        return
    }

    val currentFolderName = when (currentFolderId) {
        "root_icloud" -> "iCloud Drive"
        "root_iphone" -> "On My iPhone"
        else -> state.files.find { it.id == currentFolderId }?.name ?: "Folder"
    }
    val parentOfCurrent = state.files.find { it.id == currentFolderId }?.parentId

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IosColors.bgPrimary(isDark))
    ) {
        IosAppHeader(
            title = currentFolderName,
            isDark = isDark,
            backLabel = if (parentOfCurrent != null) "Back" else null,
            onBack = if (parentOfCurrent != null) ({ currentFolderId = parentOfCurrent }) else null,
            trailing = {
                Icon(
                    Icons.Rounded.CreateNewFolder,
                    "New",
                    tint = IosColors.Blue,
                    modifier = Modifier.size(26.dp).clickable { showCreateDialog = true }
                )
            }
        )

        // Location Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("root_icloud" to "iCloud Drive", "root_iphone" to "On My iPhone").forEach { (id, lbl) ->
                Text(
                    lbl,
                    color = if (currentFolderId == id) Color.White else IosColors.textSecondary(isDark),
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (currentFolderId == id) IosColors.Blue else IosColors.bgSecondary(isDark))
                        .clickable { currentFolderId = id }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        val itemsHere = state.files.filter { it.parentId == currentFolderId }
            .sortedByDescending { it.isFolder }

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp)
        ) {
            items(itemsHere, key = { it.id }) { node ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (node.isFolder) currentFolderId = node.id
                            else viewingFile = node
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (node.isFolder) Icons.Rounded.Folder else Icons.Rounded.Description,
                        null,
                        tint = if (node.isFolder) IosColors.Blue else IosColors.textSecondary(isDark),
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(node.name, color = IosColors.textPrimary(isDark), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text("${node.modifiedLabel} • ${node.sizeLabel}", color = IosColors.textSecondary(isDark), fontSize = 12.sp)
                    }
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        "Delete",
                        tint = IosColors.Red,
                        modifier = Modifier.size(20.dp).clickable {
                            state.files.removeAll { it.id == node.id }
                            state.saveFilesState()
                        }
                    )
                }
                IosDivider(isDark)
            }
        }
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        var isFolder by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create in $currentFolderName") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name (e.g. Memo.txt)") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isFolder, onCheckedChange = { isFolder = it })
                        Text("Create as Folder")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        state.files.add(
                            0,
                            FileNode(
                                id = UUID.randomUUID().toString(),
                                name = name.trim(),
                                isFolder = isFolder,
                                parentId = currentFolderId,
                                sizeLabel = if (isFolder) "0 items" else "1.0 KB",
                                modifiedLabel = "Just now",
                                content = if (isFolder) "" else "Created in iOS 26 Files"
                            )
                        )
                        state.saveFilesState()
                        showCreateDialog = false
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun CalendarApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var selectedDay by remember { mutableIntStateOf(30) }
    var showAddEvent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IosColors.bgPrimary(isDark))
    ) {
        IosAppHeader(
            title = "December 2026",
            isDark = isDark,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Today",
                        color = IosColors.Red,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { selectedDay = 30 }
                    )
                    Icon(
                        Icons.Rounded.Add,
                        "Add Event",
                        tint = IosColors.Red,
                        modifier = Modifier.size(26.dp).clickable { showAddEvent = true }
                    )
                }
            }
        )

        // Weekday headers
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                Text(d, color = IosColors.textSecondary(isDark), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Dec 2026 starts on Tuesday (offset 2)
        val cells = listOf(null, null) + (1..31).toList()
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(cells.size) { idx ->
                val day = cells[idx]
                if (day == null) {
                    Spacer(Modifier.size(36.dp))
                } else {
                    val hasEvent = state.events.any { it.dayOfMonth == day }
                    val isSel = day == selectedDay
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { selectedDay = day }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSel -> IosColors.Red
                                        day == 30 -> IosColors.Red.copy(alpha = 0.2f)
                                        else -> Color.Transparent
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.toString(),
                                color = if (isSel) Color.White else IosColors.textPrimary(isDark),
                                fontSize = 14.sp,
                                fontWeight = if (isSel || day == 30) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(if (hasEvent) IosColors.Blue else Color.Transparent)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = IosColors.separator(isDark))

        val dayEvents = state.events.filter { it.dayOfMonth == selectedDay }
        Text(
            text = "Events for Dec $selectedDay",
            color = IosColors.textSecondary(isDark),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (dayEvents.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No Events", color = IosColors.textSecondary(isDark), fontSize = 16.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(dayEvents, key = { it.id }) { ev ->
                    IosGroupedCard(isDark) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.fromHex(ev.colorHex))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(ev.title, color = IosColors.textPrimary(isDark), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                Text("${ev.startTime} - ${ev.endTime} • ${ev.location.ifBlank { "No location" }}", color = IosColors.textSecondary(isDark), fontSize = 12.sp)
                            }
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                null,
                                tint = IosColors.Red,
                                modifier = Modifier.size(20.dp).clickable {
                                    state.events.removeAll { it.id == ev.id }
                                    state.saveEventsState()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddEvent) {
        var title by remember { mutableStateOf("") }
        var start by remember { mutableStateOf("2:00 PM") }
        var loc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddEvent = false },
            title = { Text("New Event (Dec $selectedDay)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Title") })
                    OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start Time") })
                    OutlinedTextField(value = loc, onValueChange = { loc = it }, label = { Text("Location") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        state.events.add(
                            CalendarEvent(
                                id = UUID.randomUUID().toString(),
                                title = title.trim(),
                                dayOfMonth = selectedDay,
                                month = 12,
                                year = 2026,
                                startTime = start,
                                endTime = "3:00 PM",
                                location = loc
                            )
                        )
                        state.saveEventsState()
                        showAddEvent = false
                    }
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddEvent = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AppStoreApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var tab by remember { mutableStateOf("Today") }
    var search by remember { mutableStateOf("") }
    var selectedApp by remember { mutableStateOf<AppStoreApp?>(null) }
    val downloadingIds = remember { mutableStateMapOf<String, Boolean>() }
    val scope = rememberCoroutineScope()

    fun triggerDownload(app: AppStoreApp) {
        if (app.installed) {
            state.showToast("${app.name} launched (Simulated)")
            return
        }
        if (downloadingIds[app.id] == true) return
        scope.launch {
            downloadingIds[app.id] = true
            delay(1300L)
            downloadingIds[app.id] = false
            state.setAppInstalled(app.id, true)
            state.showToast("${app.name} installed")
        }
    }

    if (selectedApp != null) {
        val app = state.appStoreCatalog.find { it.id == selectedApp!!.id } ?: selectedApp!!
        val isDownloading = downloadingIds[app.id] == true
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(IosColors.bgPrimary(isDark))
        ) {
            IosAppHeader(
                title = app.name,
                isDark = isDark,
                backLabel = "App Store",
                onBack = { selectedApp = null }
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.fromHex(app.iconColorHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(app.name.take(2).uppercase(), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(app.name, color = IosColors.textPrimary(isDark), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(app.developer, color = IosColors.textSecondary(isDark), fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(IosColors.Blue)
                                .clickable { triggerDownload(app) }
                                .padding(horizontal = 22.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = when {
                                    isDownloading -> "Installing..."
                                    app.installed -> "OPEN"
                                    else -> "GET"
                                },
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                IosGroupedCard(isDark) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${app.rating} ★", color = IosColors.textPrimary(isDark), fontWeight = FontWeight.Bold)
                            Text(app.ratingCount, color = IosColors.textSecondary(isDark), fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(app.ageRating, color = IosColors.textPrimary(isDark), fontWeight = FontWeight.Bold)
                            Text("Age", color = IosColors.textSecondary(isDark), fontSize = 11.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(app.sizeLabel, color = IosColors.textPrimary(isDark), fontWeight = FontWeight.Bold)
                            Text("Size", color = IosColors.textSecondary(isDark), fontSize = 11.sp)
                        }
                    }
                }

                Text(app.description, color = IosColors.textPrimary(isDark), fontSize = 15.sp)
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IosColors.bgPrimary(isDark))
    ) {
        IosAppHeader(title = tab, isDark = isDark)

        if (tab == "Search") {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Games, Apps, Stories") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        val list = when (tab) {
            "Games" -> state.appStoreCatalog.filter { it.isGame }
            "Apps" -> state.appStoreCatalog.filter { !it.isGame }
            "Search" -> state.appStoreCatalog.filter {
                search.isBlank() || it.name.contains(search, true) || it.category.contains(search, true)
            }
            else -> state.appStoreCatalog
        }

        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 18.dp)
        ) {
            if (tab == "Today") {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF0A84FF), Color(0xFF5E5CE6))))
                            .clickable { selectedApp = state.appStoreCatalog.first() }
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("APP OF THE DAY", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Procreate Pocket", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Text("Design & illustrate with Liquid Glass precision.", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                        }
                    }
                }
            }

            items(list, key = { it.id }) { app ->
                val isDownloading = downloadingIds[app.id] == true
                IosGroupedCard(isDark) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedApp = app }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.fromHex(app.iconColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(app.name.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(app.name, color = IosColors.textPrimary(isDark), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text("${app.category} • ${app.rating}★", color = IosColors.textSecondary(isDark), fontSize = 12.sp)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(IosColors.bgTertiary(isDark))
                                .clickable { triggerDownload(app) }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = when {
                                    isDownloading -> "..."
                                    app.installed -> "OPEN"
                                    else -> "GET"
                                },
                                color = IosColors.Blue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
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
            listOf("Today", "Games", "Apps", "Search").forEach { t ->
                Text(
                    t,
                    color = if (tab == t) IosColors.Blue else IosColors.textSecondary(isDark),
                    fontSize = 12.sp,
                    fontWeight = if (tab == t) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.clickable { tab = t }
                )
            }
        }
    }
}
