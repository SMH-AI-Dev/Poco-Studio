package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogFactory
import com.example.data.local.SavedKeyboardEntity
import com.example.model.KeyVisualStyle
import com.example.model.KeyboardEditorState
import com.example.model.KeyboardPreset
import com.example.model.KeyboardSnippet
import com.example.ui.LocalStudioStrings
import com.example.ui.components.parseHexColor
import com.example.ui.components.toPersianDigits
import com.example.util.ExportUtils
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class KeyboardInputMode { LETTERS, SYMBOLS, EMOJI }

private val persianRows = listOf(
    listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
    listOf("ش", "س", "ی", "ب", "ل", "ا", "ت", "ن", "م", "ک", "گ"),
    listOf("ظ", "ط", "ز", "ر", "ذ", "د", "پ", "و", "چ")
)

private val persianShiftRows = listOf(
    listOf("آ", "ژ", "ئ", "ؤ", "ء", "ۀ", "ة", "ك", "ي", "إ", "أ"),
    listOf("ً", "ٌ", "ٍ", "َ", "ُ", "ِ", "ّ", "ْ", "ٰ", "«", "»"),
    listOf("،", "؛", "؟", "٪", "٫", "٬", "!", "ـ", "×")
)

private val englishRows = listOf(
    listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
    listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
    listOf("z", "x", "c", "v", "b", "n", "m")
)

private val symbolRowsFa = listOf(
    listOf("۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹", "۰"),
    listOf("@", "#", "﷼", "٪", "&", "-", "+", "(", ")", "/"),
    listOf("*", "«", "»", ":", "؛", "!", "؟", "،", ".")
)

private val symbolRowsEn = listOf(
    listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
    listOf("@", "#", "$", "€", "_", "&", "-", "+", "(", ")"),
    listOf("*", "\"", "'", ":", ";", "!", "?", ",", ".")
)

private val emojiRows = listOf(
    listOf("😀", "😂", "🥰", "😎", "🤩", "😍", "🙏", "👍"),
    listOf("❤️", "🔥", "✨", "🎉", "🚀", "💎", "⚡", "🌟"),
    listOf("😊", "🤝", "👏", "💯", "🙌", "🥳", "🤗", "💫"),
    listOf("📱", "💻", "🎨", "⌨️", "🎵", "🌙", "☀️", "🌈"),
    listOf("🌸", "🍀", "☕", "🏆", "🎯", "💡", "🛠️", "🇮🇷")
)

private val numberRowFa = listOf("۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹", "۰")
private val numberRowEn = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

private fun insertAtCursor(value: TextFieldValue, insert: String): TextFieldValue {
    val start = value.selection.min.coerceIn(0, value.text.length)
    val end = value.selection.max.coerceIn(start, value.text.length)
    val newText = value.text.replaceRange(start, end, insert)
    val newCursor = (start + insert.length).coerceIn(0, newText.length)
    return TextFieldValue(text = newText, selection = TextRange(newCursor))
}

private fun deleteAtCursor(value: TextFieldValue): TextFieldValue {
    val start = value.selection.min.coerceIn(0, value.text.length)
    val end = value.selection.max.coerceIn(start, value.text.length)
    if (start != end) {
        val newText = value.text.removeRange(start, end)
        return TextFieldValue(text = newText, selection = TextRange(start))
    }
    if (start == 0) return value
    // Handle surrogate pairs (emojis) cleanly
    val prevIndex = if (start >= 2 && Character.isLowSurrogate(value.text[start - 1])) start - 2 else start - 1
    val safePrev = prevIndex.coerceAtLeast(0)
    val newText = value.text.removeRange(safePrev, start)
    return TextFieldValue(text = newText, selection = TextRange(safePrev))
}

private fun moveCursor(value: TextFieldValue, delta: Int): TextFieldValue {
    val target = (value.selection.start + delta).coerceIn(0, value.text.length)
    return value.copy(selection = TextRange(target))
}

@Composable
fun KeyboardScreen(
    state: KeyboardEditorState,
    savedKeyboards: List<SavedKeyboardEntity>,
    snippets: List<KeyboardSnippet>,
    onAddSnippet: (String) -> Unit,
    onDeleteSnippet: (String) -> Unit,
    onApplyPreset: (KeyboardPreset) -> Unit,
    onUpdateEditor: ((KeyboardEditorState) -> KeyboardEditorState) -> Unit,
    onSaveKeyboard: () -> Unit,
    onLoadSavedKeyboard: (SavedKeyboardEntity) -> Unit,
    onDeleteSavedKeyboard: (String) -> Unit,
    onKeyFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalStudioStrings.current
    val initialText = if (s.isEn) "Hi! Try the Poco Studio keyboard" else "سلام! این کیبورد فارسی پوکو استودیو است"
    var previewField by remember {
        mutableStateOf(TextFieldValue(initialText, TextRange(initialText.length)))
    }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Editor, 1 = 500 Keyboards, 2 = Saved
    var wpmStartMs by remember { mutableStateOf(0L) }
    var wpmTypedChars by remember { mutableStateOf(0) }
    var wpmLastTickMs by remember { mutableStateOf(0L) }

    val liveWpm = remember(wpmStartMs, wpmTypedChars, wpmLastTickMs) {
        if (wpmStartMs == 0L || wpmTypedChars < 2) 0
        else {
            val minutes = ((wpmLastTickMs - wpmStartMs).coerceAtLeast(1500L)) / 60_000.0
            ((wpmTypedChars / 5.0) / minutes).toInt().coerceIn(0, 260)
        }
    }

    val accentOptions = listOf("#FFD600", "#00E5FF", "#34D399", "#A78BFA", "#FB7185", "#FB923C", "#38BDF8")
    val bgOptions = listOf("#0E1525", "#05070B", "#1E1B2E", "#0C2326", "#23141B", "#F1F5F9", "#FFFBEB")
    val keyOptions = listOf("#1D2840", "#141A24", "#2E294E", "#133B3F", "#3B202C", "#FFFFFF", "#FEF3C7")

    val charCount = previewField.text.length
    val wordCount = remember(previewField.text) {
        previewField.text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }
    val dateFmt = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + 3-Tab Mode Switcher
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text(s.kbTabEditor, maxLines = 1) },
                        leadingIcon = { Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("kb_tab_editor")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text(s.kbTabCatalog, maxLines = 1) },
                        leadingIcon = { Icon(Icons.Rounded.Keyboard, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("kb_tab_catalog")
                    )
                }
                item {
                    FilterChip(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        label = { Text("${s.kbTabSaved} (${s.num(savedKeyboards.size)})", maxLines = 1) },
                        leadingIcon = { Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("kb_tab_saved")
                    )
                }
            }
        }

        // Live Interactive Typing Test Box + On-Screen Keyboard Preview
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "#${s.num(state.presetId)} • ${if (s.isEn) state.visualStyle.name else state.visualStyle.labelFa} • ${s.kbSubtitleHint}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            onClick = {
                                onUpdateEditor { it.copy(persianLayout = !it.persianLayout) }
                            },
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("kb_lang_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = "تغییر زبان", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (state.persianLayout) "فارسی" else "EN", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    // Live Typing Output Area with cursor arrows, Clear, and counters
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (previewField.text.isEmpty()) {
                                Text(
                                    text = s.kbPlaceholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BasicTextField(
                                value = previewField,
                                onValueChange = { previewField = it },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kb_preview_input")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${s.num(charCount)} ${s.kbCharsLabel} • ${s.num(wordCount)} ${s.kbWordsLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        onKeyFeedback()
                                        previewField = moveCursor(previewField, -1)
                                    },
                                    modifier = Modifier.testTag("kb_cursor_prev")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = "حرکت مکان‌نما به قبل",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onKeyFeedback()
                                        previewField = moveCursor(previewField, 1)
                                    },
                                    modifier = Modifier.testTag("kb_cursor_next")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                        contentDescription = "حرکت مکان‌نما به بعد",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onKeyFeedback()
                                        previewField = TextFieldValue("")
                                        wpmStartMs = 0L
                                        wpmTypedChars = 0
                                        wpmLastTickMs = 0L
                                    },
                                    modifier = Modifier.testTag("kb_clear_text")
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = if (s.isEn) "Clear text" else "پاک کردن کل متن",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        // Live WPM Speed Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Speed,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${s.num(liveWpm)} WPM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("kb_wpm_badge")
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (wpmStartMs > 0L) {
                                    IconButton(
                                        onClick = {
                                            wpmStartMs = 0L
                                            wpmTypedChars = 0
                                            wpmLastTickMs = 0L
                                        },
                                        modifier = Modifier.testTag("kb_wpm_reset")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Refresh,
                                            contentDescription = if (s.isEn) "Reset WPM" else "ریست سرعت تایپ",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Poco Keyboard", previewField.text))
                                        Toast.makeText(
                                            context,
                                            if (s.isEn) "Copied text" else "متن کپی شد",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.testTag("kb_copy_text")
                                ) {
                                    Icon(
                                        Icons.Rounded.ContentCopy,
                                        contentDescription = if (s.isEn) "Copy text" else "کپی متن",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                        if (clip.isNotBlank()) {
                                            previewField = insertAtCursor(previewField, clip)
                                        }
                                    },
                                    modifier = Modifier.testTag("kb_paste_text")
                                ) {
                                    Icon(
                                        Icons.Rounded.ContentPaste,
                                        contentDescription = if (s.isEn) "Paste clipboard" else "چسباندن",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onAddSnippet(previewField.text) },
                                    modifier = Modifier.testTag("kb_save_snippet")
                                ) {
                                    Icon(
                                        Icons.Rounded.LibraryAdd,
                                        contentDescription = if (s.isEn) "Save as snippet" else "ذخیره عبارت سریع",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Clipboard Quick Snippets Bar
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(snippets, key = { it.id }) { snippet ->
                            Surface(
                                onClick = {
                                    onKeyFeedback()
                                    previewField = insertAtCursor(previewField, snippet.text)
                                },
                                shape = RoundedCornerShape(100.dp),
                                color = if (snippet.isStarter) MaterialTheme.colorScheme.surfaceVariant
                                else MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.testTag("kb_snippet_${snippet.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        start = 12.dp,
                                        end = if (snippet.isStarter) 12.dp else 4.dp,
                                        top = 6.dp,
                                        bottom = 6.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = snippet.text,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!snippet.isStarter) {
                                        IconButton(
                                            onClick = { onDeleteSnippet(snippet.id) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = if (s.isEn) "Delete snippet" else "حذف عبارت",
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Live Interactive Custom-Styled Keyboard
                    LiveInteractiveKeyboard(
                        state = state,
                        onKeyPress = { key ->
                            onKeyFeedback()
                            val now = System.currentTimeMillis()
                            if (wpmStartMs == 0L) wpmStartMs = now
                            wpmTypedChars += key.length
                            wpmLastTickMs = now
                            previewField = insertAtCursor(previewField, key)
                        },
                        onBackspace = {
                            onKeyFeedback()
                            previewField = deleteAtCursor(previewField)
                        },
                        onSpace = {
                            onKeyFeedback()
                            val now = System.currentTimeMillis()
                            if (wpmStartMs == 0L) wpmStartMs = now
                            wpmTypedChars += 1
                            wpmLastTickMs = now
                            previewField = insertAtCursor(previewField, " ")
                        },
                        onZwnj = {
                            onKeyFeedback()
                            previewField = insertAtCursor(previewField, "\u200C")
                        },
                        onEnter = {
                            onKeyFeedback()
                            previewField = insertAtCursor(previewField, "\n")
                        },
                        onToggleLang = {
                            onKeyFeedback()
                            onUpdateEditor { it.copy(persianLayout = !it.persianLayout) }
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSaveKeyboard,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_keyboard_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.kbSaveLibrary, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                ExportUtils.shareText(
                                    context,
                                    "Poco Studio Keyboard",
                                    "Keyboard: ${state.name} (#${state.presetId})\nStyle: ${state.visualStyle.name}\nBG: ${state.backgroundHex}\nKey: ${state.keyHex}\nAccent: ${state.accentKeyHex}"
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.share, maxLines = 1)
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                // FULL KEYBOARD EDITOR
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(s.kbEditorTitle, style = MaterialTheme.typography.titleMedium)

                            OutlinedTextField(
                                value = state.name,
                                onValueChange = { v -> onUpdateEditor { it.copy(name = v) } },
                                label = { Text(s.kbNameLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(s.kbKeyStyleLabel, style = MaterialTheme.typography.titleSmall)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(KeyVisualStyle.entries) { style ->
                                    FilterChip(
                                        selected = state.visualStyle == style,
                                        onClick = { onUpdateEditor { it.copy(visualStyle = style) } },
                                        label = { Text(if (s.isEn) style.name else style.labelFa) }
                                    )
                                }
                            }

                            ColorPickerRow(s.kbBgColorLabel, bgOptions, state.backgroundHex) { hex ->
                                val isLight = hex == "#F1F5F9" || hex == "#FFFBEB"
                                onUpdateEditor {
                                    it.copy(
                                        backgroundHex = hex,
                                        textHex = if (isLight) "#0F172A" else "#F8FAFC"
                                    )
                                }
                            }

                            ColorPickerRow(s.kbKeyColorLabel, keyOptions, state.keyHex) { hex ->
                                onUpdateEditor { it.copy(keyHex = hex) }
                            }

                            ColorPickerRow(s.kbAccentColorLabel, accentOptions, state.accentKeyHex) { hex ->
                                onUpdateEditor { it.copy(accentKeyHex = hex) }
                            }

                            EditorSlider(s.kbHeightLabel, "${s.num(state.heightDp)} dp", state.heightDp.toFloat(), 210f..340f) { v ->
                                onUpdateEditor { it.copy(heightDp = v.toInt()) }
                            }
                            EditorSlider(s.kbGapLabel, "${s.num(state.keyGapDp)} dp", state.keyGapDp.toFloat(), 2f..10f) { v ->
                                onUpdateEditor { it.copy(keyGapDp = v.toInt()) }
                            }
                            EditorSlider(s.kbCornerLabel, "${s.num(state.cornerRadiusDp)} dp", state.cornerRadiusDp.toFloat(), 0f..22f) { v ->
                                onUpdateEditor { it.copy(cornerRadiusDp = v.toInt()) }
                            }
                            EditorSlider(s.kbFontScaleLabel, "${s.num(state.fontScalePct)}%", state.fontScalePct.toFloat(), 80f..135f) { v ->
                                onUpdateEditor { it.copy(fontScalePct = v.toInt()) }
                            }

                            ToggleRow(s.kbShowNumbers, state.showNumberRow) { v ->
                                onUpdateEditor { it.copy(showNumberRow = v) }
                            }
                            ToggleRow(s.kbSoundEnabled, state.soundEnabled) { v ->
                                onUpdateEditor { it.copy(soundEnabled = v) }
                            }
                            ToggleRow(s.kbHapticEnabled, state.hapticEnabled) { v ->
                                onUpdateEditor { it.copy(hapticEnabled = v) }
                            }
                        }
                    }
                }
            }

            1 -> {
                // 500 KEYBOARD PRESETS BROWSER
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(s.kbSearchPlaceholder) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val q = searchQuery.trim().lowercase()
                val filtered = CatalogFactory.keyboards.filter {
                    q.isEmpty() || it.nameFa.lowercase().contains(q) || it.nameEn.lowercase().contains(q) || it.id.toString() == q
                }
                items(filtered, key = { it.id }) { kb ->
                    val isActive = kb.id == state.presetId
                    Card(
                        onClick = { onApplyPreset(kb) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        border = if (isActive) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(parseHexColor(kb.backgroundHex))
                                    .border(2.dp, parseHexColor(kb.accentKeyHex), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(28.dp)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(kb.cornerRadiusDp.coerceAtMost(8).dp))
                                        .background(parseHexColor(kb.keyHex))
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(kb.nameFa, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(
                                    "${kb.visualStyle.labelFa} • ${kb.categoryFa} • ارتفاع ${toPersianDigits(kb.heightDp)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isActive) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "فعال", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            else -> {
                // SAVED CUSTOM KEYBOARDS LIBRARY
                if (savedKeyboards.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(42.dp)
                                )
                                Text(s.kbSavedEmptyTitle, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                Text(
                                    s.kbSavedEmptySub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { selectedTab = 0 },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(s.kbGoToEditor)
                                }
                            }
                        }
                    }
                } else {
                    items(savedKeyboards, key = { it.id }) { entity ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Swatch Preview
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(parseHexColor(entity.backgroundHex))
                                            .border(2.dp, parseHexColor(entity.accentKeyHex), RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(parseHexColor(entity.keyHex))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(parseHexColor(entity.accentKeyHex))
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entity.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "مدل #${toPersianDigits(entity.presetId)} • ارتفاع ${toPersianDigits(entity.heightDp)} dp • ${if (entity.persianLayout) "فارسی" else "EN"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            dateFmt.format(Date(entity.updatedAtMs)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onLoadSavedKeyboard(entity) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("load_saved_kb_${entity.id}")
                                    ) {
                                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(s.kbLoadButton)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            ExportUtils.shareText(
                                                context,
                                                "اشتراک کیبورد ذخیره‌شده",
                                                "نام: ${entity.name}\nمدل: #${entity.presetId}\nسبک: ${entity.visualStyle}\nپس‌زمینه: ${entity.backgroundHex}\nکلید: ${entity.keyHex}\nاکسنت: ${entity.accentKeyHex}"
                                            )
                                        },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = "اشتراک‌گذاری کیبورد", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { onDeleteSavedKeyboard(entity.id) },
                                        modifier = Modifier.testTag("delete_saved_kb_${entity.id}")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Delete,
                                            contentDescription = "حذف کیبورد",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun LiveInteractiveKeyboard(
    state: KeyboardEditorState,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onSpace: () -> Unit,
    onZwnj: () -> Unit,
    onEnter: () -> Unit,
    onToggleLang: () -> Unit
) {
    var inputMode by remember { mutableStateOf(KeyboardInputMode.LETTERS) }
    var shiftActive by remember { mutableStateOf(false) }

    val bgColor = parseHexColor(state.backgroundHex, Color(0xFF0E1525))
    val keyColor = parseHexColor(state.keyHex, Color(0xFF1D2840))
    val accentColor = parseHexColor(state.accentKeyHex, Color(0xFFFFD600))
    val textColor = parseHexColor(state.textHex, Color.White)
    val borderColor = parseHexColor(state.borderHex, Color(0xFF334155))
    val gap = state.keyGapDp.coerceIn(2, 10).dp
    val radius = state.cornerRadiusDp.coerceIn(0, 22).dp
    val fontSize = (14f * (state.fontScalePct / 100f)).coerceIn(11f, 20f).sp

    val numbers = if (state.persianLayout) numberRowFa else numberRowEn
    val keyShape = RoundedCornerShape(radius)
    val bgBrush = if (state.visualStyle == KeyVisualStyle.RGB) {
        Brush.linearGradient(listOf(bgColor, accentColor.copy(alpha = 0.25f), Color(0xFF00E5FF).copy(alpha = 0.18f)))
    } else {
        Brush.verticalGradient(listOf(bgColor, bgColor))
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(state.heightDp.coerceIn(210, 340).dp)
                .clip(RoundedCornerShape(18.dp))
                .background(bgBrush)
                .border(1.dp, borderColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            AnimatedContent(
                targetState = inputMode,
                transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(if (state.showNumberRow && inputMode == KeyboardInputMode.LETTERS) 4f else 3f),
                label = "kb_mode_transition"
            ) { mode ->
                when (mode) {
                    KeyboardInputMode.LETTERS -> {
                        val activeRows = when {
                            state.persianLayout && shiftActive -> persianShiftRows
                            state.persianLayout -> persianRows
                            shiftActive -> englishRows.map { row -> row.map { it.uppercase() } }
                            else -> englishRows
                        }
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(gap)
                        ) {
                            if (state.showNumberRow) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(gap)
                                ) {
                                    numbers.forEach { num ->
                                        KeyCap(
                                            label = num,
                                            keyColor = keyColor.copy(alpha = 0.86f),
                                            textColor = textColor.copy(alpha = 0.9f),
                                            borderColor = borderColor,
                                            shape = keyShape,
                                            style = state.visualStyle,
                                            fontSize = fontSize,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onKeyPress(num) }
                                        )
                                    }
                                }
                            }

                            activeRows.forEachIndexed { rowIdx, rowKeys ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(gap)
                                ) {
                                    if (rowIdx == activeRows.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1.35f)
                                                .fillMaxSize()
                                                .clip(keyShape)
                                                .background(if (shiftActive) accentColor else keyColor)
                                                .border(1.dp, borderColor.copy(alpha = 0.6f), keyShape)
                                                .clickable { shiftActive = !shiftActive }
                                                .testTag("kb_shift_key"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.KeyboardArrowUp,
                                                contentDescription = if (shiftActive) "غیرفعال‌سازی حروف دوم" else "کلید شیفت",
                                                tint = if (shiftActive) Color(0xFF0A0E17) else textColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    rowKeys.forEach { label ->
                                        KeyCap(
                                            label = label,
                                            keyColor = keyColor,
                                            textColor = textColor,
                                            borderColor = borderColor,
                                            shape = keyShape,
                                            style = state.visualStyle,
                                            fontSize = fontSize,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onKeyPress(label) }
                                        )
                                    }
                                    if (rowIdx == activeRows.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1.35f)
                                                .fillMaxSize()
                                                .clip(keyShape)
                                                .background(accentColor.copy(alpha = 0.25f))
                                                .border(1.dp, accentColor.copy(alpha = 0.65f), keyShape)
                                                .clickable(onClick = onBackspace)
                                                .testTag("kb_backspace_key"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "پاک کردن", tint = accentColor, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    KeyboardInputMode.SYMBOLS -> {
                        val sRows = if (state.persianLayout) symbolRowsFa else symbolRowsEn
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(gap)
                        ) {
                            sRows.forEachIndexed { rIdx, sRow ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(gap)
                                ) {
                                    sRow.forEach { sym ->
                                        KeyCap(
                                            label = sym,
                                            keyColor = keyColor,
                                            textColor = textColor,
                                            borderColor = borderColor,
                                            shape = keyShape,
                                            style = state.visualStyle,
                                            fontSize = fontSize,
                                            modifier = Modifier.weight(1f),
                                            onClick = { onKeyPress(sym) }
                                        )
                                    }
                                    if (rIdx == sRows.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1.3f)
                                                .fillMaxSize()
                                                .clip(keyShape)
                                                .background(accentColor.copy(alpha = 0.25f))
                                                .border(1.dp, accentColor.copy(alpha = 0.65f), keyShape)
                                                .clickable(onClick = onBackspace),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "پاک کردن", tint = accentColor, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    KeyboardInputMode.EMOJI -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(gap)
                        ) {
                            emojiRows.forEach { eRow ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(gap)
                                ) {
                                    eRow.forEach { emoji ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                                .clip(keyShape)
                                                .background(keyColor.copy(alpha = 0.5f))
                                                .clickable { onKeyPress(emoji) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = emoji, fontSize = 18.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Control Row: Symbols | Emoji | Lang | ZWNJ (in FA) | Space | Enter
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                // Symbols toggle (?123 / ABC)
                Box(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(if (inputMode == KeyboardInputMode.SYMBOLS) accentColor else keyColor)
                        .border(1.dp, borderColor.copy(alpha = 0.55f), keyShape)
                        .clickable {
                            inputMode = if (inputMode == KeyboardInputMode.SYMBOLS) KeyboardInputMode.LETTERS else KeyboardInputMode.SYMBOLS
                        }
                        .testTag("kb_symbols_key"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (inputMode == KeyboardInputMode.SYMBOLS) "ABC" else if (state.persianLayout) "?۱۲۳" else "?123",
                        color = if (inputMode == KeyboardInputMode.SYMBOLS) Color(0xFF0A0E17) else textColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Emoji toggle
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(if (inputMode == KeyboardInputMode.EMOJI) accentColor else keyColor)
                        .border(1.dp, borderColor.copy(alpha = 0.55f), keyShape)
                        .clickable {
                            inputMode = if (inputMode == KeyboardInputMode.EMOJI) KeyboardInputMode.LETTERS else KeyboardInputMode.EMOJI
                        }
                        .testTag("kb_emoji_key"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.EmojiEmotions,
                        contentDescription = "پنل ایموجی",
                        tint = if (inputMode == KeyboardInputMode.EMOJI) Color(0xFF0A0E17) else accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Language Toggle
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(keyColor)
                        .border(1.dp, borderColor.copy(alpha = 0.55f), keyShape)
                        .clickable {
                            shiftActive = false
                            onToggleLang()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (state.persianLayout) "EN" else "فا", color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Spacebar
                Box(
                    modifier = Modifier
                        .weight(if (state.persianLayout) 2.5f else 3.55f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(keyColor)
                        .border(1.dp, borderColor.copy(alpha = 0.55f), keyShape)
                        .clickable(onClick = onSpace),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.SpaceBar, contentDescription = "فاصله", tint = textColor.copy(alpha = 0.65f), modifier = Modifier.size(15.dp))
                        Text(if (state.persianLayout) "فاصله" else "Space", color = textColor.copy(alpha = 0.85f), fontSize = 11.sp)
                    }
                }

                // Persian ZWNJ (Half-space) key
                if (state.persianLayout) {
                    Box(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxSize()
                            .clip(keyShape)
                            .background(keyColor)
                            .border(1.dp, accentColor.copy(alpha = 0.6f), keyShape)
                            .clickable(onClick = onZwnj)
                            .testTag("kb_zwnj_key"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("ن‌ف", color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Enter / Backspace (when in emoji panel show compact backspace too)
                Box(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(accentColor)
                        .clickable {
                            if (inputMode == KeyboardInputMode.EMOJI) onBackspace() else onEnter()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (inputMode == KeyboardInputMode.EMOJI) {
                        Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "حذف ایموجی", tint = Color(0xFF0A0E17), modifier = Modifier.size(18.dp))
                    } else {
                        Text("تأیید", color = Color(0xFF0A0E17), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyCap(
    label: String,
    keyColor: Color,
    textColor: Color,
    borderColor: Color,
    shape: RoundedCornerShape,
    style: KeyVisualStyle,
    fontSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = when (style) {
        KeyVisualStyle.OUTLINE -> Color.Transparent
        KeyVisualStyle.GLASS -> keyColor.copy(alpha = 0.52f)
        else -> keyColor
    }
    val stroke = when (style) {
        KeyVisualStyle.RGB, KeyVisualStyle.OUTLINE -> borderColor.copy(alpha = 0.9f)
        KeyVisualStyle.MECHANICAL -> Color.White.copy(alpha = 0.24f)
        else -> borderColor.copy(alpha = 0.32f)
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(shape)
            .background(bg)
            .border(if (style == KeyVisualStyle.FLAT) 0.dp else 1.dp, stroke, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = textColor, fontSize = fontSize, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ColorPickerRow(
    title: String,
    colors: List<String>,
    selectedHex: String,
    onPick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(colors) { hex ->
                val isSelected = selectedHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(if (isSelected) 3.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.35f), CircleShape)
                        .clickable { onPick(hex) }
                )
            }
        }
    }
}

@Composable
private fun EditorSlider(
    title: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(valueText, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun ToggleRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
