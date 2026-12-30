package com.iphonesimulator.ios26.state

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.iphonesimulator.ios26.data.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class FaceIdPhase {
    IDLE,
    SCANNING,
    SUCCESS,
    FAILED
}

class SimulatorState(
    context: Context,
    private val scope: CoroutineScope
) {
    private val persistence = PersistenceManager(context)

    // Core OS Navigation
    var screenMode by mutableStateOf(ScreenMode.LOCK_SCREEN)
    var activeApp by mutableStateOf<AppId?>(null)
    val recentApps = mutableStateListOf<AppId>()

    // Overlays
    var showControlCenter by mutableStateOf(false)
    var showNotificationCenter by mutableStateOf(false)
    var showSpotlight by mutableStateOf(false)
    var dynamicIslandExpanded by mutableStateOf(false)
    var homeEditMode by mutableStateOf(false)

    // Face ID & Lock Screen
    var faceIdPhase by mutableStateOf(FaceIdPhase.IDLE)
    var showPasscodePad by mutableStateOf(false)

    // Settings (persisted)
    var settings by mutableStateOf(persistence.loadSettings())
        private set

    // Live Clock
    var currentTimeMs by mutableLongStateOf(System.currentTimeMillis())

    // Notifications
    val notifications = mutableStateListOf<IosNotification>().apply {
        addAll(DefaultData.notifications)
    }

    // Active Call State (Phone app + Dynamic Island)
    var activeCallName by mutableStateOf<String?>(null)
    var activeCallNumber by mutableStateOf<String?>(null)
    var activeCallSeconds by mutableIntStateOf(0)
    var activeCallMuted by mutableStateOf(false)
    var activeCallSpeaker by mutableStateOf(false)

    // Music State (Music app + Dynamic Island + Control Center)
    val musicTracks = DefaultData.musicTracks
    var currentTrackIndex by mutableIntStateOf(0)
    var isMusicPlaying by mutableStateOf(false)
    var musicProgressSec by mutableIntStateOf(38)
    var musicShuffle by mutableStateOf(false)
    var musicRepeat by mutableStateOf(false)

    // Clock: Timer & Stopwatch & Alarms & World Clocks
    var timerTotalSec by mutableIntStateOf(300)
    var timerRemainingSec by mutableIntStateOf(300)
    var timerRunning by mutableStateOf(false)
    var stopwatchRunning by mutableStateOf(false)
    var stopwatchElapsedMs by mutableLongStateOf(0L)
    val stopwatchLaps = mutableStateListOf<Long>()
    val alarms = mutableStateListOf<AlarmItem>().apply {
        addAll(persistence.loadAlarms() ?: DefaultData.alarms)
    }
    val worldClocks = mutableStateListOf<WorldClockCity>().apply {
        addAll(DefaultData.worldClocks)
    }

    // Notes
    val notes = mutableStateListOf<NoteItem>().apply {
        addAll(persistence.loadNotes() ?: DefaultData.notes)
    }

    // Messages
    val chatThreads = mutableStateListOf<ChatThread>().apply {
        addAll(persistence.loadThreads() ?: DefaultData.threads)
    }

    // Phone: Contacts & Call Records
    val contacts = mutableStateListOf<ContactItem>().apply {
        addAll(persistence.loadContacts() ?: DefaultData.contacts)
    }
    val callRecords = mutableStateListOf<CallRecord>().apply {
        addAll(persistence.loadCallRecords() ?: DefaultData.callRecords)
    }

    // Photos
    val photos = mutableStateListOf<PhotoItem>().apply {
        addAll(persistence.loadPhotos() ?: DefaultData.photos)
    }

    // Weather
    val weatherCities = mutableStateListOf<WeatherCity>().apply {
        addAll(DefaultData.weatherCities)
    }
    var selectedWeatherCityIndex by mutableIntStateOf(0)

    // Files
    val files = mutableStateListOf<FileNode>().apply {
        addAll(persistence.loadFiles() ?: DefaultData.files)
    }

    // Calendar
    val events = mutableStateListOf<CalendarEvent>().apply {
        addAll(persistence.loadEvents() ?: DefaultData.events)
    }

    // App Store
    val appStoreCatalog = mutableStateListOf<AppStoreApp>().apply {
        val installed = persistence.loadInstalledAppIds()
        addAll(DefaultData.appStoreCatalog.map { it.copy(installed = installed.contains(it.id)) })
    }

    // Safari Tabs & Bookmarks
    val safariTabs = mutableStateListOf(
        SafariTab("tab1", "Apple (iOS 26 Preview)", "https://apple.com/ios-26"),
        SafariTab("tab2", "Liquid Glass Guide", "https://developer.apple.com/design")
    )
    var activeSafariTabIndex by mutableIntStateOf(0)

    // Custom iOS Keyboard Bridge
    var iosKeyboardVisible by mutableStateOf(false)
    var iosKeyboardText by mutableStateOf("")
    var iosKeyboardPlaceholder by mutableStateOf("")
    private var iosKeyboardOnTextChange: ((String) -> Unit)? = null
    private var iosKeyboardOnSubmit: (() -> Unit)? = null

    // Toast / Banner feedback
    var bannerToast by mutableStateOf<String?>(null)

    private var toneGenerator: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 35)
    }.getOrNull()

    init {
        startTickerLoops()
    }

    private fun startTickerLoops() {
        // 1-second OS ticker (clock, music, timer, active call)
        scope.launch {
            while (true) {
                delay(1000L)
                currentTimeMs = System.currentTimeMillis()
                if (isMusicPlaying) {
                    val track = musicTracks[currentTrackIndex]
                    if (musicProgressSec + 1 >= track.durationSec) {
                        nextTrack()
                    } else {
                        musicProgressSec++
                    }
                }
                if (timerRunning && timerRemainingSec > 0) {
                    timerRemainingSec--
                    if (timerRemainingSec == 0) {
                        timerRunning = false
                        playChime()
                        pushNotification(
                            AppId.CLOCK,
                            "Timer Done",
                            "Your countdown timer has finished."
                        )
                    }
                }
                if (activeCallName != null) {
                    activeCallSeconds++
                }
            }
        }

        // 50ms Stopwatch ticker when running
        scope.launch {
            var last = System.currentTimeMillis()
            while (true) {
                delay(50L)
                val now = System.currentTimeMillis()
                if (stopwatchRunning) {
                    stopwatchElapsedMs += (now - last)
                }
                last = now
            }
        }
    }

    fun playKeyClick() {
        if (!settings.hapticsEnabled) return
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 18) }
    }

    fun playDtmf(digit: Char) {
        val tone = when (digit) {
            '0' -> ToneGenerator.TONE_DTMF_0
            '1' -> ToneGenerator.TONE_DTMF_1
            '2' -> ToneGenerator.TONE_DTMF_2
            '3' -> ToneGenerator.TONE_DTMF_3
            '4' -> ToneGenerator.TONE_DTMF_4
            '5' -> ToneGenerator.TONE_DTMF_5
            '6' -> ToneGenerator.TONE_DTMF_6
            '7' -> ToneGenerator.TONE_DTMF_7
            '8' -> ToneGenerator.TONE_DTMF_8
            '9' -> ToneGenerator.TONE_DTMF_9
            '*' -> ToneGenerator.TONE_DTMF_S
            '#' -> ToneGenerator.TONE_DTMF_P
            else -> return
        }
        runCatching { toneGenerator?.startTone(tone, 90) }
    }

    fun playChime() {
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180) }
    }

    fun updateSettings(transform: (OsSettings) -> OsSettings) {
        settings = transform(settings)
        persistence.saveSettings(settings)
    }

    fun showToast(msg: String) {
        bannerToast = msg
        scope.launch {
            delay(2200L)
            if (bannerToast == msg) bannerToast = null
        }
    }

    // Lock / Unlock Flow
    fun triggerFaceIdUnlock() {
        if (!settings.faceIdEnabled) {
            showPasscodePad = true
            return
        }
        if (faceIdPhase == FaceIdPhase.SCANNING) return
        scope.launch {
            faceIdPhase = FaceIdPhase.SCANNING
            delay(550L)
            faceIdPhase = FaceIdPhase.SUCCESS
            playChime()
            delay(360L)
            faceIdPhase = FaceIdPhase.IDLE
            showPasscodePad = false
            screenMode = if (activeApp != null) ScreenMode.APP_OPEN else ScreenMode.HOME_SCREEN
        }
    }

    fun unlockWithPasscode(pin: String): Boolean {
        return if (pin == settings.passcode) {
            playChime()
            showPasscodePad = false
            faceIdPhase = FaceIdPhase.IDLE
            screenMode = if (activeApp != null) ScreenMode.APP_OPEN else ScreenMode.HOME_SCREEN
            true
        } else {
            false
        }
    }

    fun lockDevice(toAlwaysOn: Boolean = false) {
        showControlCenter = false
        showNotificationCenter = false
        showSpotlight = false
        dynamicIslandExpanded = false
        iosKeyboardVisible = false
        homeEditMode = false
        faceIdPhase = FaceIdPhase.IDLE
        showPasscodePad = false
        screenMode = if (toAlwaysOn && settings.alwaysOnDisplay) {
            ScreenMode.ALWAYS_ON_DISPLAY
        } else {
            ScreenMode.LOCK_SCREEN
        }
    }

    fun openApp(appId: AppId) {
        showControlCenter = false
        showNotificationCenter = false
        showSpotlight = false
        dynamicIslandExpanded = false
        homeEditMode = false
        iosKeyboardVisible = false
        activeApp = appId
        recentApps.remove(appId)
        recentApps.add(0, appId)
        screenMode = ScreenMode.APP_OPEN
    }

    fun goHome() {
        showControlCenter = false
        showNotificationCenter = false
        showSpotlight = false
        dynamicIslandExpanded = false
        iosKeyboardVisible = false
        if (homeEditMode) {
            homeEditMode = false
            return
        }
        activeApp = null
        screenMode = ScreenMode.HOME_SCREEN
    }

    fun openAppSwitcher() {
        showControlCenter = false
        showNotificationCenter = false
        showSpotlight = false
        dynamicIslandExpanded = false
        iosKeyboardVisible = false
        screenMode = ScreenMode.APP_SWITCHER
    }

    fun closeRecentApp(appId: AppId) {
        recentApps.remove(appId)
        if (activeApp == appId) {
            activeApp = null
        }
        if (recentApps.isEmpty() && screenMode == ScreenMode.APP_SWITCHER) {
            screenMode = ScreenMode.HOME_SCREEN
        }
    }

    // Notifications
    fun pushNotification(appId: AppId, title: String, body: String) {
        if (settings.focusMode == FocusMode.DO_NOT_DISTURB || settings.focusMode == FocusMode.SLEEP) return
        notifications.add(
            0,
            IosNotification(
                id = UUID.randomUUID().toString(),
                appId = appId,
                title = title,
                body = body,
                timeLabel = "now"
            )
        )
    }

    fun clearNotification(id: String) {
        notifications.removeAll { it.id == id }
    }

    fun clearAllNotifications() {
        notifications.clear()
    }

    // Music Controls
    fun toggleMusic() {
        isMusicPlaying = !isMusicPlaying
    }

    fun nextTrack() {
        currentTrackIndex = if (musicShuffle) {
            (musicTracks.indices).random()
        } else {
            (currentTrackIndex + 1) % musicTracks.size
        }
        musicProgressSec = 0
    }

    fun prevTrack() {
        if (musicProgressSec > 3) {
            musicProgressSec = 0
        } else {
            currentTrackIndex = (currentTrackIndex - 1 + musicTracks.size) % musicTracks.size
            musicProgressSec = 0
        }
    }

    // Phone Call Controls
    fun startCall(name: String, number: String) {
        activeCallName = name
        activeCallNumber = number
        activeCallSeconds = 0
        activeCallMuted = false
        activeCallSpeaker = false
        callRecords.add(
            0,
            CallRecord(
                id = UUID.randomUUID().toString(),
                name = name,
                number = number,
                type = "Outgoing",
                timeLabel = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date()),
                durationLabel = "Active"
            )
        )
        persistence.saveCallRecords(callRecords)
    }

    fun endCall() {
        val dur = activeCallSeconds
        if (callRecords.isNotEmpty() && callRecords[0].durationLabel == "Active") {
            callRecords[0] = callRecords[0].copy(
                durationLabel = "${dur / 60}m ${dur % 60}s"
            )
            persistence.saveCallRecords(callRecords)
        }
        activeCallName = null
        activeCallNumber = null
        activeCallSeconds = 0
    }

    // Notes persistence helpers
    fun saveNotesState() = persistence.saveNotes(notes)

    // Messages persistence helpers + simulated smart reply
    fun sendMessage(threadId: String, text: String) {
        val idx = chatThreads.indexOfFirst { it.id == threadId }
        if (idx == -1 || text.isBlank()) return
        val thread = chatThreads[idx]
        val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        val updated = thread.copy(
            unreadCount = 0,
            messages = thread.messages + ChatMessage(
                id = UUID.randomUUID().toString(),
                text = text.trim(),
                isFromMe = true,
                timestampLabel = timeStr,
                isSms = !thread.isIMessage
            )
        )
        chatThreads[idx] = updated
        persistence.saveThreads(chatThreads)

        // Simulated natural reply
        scope.launch {
            delay(1400L)
            val currentIdx = chatThreads.indexOfFirst { it.id == threadId }
            if (currentIdx != -1) {
                val t = chatThreads[currentIdx]
                val reply = generateSmartReply(text, t.contactName)
                val replyTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
                chatThreads[currentIdx] = t.copy(
                    messages = t.messages + ChatMessage(
                        id = UUID.randomUUID().toString(),
                        text = reply,
                        isFromMe = false,
                        timestampLabel = replyTime,
                        isSms = !t.isIMessage
                    )
                )
                persistence.saveThreads(chatThreads)
                if (activeApp != AppId.MESSAGES) {
                    pushNotification(AppId.MESSAGES, t.contactName, reply)
                }
            }
        }
    }

    private fun generateSmartReply(input: String, sender: String): String {
        val low = input.lowercase()
        return when {
            "hello" in low || "hi" in low || "hey" in low -> "Hey! Good to hear from you. How's iOS 26 feeling?"
            "?" in low -> "Definitely! Everything looks super crisp on Liquid Glass."
            "camera" in low || "photo" in low -> "Try the 2x portrait lens in Camera — it saves right to Photos!"
            "music" in low -> "Check out 'Liquid Horizon' in Music, it syncs with Dynamic Island too."
            else -> "Got it! Sounds great 👍 ($sender)"
        }
    }

    fun toggleReaction(threadId: String, messageId: String, reaction: String) {
        val idx = chatThreads.indexOfFirst { it.id == threadId }
        if (idx == -1) return
        val t = chatThreads[idx]
        val newMsgs = t.messages.map { m ->
            if (m.id == messageId) m.copy(reaction = if (m.reaction == reaction) null else reaction) else m
        }
        chatThreads[idx] = t.copy(messages = newMsgs)
        persistence.saveThreads(chatThreads)
    }

    fun createNewThread(name: String, phone: String, initialMsg: String) {
        val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        val thread = ChatThread(
            id = UUID.randomUUID().toString(),
            contactName = name,
            phoneNumber = phone,
            avatarColorHex = 0xFF0A84FF,
            unreadCount = 0,
            isIMessage = true,
            messages = if (initialMsg.isBlank()) emptyList() else listOf(
                ChatMessage(UUID.randomUUID().toString(), initialMsg, true, timeStr)
            )
        )
        chatThreads.add(0, thread)
        persistence.saveThreads(chatThreads)
    }

    // Contacts
    fun addContact(name: String, phone: String, email: String, company: String) {
        contacts.add(
            0,
            ContactItem(
                id = UUID.randomUUID().toString(),
                name = name,
                phone = phone,
                email = email,
                company = company,
                avatarColorHex = listOf(0xFF0A84FF, 0xFF30D158, 0xFF5E5CE6, 0xFFFF9F0A, 0xFFFF375F).random()
            )
        )
        persistence.saveContacts(contacts)
    }

    // Photos
    fun addPhoto(photo: PhotoItem) {
        photos.add(0, photo)
        persistence.savePhotos(photos)
    }

    fun updatePhoto(photo: PhotoItem) {
        val idx = photos.indexOfFirst { it.id == photo.id }
        if (idx != -1) {
            photos[idx] = photo
            persistence.savePhotos(photos)
        }
    }

    fun deletePhoto(id: String) {
        photos.removeAll { it.id == id }
        persistence.savePhotos(photos)
    }

    // Alarms
    fun saveAlarmsState() = persistence.saveAlarms(alarms)

    // Files
    fun saveFilesState() = persistence.saveFiles(files)

    // Calendar
    fun saveEventsState() = persistence.saveEvents(events)

    // App Store
    fun setAppInstalled(id: String, installed: Boolean) {
        val idx = appStoreCatalog.indexOfFirst { it.id == id }
        if (idx != -1) {
            appStoreCatalog[idx] = appStoreCatalog[idx].copy(installed = installed)
            persistence.saveInstalledAppIds(appStoreCatalog.filter { it.installed }.map { it.id }.toSet())
        }
    }

    // Keyboard Bridge
    fun openIosKeyboard(
        initialText: String,
        placeholder: String,
        onTextChange: (String) -> Unit,
        onSubmit: () -> Unit
    ) {
        if (!settings.useCustomIosKeyboard) return
        iosKeyboardText = initialText
        iosKeyboardPlaceholder = placeholder
        iosKeyboardOnTextChange = onTextChange
        iosKeyboardOnSubmit = onSubmit
        iosKeyboardVisible = true
    }

    fun updateIosKeyboardText(newText: String) {
        iosKeyboardText = newText
        iosKeyboardOnTextChange?.invoke(newText)
    }

    fun submitIosKeyboard() {
        iosKeyboardOnSubmit?.invoke()
        iosKeyboardVisible = false
    }

    fun dismissIosKeyboard() {
        iosKeyboardVisible = false
    }

    fun resetAllData() {
        persistence.clearAll()
        settings = OsSettings()
        notes.clear(); notes.addAll(DefaultData.notes)
        chatThreads.clear(); chatThreads.addAll(DefaultData.threads)
        contacts.clear(); contacts.addAll(DefaultData.contacts)
        callRecords.clear(); callRecords.addAll(DefaultData.callRecords)
        photos.clear(); photos.addAll(DefaultData.photos)
        alarms.clear(); alarms.addAll(DefaultData.alarms)
        files.clear(); files.addAll(DefaultData.files)
        events.clear(); events.addAll(DefaultData.events)
        appStoreCatalog.clear(); appStoreCatalog.addAll(DefaultData.appStoreCatalog)
        showToast("Simulator reset to factory defaults")
    }
}
