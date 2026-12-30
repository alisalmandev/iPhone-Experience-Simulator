package com.iphonesimulator.ios26.data

object DefaultData {
    val notifications = listOf(
        IosNotification(
            id = "n1",
            appId = AppId.MESSAGES,
            title = "Sara Jenkins",
            body = "Are we still testing out the new iOS 26 Liquid Glass UI tonight?",
            timeLabel = "2m ago"
        ),
        IosNotification(
            id = "n2",
            appId = AppId.CALENDAR,
            title = "Design Review",
            body = "Today at 4:30 PM • Apple Park Studio",
            timeLabel = "18m ago"
        ),
        IosNotification(
            id = "n3",
            appId = AppId.WEATHER,
            title = "Weather",
            body = "Clear skies expected all evening. High 23°C, Low 15°C.",
            timeLabel = "1h ago"
        )
    )

    val notes = listOf(
        NoteItem(
            id = "note1",
            title = "iPhone Switch Checklist",
            body = "Things to test in this iOS 26 simulator before buying:",
            folder = "Notes",
            isPinned = true,
            checklist = listOf(
                ChecklistRow("c1", "Try Dynamic Island live music & timer", true),
                ChecklistRow("c2", "Test Control Center & Notification Center", true),
                ChecklistRow("c3", "Customize Lock Screen Liquid Glass clock", false),
                ChecklistRow("c4", "Explore App Library & Spotlight Search", false)
            )
        ),
        NoteItem(
            id = "note2",
            title = "Weekend Packing List",
            body = "Passport, MagSafe charger, AirPods Pro, sunglasses, light jacket, camera lens cloth.",
            folder = "Notes",
            isPinned = false
        ),
        NoteItem(
            id = "note3",
            title = "Liquid Glass Design Ideas",
            body = "Translucent specular edges, subtle refraction, smooth spring physics, and high-contrast typography.",
            folder = "Notes",
            isPinned = false
        )
    )

    val threads = listOf(
        ChatThread(
            id = "t1",
            contactName = "Sara Jenkins",
            phoneNumber = "+1 (408) 555-0142",
            avatarColorHex = 0xFF5E5CE6,
            unreadCount = 1,
            isIMessage = true,
            messages = listOf(
                ChatMessage("m1", "Hey! How are you liking the iPhone experience so far?", false, "10:14 AM"),
                ChatMessage("m2", "The Liquid Glass animations and Dynamic Island feel super smooth!", true, "10:16 AM", reaction = "❤️"),
                ChatMessage("m3", "Are we still testing out the new iOS 26 Liquid Glass UI tonight?", false, "10:18 AM")
            )
        ),
        ChatThread(
            id = "t2",
            contactName = "Alex Rivera",
            phoneNumber = "+1 (415) 555-0198",
            avatarColorHex = 0xFF30D158,
            unreadCount = 0,
            isIMessage = true,
            messages = listOf(
                ChatMessage("m4", "Sent you the studio files in iCloud Drive.", false, "Yesterday"),
                ChatMessage("m5", "Got them, checking the Files app now!", true, "Yesterday")
            )
        ),
        ChatThread(
            id = "t3",
            contactName = "Carrier Info",
            phoneNumber = "8800",
            avatarColorHex = 0xFF8E8E93,
            unreadCount = 0,
            isIMessage = false,
            messages = listOf(
                ChatMessage("m6", "Welcome to 5G Ultra Wideband. Your plan is active.", false, "Monday", isSms = true)
            )
        )
    )

    val contacts = listOf(
        ContactItem("ct1", "Sara Jenkins", "+1 (408) 555-0142", "sara@icloud.com", "Cupertino Design", true, 0xFF5E5CE6),
        ContactItem("ct2", "Alex Rivera", "+1 (415) 555-0198", "alex.r@me.com", "Studio Nine", true, 0xFF30D158),
        ContactItem("ct3", "Maya Lin", "+1 (650) 555-0117", "maya.lin@icloud.com", "Wave Audio", true, 0xFFFF9F0A),
        ContactItem("ct4", "David Kim", "+1 (212) 555-0174", "dkim@icloud.com", "Horizon Labs", false, 0xFF0A84FF),
        ContactItem("ct5", "Apple Support", "1-800-275-2273", "support@apple.com", "Apple Inc.", false, 0xFF8E8E93)
    )

    val callRecords = listOf(
        CallRecord("cr1", "Sara Jenkins", "+1 (408) 555-0142", "Incoming", "10:05 AM", "4m 18s"),
        CallRecord("cr2", "Alex Rivera", "+1 (415) 555-0198", "Outgoing", "Yesterday", "1m 52s"),
        CallRecord("cr3", "Maya Lin", "+1 (650) 555-0117", "Missed", "Yesterday", "0m 00s"),
        CallRecord("cr4", "David Kim", "+1 (212) 555-0174", "Outgoing", "Monday", "8m 09s")
    )

    val photos = listOf(
        PhotoItem("p1", "Golden Hour Coast", "Big Sur • 48MP", "Recents", "Today", listOf(0xFFFF6B6B, 0xFFFFD93D, 0xFF1E3A8A), "sunset", true),
        PhotoItem("p2", "Alpine Ridge", "Yosemite • 24mm", "Nature", "Yesterday", listOf(0xFF0F2027, 0xFF2C5364, 0xFF89F7FE), "mountain", false),
        PhotoItem("p3", "Neon Rain", "Tokyo • Night Mode", "Travel", "Dec 27", listOf(0xFF120428, 0xFF7B2CBF, 0xFF00F5D4), "neon", true),
        PhotoItem("p4", "Pacific Swell", "Monterey • 1x", "Nature", "Dec 25", listOf(0xFF03045E, 0xFF0077B6, 0xFF90E0EF), "ocean", false),
        PhotoItem("p5", "Studio Portrait", "Cupertino • f/1.8", "People", "Dec 22", listOf(0xFF2B2D42, 0xFF8D99AE, 0xFFEDF2F4), "portrait", false),
        PhotoItem("p6", "Desert Horizon", "Joshua Tree • 0.5x", "Travel", "Dec 19", listOf(0xFF3D2C2E, 0xFFD4A373, 0xFFFEFAE0), "sunset", false)
    )

    val weatherCities = listOf(
        WeatherCity("w1", "Cupertino", "United States", 21, 23, 13, "Clear", 48, 12, 5, 22, "7:19 AM", "4:58 PM", true),
        WeatherCity("w2", "Casablanca", "Morocco", 19, 21, 12, "Partly Cloudy", 64, 16, 4, 28, "7:32 AM", "5:31 PM", false),
        WeatherCity("w3", "Tokyo", "Japan", 11, 13, 5, "Sunny", 39, 9, 3, 19, "6:49 AM", "4:36 PM", false),
        WeatherCity("w4", "London", "United Kingdom", 8, 10, 4, "Rain", 84, 22, 1, 24, "8:06 AM", "3:59 PM", false),
        WeatherCity("w5", "New York", "United States", 6, 8, 1, "Windy", 52, 27, 2, 31, "7:20 AM", "4:37 PM", false)
    )

    val alarms = listOf(
        AlarmItem("a1", 7, 0, "Morning Wakeup", true, "Weekdays"),
        AlarmItem("a2", 8, 30, "Coffee & News", false, "Weekends"),
        AlarmItem("a3", 22, 30, "Wind Down", true, "Every day")
    )

    val worldClocks = listOf(
        WorldClockCity("wc1", "Cupertino", -8),
        WorldClockCity("wc2", "Casablanca", 1),
        WorldClockCity("wc3", "London", 0),
        WorldClockCity("wc4", "Tokyo", 9)
    )

    val musicTracks = listOf(
        MusicTrack(
            id = "mu1",
            title = "Liquid Horizon",
            artist = "Glasswave",
            album = "Prism 26",
            durationSec = 214,
            coverColors = listOf(0xFF0A84FF, 0xFF5E5CE6, 0xFF64D2FF),
            genre = "Electronic",
            lyrics = listOf(
                "Sunlight refracting through the morning glass",
                "Every ripple holds a quiet melody",
                "Floating weightless in the crystal air",
                "Turning pixels into living harmony"
            )
        ),
        MusicTrack(
            id = "mu2",
            title = "Midnight Cupertino",
            artist = "Infinite Loop",
            album = "Silicon Dreams",
            durationSec = 192,
            coverColors = listOf(0xFFBF5AF2, 0xFFFF375F, 0xFF1C1C1E),
            genre = "Synthwave",
            lyrics = listOf(
                "Neon reflections on the quiet boulevard",
                "City lights pulsing in sixty frames",
                "Everything is moving in effortless flow"
            )
        ),
        MusicTrack(
            id = "mu3",
            title = "Pacific Breeze",
            artist = "Maya Lin",
            album = "Coastline",
            durationSec = 245,
            coverColors = listOf(0xFF30D158, 0xFF00C7BE, 0xFF0B132B),
            genre = "Ambient",
            lyrics = listOf(
                "Waves roll softly on the golden shore",
                "Breathe in the salt and the open sky",
                "Time slows down when the tide comes in"
            )
        ),
        MusicTrack(
            id = "mu4",
            title = "Titanium Pulse",
            artist = "Studio Nine",
            album = "Spatial Audio",
            durationSec = 178,
            coverColors = listOf(0xFFFF9F0A, 0xFFFF453A, 0xFF2C2C2E),
            genre = "Pop",
            lyrics = listOf(
                "Hear the rhythm echo in three dimensions",
                "Every beat sharp, every note alive"
            )
        )
    )

    val files = listOf(
        FileNode("f1", "Documents", true, "root_icloud", "3 items", "Today", isFavorite = true),
        FileNode("f2", "Design Assets", true, "root_icloud", "2 items", "Yesterday", tagColorHex = 0xFF0A84FF),
        FileNode("f3", "iPhone_Comparison.txt", false, "root_icloud", "4.2 KB", "Today", "iOS 26 Liquid Glass Simulator Notes:\n- Smooth spring animations\n- Dynamic Island live activities\n- Full dark & light mode\n- Local persistence enabled"),
        FileNode("f4", "Meeting_Agenda.txt", false, "f1", "1.8 KB", "Today", "1. Review Liquid Glass UI\n2. Test Safari & Notes\n3. Finalize Q1 Roadmap"),
        FileNode("f5", "Budget_2027.csv", false, "f1", "2.1 KB", "Dec 28", "Item,Cost\niPhone 17 Pro,1099\nAirPods Pro,249\nMagSafe Charger,39"),
        FileNode("f6", "App_Icons_Spec.md", false, "f2", "3.4 KB", "Dec 26", "# App Icon Spec\nCorner Radius: Continuous Squircle\nSurface: Specular Liquid Glass"),
        FileNode("f7", "Downloads", true, "root_iphone", "1 item", "Today"),
        FileNode("f8", "Welcome_to_iOS26.txt", false, "root_iphone", "1.1 KB", "Today", "Welcome to your iPhone Experience Simulator!\nAll files created here are saved locally on your device.")
    )

    val events = listOf(
        CalendarEvent("ev1", "Design Review", 30, 12, 2026, "4:30 PM", "5:30 PM", "Apple Park Studio", 0xFF0A84FF),
        CalendarEvent("ev2", "Dinner with Sara", 30, 12, 2026, "7:30 PM", "9:00 PM", "Bistro Central", 0xFFFF375F),
        CalendarEvent("ev3", "New Year's Eve", 31, 12, 2026, "8:00 PM", "11:59 PM", "Downtown Plaza", 0xFFFF9F0A)
    )

    val appStoreCatalog = listOf(
        AppStoreApp("as1", "Procreate Pocket", "Savage Interactive", "Graphics & Design", 4.8f, "142K", "4+", "312 MB", "Sketch, paint, and illustrate anywhere with Apple Pencil-grade brushes and Liquid Glass canvas tools.", 0xFFFF375F, isGame = false),
        AppStoreApp("as2", "Alto's Odyssey", "Snowman", "Games", 4.9f, "210K", "9+", "185 MB", "Explore endless desert dunes, ancient temples, and dynamic weather in this serene sandboarding journey.", 0xFFFF9F0A, isGame = true),
        AppStoreApp("as3", "Things 3", "Cultured Code", "Productivity", 4.9f, "89K", "4+", "64 MB", "Plan your day, manage projects, and achieve your goals with award-winning clarity.", 0xFF0A84FF, isGame = false),
        AppStoreApp("as4", "Flighty", "Flighty Inc.", "Travel", 4.8f, "94K", "4+", "112 MB", "Real-time flight tracking with Dynamic Island Live Activities and instant delay alerts.", 0xFF30D158, isGame = false),
        AppStoreApp("as5", "Monument Valley 3", "ustwo games", "Games", 4.9f, "176K", "4+", "420 MB", "Guide Noor through impossible architecture and shifting perspectives.", 0xFFBF5AF2, isGame = true),
        AppStoreApp("as6", "Halide Mark II", "Lux Optics", "Photo & Video", 4.7f, "54K", "4+", "48 MB", "Pro manual camera with tactile controls, RAW capture, and zero-shutter-lag.", 0xFF5E5CE6, isGame = false)
    )
}
