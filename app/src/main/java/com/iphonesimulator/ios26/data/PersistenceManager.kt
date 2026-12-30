package com.iphonesimulator.ios26.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class PersistenceManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ios26_simulator_prefs", Context.MODE_PRIVATE)

    fun saveSettings(s: OsSettings) {
        val obj = JSONObject().apply {
            put("isDarkMode", s.isDarkMode)
            put("brightness", s.brightness.toDouble())
            put("volume", s.volume.toDouble())
            put("wifiEnabled", s.wifiEnabled)
            put("connectedWifiName", s.connectedWifiName)
            put("bluetoothEnabled", s.bluetoothEnabled)
            put("cellularEnabled", s.cellularEnabled)
            put("airplaneMode", s.airplaneMode)
            put("airdropEnabled", s.airdropEnabled)
            put("hotspotEnabled", s.hotspotEnabled)
            put("orientationLocked", s.orientationLocked)
            put("lowPowerMode", s.lowPowerMode)
            put("alwaysOnDisplay", s.alwaysOnDisplay)
            put("faceIdEnabled", s.faceIdEnabled)
            put("passcode", s.passcode)
            put("focusMode", s.focusMode.name)
            put("flashlightOn", s.flashlightOn)
            put("wallpaperId", s.wallpaperId)
            put("lockClockStyle", s.lockClockStyle.name)
            put("lockClockColorHex", s.lockClockColorHex)
            put("useCustomIosKeyboard", s.useCustomIosKeyboard)
            put("hapticsEnabled", s.hapticsEnabled)
            put("textScale", s.textScale.toDouble())
        }
        prefs.edit().putString("os_settings", obj.toString()).apply()
    }

    fun loadSettings(): OsSettings {
        val raw = prefs.getString("os_settings", null) ?: return OsSettings()
        return runCatching {
            val o = JSONObject(raw)
            OsSettings(
                isDarkMode = o.optBoolean("isDarkMode", true),
                brightness = o.optDouble("brightness", 0.88).toFloat(),
                volume = o.optDouble("volume", 0.65).toFloat(),
                wifiEnabled = o.optBoolean("wifiEnabled", true),
                connectedWifiName = o.optString("connectedWifiName", "Apple-5G-Home"),
                bluetoothEnabled = o.optBoolean("bluetoothEnabled", true),
                cellularEnabled = o.optBoolean("cellularEnabled", true),
                airplaneMode = o.optBoolean("airplaneMode", false),
                airdropEnabled = o.optBoolean("airdropEnabled", true),
                hotspotEnabled = o.optBoolean("hotspotEnabled", false),
                orientationLocked = o.optBoolean("orientationLocked", false),
                lowPowerMode = o.optBoolean("lowPowerMode", false),
                alwaysOnDisplay = o.optBoolean("alwaysOnDisplay", true),
                faceIdEnabled = o.optBoolean("faceIdEnabled", true),
                passcode = o.optString("passcode", "1234"),
                focusMode = runCatching { FocusMode.valueOf(o.optString("focusMode", "NONE")) }.getOrDefault(FocusMode.NONE),
                flashlightOn = false,
                wallpaperId = o.optString("wallpaperId", "liquid_iridescent"),
                lockClockStyle = runCatching { LockClockStyle.valueOf(o.optString("lockClockStyle", "LIQUID_GLASS")) }.getOrDefault(LockClockStyle.LIQUID_GLASS),
                lockClockColorHex = o.optLong("lockClockColorHex", 0xFFFFFFFF),
                useCustomIosKeyboard = o.optBoolean("useCustomIosKeyboard", true),
                hapticsEnabled = o.optBoolean("hapticsEnabled", true),
                textScale = o.optDouble("textScale", 1.0).toFloat()
            )
        }.getOrDefault(OsSettings())
    }

    fun saveNotes(notes: List<NoteItem>) {
        val arr = JSONArray()
        notes.forEach { n ->
            val cl = JSONArray()
            n.checklist.forEach { row ->
                cl.put(JSONObject().apply {
                    put("id", row.id)
                    put("text", row.text)
                    put("checked", row.checked)
                })
            }
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("title", n.title)
                put("body", n.body)
                put("folder", n.folder)
                put("isPinned", n.isPinned)
                put("isLocked", n.isLocked)
                put("checklist", cl)
                put("updatedAtMs", n.updatedAtMs)
            })
        }
        prefs.edit().putString("notes", arr.toString()).apply()
    }

    fun loadNotes(): List<NoteItem>? {
        val raw = prefs.getString("notes", null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val clArr = o.optJSONArray("checklist") ?: JSONArray()
                val checklist = (0 until clArr.length()).map { j ->
                    val r = clArr.getJSONObject(j)
                    ChecklistRow(r.getString("id"), r.getString("text"), r.getBoolean("checked"))
                }
                NoteItem(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    body = o.getString("body"),
                    folder = o.optString("folder", "Notes"),
                    isPinned = o.optBoolean("isPinned", false),
                    isLocked = o.optBoolean("isLocked", false),
                    checklist = checklist,
                    updatedAtMs = o.optLong("updatedAtMs", System.currentTimeMillis())
                )
            }
        }.getOrNull()
    }

    fun saveThreads(threads: List<ChatThread>) {
        val arr = JSONArray()
        threads.forEach { t ->
            val msgs = JSONArray()
            t.messages.forEach { m ->
                msgs.put(JSONObject().apply {
                    put("id", m.id)
                    put("text", m.text)
                    put("isFromMe", m.isFromMe)
                    put("timestampLabel", m.timestampLabel)
                    put("isSms", m.isSms)
                    put("reaction", m.reaction ?: "")
                })
            }
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("contactName", t.contactName)
                put("phoneNumber", t.phoneNumber)
                put("avatarColorHex", t.avatarColorHex)
                put("unreadCount", t.unreadCount)
                put("isIMessage", t.isIMessage)
                put("messages", msgs)
            })
        }
        prefs.edit().putString("threads", arr.toString()).apply()
    }

    fun loadThreads(): List<ChatThread>? {
        val raw = prefs.getString("threads", null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val mArr = o.getJSONArray("messages")
                val msgs = (0 until mArr.length()).map { j ->
                    val m = mArr.getJSONObject(j)
                    ChatMessage(
                        id = m.getString("id"),
                        text = m.getString("text"),
                        isFromMe = m.getBoolean("isFromMe"),
                        timestampLabel = m.getString("timestampLabel"),
                        isSms = m.optBoolean("isSms", false),
                        reaction = m.optString("reaction", "").ifEmpty { null }
                    )
                }
                ChatThread(
                    id = o.getString("id"),
                    contactName = o.getString("contactName"),
                    phoneNumber = o.getString("phoneNumber"),
                    avatarColorHex = o.getLong("avatarColorHex"),
                    unreadCount = o.optInt("unreadCount", 0),
                    isIMessage = o.optBoolean("isIMessage", true),
                    messages = msgs
                )
            }
        }.getOrNull()
    }

    fun saveContacts(contacts: List<ContactItem>) {
        val arr = JSONArray()
        contacts.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("phone", c.phone)
                put("email", c.email)
                put("company", c.company)
                put("isFavorite", c.isFavorite)
                put("avatarColorHex", c.avatarColorHex)
            })
        }
        prefs.edit().putString("contacts", arr.toString()).apply()
    }

    fun loadContacts(): List<ContactItem>? {
        val raw = prefs.getString("contacts", null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ContactItem(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    phone = o.getString("phone"),
                    email = o.optString("email", ""),
                    company = o.optString("company", ""),
                    isFavorite = o.optBoolean("isFavorite", false),
                    avatarColorHex = o.optLong("avatarColorHex", 0xFF0A84FF)
                )
            }
        }.getOrNull()
    }

    fun saveCallRecords(records: List<CallRecord>) {
        val arr = JSONArray()
        records.forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                put("name", r.name)
                put("number", r.number)
                put("type", r.type)
                put("timeLabel", r.timeLabel)
                put("durationLabel", r.durationLabel)
            })
        }
        prefs.edit().putString("call_records", arr.toString()).apply()
    }

    fun loadCallRecords(): List<CallRecord>? {
        val raw = prefs.getString("call_records", null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                CallRecord(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    number = o.getString("number"),
                    type = o.getString("type"),
                    timeLabel = o.getString("timeLabel"),
                    durationLabel = o.optString("durationLabel", "1m 12s")
                )
            }
        }.getOrNull()
    }

    fun savePhotos(photos: List<PhotoItem>) {
        val arr = JSONArray()
        photos.forEach { p ->
            val cols = JSONArray()
            p.gradientColors.forEach { cols.put(it) }
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("title", p.title)
                put("subtitle", p.subtitle)
                put("album", p.album)
                put("dateLabel", p.dateLabel)
                put("gradientColors", cols)
                put("sceneType", p.sceneType)
                put("isFavorite", p.isFavorite)
                put("brightnessAdj", p.brightnessAdj.toDouble())
                put("contrastAdj", p.contrastAdj.toDouble())
                put("filterName", p.filterName)
            })
        }
        prefs.edit().putString("photos", arr.toString()).apply()
    }

    fun loadPhotos(): List<PhotoItem>? {
        val raw = prefs.getString("photos", null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val colsArr = o.getJSONArray("gradientColors")
                val cols = (0 until colsArr.length()).map { colsArr.getLong(it) }
                PhotoItem(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    subtitle = o.getString("subtitle"),
                    album = o.optString("album", "Recents"),
                    dateLabel = o.optString("dateLabel", "Today"),
                    gradientColors = cols,
                    sceneType = o.getString("sceneType"),
                    isFavorite = o.optBoolean("isFavorite", false),
                    brightnessAdj = o.optDouble("brightnessAdj", 0.0).toFloat(),
                    contrastAdj = o.optDouble("contrastAdj", 1.0).toFloat(),
                    filterName = o.optString("filterName", "Original")
                )
            }
        }.getOrNull()
    }

    fun saveAlarms(alarms: List<AlarmItem>) {
        val arr = JSONArray()
        alarms.forEach { a ->
            arr.put(JSONObject().apply {
                put("id", a.id)
                put("hour", a.hour)
                put("minute", a.minute)
                put("label", a.label)
                put("enabled", a.enabled)
                put("repeatDays", a.repeatDays)
            })
        }
        prefs.edit().putString("alarms", arr.toString()).apply()
    }

    fun loadAlarms(): List<AlarmItem>? {
        val raw = prefs.getString("alarms", null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                AlarmItem(
                    id = o.getString("id"),
                    hour = o.getInt("hour"),
                    minute = o.getInt("minute"),
                    label = o.getString("label"),
                    enabled = o.getBoolean("enabled"),
                    repeatDays = o.optString("repeatDays", "Every day")
                )
            }
        }.getOrNull()
    }

    fun saveEvents(events: List<CalendarEvent>) {
        val arr = JSONArray()
        events.forEach { e ->
            arr.put(JSONObject().apply {
                put("id", e.id)
                put("title", e.title)
                put("dayOfMonth", e.dayOfMonth)
                put("month", e.month)
                put("year", e.year)
                put("startTime", e.startTime)
                put("endTime", e.endTime)
                put("location", e.location)
                put("colorHex", e.colorHex)
            })
        }
        prefs.edit().putString("events", arr.toString()).apply()
    }

    fun loadEvents(): List<CalendarEvent>? {
        val raw = prefs.getString("events", null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                CalendarEvent(
                    id = o.getString("id"),
                    title = o.getString("title"),
                    dayOfMonth = o.getInt("dayOfMonth"),
                    month = o.getInt("month"),
                    year = o.getInt("year"),
                    startTime = o.getString("startTime"),
                    endTime = o.getString("endTime"),
                    location = o.optString("location", ""),
                    colorHex = o.optLong("colorHex", 0xFF0A84FF)
                )
            }
        }.getOrNull()
    }

    fun saveFiles(files: List<FileNode>) {
        val arr = JSONArray()
        files.forEach { f ->
            arr.put(JSONObject().apply {
                put("id", f.id)
                put("name", f.name)
                put("isFolder", f.isFolder)
                put("parentId", f.parentId)
                put("sizeLabel", f.sizeLabel)
                put("modifiedLabel", f.modifiedLabel)
                put("content", f.content)
                put("isFavorite", f.isFavorite)
                put("tagColorHex", f.tagColorHex ?: -1L)
            })
        }
        prefs.edit().putString("files", arr.toString()).apply()
    }

    fun loadFiles(): List<FileNode>? {
        val raw = prefs.getString("files", null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val tag = o.optLong("tagColorHex", -1L)
                FileNode(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    isFolder = o.getBoolean("isFolder"),
                    parentId = o.getString("parentId"),
                    sizeLabel = o.getString("sizeLabel"),
                    modifiedLabel = o.getString("modifiedLabel"),
                    content = o.optString("content", ""),
                    isFavorite = o.optBoolean("isFavorite", false),
                    tagColorHex = if (tag == -1L) null else tag
                )
            }
        }.getOrNull()
    }

    fun saveInstalledAppIds(ids: Set<String>) {
        prefs.edit().putStringSet("installed_store_apps", ids).apply()
    }

    fun loadInstalledAppIds(): Set<String> =
        prefs.getStringSet("installed_store_apps", emptySet()) ?: emptySet()

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
