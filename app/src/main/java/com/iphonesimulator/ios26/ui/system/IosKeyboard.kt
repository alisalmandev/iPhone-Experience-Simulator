package com.iphonesimulator.ios26.ui.system

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iphonesimulator.ios26.state.SimulatorState
import com.iphonesimulator.ios26.ui.theme.IosColors

private enum class KeyboardPage { LETTERS, NUMBERS, SYMBOLS, EMOJI }

@Composable
fun IosKeyboardOverlay(
    state: SimulatorState,
    modifier: Modifier = Modifier
) {
    val isDark = state.settings.isDarkMode
    var shifted by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(KeyboardPage.LETTERS) }

    val bg = if (isDark) Color(0xEE1C1C1E) else Color(0xEED1D3D9)
    val keyBg = if (isDark) Color(0xFF464649) else Color(0xFFFFFFFF)
    val funcKeyBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFAEB3BE)
    val keyText = if (isDark) Color.White else Color.Black

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(bg)
            .navigationBarsPadding()
            .padding(top = 6.dp, bottom = 6.dp)
    ) {
        // Live input preview + Done bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = state.iosKeyboardText.ifEmpty { state.iosKeyboardPlaceholder },
                color = if (state.iosKeyboardText.isEmpty()) IosColors.textSecondary(isDark) else keyText,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.7f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Done",
                color = IosColors.Blue,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { state.dismissIosKeyboard() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Predictive strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val suggestions = listOf("iOS 26", "Liquid Glass", "Sounds great!")
            suggestions.forEach { word ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            state.playKeyClick()
                            val sep = if (state.iosKeyboardText.isEmpty() || state.iosKeyboardText.endsWith(" ")) "" else " "
                            state.updateIosKeyboardText(state.iosKeyboardText + sep + word + " ")
                        }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(word, color = keyText, fontSize = 13.sp, maxLines = 1)
                }
            }
        }

        when (page) {
            KeyboardPage.EMOJI -> {
                val emojis = listOf(
                    "😀", "😂", "🥰", "😎", "🤩", "🥳", "🤔", "🙌",
                    "❤️", "🔥", "✨", "🎉", "👍", "👏", "💯", "🚀",
                    "📱", "🎵", "📸", "☀️", "🌊", "🌈", "☕", "🍕"
                )
                emojis.chunked(8).forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        row.forEach { em ->
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        state.playKeyClick()
                                        state.updateIosKeyboardText(state.iosKeyboardText + em)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(em, fontSize = 24.sp)
                            }
                        }
                    }
                }
            }

            else -> {
                val rows = when (page) {
                    KeyboardPage.LETTERS -> listOf(
                        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                        listOf("z", "x", "c", "v", "b", "n", "m")
                    )
                    KeyboardPage.NUMBERS -> listOf(
                        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
                        listOf("-", "/", ":", ";", "(", ")", "$", "&", "@", "\""),
                        listOf(".", ",", "?", "!", "'")
                    )
                    KeyboardPage.SYMBOLS -> listOf(
                        listOf("[", "]", "{", "}", "#", "%", "^", "*", "+", "="),
                        listOf("_", "\\", "|", "~", "<", ">", "€", "£", "¥", "•"),
                        listOf(".", ",", "?", "!", "'")
                    )
                    else -> emptyList()
                }

                // Row 1
                KeyRow(
                    keys = rows[0],
                    shifted = shifted && page == KeyboardPage.LETTERS,
                    keyBg = keyBg,
                    keyText = keyText,
                    onKey = { k ->
                        state.playKeyClick()
                        state.updateIosKeyboardText(state.iosKeyboardText + k)
                        if (shifted) shifted = false
                    }
                )

                // Row 2
                KeyRow(
                    keys = rows[1],
                    shifted = shifted && page == KeyboardPage.LETTERS,
                    keyBg = keyBg,
                    keyText = keyText,
                    horizontalPad = if (page == KeyboardPage.LETTERS) 18.dp else 4.dp,
                    onKey = { k ->
                        state.playKeyClick()
                        state.updateIosKeyboardText(state.iosKeyboardText + k)
                        if (shifted) shifted = false
                    }
                )

                // Row 3 with Shift / Symbols + Backspace
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(42.dp)
                            .shadow(1.dp, RoundedCornerShape(6.dp))
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (shifted && page == KeyboardPage.LETTERS) Color.White else funcKeyBg)
                            .clickable {
                                state.playKeyClick()
                                when (page) {
                                    KeyboardPage.LETTERS -> shifted = !shifted
                                    KeyboardPage.NUMBERS -> page = KeyboardPage.SYMBOLS
                                    KeyboardPage.SYMBOLS -> page = KeyboardPage.NUMBERS
                                    else -> {}
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        when (page) {
                            KeyboardPage.LETTERS -> Icon(
                                Icons.Rounded.ArrowUpward,
                                null,
                                tint = if (shifted) Color.Black else keyText,
                                modifier = Modifier.size(20.dp)
                            )
                            KeyboardPage.NUMBERS -> Text("#+=", color = keyText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            else -> Text("123", color = keyText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    rows[2].forEach { raw ->
                        val label = if (shifted && page == KeyboardPage.LETTERS) raw.uppercase() else raw
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .shadow(1.dp, RoundedCornerShape(6.dp))
                                .clip(RoundedCornerShape(6.dp))
                                .background(keyBg)
                                .clickable {
                                    state.playKeyClick()
                                    state.updateIosKeyboardText(state.iosKeyboardText + label)
                                    if (shifted) shifted = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = keyText, fontSize = 20.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(42.dp)
                            .shadow(1.dp, RoundedCornerShape(6.dp))
                            .clip(RoundedCornerShape(6.dp))
                            .background(funcKeyBg)
                            .clickable {
                                state.playKeyClick()
                                if (state.iosKeyboardText.isNotEmpty()) {
                                    state.updateIosKeyboardText(state.iosKeyboardText.dropLast(1))
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Backspace, null, tint = keyText, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Bottom Control Row: 123/ABC, Emoji, Space, Return
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(funcKeyBg)
                    .clickable {
                        state.playKeyClick()
                        page = if (page == KeyboardPage.LETTERS) KeyboardPage.NUMBERS else KeyboardPage.LETTERS
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (page == KeyboardPage.LETTERS) "123" else "ABC",
                    color = keyText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(funcKeyBg)
                    .clickable {
                        state.playKeyClick()
                        page = if (page == KeyboardPage.EMOJI) KeyboardPage.LETTERS else KeyboardPage.EMOJI
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SentimentSatisfiedAlt, null, tint = keyText, modifier = Modifier.size(20.dp))
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .shadow(1.dp, RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
                    .background(keyBg)
                    .clickable {
                        state.playKeyClick()
                        state.updateIosKeyboardText(state.iosKeyboardText + " ")
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("space", color = keyText, fontSize = 15.sp)
            }

            Box(
                modifier = Modifier
                    .width(84.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(IosColors.Blue)
                    .clickable {
                        state.playKeyClick()
                        state.submitIosKeyboard()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardReturn, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun KeyRow(
    keys: List<String>,
    shifted: Boolean,
    keyBg: Color,
    keyText: Color,
    horizontalPad: androidx.compose.ui.unit.Dp = 4.dp,
    onKey: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPad, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        keys.forEach { raw ->
            val label = if (shifted) raw.uppercase() else raw
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .shadow(1.dp, RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
                    .background(keyBg)
                    .clickable { onKey(label) },
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = keyText, fontSize = 20.sp)
            }
        }
    }
}
