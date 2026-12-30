package com.iphonesimulator.ios26.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.AppId
import com.iphonesimulator.ios26.data.WallpaperPreset
import com.iphonesimulator.ios26.data.fromHex

object IosColors {
    val Blue = Color(0xFF0A84FF)
    val Green = Color(0xFF30D158)
    val Indigo = Color(0xFF5E5CE6)
    val Orange = Color(0xFFFF9F0A)
    val Pink = Color(0xFFFF375F)
    val Purple = Color(0xFFBF5AF2)
    val Red = Color(0xFFFF453A)
    val Teal = Color(0xFF64D2FF)
    val Yellow = Color(0xFFFFD60A)

    fun bgPrimary(isDark: Boolean) = if (isDark) Color(0xFF000000) else Color(0xFFF2F2F7)
    fun bgSecondary(isDark: Boolean) = if (isDark) Color(0xFF1C1C1E) else Color(0xFFFFFFFF)
    fun bgTertiary(isDark: Boolean) = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
    fun textPrimary(isDark: Boolean) = if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)
    fun textSecondary(isDark: Boolean) = if (isDark) Color(0xFFAEAEB2) else Color(0xFF6C6C70)
    fun separator(isDark: Boolean) = if (isDark) Color(0x33FFFFFF) else Color(0x22000000)
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    isDark: Boolean = true,
    shape: Shape = RoundedCornerShape(26.dp),
    tintAlpha: Float = if (isDark) 0.24f else 0.52f,
    elevation: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val baseColor = if (isDark) Color(0xFF161A26).copy(alpha = tintAlpha + 0.35f)
    else Color(0xFFFFFFFF).copy(alpha = tintAlpha + 0.24f)

    val borderBrush = remember(isDark) {
        Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.42f),
                    Color.White.copy(alpha = 0.10f),
                    Color.White.copy(alpha = 0.24f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.90f),
                    Color.White.copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.65f)
                )
            }
        )
    }

    val specularBrush = remember(isDark) {
        Brush.verticalGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.14f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.18f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.45f),
                    Color.White.copy(alpha = 0.10f),
                    Color.Black.copy(alpha = 0.04f)
                )
            }
        )
    }

    Box(
        modifier = modifier
            .shadow(elevation, shape, ambientColor = Color.Black.copy(alpha = 0.35f))
            .clip(shape)
            .background(baseColor)
            .background(specularBrush)
            .border(BorderStroke(1.dp, borderBrush), shape),
        content = content
    )
}

@Composable
fun WallpaperBackground(
    preset: WallpaperPreset,
    dimFactor: Float = 0f,
    animateOrbs: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = remember(preset.id) { preset.colors.map { Color.fromHex(it) } }
    val infiniteTransition = rememberInfiniteTransition(label = "wallpaper_orbs")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = colors,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
            )
            val shift = if (animateOrbs) drift else 0.5f
            // Specular Liquid Glass depth orbs
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.last().copy(alpha = 0.42f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * (0.25f + 0.25f * shift), size.height * 0.26f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * (0.25f + 0.25f * shift), size.height * 0.26f),
                radius = size.width * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors[1].copy(alpha = 0.50f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * (0.80f - 0.22f * shift), size.height * 0.74f),
                    radius = size.width * 0.80f
                ),
                center = Offset(size.width * (0.80f - 0.22f * shift), size.height * 0.74f),
                radius = size.width * 0.80f
            )
            if (dimFactor > 0f) {
                drawRect(Color.Black.copy(alpha = dimFactor.coerceIn(0f, 0.92f)))
            }
        }
    }
}

@Composable
fun IosToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) IosColors.Green else Color(0xFF787880).copy(alpha = 0.45f),
        animationSpec = tween(220),
        label = "toggle_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 2.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "toggle_thumb"
    )

    Box(
        modifier = modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(26.dp)
                .shadow(3.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

fun appIconVisuals(appId: AppId): Triple<List<Color>, ImageVector, Color> = when (appId) {
    AppId.SETTINGS -> Triple(listOf(Color(0xFF8E8E93), Color(0xFF48484A)), Icons.Rounded.Settings, Color.White)
    AppId.CAMERA -> Triple(listOf(Color(0xFF636366), Color(0xFF2C2C2E)), Icons.Rounded.PhotoCamera, Color.White)
    AppId.PHOTOS -> Triple(listOf(Color(0xFFFF9F0A), Color(0xFFFF375F), Color(0xFF5E5CE6)), Icons.Rounded.PhotoLibrary, Color.White)
    AppId.MESSAGES -> Triple(listOf(Color(0xFF34C759), Color(0xFF248A3D)), Icons.Rounded.ChatBubble, Color.White)
    AppId.PHONE -> Triple(listOf(Color(0xFF30D158), Color(0xFF1E8E3E)), Icons.Rounded.Call, Color.White)
    AppId.SAFARI -> Triple(listOf(Color(0xFF0A84FF), Color(0xFF64D2FF)), Icons.Rounded.Explore, Color.White)
    AppId.CALCULATOR -> Triple(listOf(Color(0xFF2C2C2E), Color(0xFF1C1C1E)), Icons.Rounded.Calculate, IosColors.Orange)
    AppId.CLOCK -> Triple(listOf(Color(0xFF1C1C1E), Color(0xFF000000)), Icons.Rounded.Schedule, Color.White)
    AppId.NOTES -> Triple(listOf(Color(0xFFFFD60A), Color(0xFFFF9F0A)), Icons.Rounded.EditNote, Color(0xFF1C1C1E))
    AppId.WEATHER -> Triple(listOf(Color(0xFF0A84FF), Color(0xFF5AC8FA)), Icons.Rounded.WbSunny, Color(0xFFFFD60A))
    AppId.MUSIC -> Triple(listOf(Color(0xFFFF375F), Color(0xFFFF2D55)), Icons.Rounded.MusicNote, Color.White)
    AppId.FILES -> Triple(listOf(Color(0xFF007AFF), Color(0xFF5AC8FA)), Icons.Rounded.Folder, Color.White)
    AppId.CALENDAR -> Triple(listOf(Color(0xFFFFFFFF), Color(0xFFF2F2F7)), Icons.Rounded.CalendarToday, IosColors.Red)
    AppId.APP_STORE -> Triple(listOf(Color(0xFF0A84FF), Color(0xFF0051D5)), Icons.Rounded.Storefront, Color.White)
}

@Composable
fun IosAppIcon(
    appId: AppId,
    size: Dp = 60.dp,
    badgeCount: Int = 0,
    jiggle: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (gradColors, icon, iconTint) = remember(appId) { appIconVisuals(appId) }
    val shape = RoundedCornerShape(size * 0.24f)

    val jiggleTransition = rememberInfiniteTransition(label = "jiggle")
    val angle by jiggleTransition.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(140, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jiggle_angle"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationZ = if (jiggle) angle else 0f
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.TopEnd
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(6.dp, shape, ambientColor = Color.Black.copy(alpha = 0.4f))
                .clip(shape)
                .background(Brush.linearGradient(gradColors))
                .border(
                    width = 0.8.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.12f))
                    ),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Top Liquid Glass sheen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)
                        )
                    )
            )

            if (appId == AppId.CALENDAR) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "WED",
                        color = IosColors.Red,
                        fontSize = (size.value * 0.18f).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "30",
                        color = Color(0xFF1C1C1E),
                        fontSize = (size.value * 0.42f).sp,
                        fontWeight = FontWeight.Light,
                        lineHeight = (size.value * 0.42f).sp
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = appId.title,
                    tint = iconTint,
                    modifier = Modifier.size(size * 0.56f)
                )
            }
        }

        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .offset(x = 4.dp, y = (-4).dp)
                    .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                    .clip(CircleShape)
                    .background(IosColors.Red)
                    .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
