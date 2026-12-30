package com.iphonesimulator.ios26

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.AppId
import com.iphonesimulator.ios26.data.ScreenMode
import com.iphonesimulator.ios26.data.WallpaperCatalog
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.apps.*
import com.iphonesimulator.ios26.ui.system.*
import com.iphonesimulator.ios26.ui.theme.LiquidGlassSurface
import com.iphonesimulator.ios26.ui.theme.WallpaperBackground

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val state = remember { SimulatorState(context.applicationContext, scope) }
            val isDark = state.settings.isDarkMode

            MaterialTheme(
                colorScheme = if (isDark) darkColorScheme() else lightColorScheme()
            ) {
                IPhoneSimulatorRoot(state)
            }
        }
    }
}

@Composable
private fun IPhoneSimulatorRoot(state: SimulatorState) {
    // Handle Android Back button gracefully inside the simulator
    BackHandler(enabled = true) {
        when {
            state.iosKeyboardVisible -> state.dismissIosKeyboard()
            state.showControlCenter -> state.showControlCenter = false
            state.showNotificationCenter -> state.showNotificationCenter = false
            state.showSpotlight -> state.showSpotlight = false
            state.dynamicIslandExpanded -> state.dynamicIslandExpanded = false
            state.screenMode == ScreenMode.APP_SWITCHER -> state.goHome()
            state.screenMode == ScreenMode.APP_OPEN -> state.goHome()
            state.screenMode == ScreenMode.HOME_SCREEN -> state.lockDevice(toAlwaysOn = true)
            state.screenMode == ScreenMode.LOCK_SCREEN -> state.screenMode = ScreenMode.ALWAYS_ON_DISPLAY
            else -> {}
        }
    }

    val wallpaper = WallpaperCatalog.byId(state.settings.wallpaperId)
    val dimOverlay = (1f - state.settings.brightness).coerceIn(0f, 0.72f)

    val lightStatusBarContent = when {
        state.showControlCenter || state.showNotificationCenter || state.showSpotlight -> true
        state.screenMode != ScreenMode.APP_OPEN -> true
        state.activeApp in listOf(AppId.CAMERA, AppId.CALCULATOR, AppId.WEATHER) -> true
        else -> state.settings.isDarkMode
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Wallpaper Layer
        WallpaperBackground(
            preset = wallpaper,
            dimFactor = if (state.screenMode == ScreenMode.ALWAYS_ON_DISPLAY) 0.55f else 0f,
            animateOrbs = state.screenMode != ScreenMode.ALWAYS_ON_DISPLAY
        )

        // Main Screen Mode Layer with iOS Spring Transitions
        AnimatedContent(
            targetState = Pair(state.screenMode, state.activeApp),
            transitionSpec = {
                (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    scaleIn(initialScale = 0.94f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                    .togetherWith(
                        fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
                            scaleOut(targetScale = 0.96f)
                    )
            },
            label = "os_screen"
        ) { (mode, app) ->
            when (mode) {
                ScreenMode.ALWAYS_ON_DISPLAY -> AlwaysOnDisplayScreen(state)
                ScreenMode.LOCK_SCREEN -> LockScreen(state)
                ScreenMode.HOME_SCREEN -> HomeScreen(state)
                ScreenMode.APP_SWITCHER -> AppSwitcherScreen(state)
                ScreenMode.APP_OPEN -> {
                    when (app) {
                        AppId.SETTINGS -> SettingsApp(state)
                        AppId.CAMERA -> CameraApp(state)
                        AppId.PHOTOS -> PhotosApp(state)
                        AppId.MESSAGES -> MessagesApp(state)
                        AppId.PHONE -> PhoneApp(state)
                        AppId.SAFARI -> SafariApp(state)
                        AppId.CALCULATOR -> CalculatorApp(state)
                        AppId.CLOCK -> ClockApp(state)
                        AppId.NOTES -> NotesApp(state)
                        AppId.WEATHER -> WeatherApp(state)
                        AppId.MUSIC -> MusicApp(state)
                        AppId.FILES -> FilesApp(state)
                        AppId.CALENDAR -> CalendarApp(state)
                        AppId.APP_STORE -> AppStoreApp(state)
                        null -> HomeScreen(state)
                    }
                }
            }
        }

        // Control Center Overlay
        AnimatedVisibility(
            visible = state.showControlCenter,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 }
        ) {
            ControlCenterOverlay(state)
        }

        // Notification Center Overlay
        AnimatedVisibility(
            visible = state.showNotificationCenter,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 }
        ) {
            NotificationCenterOverlay(state)
        }

        // Spotlight Search Overlay
        AnimatedVisibility(
            visible = state.showSpotlight,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            SpotlightSearchOverlay(state)
        }

        // Status Bar + Dynamic Island (always on top except AOD dim)
        StatusBarWithDynamicIsland(
            state = state,
            lightContent = lightStatusBarContent,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Flashlight Active Indicator
        if (state.settings.flashlightOn) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 48.dp, end = 16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFD60A).copy(alpha = 0.9f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Flashlight ON", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Custom Native-Style iOS Keyboard Overlay
        AnimatedVisibility(
            visible = state.iosKeyboardVisible,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            IosKeyboardOverlay(state)
        }

        // Home Indicator Bar
        if (state.screenMode != ScreenMode.ALWAYS_ON_DISPLAY && !state.iosKeyboardVisible) {
            HomeIndicatorBar(
                state = state,
                lightContent = lightStatusBarContent,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // Toast Banner
        AnimatedVisibility(
            visible = state.bannerToast != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 52.dp)
        ) {
            LiquidGlassSurface(shape = CircleShape, tintAlpha = 0.45f) {
                Text(
                    text = state.bannerToast ?: "",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                )
            }
        }

        // Simulated Screen Brightness Dimmer
        if (dimOverlay > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimOverlay))
            )
        }
    }
}
