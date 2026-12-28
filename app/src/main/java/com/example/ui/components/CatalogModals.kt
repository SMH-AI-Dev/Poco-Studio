package com.example.ui.components

import android.graphics.Color as AndroidColor
import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.CustomThemeEntity
import com.example.model.WallpaperPreset
import com.example.ui.LocalStudioStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.ExportUtils
import com.example.util.WallpaperApplier
import com.example.util.WallpaperTarget
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val hexRegex = Regex("^#[0-9A-Fa-f]{6}$")

private fun hexToRgb(hex: String, fallback: Triple<Int, Int, Int>): Triple<Int, Int, Int> {
    return try {
        val c = AndroidColor.parseColor(hex)
        Triple(AndroidColor.red(c), AndroidColor.green(c), AndroidColor.blue(c))
    } catch (_: Exception) {
        fallback
    }
}

private fun rgbToHex(r: Int, g: Int, b: Int): String {
    return String.format(Locale.US, "#%02X%02X%02X", r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
}

@Composable
fun WallpaperPreviewDialog(
    preset: WallpaperPreset,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onApplyToLauncherPreview: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalStudioStrings.current
    val scope = rememberCoroutineScope()
    var showClock by remember { mutableStateOf(true) }
    var applyingTarget by remember { mutableStateOf<WallpaperTarget?>(null) }

    val nowTime = remember { SimpleDateFormat("HH:mm", Locale.US).format(Date()) }
    val nowDate = remember { SimpleDateFormat("EEEE, MMM d", Locale.US).format(Date()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full-bleed crisp wallpaper canvas
            WallpaperCanvas(preset = preset, modifier = Modifier.fillMaxSize())

            // Subtle top & bottom gradient scrims for readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.TopCenter)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.58f), Color.Transparent)))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.86f))))
            )

            // Top bar controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f)
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("wallpaper_preview_close")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = if (showClock) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.4f)
                    ) {
                        Row(
                            modifier = Modifier
                                .clickable { showClock = !showClock }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = s.toggleClockOverlay, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.toggleClockOverlay, color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.45f)) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = s.favoritesOnly,
                                tint = if (isFavorite) Color(0xFFFF4D6D) else Color.White
                            )
                        }
                    }

                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.45f)) {
                        IconButton(onClick = {
                            ExportUtils.shareText(
                                context,
                                "Poco Studio Wallpaper",
                                "${if (s.isEn) preset.nameEn else preset.nameFa} (#${preset.id})\nColors: ${preset.colorAHex}, ${preset.colorBHex}, ${preset.colorCHex}"
                            )
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = s.share, tint = Color.White)
                        }
                    }
                }
            }

            // Optional Lock Screen Clock Overlay Preview
            if (showClock) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 120.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (s.isEn) nowTime else nowTime.map {
                            if (it in '0'..'9') ('۰' + (it - '0')) else it
                        }.joinToString(""),
                        fontSize = 68.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White
                    )
                    Text(
                        text = nowDate,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Bottom Apply Sheet Actions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (s.isEn) preset.nameEn else preset.nameFa,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "#${s.num(preset.id)} • ${s.categoryChip(preset.categoryFa)} • ${preset.style.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.82f)
                )

                fun doApply(target: WallpaperTarget) {
                    if (applyingTarget != null) return
                    applyingTarget = target
                    scope.launch {
                        val res = WallpaperApplier.applyWallpaper(context, preset, target)
                        applyingTarget = null
                        if (res.isSuccess) {
                            val msg = when (target) {
                                WallpaperTarget.HOME -> s.wallpaperAppliedHome
                                WallpaperTarget.LOCK -> s.wallpaperAppliedLock
                                WallpaperTarget.BOTH -> s.wallpaperAppliedBoth
                            }
                            onApplyToLauncherPreview()
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(
                                context,
                                "${s.wallpaperApplyFailed}: ${res.exceptionOrNull()?.localizedMessage ?: ""}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { doApply(WallpaperTarget.HOME) },
                        enabled = applyingTarget == null,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("apply_wallpaper_home"),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        if (applyingTarget == WallpaperTarget.HOME) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.applyHome, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Button(
                        onClick = { doApply(WallpaperTarget.LOCK) },
                        enabled = applyingTarget == null,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("apply_wallpaper_lock"),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        if (applyingTarget == WallpaperTarget.LOCK) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.applyLock, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { doApply(WallpaperTarget.BOTH) },
                        enabled = applyingTarget == null,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("apply_wallpaper_both"),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        if (applyingTarget == WallpaperTarget.BOTH) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(s.applyBoth, color = Color.White, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            onApplyToLauncherPreview()
                            onDismiss()
                        },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.useInPreview, color = Color.White, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomThemeCreatorContent(
    editingTheme: CustomThemeEntity?,
    onSave: (String?, String, String, String, String, String, Int, Int, Boolean, String) -> Unit
) {
    val s = LocalStudioStrings.current
    val isEditing = editingTheme != null

    var name by remember(editingTheme?.id) {
        mutableStateOf(editingTheme?.name ?: if (s.isEn) "My Poco Gold" else "تم طلایی پوکو من")
    }
    var primaryHex by remember(editingTheme?.id) {
        mutableStateOf(editingTheme?.primaryHex ?: "#FFD600")
    }
    var secondaryHex by remember(editingTheme?.id) {
        mutableStateOf(editingTheme?.secondaryHex ?: "#00E5FF")
    }
    var darkVariant by remember(editingTheme?.id) {
        mutableStateOf(editingTheme?.darkVariant ?: true)
    }
    var radius by remember(editingTheme?.id) {
        mutableFloatStateOf((editingTheme?.cornerRadius ?: 20).toFloat())
    }
    var blur by remember(editingTheme?.id) {
        mutableFloatStateOf((editingTheme?.blurStrength ?: 55).toFloat())
    }
    var note by remember(editingTheme?.id) {
        mutableStateOf(editingTheme?.authorNote ?: "")
    }
    var editingChannel by remember { mutableStateOf(0) } // 0 = Primary, 1 = Secondary

    val primaryPalette = listOf("#FFD600", "#00E5FF", "#34D399", "#A78BFA", "#FB7185", "#FB923C", "#38BDF8", "#F43F5E")
    val surfaceHex = if (darkVariant) "#111827" else "#FFFFFF"
    val bgHex = if (darkVariant) "#0A0E17" else "#F5F7FB"

    val activeHex = if (editingChannel == 0) primaryHex else secondaryHex
    val (rVal, gVal, bVal) = hexToRgb(activeHex, Triple(255, 214, 0))
    var hexDraft by remember(activeHex, editingChannel) { mutableStateOf(activeHex.uppercase()) }
    val hexValid = hexRegex.matches(hexDraft.trim())

    fun applyHexFromSlider(newR: Int, newG: Int, newB: Int) {
        val next = rgbToHex(newR, newG, newB)
        hexDraft = next
        if (editingChannel == 0) primaryHex = next else secondaryHex = next
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (isEditing) s.editThemeTitle else s.createThemeTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        // Live preview card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(radius.toInt().dp))
                .background(parseHexColor(bgHex))
                .border(2.dp, parseHexColor(primaryHex), RoundedCornerShape(radius.toInt().dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(Modifier.size(34.dp).clip(CircleShape).background(parseHexColor(primaryHex)))
                Box(Modifier.size(26.dp).clip(CircleShape).background(parseHexColor(secondaryHex)))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        name.ifBlank { s.themeNameLabel },
                        color = if (darkVariant) Color.White else Color(0xFF0F172A),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1
                    )
                    Text(
                        "$primaryHex  •  $secondaryHex",
                        fontFamily = JetBrainsMonoFamily,
                        color = if (darkVariant) Color(0xFFCBD5E1) else Color(0xFF475569),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(s.themeNameLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Primary / Secondary Channel Selector
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FilterChip(
                selected = editingChannel == 0,
                onClick = { editingChannel = 0 },
                label = { Text(s.primaryColorLabel) },
                leadingIcon = {
                    Box(Modifier.size(16.dp).clip(CircleShape).background(parseHexColor(primaryHex)))
                },
                modifier = Modifier.weight(1f)
            )
            FilterChip(
                selected = editingChannel == 1,
                onClick = { editingChannel = 1 },
                label = { Text(s.secondaryColorLabel) },
                leadingIcon = {
                    Box(Modifier.size(16.dp).clip(CircleShape).background(parseHexColor(secondaryHex)))
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Quick Swatches for active channel
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val list = if (editingChannel == 0) primaryPalette else primaryPalette.reversed()
            items(list) { hex ->
                val isSelected = activeHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(if (isSelected) 3.dp else 1.dp, if (isSelected) Color.White else Color.Gray.copy(alpha = 0.4f), CircleShape)
                        .clickable {
                            hexDraft = hex
                            if (editingChannel == 0) primaryHex = hex else secondaryHex = hex
                        }
                )
            }
        }

        // Hex Input Field
        OutlinedTextField(
            value = hexDraft,
            onValueChange = { raw ->
                val cleaned = if (raw.startsWith("#")) raw.take(7) else "#${raw.take(6)}"
                hexDraft = cleaned.uppercase()
                if (hexRegex.matches(hexDraft)) {
                    if (editingChannel == 0) primaryHex = hexDraft else secondaryHex = hexDraft
                }
            },
            label = { Text(s.hexInputLabel) },
            isError = !hexValid,
            supportingText = if (!hexValid) {
                { Text(s.hexInvalidError) }
            } else null,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("theme_hex_input")
        )

        // RGB Sliders for precision tuning
        RgbSliderRow("R", rVal, Color(0xFFEF4444)) { applyHexFromSlider(it, gVal, bVal) }
        RgbSliderRow("G", gVal, Color(0xFF22C55E)) { applyHexFromSlider(rVal, it, bVal) }
        RgbSliderRow("B", bVal, Color(0xFF3B82F6)) { applyHexFromSlider(rVal, gVal, it) }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(s.darkVariantLabel, style = MaterialTheme.typography.bodyLarge)
            Switch(checked = darkVariant, onCheckedChange = { darkVariant = it })
        }

        Column {
            Text("${s.cornerRadiusLabel}: ${s.num(radius.toInt())} dp", style = MaterialTheme.typography.bodyMedium)
            Slider(value = radius, onValueChange = { radius = it }, valueRange = 8f..32f)
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text(s.designerNoteLabel) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                onSave(
                    editingTheme?.id,
                    name,
                    primaryHex,
                    secondaryHex,
                    surfaceHex,
                    bgHex,
                    radius.toInt(),
                    blur.toInt(),
                    darkVariant,
                    note
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_custom_theme_button")
        ) {
            Text(if (isEditing) s.updateAndApplyTheme else s.saveAndApplyTheme, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun RgbSliderRow(
    channel: String,
    value: Int,
    color: Color,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = channel,
            color = color,
            fontWeight = FontWeight.Bold,
            fontFamily = JetBrainsMonoFamily,
            modifier = Modifier.width(18.dp),
            textAlign = TextAlign.Center
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color
            ),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value.toString().padStart(3, '0'),
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.width(34.dp),
            textAlign = TextAlign.End
        )
    }
}
