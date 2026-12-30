# iPhone Experience Simulator (iOS 26 Liquid Glass) for Android

A complete, interactive **iOS 26 Liquid Glass** simulator built as a native Android application using **Kotlin** and **Jetpack Compose**. Experience the look, feel, gestures, and core apps of an iPhone directly on your Android phone before switching.

> **Disclaimer:** This application simulates the iOS user interface and workflows on Android for preview and educational purposes. It does not claim to run the actual iOS operating system.

---

## Download & Install (APK)

1. Download the latest APK directly from the repository:
   - **[Download iPhone-Experience-Simulator-v1.0.0.apk](https://github.com/alisalmandev/iPhone-Experience-Simulator/raw/main/apk/iPhone-Experience-Simulator-v1.0.0.apk)**
   - Or open the **[apk/](https://github.com/alisalmandev/iPhone-Experience-Simulator/tree/main/apk)** folder on GitHub and tap **View raw** / **Download**.
2. Open the downloaded `.apk` file on your Android phone.
3. If prompted, allow **Install unknown apps** for your browser or file manager.

---

## Key Features

- **iOS 26 Liquid Glass Design**: Translucent specular surfaces, depth-layered cards, smooth 60 FPS spring animations, and Dark/Light mode support.
- **Dynamic Island**: Interactive pill supporting compact and expanded live activities (Music Now Playing, Countdown Timer, Active Phone Call, Face ID scan, Screen Recording).
- **Lock Screen & Always-On Display (AOD)**: Dimmed AOD mode, customizable Lock Screen clock styles & wallpapers, Lock Screen widgets, Flashlight & Camera quick actions, Face ID unlock animation, and Passcode fallback (default: `1234`).
- **Home Screen & App Library**: Multi-page Home Screen with Weather, Calendar, and Music widgets, persistent Dock, jiggle edit mode, Spotlight Search, and categorized App Library.
- **Control Center & Notification Center**: Swipe down from top-right for Control Center (Wi-Fi, Bluetooth, Cellular, Airplane Mode, Brightness & Volume sliders, Focus, Dark Mode, Low Power Mode, Flashlight, Screen Recording) or top-left for Notification Center.
- **Multitasking & App Switcher**: Card-stack recent apps switcher with tap-to-resume and swipe-up-to-close.
- **Native-Style iOS Keyboard**: Built-in QWERTY, numbers, symbols, emoji picker, and predictive bar (toggleable in Settings).
- **Local Persistence & Privacy**: All settings, notes, messages, contacts, alarms, events, files, and photos are saved locally on-device. **Zero unnecessary permissions, zero ads, no root required.**

---

## 14 Interactive Simulated Apps

1. **Settings** — Wi-Fi, Bluetooth, Cellular, Display & Brightness, 6 Liquid Glass Wallpapers, Lock Screen clock styles, Face ID & Passcode, Battery, About, Reset Data.
2. **Camera** — Simulated viewfinder with `0.5x`/`1x`/`2x`/`5x` zoom, Photo/Portrait/Video/Pano/Slo-Mo modes, flash, timer, filters, front/rear flip, and capture saved directly to Photos.
3. **Photos** — Library grid, Favorites, Search, full-screen zoom viewer, and Brightness/Filter editor.
4. **Messages** — iMessage & SMS threads, tapback reactions, smart auto-replies, and new conversation composer.
5. **Phone** — Favorites, Recents, Contacts (add & call), DTMF Keypad, Voicemail, and Active Call screen synced with Dynamic Island.
6. **Safari** — Bottom Liquid Glass address bar, tab switcher, bookmarks, and simulated web pages.
7. **Calculator** — Basic & Scientific modes with calculation history.
8. **Clock** — World Clock, Alarms, millisecond Stopwatch with laps, and Timer synced with Dynamic Island.
9. **Notes** — Search, pinned notes, interactive checklists, and local persistence.
10. **Weather** — 5 cities with dynamic sky gradients, hourly & 10-day forecasts, UV, Humidity, Wind, and AQI cards.
11. **Music** — Listen Now, Library, mini/full player, scrubber, shuffle/repeat, and lyrics view.
12. **Files** — iCloud Drive & On My iPhone browser, folder creation, and text file editor.
13. **Calendar** — Interactive December 2026 month grid, event creation/deletion, synced with Home & Lock Screen widgets.
14. **App Store** — Today, Games, Apps, Search tabs, app details, and animated `GET` / `OPEN` install flow.

---

## Build from Source

### Requirements
- Android SDK (`compileSdk 35`, `minSdk 26`)
- Java 17+
- Gradle 8.8+

### Commands
```bash
# Build Debug APK
gradle assembleDebug

# Build Release APK (minified & resource-shrunk)
gradle assembleRelease

# Install via ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
