package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogFactory
import com.example.model.DeviceTelemetry
import com.example.model.IconPackPreset
import com.example.model.IconRenderStyle
import com.example.model.IconShapeStyle
import com.example.model.LauncherConfig
import com.example.model.WallpaperPreset
import com.example.model.WallpaperStyle
import com.example.model.WidgetPreset
import com.example.model.WidgetType
import com.example.ui.LocalStudioStrings
import com.example.ui.theme.OutfitFamily
import kotlin.math.PI
import kotlin.math.abs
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
                                text = "${if (LocalStudioStrings.current.isEn) telemetry.batteryPct.toString() else toPersianDigits(telemetry.batteryPct)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            WidgetType.BATTERY_RAM, WidgetType.SYSTEM_STATUS -> {
                val s = LocalStudioStrings.current
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TelemetryMiniMetric(Icons.Rounded.BatteryChargingFull, if (s.isEn) "Battery" else "باتری", "${s.num(telemetry.batteryPct)}%", accent)
                    TelemetryMiniMetric(Icons.Rounded.Memory, if (s.isEn) "RAM" else "رم", "${s.num(telemetry.ramUsedPct)}%", accent)
                    TelemetryMiniMetric(Icons.Rounded.Settings, if (s.isEn) "Free" else "آزاد", "${s.num(telemetry.storageFreeGb.toInt())}GB", accent)
                }
            }
            WidgetType.DATE_JALALI -> {
                val s = LocalStudioStrings.current
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (s.isEn) "Today • Solar Calendar" else "امروز • تقویم خورشیدی", style = MaterialTheme.typography.labelSmall, color = accent)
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
                val s = LocalStudioStrings.current
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(if (s.isEn) "Deep Focus" else "تمرکز عمیق", style = MaterialTheme.typography.labelSmall, color = accent)
                        Text(if (s.isEn) "25:00" else "۲۵:۰۰", fontFamily = OutfitFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                }
            }
            WidgetType.MUSIC_WAVE -> {
                val s = LocalStudioStrings.current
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
                    Text(if (s.isEn) "Ready" else "آماده پخش", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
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

private data class MockAppItem(
    val nameFa: String,
    val nameEn: String,
    val icon: ImageVector,
    val category: String,
    val categoryEn: String,
    val badge: Int = 0
)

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
    val s = LocalStudioStrings.current
    val allApps = remember {
        listOf(
            MockAppItem("تلفن", "Phone", Icons.Rounded.Call, "ارتباطات", "Social", 2),
            MockAppItem("پیام", "Messages", Icons.Rounded.ChatBubble, "ارتباطات", "Social", 5),
            MockAppItem("ایمیل", "Mail", Icons.Rounded.Email, "ارتباطات", "Social", 1),
            MockAppItem("مرورگر", "Browser", Icons.Rounded.Language, "ابزارها", "Tools"),
            MockAppItem("دوربین", "Camera", Icons.Rounded.CameraAlt, "رسانه", "Media"),
            MockAppItem("گالری", "Gallery", Icons.Rounded.PhotoLibrary, "رسانه", "Media"),
            MockAppItem("موزیک", "Music", Icons.Rounded.MusicNote, "رسانه", "Media"),
            MockAppItem("ویدیو", "Video", Icons.Rounded.VideoLibrary, "رسانه", "Media"),
            MockAppItem("تم‌ها", "Themes", Icons.Rounded.Palette, "طراحی", "Design", 1),
            MockAppItem("تقویم", "Calendar", Icons.Rounded.CalendarMonth, "ابزارها", "Tools"),
            MockAppItem("ماشین‌حساب", "Calc", Icons.Rounded.Calculate, "ابزارها", "Tools"),
            MockAppItem("تایمر", "Timer", Icons.Rounded.Timer, "ابزارها", "Tools"),
            MockAppItem("نقشه", "Maps", Icons.Rounded.Map, "ابزارها", "Tools"),
            MockAppItem("فروشگاه", "Store", Icons.Rounded.ShoppingBag, "طراحی", "Design", 3),
            MockAppItem("تنظیمات", "Settings", Icons.Rounded.Settings, "طراحی", "Design"),
            MockAppItem("فایل‌ها", "Files", Icons.Rounded.Folder, "ابزارها", "Tools")
        )
    }

    val drawerCategories = remember {
        listOf(
            "همه" to "All",
            "ارتباطات" to "Social",
            "ابزارها" to "Tools",
            "رسانه" to "Media",
            "طراحی" to "Design"
        )
    }
    val cols = config.gridCols.coerceIn(3, 5)
    val iconSize = (config.iconSizeDp * 0.70f).dp.coerceIn(30.dp, 42.dp)
    val pagerState = rememberPagerState(pageCount = { 3 })
    var isDrawerOpen by remember { mutableStateOf(false) }
    var isFolderOpen by remember { mutableStateOf(false) }
    var drawerQuery by remember { mutableStateOf("") }
    var drawerCategory by remember { mutableStateOf("همه") }
    var drawerGridMode by remember { mutableStateOf(true) }

    val secondaryWidget = remember(config.activeWidgetId) {
        CatalogFactory.widgetById(((config.activeWidgetId + 2) % CatalogFactory.CATALOG_SIZE) + 1)
    }
    val thirdWidget = remember(config.activeWidgetId) {
        CatalogFactory.widgetById(((config.activeWidgetId + 5) % CatalogFactory.CATALOG_SIZE) + 1)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(28.dp))
            .border(3.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
    ) {
        WallpaperCanvas(preset = wallpaper, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.16f), Color.Black.copy(alpha = 0.38f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Mock status bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(telemetry.timeText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    "صفحه ${toPersianDigits(pagerState.currentPage + 1)} از ۳ • ${config.transitionStyle}",
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                    Text("${toPersianDigits(telemetry.batteryPct)}%", fontSize = 10.sp, color = Color.White)
                }
            }

            // Swipeable 3-Page Home Screen
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val offset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
                val absOff = abs(offset)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            when {
                                config.transitionStyle.contains("مکعب") -> {
                                    rotationY = offset * -24f
                                    cameraDistance = 12f * density
                                    alpha = 1f - absOff * 0.35f
                                }
                                config.transitionStyle.contains("عمق") -> {
                                    scaleX = 1f - absOff * 0.14f
                                    scaleY = 1f - absOff * 0.14f
                                    alpha = 1f - absOff * 0.5f
                                }
                                config.transitionStyle.contains("موج") -> {
                                    translationY = absOff * 22f
                                    scaleX = 1f - absOff * 0.08f
                                    scaleY = 1f - absOff * 0.08f
                                }
                                config.transitionStyle.contains("پراکندگی") -> {
                                    alpha = 1f - absOff * 0.75f
                                    scaleX = 1f + absOff * 0.06f
                                    scaleY = 1f + absOff * 0.06f
                                }
                                else -> {
                                    alpha = 1f - absOff * 0.25f
                                }
                            }
                        }
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    when (page) {
                        0 -> {
                            WidgetPreviewCard(widget = widget, telemetry = telemetry, modifier = Modifier.fillMaxWidth())
                            val homeApps = allApps.take((cols * 2 - 1).coerceAtLeast(3))
                            val gridItems = buildList {
                                addAll(homeApps)
                                add(MockAppItem("پوشه پوکو", "Poco Folder", Icons.Rounded.Folder, "پوشه", "Folder", 4))
                            }
                            PreviewAppGrid(
                                apps = gridItems,
                                cols = cols,
                                iconPack = iconPack,
                                iconSize = iconSize,
                                showLabels = config.showLabels,
                                showBadge = config.badgeStyle != "بدون نشان",
                                onAppClick = { item ->
                                    if (item.category == "پوشه") isFolderOpen = true
                                    else onQuickAction(if (s.isEn) item.nameEn else item.nameFa)
                                }
                            )
                        }
                        1 -> {
                            WidgetPreviewCard(widget = secondaryWidget, telemetry = telemetry, modifier = Modifier.fillMaxWidth())
                            PreviewAppGrid(
                                apps = allApps.drop(4).take(cols * 2),
                                cols = cols,
                                iconPack = iconPack,
                                iconSize = iconSize,
                                showLabels = config.showLabels,
                                showBadge = config.badgeStyle != "بدون نشان",
                                onAppClick = { onQuickAction(if (s.isEn) it.nameEn else it.nameFa) }
                            )
                        }
                        else -> {
                            WidgetPreviewCard(widget = thirdWidget, telemetry = telemetry, modifier = Modifier.fillMaxWidth())
                            PreviewAppGrid(
                                apps = allApps.reversed().take(cols * 2),
                                cols = cols,
                                iconPack = iconPack,
                                iconSize = iconSize,
                                showLabels = config.showLabels,
                                showBadge = config.badgeStyle != "بدون نشان",
                                onAppClick = { onQuickAction(if (s.isEn) it.nameEn else it.nameFa) }
                            )
                        }
                    }
                }
            }

            // Page indicator + App Drawer trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { isDrawerOpen = true },
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.testTag("open_preview_drawer_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(3) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(if (pagerState.currentPage == idx) 7.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (pagerState.currentPage == idx) parseHexColor(iconPack.primaryHex)
                                        else Color.White.copy(alpha = 0.45f)
                                    )
                            )
                        }
                        Icon(
                            Icons.Rounded.KeyboardArrowUp,
                            contentDescription = if (s.isEn) "Open app drawer" else "باز کردن کشوی برنامه‌ها",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(if (s.isEn) "App Drawer" else "کشوی برنامه‌ها", color = Color.White, fontSize = 9.sp)
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Floating Dock
            val dockBg = if (config.dockStyle.contains("تاریک")) Color(0xFF0A0E17).copy(alpha = 0.74f)
            else if (config.dockStyle.contains("شفاف")) Color.White.copy(alpha = 0.08f)
            else Color.White.copy(alpha = 0.16f)
            val dockBorder = if (config.dockStyle.contains("نورانی")) parseHexColor(iconPack.primaryHex).copy(alpha = 0.85f)
            else Color.White.copy(alpha = 0.22f)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(dockBg)
                    .border(1.dp, dockBorder, RoundedCornerShape(22.dp))
                    .padding(vertical = 8.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                allApps.take(3).forEach { app ->
                    AppIconTile(
                        icon = app.icon,
                        pack = iconPack,
                        sizeDp = 34.dp,
                        onClick = { onQuickAction(app.nameFa) }
                    )
                }
                AppIconTile(
                    icon = Icons.Rounded.Apps,
                    pack = iconPack,
                    sizeDp = 34.dp,
                    onClick = { isDrawerOpen = true }
                )
            }
        }

        // Interactive Folder Overlay
        AnimatedVisibility(
            visible = isFolderOpen,
            enter = fadeIn() + scaleIn(initialScale = 0.82f),
            exit = fadeOut() + scaleOut(targetScale = 0.82f),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable { isFolderOpen = false },
                contentAlignment = Alignment.Center
            ) {
                val folderCorner = when {
                    config.folderStyle.contains("حباب") -> 32.dp
                    config.folderStyle.contains("اسکویرکل") -> 24.dp
                    else -> 20.dp
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .clip(RoundedCornerShape(folderCorner))
                        .background(Color(0xFF111827).copy(alpha = 0.92f))
                        .border(1.dp, parseHexColor(iconPack.primaryHex).copy(alpha = 0.45f), RoundedCornerShape(folderCorner))
                        .clickable(enabled = false) {}
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (s.isEn) "Poco Tools Folder" else "پوشه ابزارهای پوکو", color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { isFolderOpen = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = if (s.isEn) "Close folder" else "بستن پوشه", tint = Color.White)
                        }
                    }
                    PreviewAppGrid(
                        apps = allApps.filter { it.category == "ابزارها" }.take(6),
                        cols = 3,
                        iconPack = iconPack,
                        iconSize = 38.dp,
                        showLabels = true,
                        showBadge = true,
                        onAppClick = {
                            isFolderOpen = false
                            onQuickAction(if (s.isEn) it.nameEn else it.nameFa)
                        }
                    )
                }
            }
        }

        // Interactive Full App Drawer Overlay
        AnimatedVisibility(
            visible = isDrawerOpen,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.fillMaxSize()
        ) {
            val filteredApps = remember(drawerQuery, drawerCategory) {
                val dq = drawerQuery.trim().lowercase()
                allApps.filter { app ->
                    (drawerCategory == "همه" || app.category == drawerCategory) &&
                        (dq.isEmpty() || app.nameFa.contains(dq) || app.nameEn.lowercase().contains(dq))
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0E17).copy(alpha = 0.94f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (s.isEn) "App Drawer (${filteredApps.size})" else "کشوی برنامه‌ها (${toPersianDigits(filteredApps.size)})",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        IconButton(onClick = { drawerGridMode = !drawerGridMode }) {
                            Icon(
                                if (drawerGridMode) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                                contentDescription = if (s.isEn) "Toggle layout" else "تغییر چیدمان کشو",
                                tint = parseHexColor(iconPack.primaryHex)
                            )
                        }
                        IconButton(onClick = { isDrawerOpen = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = if (s.isEn) "Close drawer" else "بستن کشو", tint = Color.White)
                        }
                    }
                }

                // Compact Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (drawerQuery.isEmpty()) {
                            Text(if (s.isEn) "Search apps..." else "جستجو در برنامه‌ها...", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
                        }
                        BasicTextField(
                            value = drawerQuery,
                            onValueChange = { drawerQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 12.sp),
                            cursorBrush = SolidColor(parseHexColor(iconPack.primaryHex)),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Category Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(drawerCategories) { (catFa, catEn) ->
                        val active = drawerCategory == catFa
                        Surface(
                            onClick = { drawerCategory = catFa },
                            shape = RoundedCornerShape(100.dp),
                            color = if (active) parseHexColor(iconPack.primaryHex) else Color.White.copy(alpha = 0.10f)
                        ) {
                            Text(
                                text = if (s.isEn) catEn else catFa,
                                color = if (active) Color(0xFF0A0E17) else Color.White,
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Apps Grid or List
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (drawerGridMode) {
                        items(filteredApps.chunked(4)) { row ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                row.forEach { app ->
                                    val label = if (s.isEn) app.nameEn else app.nameFa
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(60.dp)
                                    ) {
                                        AppIconTile(
                                            icon = app.icon,
                                            pack = iconPack,
                                            sizeDp = 38.dp,
                                            badgeCount = app.badge,
                                            showBadge = config.badgeStyle != "بدون نشان",
                                            onClick = {
                                                isDrawerOpen = false
                                                onQuickAction(label)
                                            }
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(label, color = Color.White, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                repeat(4 - row.size) { Spacer(Modifier.width(60.dp)) }
                            }
                        }
                    } else {
                        items(filteredApps) { app ->
                            val label = if (s.isEn) app.nameEn else app.nameFa
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .clickable {
                                        isDrawerOpen = false
                                        onQuickAction(label)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconTile(icon = app.icon, pack = iconPack, sizeDp = 30.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(if (s.isEn) app.categoryEn else app.category, color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewAppGrid(
    apps: List<MockAppItem>,
    cols: Int,
    iconPack: IconPackPreset,
    iconSize: Dp,
    showLabels: Boolean,
    showBadge: Boolean,
    onAppClick: (MockAppItem) -> Unit
) {
    val rows = apps.chunked(cols)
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
                            showBadge = showBadge,
                            onClick = { onAppClick(app) }
                        )
                        if (showLabels) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (LocalStudioStrings.current.isEn) app.nameEn else app.nameFa,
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
}
