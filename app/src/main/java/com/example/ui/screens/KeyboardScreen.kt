package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogFactory
import com.example.model.KeyVisualStyle
import com.example.model.KeyboardEditorState
import com.example.model.KeyboardPreset
import com.example.ui.components.parseHexColor
import com.example.ui.components.toPersianDigits
import com.example.util.ExportUtils

private val persianRows = listOf(
    listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج"),
    listOf("ش", "س", "ی", "ب", "ل", "ا", "ت", "ن", "م", "ک", "گ"),
    listOf("ظ", "ط", "ز", "ر", "ذ", "د", "پ", "و", "چ")
)

private val englishRows = listOf(
    listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
    listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
    listOf("Z", "X", "C", "V", "B", "N", "M")
)

private val numberRowFa = listOf("۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹", "۰")
private val numberRowEn = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")

@Composable
fun KeyboardScreen(
    state: KeyboardEditorState,
    onApplyPreset: (KeyboardPreset) -> Unit,
    onUpdateEditor: ((KeyboardEditorState) -> KeyboardEditorState) -> Unit,
    onSaveKeyboard: () -> Unit,
    onKeyFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var previewText by remember { mutableStateOf("سلام! این کیبورد فارسی پوکو استودیو است") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Editor, 1 = 500 Keyboards

    val accentOptions = listOf("#FFD600", "#00E5FF", "#34D399", "#A78BFA", "#FB7185", "#FB923C", "#38BDF8")
    val bgOptions = listOf("#0E1525", "#05070B", "#1E1B2E", "#0C2326", "#23141B", "#F1F5F9", "#FFFBEB")
    val keyOptions = listOf("#1D2840", "#141A24", "#2E294E", "#133B3F", "#3B202C", "#FFFFFF", "#FEF3C7")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Mode Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("ویرایشگر کامل کیبورد") },
                    leadingIcon = { Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("۵۰۰ نمونه کیبورد") },
                    leadingIcon = { Icon(Icons.Rounded.Keyboard, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f)
                )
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
                                "مدل #${toPersianDigits(state.presetId)} • سبک ${state.visualStyle.labelFa} • تست زنده تایپ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            onClick = {
                                onUpdateEditor { it.copy(persianLayout = !it.persianLayout) }
                            },
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (state.persianLayout) "فارسی" else "EN", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    // Live Typing Output Area
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = previewText.ifEmpty { "روی کلیدهای پایین بزنید و تایپ را تست کنید..." },
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (previewText.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Live Interactive Custom-Styled Keyboard
                    LiveInteractiveKeyboard(
                        state = state,
                        onKeyPress = { key ->
                            onKeyFeedback()
                            previewText += key
                        },
                        onBackspace = {
                            onKeyFeedback()
                            if (previewText.isNotEmpty()) previewText = previewText.dropLast(1)
                        },
                        onSpace = {
                            onKeyFeedback()
                            previewText += " "
                        },
                        onEnter = {
                            onKeyFeedback()
                            previewText += "\n"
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
                                .testTag("save_keyboard_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("ذخیره تنظیمات")
                        }
                        OutlinedButton(
                            onClick = {
                                ExportUtils.shareText(
                                    context,
                                    "اشتراک کیبورد Poco Studio",
                                    "کیبورد: ${state.name} (#${state.presetId})\nسبک: ${state.visualStyle.labelFa}\nرنگ پس‌زمینه: ${state.backgroundHex}\nرنگ کلید: ${state.keyHex}\nرنگ کلید اصلی: ${state.accentKeyHex}"
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("اشتراک‌گذاری")
                        }
                    }
                }
            }
        }

        if (selectedTab == 0) {
            // FULL KEYBOARD EDITOR
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("ویرایش تمام اجزای کیبورد", style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = state.name,
                            onValueChange = { v -> onUpdateEditor { it.copy(name = v) } },
                            label = { Text("نام کیبورد") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("سبک طراحی کلیدها", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(KeyVisualStyle.entries) { style ->
                                FilterChip(
                                    selected = state.visualStyle == style,
                                    onClick = { onUpdateEditor { it.copy(visualStyle = style) } },
                                    label = { Text(style.labelFa) }
                                )
                            }
                        }

                        ColorPickerRow("رنگ پس‌زمینه کیبورد", bgOptions, state.backgroundHex) { hex ->
                            val isLight = hex == "#F1F5F9" || hex == "#FFFBEB"
                            onUpdateEditor {
                                it.copy(
                                    backgroundHex = hex,
                                    textHex = if (isLight) "#0F172A" else "#F8FAFC"
                                )
                            }
                        }

                        ColorPickerRow("رنگ کلیدها", keyOptions, state.keyHex) { hex ->
                            onUpdateEditor { it.copy(keyHex = hex) }
                        }

                        ColorPickerRow("رنگ کلید ویژه (اینتر / فضا)", accentOptions, state.accentKeyHex) { hex ->
                            onUpdateEditor { it.copy(accentKeyHex = hex) }
                        }

                        EditorSlider("ارتفاع کیبورد", "${toPersianDigits(state.heightDp)} dp", state.heightDp.toFloat(), 190f..320f) { v ->
                            onUpdateEditor { it.copy(heightDp = v.toInt()) }
                        }
                        EditorSlider("فاصله بین کلیدها", "${toPersianDigits(state.keyGapDp)} dp", state.keyGapDp.toFloat(), 2f..10f) { v ->
                            onUpdateEditor { it.copy(keyGapDp = v.toInt()) }
                        }
                        EditorSlider("گردی گوشه کلیدها", "${toPersianDigits(state.cornerRadiusDp)} dp", state.cornerRadiusDp.toFloat(), 0f..22f) { v ->
                            onUpdateEditor { it.copy(cornerRadiusDp = v.toInt()) }
                        }
                        EditorSlider("اندازه فونت کلیدها", "${toPersianDigits(state.fontScalePct)}%", state.fontScalePct.toFloat(), 80f..135f) { v ->
                            onUpdateEditor { it.copy(fontScalePct = v.toInt()) }
                        }

                        ToggleRow("نمایش ردیف اعداد", state.showNumberRow) { v ->
                            onUpdateEditor { it.copy(showNumberRow = v) }
                        }
                        ToggleRow("صدای کلیک کلیدها", state.soundEnabled) { v ->
                            onUpdateEditor { it.copy(soundEnabled = v) }
                        }
                        ToggleRow("لرزش ملایم (هپتیک)", state.hapticEnabled) { v ->
                            onUpdateEditor { it.copy(hapticEnabled = v) }
                        }
                    }
                }
            }
        } else {
            // 500 KEYBOARD PRESETS BROWSER
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("جستجو در ۵۰۰ نمونه کیبورد...") },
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

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun LiveInteractiveKeyboard(
    state: KeyboardEditorState,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
    onToggleLang: () -> Unit
) {
    val bgColor = parseHexColor(state.backgroundHex, Color(0xFF0E1525))
    val keyColor = parseHexColor(state.keyHex, Color(0xFF1D2840))
    val accentColor = parseHexColor(state.accentKeyHex, Color(0xFFFFD600))
    val textColor = parseHexColor(state.textHex, Color.White)
    val borderColor = parseHexColor(state.borderHex, Color(0xFF334155))
    val gap = state.keyGapDp.coerceIn(2, 10).dp
    val radius = state.cornerRadiusDp.coerceIn(0, 22).dp
    val fontSize = (14f * (state.fontScalePct / 100f)).coerceIn(11f, 20f).sp

    val rows = if (state.persianLayout) persianRows else englishRows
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
                .height(state.heightDp.coerceIn(190, 320).dp)
                .clip(RoundedCornerShape(18.dp))
                .background(bgBrush)
                .border(1.dp, borderColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .padding(horizontal = 6.dp, vertical = 8.dp),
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

            rows.forEachIndexed { rowIdx, rowKeys ->
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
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
                    if (rowIdx == rows.lastIndex) {
                        Box(
                            modifier = Modifier
                                .weight(1.4f)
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

            // Bottom Space / Lang / Enter row
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(keyColor)
                        .border(1.dp, borderColor.copy(alpha = 0.55f), keyShape)
                        .clickable(onClick = onToggleLang),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (state.persianLayout) "EN" else "فا", color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(4.5f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(keyColor)
                        .border(1.dp, borderColor.copy(alpha = 0.55f), keyShape)
                        .clickable(onClick = onSpace),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.SpaceBar, contentDescription = "فاصله", tint = textColor.copy(alpha = 0.65f), modifier = Modifier.size(16.dp))
                        Text(if (state.persianLayout) "فارسی • Poco" else "English • Poco", color = textColor.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1.8f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(accentColor)
                        .clickable(onClick = onEnter),
                    contentAlignment = Alignment.Center
                ) {
                    Text("تأیید", color = Color(0xFF0A0E17), fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
