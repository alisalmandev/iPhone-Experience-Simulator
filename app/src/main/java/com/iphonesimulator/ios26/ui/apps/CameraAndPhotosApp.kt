package com.iphonesimulator.ios26.ui.apps

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.AppId
import com.iphonesimulator.ios26.data.PhotoItem
import com.iphonesimulator.ios26.data.fromHex
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun CameraApp(state: SimulatorState) {
    val scope = rememberCoroutineScope()
    var zoom by remember { mutableFloatStateOf(1f) }
    var mode by remember { mutableStateOf("PHOTO") }
    var flashMode by remember { mutableStateOf("Auto") }
    var timerSec by remember { mutableIntStateOf(0) }
    var countdown by remember { mutableIntStateOf(0) }
    var isFrontCamera by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var showShutterFlash by remember { mutableStateOf(false) }
    var activeFilter by remember { mutableStateOf("Original") }
    var showFilters by remember { mutableStateOf(false) }

    val animZoom by animateFloatAsState(zoom, tween(250), label = "cam_zoom")

    val sceneColors = if (isFrontCamera) {
        listOf(0xFF1F2937, 0xFF4B5563, 0xFF93C5FD)
    } else {
        when (activeFilter) {
            "Vivid" -> listOf(0xFFFF453A, 0xFFFF9F0A, 0xFF0A84FF)
            "Dramatic" -> listOf(0xFF090D16, 0xFF374151, 0xFF6366F1)
            "Mono" -> listOf(0xFF111111, 0xFF555555, 0xFFCCCCCC)
            else -> listOf(0xFF0B132B, 0xFF3A86FF, 0xFFFFBE0B)
        }
    }

    fun capturePhoto() {
        scope.launch {
            if (timerSec > 0) {
                for (i in timerSec downTo 1) {
                    countdown = i
                    delay(1000L)
                }
                countdown = 0
            }
            showShutterFlash = true
            state.playChime()
            val newPhoto = PhotoItem(
                id = UUID.randomUUID().toString(),
                title = if (isFrontCamera) "Selfie ${state.photos.size + 1}" else "Camera ${zoom}x Shot",
                subtitle = "$mode • $activeFilter • ${zoom}x",
                album = "Recents",
                dateLabel = "Just now",
                gradientColors = sceneColors,
                sceneType = if (isFrontCamera) "portrait" else "sunset",
                filterName = activeFilter
            )
            state.addPhoto(newPhoto)
            delay(140L)
            showShutterFlash = false
            state.showToast("Saved to Photos")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(top = 50.dp, bottom = 22.dp)
    ) {
        // Top Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable {
                        flashMode = when (flashMode) {
                            "Auto" -> "On"
                            "On" -> "Off"
                            else -> "Auto"
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (flashMode == "Off") Icons.Rounded.FlashOff else Icons.Rounded.FlashOn,
                    null,
                    tint = if (flashMode == "On") IosColors.Yellow else Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(flashMode, color = Color.White, fontSize = 12.sp)
            }

            Text(
                text = if (timerSec == 0) "Timer Off" else "${timerSec}s",
                color = if (timerSec > 0) IosColors.Yellow else Color.White,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable {
                        timerSec = when (timerSec) {
                            0 -> 3
                            3 -> 10
                            else -> 0
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )

            Icon(
                Icons.Rounded.AutoAwesome,
                "Filters",
                tint = if (showFilters) IosColors.Yellow else Color.White,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { showFilters = !showFilters }
            )
        }

        // Viewfinder
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            SimulatedSceneCanvas(
                colors = sceneColors,
                sceneType = if (isFrontCamera) "portrait" else "sunset",
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = animZoom
                        scaleY = animZoom
                    }
            )

            // Rule of thirds subtle grid
            Canvas(Modifier.fillMaxSize()) {
                val c = Color.White.copy(alpha = 0.18f)
                drawLine(c, Offset(size.width / 3f, 0f), Offset(size.width / 3f, size.height), 1f)
                drawLine(c, Offset(size.width * 2f / 3f, 0f), Offset(size.width * 2f / 3f, size.height), 1f)
                drawLine(c, Offset(0f, size.height / 3f), Offset(size.width, size.height / 3f), 1f)
                drawLine(c, Offset(0f, size.height * 2f / 3f), Offset(size.width, size.height * 2f / 3f), 1f)
            }

            if (countdown > 0) {
                Text("$countdown", color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Bold)
            }

            if (showShutterFlash) {
                Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.85f)))
            }

            // Zoom pills at bottom of viewfinder
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.52f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0.5f, 1f, 2f, 5f).forEach { z ->
                    val label = if (z == 0.5f) ".5" else "${z.toInt()}x"
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (zoom == z) Color.White.copy(alpha = 0.25f) else Color.Transparent)
                            .clickable { zoom = z },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = if (zoom == z) IosColors.Yellow else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (showFilters) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Original", "Vivid", "Dramatic", "Mono").forEach { f ->
                    Text(
                        text = f,
                        color = if (activeFilter == f) IosColors.Yellow else Color.White,
                        fontSize = 13.sp,
                        fontWeight = if (activeFilter == f) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable { activeFilter = f }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Mode Strip
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 20.dp)
        ) {
            items(listOf("SLO-MO", "VIDEO", "PHOTO", "PORTRAIT", "PANO")) { m ->
                Text(
                    text = m,
                    color = if (mode == m) IosColors.Yellow else Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    fontWeight = if (mode == m) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.clickable {
                        mode = m
                        isRecording = false
                    }
                )
            }
        }

        // Shutter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Last Photo Thumbnail -> Opens Photos
            val latest = state.photos.firstOrNull()
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable { state.openApp(AppId.PHOTOS) }
            ) {
                if (latest != null) {
                    SimulatedSceneCanvas(latest.gradientColors, latest.sceneType, Modifier.fillMaxSize())
                }
            }

            // Shutter Button
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .border(4.dp, Color.White, CircleShape)
                    .padding(6.dp)
                    .clip(if (isRecording) RoundedCornerShape(10.dp) else CircleShape)
                    .background(if (mode == "VIDEO" || mode == "SLO-MO") IosColors.Red else Color.White)
                    .clickable {
                        if (mode == "VIDEO" || mode == "SLO-MO") {
                            isRecording = !isRecording
                            if (!isRecording) state.showToast("Video clip saved to Photos")
                        } else {
                            capturePhoto()
                        }
                    }
            )

            // Flip Camera
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .clickable { isFrontCamera = !isFrontCamera },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Cameraswitch, "Flip", tint = Color.White, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
fun SimulatedSceneCanvas(
    colors: List<Long>,
    sceneType: String,
    modifier: Modifier = Modifier,
    brightnessAdj: Float = 0f
) {
    val parsed = colors.map { Color.fromHex(it) }
    Canvas(modifier = modifier) {
        drawRect(Brush.linearGradient(parsed))
        when (sceneType) {
            "sunset" -> {
                drawCircle(
                    color = Color(0xFFFFD166).copy(alpha = 0.85f),
                    radius = size.minDimension * 0.18f,
                    center = Offset(size.width * 0.5f, size.height * 0.42f)
                )
            }
            "mountain" -> {
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = size.minDimension * 0.25f,
                    center = Offset(size.width * 0.3f, size.height * 0.3f)
                )
            }
            "portrait" -> {
                drawCircle(
                    color = Color.White.copy(alpha = 0.28f),
                    radius = size.minDimension * 0.16f,
                    center = Offset(size.width * 0.5f, size.height * 0.38f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.20f),
                    radius = size.minDimension * 0.28f,
                    center = Offset(size.width * 0.5f, size.height * 0.82f)
                )
            }
        }
        if (brightnessAdj != 0f) {
            drawRect(
                if (brightnessAdj > 0f) Color.White.copy(alpha = brightnessAdj.coerceIn(0f, 0.5f))
                else Color.Black.copy(alpha = (-brightnessAdj).coerceIn(0f, 0.6f))
            )
        }
    }
}

@Composable
fun PhotosApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var tab by remember { mutableStateOf("Library") }
    var search by remember { mutableStateOf("") }
    var selectedPhoto by remember { mutableStateOf<PhotoItem?>(null) }
    var editing by remember { mutableStateOf(false) }

    if (selectedPhoto != null) {
        val photo = state.photos.find { it.id == selectedPhoto!!.id } ?: selectedPhoto!!
        var zoomed by remember { mutableStateOf(false) }
        var editBright by remember(photo.id) { mutableFloatStateOf(photo.brightnessAdj) }
        var editFilter by remember(photo.id) { mutableStateOf(photo.filterName) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(top = 50.dp, bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editing) "Cancel" else "Back",
                    color = IosColors.Blue,
                    fontSize = 16.sp,
                    modifier = Modifier.clickable {
                        if (editing) editing = false else selectedPhoto = null
                    }
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(photo.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(photo.subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }
                Text(
                    text = if (editing) "Done" else "Edit",
                    color = IosColors.Blue,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable {
                        if (editing) {
                            val updated = photo.copy(brightnessAdj = editBright, filterName = editFilter)
                            state.updatePhoto(updated)
                            selectedPhoto = updated
                            editing = false
                        } else {
                            editing = true
                        }
                    }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = { zoomed = !zoomed })
                    }
            ) {
                val displayColors = when (editFilter) {
                    "Noir" -> listOf(0xFF111111, 0xFF444444, 0xFFBBBBBB)
                    "Warm" -> listOf(0xFF5C2B29, 0xFFE76F51, 0xFFF4A261)
                    else -> photo.gradientColors
                }
                SimulatedSceneCanvas(
                    colors = displayColors,
                    sceneType = photo.sceneType,
                    brightnessAdj = editBright,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val s = if (zoomed) 1.75f else 1f
                            scaleX = s
                            scaleY = s
                        }
                )
            }

            if (editing) {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text("Brightness", color = Color.White, fontSize = 12.sp)
                    Slider(
                        value = editBright,
                        onValueChange = { editBright = it },
                        valueRange = -0.4f..0.4f
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("Original", "Warm", "Noir").forEach { f ->
                            Text(
                                f,
                                color = if (editFilter == f) IosColors.Yellow else Color.White,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .clickable { editFilter = f }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        Icons.Rounded.IosShare,
                        "Share",
                        tint = IosColors.Blue,
                        modifier = Modifier.size(26.dp).clickable { state.showToast("Share Sheet opened") }
                    )
                    Icon(
                        if (photo.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        "Favorite",
                        tint = if (photo.isFavorite) IosColors.Red else IosColors.Blue,
                        modifier = Modifier.size(26.dp).clickable {
                            val upd = photo.copy(isFavorite = !photo.isFavorite)
                            state.updatePhoto(upd)
                            selectedPhoto = upd
                        }
                    )
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        "Delete",
                        tint = IosColors.Red,
                        modifier = Modifier.size(26.dp).clickable {
                            state.deletePhoto(photo.id)
                            selectedPhoto = null
                        }
                    )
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
            title = tab,
            isDark = isDark,
            trailing = {
                Text(
                    "+ Camera",
                    color = IosColors.Blue,
                    fontSize = 15.sp,
                    modifier = Modifier.clickable { state.openApp(AppId.CAMERA) }
                )
            }
        )

        if (tab == "Search") {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search Photos, Places, Filters") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        val visiblePhotos = when (tab) {
            "Favorites" -> state.photos.filter { it.isFavorite }
            "Search" -> state.photos.filter {
                search.isBlank() || it.title.contains(search, true) || it.subtitle.contains(search, true)
            }
            else -> state.photos
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            items(visiblePhotos, key = { it.id }) { p ->
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clickable { selectedPhoto = p }
                ) {
                    SimulatedSceneCanvas(p.gradientColors, p.sceneType, Modifier.fillMaxSize(), p.brightnessAdj)
                    if (p.isFavorite) {
                        Icon(
                            Icons.Rounded.Favorite,
                            null,
                            tint = Color.White,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .size(14.dp)
                        )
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
            listOf("Library", "Favorites", "Search").forEach { t ->
                Text(
                    t,
                    color = if (tab == t) IosColors.Blue else IosColors.textSecondary(isDark),
                    fontSize = 13.sp,
                    fontWeight = if (tab == t) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.clickable { tab = t }
                )
            }
        }
    }
}
