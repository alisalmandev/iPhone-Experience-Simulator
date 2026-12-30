package com.iphonesimulator.ios26.data

import androidx.compose.ui.graphics.Color

enum class AppId(
    val title: String,
    val category: String
) {
    SETTINGS("Settings", "Utilities"),
    CAMERA("Camera", "Creativity"),
    PHOTOS("Photos", "Creativity"),
    MESSAGES("Messages", "Social"),
    PHONE("Phone", "Social"),
    SAFARI("Safari", "Information & Reading"),
    CALCULATOR("Calculator", "Utilities"),
    CLOCK("Clock", "Utilities"),
    NOTES("Notes", "Productivity & Finance"),
    WEATHER("Weather", "Information & Reading"),
    MUSIC("Music", "Entertainment"),
    FILES("Files", "Productivity & Finance"),
    CALENDAR("Calendar", "Productivity & Finance"),
    APP_STORE("App Store", "Entertainment")
}

enum class ScreenMode {
    ALWAYS_ON_DISPLAY,
    LOCK_SCREEN,
    HOME_SCREEN,
    APP_OPEN,
    APP_SWITCHER
}

enum class FocusMode(val label: String) {
    NONE("Off"),
    DO_NOT_DISTURB("Do Not Disturb"),
    PERSONAL("Personal"),
    WORK("Work"),
    SLEEP("Sleep")
}

enum class LockClockStyle(val label: String) {
    LIQUID_GLASS("Liquid Glass"),
    CLASSIC_ROUND("Classic"),
    EDITORIAL_SERIF("Editorial"),
    BOLD_MODERN("Modern")
}

data class WallpaperPreset(
    val id: String,
    val name: String,
    val colors: List<Long>,
    val accentHex: Long,
    val isDarkFriendly: Boolean = true
)

data class OsSettings(
    val isDarkMode: Boolean = true,
    val brightness: Float = 0.88f,
    val volume: Float = 0.65f,
    val wifiEnabled: Boolean = true,
    val connectedWifiName: String = "Apple-5G-Home",
    val bluetoothEnabled: Boolean = true,
    val cellularEnabled: Boolean = true,
    val airplaneMode: Boolean = false,
    val airdropEnabled: Boolean = true,
    val hotspotEnabled: Boolean = false,
    val orientationLocked: Boolean = false,
    val lowPowerMode: Boolean = false,
    val alwaysOnDisplay: Boolean = true,
    val faceIdEnabled: Boolean = true,
    val passcode: String = "1234",
    val focusMode: FocusMode = FocusMode.NONE,
    val flashlightOn: Boolean = false,
    val screenRecording: Boolean = false,
    val wallpaperId: String = "liquid_iridescent",
    val lockClockStyle: LockClockStyle = LockClockStyle.LIQUID_GLASS,
    val lockClockColorHex: Long = 0xFFFFFFFF,
    val useCustomIosKeyboard: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val textScale: Float = 1.0f
)

data class IosNotification(
    val id: String,
    val appId: AppId,
    val title: String,
    val body: String,
    val timeLabel: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class ChecklistRow(
    val id: String,
    val text: String,
    val checked: Boolean
)

data class NoteItem(
    val id: String,
    val title: String,
    val body: String,
    val folder: String = "Notes",
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
    val checklist: List<ChecklistRow> = emptyList(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromMe: Boolean,
    val timestampLabel: String,
    val isSms: Boolean = false,
    val reaction: String? = null
)

data class ChatThread(
    val id: String,
    val contactName: String,
    val phoneNumber: String,
    val avatarColorHex: Long,
    val unreadCount: Int = 0,
    val isIMessage: Boolean = true,
    val messages: List<ChatMessage>
)

data class ContactItem(
    val id: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val company: String = "",
    val isFavorite: Boolean = false,
    val avatarColorHex: Long = 0xFF0A84FF
)

data class CallRecord(
    val id: String,
    val name: String,
    val number: String,
    val type: String, // "Outgoing", "Incoming", "Missed"
    val timeLabel: String,
    val durationLabel: String = "2m 14s"
)

data class PhotoItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val album: String = "Recents",
    val dateLabel: String = "Today",
    val gradientColors: List<Long>,
    val sceneType: String, // "sunset", "ocean", "mountain", "neon", "portrait", "camera_shot"
    val isFavorite: Boolean = false,
    val brightnessAdj: Float = 0f,
    val contrastAdj: Float = 1f,
    val filterName: String = "Original"
)

data class WeatherCity(
    val id: String,
    val name: String,
    val country: String,
    val tempC: Int,
    val highC: Int,
    val lowC: Int,
    val condition: String, // "Clear", "Partly Cloudy", "Rain", "Sunny", "Windy"
    val humidity: Int,
    val windKmh: Int,
    val uvIndex: Int,
    val aqi: Int,
    val sunrise: String,
    val sunset: String,
    val isCurrentLocation: Boolean = false
)

data class AlarmItem(
    val id: String,
    val hour: Int,
    val minute: Int,
    val label: String,
    val enabled: Boolean,
    val repeatDays: String = "Every day"
)

data class WorldClockCity(
    val id: String,
    val city: String,
    val offsetHoursFromUtc: Int
)

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSec: Int,
    val coverColors: List<Long>,
    val genre: String,
    val lyrics: List<String>
)

data class FileNode(
    val id: String,
    val name: String,
    val isFolder: Boolean,
    val parentId: String, // "root_icloud", "root_iphone", or folder id
    val sizeLabel: String,
    val modifiedLabel: String,
    val content: String = "",
    val isFavorite: Boolean = false,
    val tagColorHex: Long? = null
)

data class CalendarEvent(
    val id: String,
    val title: String,
    val dayOfMonth: Int,
    val month: Int, // 1..12
    val year: Int,
    val startTime: String,
    val endTime: String,
    val location: String = "",
    val colorHex: Long = 0xFF0A84FF
)

data class AppStoreApp(
    val id: String,
    val name: String,
    val developer: String,
    val category: String,
    val rating: Float,
    val ratingCount: String,
    val ageRating: String,
    val sizeLabel: String,
    val description: String,
    val iconColorHex: Long,
    val isGame: Boolean = false,
    val installed: Boolean = false
)

data class SafariTab(
    val id: String,
    val title: String,
    val url: String,
    val isPrivate: Boolean = false
)

object WallpaperCatalog {
    val presets = listOf(
        WallpaperPreset(
            id = "liquid_iridescent",
            name = "iOS 26 Liquid Glass",
            colors = listOf(0xFF0B132B, 0xFF1C2541, 0xFF3A86FF, 0xFF72EFDD),
            accentHex = 0xFF56CFE1
        ),
        WallpaperPreset(
            id = "midnight_aurora",
            name = "Midnight Aurora",
            colors = listOf(0xFF050816, 0xFF1B1464, 0xFF6F1E51, 0xFF00D2D3),
            accentHex = 0xFF00D2D3
        ),
        WallpaperPreset(
            id = "solar_flare",
            name = "Solar Glass",
            colors = listOf(0xFF1A0B2E, 0xFF7B2CBF, 0xFFFF6D00, 0xFFFFB703),
            accentHex = 0xFFFF9E00
        ),
        WallpaperPreset(
            id = "ocean_depth",
            name = "Pacific Depth",
            colors = listOf(0xFF03045E, 0xFF0077B6, 0xFF00B4D8, 0xFF90E0EF),
            accentHex = 0xFF00B4D8
        ),
        WallpaperPreset(
            id = "desert_dunes",
            name = "Titanium Sand",
            colors = listOf(0xFF1F1D1A, 0xFF5C4B3B, 0xFFA68A64, 0xFFE6CCB2),
            accentHex = 0xFFDDB892
        ),
        WallpaperPreset(
            id = "emerald_prism",
            name = "Emerald Prism",
            colors = listOf(0xFF081C15, 0xFF1B4332, 0xFF2D6A4F, 0xFF52B788),
            accentHex = 0xFF52B788
        )
    )

    fun byId(id: String): WallpaperPreset = presets.find { it.id == id } ?: presets.first()
}

fun Color.Companion.fromHex(hex: Long): Color = Color(hex.toInt())
