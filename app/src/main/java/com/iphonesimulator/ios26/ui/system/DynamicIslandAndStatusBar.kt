package com.iphonesimulator.ios26.ui.system

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.iphonesimulator.ios26.data.ScreenMode
import com.iphonesimulator.ios26.data.fromHex
import com.iphonesimulator.ios26.state.FaceIdPhase
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatusBarWithDynamicIsland(
    state: SimulatorState,
    lightContent: Boolean,
    modifier: Modifier = Modifier
) {
    val textColor = if (lightContent) Color.White else Color.Black
    val timeStr = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(state.currentTimeMs))

    val hasLiveActivity = state.activeCallName != null ||
        state.isMusicPlaying ||
        state.timerRunning ||
        state.settings.screenRecording ||
        state.faceIdPhase != FaceIdPhase.IDLE

    val islandWidth by animateDpAsState(
        targetValue = when {
            state.dynamicIslandExpanded -> 340.dp
            state.faceIdPhase != FaceIdPhase.IDLE -> 150.dp
            hasLiveActivity -> 196.dp
            else -> 122.dp
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "island_width"
    )

    val islandHeight by animateDpAsState(
        targetValue = when {
            state.dynamicIslandExpanded -> 148.dp
            state.faceIdPhase != FaceIdPhase.IDLE -> 44.dp
            else -> 34.dp
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "island_height"
    )

    val islandRadius by animateDpAsState(
        targetValue = if (state.dynamicIslandExpanded) 36.dp else 22.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "island_radius"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        // Left & Right Status Bar zones (invisible swipe-down targets too)
        if (!state.dynamicIslandExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Time + Focus (Swipe/Tap -> Notification Center)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(state.screenMode) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount > 14f && state.screenMode != ScreenMode.ALWAYS_ON_DISPLAY) {
                                    state.showNotificationCenter = true
                                }
                            }
                        }
                        .clickable {
                            if (state.screenMode != ScreenMode.ALWAYS_ON_DISPLAY) {
                                state.showNotificationCenter = !state.showNotificationCenter
                                state.showControlCenter = false
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timeStr,
                        color = textColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (state.settings.focusMode != FocusMode.NONE) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = "Focus",
                            tint = IosColors.Indigo,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Spacer(Modifier.width(islandWidth + 8.dp))

                // Right: Signal, Wi-Fi/5G, Battery (Swipe/Tap -> Control Center)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(state.screenMode) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount > 14f && state.screenMode != ScreenMode.ALWAYS_ON_DISPLAY) {
                                    state.showControlCenter = true
                                }
                            }
                        }
                        .clickable {
                            if (state.screenMode != ScreenMode.ALWAYS_ON_DISPLAY) {
                                state.showControlCenter = !state.showControlCenter
                                state.showNotificationCenter = false
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    if (state.settings.airplaneMode) {
                        Icon(
                            imageVector = Icons.Rounded.AirplanemodeActive,
                            contentDescription = "Airplane Mode",
                            tint = IosColors.Orange,
                            modifier = Modifier.size(15.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.SignalCellularAlt,
                            contentDescription = "Signal",
                            tint = if (state.settings.cellularEnabled) textColor else textColor.copy(alpha = 0.35f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        if (state.settings.wifiEnabled) {
                            Icon(
                                imageVector = Icons.Rounded.Wifi,
                                contentDescription = "Wi-Fi",
                                tint = textColor,
                                modifier = Modifier.size(14.dp)
                            )
                        } else if (state.settings.cellularEnabled) {
                            Text(
                                text = "5G",
                                color = textColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(5.dp))
                    // Battery Pill
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(12.dp)
                            .border(1.dp, textColor.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                            .padding(1.5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.84f)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (state.settings.lowPowerMode) IosColors.Yellow else IosColors.Green)
                        )
                    }
                }
            }
        }

        // Dynamic Island Pill
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .width(islandWidth)
                .height(islandHeight)
                .shadow(14.dp, RoundedCornerShape(islandRadius))
                .clip(RoundedCornerShape(islandRadius))
                .background(Color.Black)
                .border(
                    width = 0.8.dp,
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(islandRadius)
                )
                .clickable {
                    if (state.screenMode != ScreenMode.ALWAYS_ON_DISPLAY) {
                        state.dynamicIslandExpanded = !state.dynamicIslandExpanded
                    }
                }
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = Triple(
                    state.dynamicIslandExpanded,
                    state.faceIdPhase,
                    hasLiveActivity
                ),
                label = "island_content"
            ) { (expanded, facePhase, live) ->
                when {
                    facePhase != FaceIdPhase.IDLE -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = when (facePhase) {
                                    FaceIdPhase.SCANNING -> Icons.Rounded.Face
                                    FaceIdPhase.SUCCESS -> Icons.Rounded.CheckCircle
                                    else -> Icons.Rounded.Error
                                },
                                contentDescription = "Face ID",
                                tint = if (facePhase == FaceIdPhase.SUCCESS) IosColors.Green else IosColors.Blue,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = when (facePhase) {
                                    FaceIdPhase.SCANNING -> "Face ID"
                                    FaceIdPhase.SUCCESS -> "Unlocked"
                                    else -> "Try Again"
                                },
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    expanded -> ExpandedDynamicIsland(state)

                    live -> CompactLiveIsland(state)

                    else -> {
                        // Idle camera dot
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF101828))
                                    .border(1.dp, Color(0xFF1E3A8A), CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactLiveIsland(state: SimulatorState) {
    val inf = rememberInfiniteTransition(label = "eq")
    val barScale by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq_bar"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when {
            state.activeCallName != null -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Call, null, tint = IosColors.Green, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = state.activeCallName ?: "",
                        color = Color.White,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 88.dp)
                    )
                }
                Text(
                    text = String.format("%d:%02d", state.activeCallSeconds / 60, state.activeCallSeconds % 60),
                    color = IosColors.Green,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            state.isMusicPlaying -> {
                val track = state.musicTracks[state.currentTrackIndex]
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.linearGradient(track.coverColors.map { Color.fromHex(it) }))
                )
                Text(
                    text = track.title,
                    color = Color.White,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(0.8f, 1.0f, 0.6f).forEach { h ->
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height((12 * h * barScale).dp.coerceAtLeast(4.dp))
                                .clip(CircleShape)
                                .background(IosColors.Pink)
                        )
                    }
                }
            }

            state.timerRunning -> {
                Icon(Icons.Rounded.Timer, null, tint = IosColors.Orange, modifier = Modifier.size(16.dp))
                Text(
                    text = String.format("%02d:%02d", state.timerRemainingSec / 60, state.timerRemainingSec % 60),
                    color = IosColors.Orange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            else -> {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(IosColors.Red)
                )
                Text("REC", color = IosColors.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ExpandedDynamicIsland(state: SimulatorState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        when {
            state.activeCallName != null -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = state.activeCallName ?: "Call",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = String.format("%d:%02d • Mobile", state.activeCallSeconds / 60, state.activeCallSeconds % 60),
                            color = IosColors.Green,
                            fontSize = 12.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IslandRoundButton(
                            icon = if (state.activeCallMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            bg = if (state.activeCallMuted) Color.White else Color.White.copy(alpha = 0.2f),
                            tint = if (state.activeCallMuted) Color.Black else Color.White
                        ) { state.activeCallMuted = !state.activeCallMuted }
                        IslandRoundButton(
                            icon = Icons.Rounded.CallEnd,
                            bg = IosColors.Red,
                            tint = Color.White
                        ) {
                            state.endCall()
                            state.dynamicIslandExpanded = false
                        }
                    }
                }
            }

            state.timerRunning -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, null, tint = IosColors.Orange, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Timer", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                            Text(
                                text = String.format("%02d:%02d", state.timerRemainingSec / 60, state.timerRemainingSec % 60),
                                color = IosColors.Orange,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Light
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IslandRoundButton(
                            icon = if (state.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            bg = IosColors.Orange.copy(alpha = 0.25f),
                            tint = IosColors.Orange
                        ) { state.timerRunning = !state.timerRunning }
                        IslandRoundButton(
                            icon = Icons.Rounded.Close,
                            bg = Color.White.copy(alpha = 0.18f),
                            tint = Color.White
                        ) {
                            state.timerRunning = false
                            state.timerRemainingSec = state.timerTotalSec
                            state.dynamicIslandExpanded = false
                        }
                    }
                }
            }

            else -> {
                val track = state.musicTracks[state.currentTrackIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            state.openApp(AppId.MUSIC)
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(track.coverColors.map { Color.fromHex(it) })),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(track.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(track.artist, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp, maxLines = 1)
                    }
                    Icon(
                        imageVector = if (state.isMusicPlaying) Icons.Rounded.Equalizer else Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = IosColors.Pink,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Bottom Controls Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.SkipPrevious,
                null,
                tint = Color.White,
                modifier = Modifier
                    .size(26.dp)
                    .clickable { state.prevTrack() }
            )
            Icon(
                if (state.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                null,
                tint = Color.White,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { state.toggleMusic() }
            )
            Icon(
                Icons.Rounded.SkipNext,
                null,
                tint = Color.White,
                modifier = Modifier
                    .size(26.dp)
                    .clickable { state.nextTrack() }
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .clickable {
                        state.dynamicIslandExpanded = false
                        state.openAppSwitcher()
                    }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Switcher", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .clickable {
                        state.dynamicIslandExpanded = false
                        state.lockDevice(toAlwaysOn = false)
                    }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Lock", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun IslandRoundButton(
    icon: ImageVector,
    bg: Color,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
    }
}
