package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeviceTelemetry
import com.example.model.IconPackPreset
import com.example.model.IconRenderStyle
import com.example.model.IconShapeStyle
import com.example.model.LauncherConfig
import com.example.model.WallpaperPreset
import com.example.model.WallpaperStyle
import com.example.model.WidgetPreset
import com.example.model.WidgetType
import com.example.ui.theme.OutfitFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WallpaperCanvas(
    preset: WallpaperPreset,
    modifier: Modifier = Modifier
) {
    val cA = parseHexColor(preset.colorAHex, Color(0xFF0A0E17))
    val cB = parseHexColor(preset.colorBHex, Color(0xFFFFD600))
    val cC = parseHexColor(preset.colorCHex, Color(0xFF00E5FF))

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(cA, cA.copy(alpha = 0.92f), cB.copy(alpha = 0.35f)),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )
        val seedF = (preset.seed % 100) / 100f
        when (preset.style) {
            WallpaperStyle.AURORA -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(cB.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(w * (0.2f + seedF * 0.6f), h * 0.30f),
                        radius = w * 0.72f
                    ),
                    radius = w * 0.72f,
                    center = Offset(w * (0.2f + seedF * 0.6f), h * 0.30f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(cC.copy(alpha = 0.58f), Color.Transparent),
                        center = Offset(w * (0.8f - seedF * 0.5f), h * 0.75f),
                        radius = w * 0.75f
                    ),
                    radius = w * 0.75f,
                    center = Offset(w * (0.8f - seedF * 0.5f), h * 0.75f)
                )
            }
            WallpaperStyle.WAVES, WallpaperStyle.SILK -> {
                for (band in 0..2) {
                    val path = Path().apply {
                        val baseY = h * (0.28f + band * 0.22f)
                        moveTo(0f, baseY)
                        cubicTo(
                            w * 0.30f, baseY - h * (0.12f + seedF * 0.08f),
                            w * 0.68f, baseY + h * 0.14f,
                            w, baseY - h * 0.06f
                        )
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    val color = if (band % 2 == 0) cB else cC
                    drawPath(
                        path = path,
                        brush = Brush.verticalGradient(
                            colors = listOf(color.copy(alpha = 0.36f - band * 0.07f), Color.Transparent),
                            startY = h * 0.2f,
                            endY = h
                        )
                    )
                }
            }
            WallpaperStyle.RINGS -> {
                val center = Offset(w * (0.35f + seedF * 0.3f), h * 0.48f)
                for (i in 1..5) {
                    drawCircle(
                        color = (if (i % 2 == 0) cB else cC).copy(alpha = 0.45f - i * 0.06f),
                        radius = w * (0.14f * i),
                        center = center,
                        style = Stroke(width = (3f + (i % 2) * 2f))
                    )
                }
            }
            WallpaperStyle.PRISM -> {
                val p1 = Path().apply {
                    moveTo(w * 0.1f, h * 0.15f)
                    lineTo(w * 0.85f, h * (0.28f + seedF * 0.2f))
                    lineTo(w * 0.42f, h * 0.88f)
                    close()
                }
                drawPath(p1, Brush.linearGradient(listOf(cB.copy(alpha = 0.46f), cC.copy(alpha = 0.22f))))
                val p2 = Path().apply {
                    moveTo(w * 0.9f, h * 0.08f)
                    lineTo(w * 0.35f, h * 0.55f)
                    lineTo(w * 0.95f, h * 0.86f)
                    close()
                }
                drawPath(p2, Brush.linearGradient(listOf(cC.copy(alpha = 0.40f), Color.Transparent)))
            }
            WallpaperStyle.MESH -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(cB.copy(alpha = 0.55f), Color.Transparent), Offset(w * 0.15f, h * 0.15f), w * 0.7f),
                    radius = w * 0.7f,
                    center = Offset(w * 0.15f, h * 0.15f)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(cC.copy(alpha = 0.50f), Color.Transparent), Offset(w * 0.88f, h * 0.40f), w * 0.65f),
                    radius = w * 0.65f,
                    center = Offset(w * 0.88f, h * 0.40f)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(cB.copy(alpha = 0.38f), Color.Transparent), Offset(w * 0.42f, h * 0.92f), w * 0.62f),
                    radius = w * 0.62f,
                    center = Offset(w * 0.42f, h * 0.92f)
                )
            }
            WallpaperStyle.STARS -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(cC.copy(alpha = 0.32f), Color.Transparent), Offset(w * 0.5f, h * 0.3f), w * 0.8f),
                    radius = w * 0.8f,
                    center = Offset(w * 0.5f, h * 0.3f)
                )
                for (i in 0 until 26) {
                    val sx = ((preset.seed * (i + 7) * 37) % 100) / 100f * w
                    val sy = ((preset.seed * (i + 13) * 53) % 100) / 100f * h
                    val r = 1.5f + (i % 3) * 1.4f
                    drawCircle(
                        color = (if (i % 3 == 0) cB else Color.White).copy(alpha = 0.55f + (i % 4) * 0.1f),
                        radius = r,
                        center = Offset(sx, sy)
                    )
                }
            }
            WallpaperStyle.GRID -> {
                val step = (w / 7f).coerceAtLeast(18f)
                var x = 0f
                while (x <= w) {
                    drawLine(cC.copy(alpha = 0.18f), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y <= h) {
                    drawLine(cB.copy(alpha = 0.16f), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    y += step
                }
                drawCircle(
                    brush = Brush.radialGradient(listOf(cB.copy(alpha = 0.45f), Color.Transparent), Offset(w * 0.5f, h * 0.5f), w * 0.5f),
                    radius = w * 0.5f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
            }
        }
    }
}

fun iconShapeFor(style: IconShapeStyle, cornerPct: Int): Shape = when (style) {
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(percent = cornerPct.coerceIn(22, 42))
    IconShapeStyle.PEBBLE -> RoundedCornerShape(topStartPercent = 48, topEndPercent = 28, bottomEndPercent = 48, bottomStartPercent = 28)
    IconShapeStyle.TEARDROP -> RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomEndPercent = 10, bottomStartPercent = 50)
    IconShapeStyle.SHIELD -> RoundedCornerShape(topStartPercent = 22, topEndPercent = 22, bottomEndPercent = 50, bottomStartPercent = 50)
    IconShapeStyle.HEXAGON -> GenericShape { size, _ ->
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(cx, cy) * 0.98f
        for (i in 0 until 6) {
            val angle = (PI / 3.0 * i - PI / 2.0)
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    IconShapeStyle.DIAMOND -> GenericShape { size, _ ->
        moveTo(size.width / 2f, 0f)
        lineTo(size.width, size.height / 2f)
        lineTo(size.width / 2f, size.height)
        lineTo(0f, size.height / 2f)
        close()
    }
}

@Composable
fun AppIconTile(
    icon: ImageVector,
    pack: IconPackPreset,
    sizeDp: Dp = 44.dp,
    badgeCount: Int = 0,
    showBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val primary = parseHexColor(pack.primaryHex, Color(0xFFFFD600))
    val secondary = parseHexColor(pack.secondaryHex, Color(0xFF00E5FF))
    val shape = iconShapeFor(pack.shape, pack.cornerPct)

    val bgBrush = when (pack.renderStyle) {
        IconRenderStyle.GRADIENT -> Brush.linearGradient(listOf(primary, secondary))
        IconRenderStyle.GLASS -> Brush.linearGradient(listOf(primary.copy(alpha = 0.34f), secondary.copy(alpha = 0.22f)))
        IconRenderStyle.OUTLINE -> Brush.linearGradient(listOf(Color(0xFF0F172A).copy(alpha = 0.65f), Color(0xFF0F172A).copy(alpha = 0.45f)))
        IconRenderStyle.DUOTONE -> Brush.verticalGradient(listOf(primary.copy(alpha = 0.85f), Color(0xFF0B1120)))
        IconRenderStyle.NEON -> Brush.radialGradient(listOf(Color(0xFF090D16), primary.copy(alpha = 0.28f)))
        IconRenderStyle.MINIMAL -> Brush.linearGradient(listOf(Color(0xFFFFFFFF).copy(alpha = 0.16f), Color(0xFFFFFFFF).copy(alpha = 0.08f)))
        IconRenderStyle.BEVEL -> Brush.verticalGradient(listOf(primary, primary.copy(alpha = 0.6f)))
    }
    val tint = when (pack.renderStyle) {
        IconRenderStyle.GRADIENT, IconRenderStyle.BEVEL -> Color(0xFF0A0E17)
        IconRenderStyle.NEON -> primary
        IconRenderStyle.OUTLINE -> secondary
        else -> Color.White
    }
    val borderColor = when (pack.renderStyle) {
        IconRenderStyle.OUTLINE, IconRenderStyle.NEON -> primary.copy(alpha = 0.9f)
        IconRenderStyle.GLASS, IconRenderStyle.MINIMAL -> Color.White.copy(alpha = 0.28f)
        else -> if (pack.glowEnabled) secondary.copy(alpha = 0.55f) else Color.Transparent
    }

    Box(contentAlignment = Alignment.TopEnd) {
        Box(
            modifier = Modifier
                .size(sizeDp)
                .clip(shape)
                .background(bgBrush)
                .border(pack.strokeDp.dp, borderColor, shape)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(sizeDp * 0.50f)
            )
        }
        if (showBadge && badgeCount > 0) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF4D6D))
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = toPersianDigits(badgeCount.coerceAtMost(9)),
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun WidgetPreviewCard(
    widget: WidgetPreset,
    telemetry: DeviceTelemetry,
    modifier: Modifier = Modifier
) {
    val accent = parseHexColor(widget.accentHex, Color(0xFFFFD600))
    val surface = parseHexColor(widget.surfaceHex, Color(0xFF111827))
    val shape = RoundedCornerShape(widget.cornerRadius.coerceIn(10, 26).dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(surface.copy(alpha = if (widget.translucent) 0.72f else 0.96f))
            .border(1.dp, accent.copy(alpha = 0.35f), shape)
            .padding(12.dp)
    ) {
        when (widget.type) {
            WidgetType.CLOCK_PERSIAN, WidgetType.CLOCK_CYBER -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = telemetry.timeText,
                            fontFamily = OutfitFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = accent
                        )
                        Text(
                            text = telemetry.jalaliDateFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accent.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${toPersianDigits(telemetry.batteryPct)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            WidgetType.BATTERY_RAM, WidgetType.SYSTEM_STATUS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TelemetryMiniMetric(Icons.Rounded.BatteryChargingFull, "باتری", "${toPersianDigits(telemetry.batteryPct)}%", accent)
                    TelemetryMiniMetric(Icons.Rounded.Memory, "رم", "${toPersianDigits(telemetry.ramUsedPct)}%", accent)
                    TelemetryMiniMetric(Icons.Rounded.Settings, "آزاد", "${toPersianDigits(telemetry.storageFreeGb.toInt())}GB", accent)
                }
            }
            WidgetType.DATE_JALALI -> {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("امروز • تقویم خورشیدی", style = MaterialTheme.typography.labelSmall, color = accent)
                    Spacer(Modifier.height(2.dp))
                    Text(telemetry.jalaliDateFa, style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
            }
            WidgetType.QUICK_TOGGLES -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf(Icons.Rounded.Wifi, Icons.Rounded.Palette, Icons.Rounded.Timer, Icons.Rounded.BatteryStd).forEach { ic ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(ic, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            WidgetType.FOCUS_TIMER -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("تمرکز عمیق", style = MaterialTheme.typography.labelSmall, color = accent)
                        Text("۲۵:۰۰", fontFamily = OutfitFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                }
            }
            WidgetType.MUSIC_WAVE -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf(10, 22, 16, 26, 12, 20, 14).forEach { bar ->
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(bar.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accent.copy(alpha = 0.85f))
                            )
                        }
                    }
                    Text("آماده پخش", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }
    }
}

@Composable
private fun TelemetryMiniMetric(icon: ImageVector, label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
    }
}

private data class MockAppItem(val nameFa: String, val icon: ImageVector, val badge: Int = 0)

@Composable
fun LivePocoPhonePreview(
    config: LauncherConfig,
    wallpaper: WallpaperPreset,
    iconPack: IconPackPreset,
    widget: WidgetPreset,
    telemetry: DeviceTelemetry,
    modifier: Modifier = Modifier,
    onQuickAction: (String) -> Unit = {}
) {
    val sampleApps = listOf(
        MockAppItem("تلفن", Icons.Rounded.Call, 2),
        MockAppItem("پیام", Icons.Rounded.ChatBubble, 5),
        MockAppItem("مرورگر", Icons.Rounded.Language),
        MockAppItem("دوربین", Icons.Rounded.CameraAlt),
        MockAppItem("موزیک", Icons.Rounded.MusicNote),
        MockAppItem("تم‌ها", Icons.Rounded.Palette, 1),
        MockAppItem("تایمر", Icons.Rounded.Timer),
        MockAppItem("تنظیمات", Icons.Rounded.Settings)
    )
    val cols = config.gridCols.coerceIn(3, 5)
    val iconSize = (config.iconSizeDp * 0.72f).dp.coerceIn(30.dp, 44.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.12f)
            .clip(RoundedCornerShape(28.dp))
            .border(3.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
    ) {
        WallpaperCanvas(preset = wallpaper, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.18f), Color.Black.copy(alpha = 0.36f))
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Mock status bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(telemetry.timeText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                    Text("${toPersianDigits(telemetry.batteryPct)}%", fontSize = 10.sp, color = Color.White)
                }
            }

            // Live Widget
            WidgetPreviewCard(widget = widget, telemetry = telemetry, modifier = Modifier.fillMaxWidth())

            // App Icon Grid
            val rows = sampleApps.take(cols * 2).chunked(cols)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        rowItems.forEach { app ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(56.dp)
                            ) {
                                AppIconTile(
                                    icon = app.icon,
                                    pack = iconPack,
                                    sizeDp = iconSize,
                                    badgeCount = app.badge,
                                    showBadge = config.badgeStyle != "بدون نشان",
                                    onClick = { onQuickAction(app.nameFa) }
                                )
                                if (config.showLabels) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = app.nameFa,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating Dock
            val dockBg = if (config.dockStyle.contains("تاریک")) Color(0xFF0A0E17).copy(alpha = 0.72f)
            else if (config.dockStyle.contains("شفاف")) Color.White.copy(alpha = 0.08f)
            else Color.White.copy(alpha = 0.16f)
            val dockBorder = if (config.dockStyle.contains("نورانی")) parseHexColor(iconPack.primaryHex).copy(alpha = 0.8f)
            else Color.White.copy(alpha = 0.22f)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(dockBg)
                    .border(1.dp, dockBorder, RoundedCornerShape(22.dp))
                    .padding(vertical = 8.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                sampleApps.take(4).forEach { app ->
                    AppIconTile(
                        icon = app.icon,
                        pack = iconPack,
                        sizeDp = 34.dp,
                        onClick = { onQuickAction(app.nameFa) }
                    )
                }
            }
        }
    }
}
