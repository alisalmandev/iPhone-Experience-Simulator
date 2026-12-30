package com.iphonesimulator.ios26.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.data.ChatThread
import com.iphonesimulator.ios26.data.fromHex
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessagesApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var activeThreadId by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var showNewChatDialog by remember { mutableStateOf(false) }

    val activeThread = state.chatThreads.find { it.id == activeThreadId }

    if (activeThread != null) {
        var draft by remember { mutableStateOf("") }
        var reactTargetMsgId by remember { mutableStateOf<String?>(null) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(IosColors.bgPrimary(isDark))
        ) {
            IosAppHeader(
                title = activeThread.contactName,
                isDark = isDark,
                backLabel = "Messages",
                onBack = { activeThreadId = null },
                trailing = {
                    Icon(
                        Icons.Rounded.Call,
                        "Call",
                        tint = IosColors.Blue,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { state.startCall(activeThread.contactName, activeThread.phoneNumber) }
                    )
                }
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                items(activeThread.messages, key = { it.id }) { msg ->
                    val bubbleBg = when {
                        !msg.isFromMe -> IosColors.bgTertiary(isDark)
                        msg.isSms -> IosColors.Green
                        else -> IosColors.Blue
                    }
                    val bubbleText = if (msg.isFromMe) Color.White else IosColors.textPrimary(isDark)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (msg.isFromMe) Alignment.End else Alignment.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 270.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(bubbleBg)
                                .combinedClickable(
                                    onClick = { reactTargetMsgId = if (reactTargetMsgId == msg.id) null else msg.id },
                                    onLongClick = { reactTargetMsgId = msg.id }
                                )
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(msg.text, color = bubbleText, fontSize = 15.sp)
                        }
                        if (msg.reaction != null) {
                            Text(
                                text = msg.reaction,
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .offset(y = (-6).dp)
                                    .clip(CircleShape)
                                    .background(IosColors.bgSecondary(isDark))
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                        if (reactTargetMsgId == msg.id) {
                            Row(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clip(CircleShape)
                                    .background(IosColors.bgSecondary(isDark))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                listOf("❤️", "👍", "😂", "🔥", "‼️").forEach { em ->
                                    Text(
                                        em,
                                        fontSize = 18.sp,
                                        modifier = Modifier.clickable {
                                            state.toggleReaction(activeThread.id, msg.id, em)
                                            reactTargetMsgId = null
                                        }
                                    )
                                }
                            }
                        }
                        Text(msg.timestampLabel, color = IosColors.textSecondary(isDark), fontSize = 10.sp)
                    }
                }
            }

            // Message Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IosColors.bgSecondary(isDark))
                    .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 26.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.settings.useCustomIosKeyboard) {
                    IconButton(onClick = {
                        state.openIosKeyboard(
                            initialText = draft,
                            placeholder = if (activeThread.isIMessage) "iMessage" else "Text Message",
                            onTextChange = { draft = it },
                            onSubmit = {
                                if (draft.isNotBlank()) {
                                    state.sendMessage(activeThread.id, draft)
                                    draft = ""
                                }
                            }
                        )
                    }) {
                        Icon(Icons.Rounded.Keyboard, "iOS Keyboard", tint = IosColors.Blue)
                    }
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (activeThread.isIMessage) "iMessage" else "SMS") },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (draft.isNotBlank()) IosColors.Blue else IosColors.bgTertiary(isDark))
                        .clickable {
                            if (draft.isNotBlank()) {
                                state.sendMessage(activeThread.id, draft)
                                draft = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, null, tint = Color.White, modifier = Modifier.size(18.dp))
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
            title = "Messages",
            isDark = isDark,
            trailing = {
                Icon(
                    Icons.Rounded.EditNote,
                    "New Message",
                    tint = IosColors.Blue,
                    modifier = Modifier.size(24.dp).clickable { showNewChatDialog = true }
                )
            }
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search Messages") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        )

        val filtered = state.chatThreads.filter {
            search.isBlank() || it.contactName.contains(search, true)
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            items(filtered, key = { it.id }) { thread ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val idx = state.chatThreads.indexOfFirst { it.id == thread.id }
                            if (idx != -1) state.chatThreads[idx] = thread.copy(unreadCount = 0)
                            activeThreadId = thread.id
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (thread.unreadCount > 0) IosColors.Blue else Color.Transparent)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.fromHex(thread.avatarColorHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            thread.contactName.take(1).uppercase(),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(thread.contactName, color = IosColors.textPrimary(isDark), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(thread.messages.lastOrNull()?.timestampLabel ?: "", color = IosColors.textSecondary(isDark), fontSize = 12.sp)
                        }
                        Text(
                            text = thread.messages.lastOrNull()?.text ?: "No messages",
                            color = IosColors.textSecondary(isDark),
                            fontSize = 14.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IosDivider(isDark)
            }
        }
    }

    if (showNewChatDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var msg by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewChatDialog = false },
            title = { Text("New iMessage") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Contact Name") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / Apple ID") })
                    OutlinedTextField(value = msg, onValueChange = { msg = it }, label = { Text("Message") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        state.createNewThread(name.trim(), phone.ifBlank { "+1 555-0100" }, msg)
                        showNewChatDialog = false
                    }
                }) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { showNewChatDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun PhoneApp(state: SimulatorState) {
    val isDark = state.settings.isDarkMode
    var tab by remember { mutableStateOf("Keypad") }
    var dialed by remember { mutableStateOf("") }
    var showAddContact by remember { mutableStateOf(false) }

    if (state.activeCallName != null) {
        ActiveCallOverlay(state)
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
            trailing = if (tab == "Contacts") {
                {
                    Icon(
                        Icons.Rounded.Add,
                        "Add Contact",
                        tint = IosColors.Blue,
                        modifier = Modifier.size(26.dp).clickable { showAddContact = true }
                    )
                }
            } else null
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (tab) {
                "Favorites" -> {
                    val favs = state.contacts.filter { it.isFavorite }
                    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        items(favs, key = { it.id }) { c ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { state.startCall(c.name, c.phone) }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(42.dp).clip(CircleShape).background(Color.fromHex(c.avatarColorHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(c.name.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, color = IosColors.textPrimary(isDark), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Mobile • ${c.phone}", color = IosColors.textSecondary(isDark), fontSize = 12.sp)
                                }
                                Icon(Icons.Rounded.Call, null, tint = IosColors.Green)
                            }
                            IosDivider(isDark)
                        }
                    }
                }

                "Recents" -> {
                    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        items(state.callRecords, key = { it.id }) { rec ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { state.startCall(rec.name, rec.number) }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (rec.type == "Outgoing") Icons.Rounded.CallMade else Icons.Rounded.CallReceived,
                                    null,
                                    tint = if (rec.type == "Missed") IosColors.Red else IosColors.textSecondary(isDark),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        rec.name,
                                        color = if (rec.type == "Missed") IosColors.Red else IosColors.textPrimary(isDark),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text("${rec.type} • ${rec.durationLabel}", color = IosColors.textSecondary(isDark), fontSize = 12.sp)
                                }
                                Text(rec.timeLabel, color = IosColors.textSecondary(isDark), fontSize = 13.sp)
                            }
                            IosDivider(isDark)
                        }
                    }
                }

                "Contacts" -> {
                    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        items(state.contacts, key = { it.id }) { c ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { state.startCall(c.name, c.phone) }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.fromHex(c.avatarColorHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(c.name.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, color = IosColors.textPrimary(isDark), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                                    Text(c.phone, color = IosColors.textSecondary(isDark), fontSize = 12.sp)
                                }
                                Icon(Icons.Rounded.Call, null, tint = IosColors.Blue)
                            }
                            IosDivider(isDark)
                        }
                    }
                }

                "Keypad" -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text(
                            text = dialed.ifEmpty { "Enter Number" },
                            color = if (dialed.isEmpty()) IosColors.textSecondary(isDark) else IosColors.textPrimary(isDark),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Light,
                            maxLines = 1
                        )

                        val rows = listOf(
                            listOf("1" to "", "2" to "ABC", "3" to "DEF"),
                            listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
                            listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
                            listOf("*" to "", "0" to "+", "#" to "")
                        )
                        rows.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                                row.forEach { (num, sub) ->
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(IosColors.bgTertiary(isDark))
                                            .clickable {
                                                state.playDtmf(num.first())
                                                dialed += num
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(num, color = IosColors.textPrimary(isDark), fontSize = 26.sp)
                                            if (sub.isNotEmpty()) {
                                                Text(sub, color = IosColors.textSecondary(isDark), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(28.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(Modifier.size(48.dp))
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(IosColors.Green)
                                    .clickable {
                                        if (dialed.isNotBlank()) {
                                            val match = state.contacts.find { it.phone.contains(dialed) }
                                            state.startCall(match?.name ?: dialed, dialed)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Call, null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            IconButton(
                                onClick = { if (dialed.isNotEmpty()) dialed = dialed.dropLast(1) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.Backspace, null, tint = IosColors.textSecondary(isDark))
                            }
                        }
                    }
                }

                else -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Voicemail, null, tint = IosColors.textSecondary(isDark), modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Visual Voicemail", color = IosColors.textPrimary(isDark), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Text("No new voicemails", color = IosColors.textSecondary(isDark), fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // Bottom Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(IosColors.bgSecondary(isDark))
                .padding(top = 10.dp, bottom = 26.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Favorites", "Recents", "Contacts", "Keypad", "Voicemail").forEach { t ->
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

    if (showAddContact) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddContact = false },
            title = { Text("New Contact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        state.addContact(name.trim(), phone.trim(), "", "")
                        showAddContact = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddContact = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ActiveCallOverlay(state: SimulatorState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(top = 84.dp, bottom = 46.dp, start = 28.dp, end = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = String.format("%02d:%02d", state.activeCallSeconds / 60, state.activeCallSeconds % 60),
                color = IosColors.Green,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(state.activeCallName ?: "", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Light)
            Text(state.activeCallNumber ?: "", color = Color.White.copy(alpha = 0.65f), fontSize = 15.sp)
        }

        Column(verticalArrangement = Arrangement.spacedBy(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                CallActionCircle(Icons.Rounded.MicOff, "Mute", state.activeCallMuted) {
                    state.activeCallMuted = !state.activeCallMuted
                }
                CallActionCircle(Icons.Rounded.Dialpad, "Keypad", false) {
                    state.showToast("In-call keypad ready")
                }
                CallActionCircle(Icons.Rounded.VolumeUp, "Speaker", state.activeCallSpeaker) {
                    state.activeCallSpeaker = !state.activeCallSpeaker
                }
            }
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(IosColors.Red)
                    .clickable { state.endCall() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CallEnd, "End Call", tint = Color.White, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
private fun CallActionCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(if (active) Color.White else Color.White.copy(alpha = 0.16f))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = if (active) Color.Black else Color.White, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color.White, fontSize = 12.sp)
    }
}
