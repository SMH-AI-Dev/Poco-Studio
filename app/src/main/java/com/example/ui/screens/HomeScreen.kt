package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CatalogFactory
import com.example.model.CatalogKind
import com.example.model.DeviceTelemetry
import com.example.model.LauncherConfig
import com.example.model.LauncherPreset
import com.example.ui.components.LivePocoPhonePreview
import com.example.ui.components.toPersianDigits
import com.example.util.ExportUtils
import kotlin.random.Random

@Composable
fun HomeScreen(
    config: LauncherConfig,
    telemetry: DeviceTelemetry,
    onApplyPreset: (LauncherPreset) -> Unit,
    onUpdateConfig: ((LauncherConfig) -> LauncherConfig, String?) -> Unit,
    onNavigateCatalog: (CatalogKind) -> Unit,
    onNavigateKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val wallpaper = CatalogFactory.wallpaperById(config.activeWallpaperId)
    val iconPack = CatalogFactory.iconPackById(config.activeIconPackId)
    val widget = CatalogFactory.widgetById(config.activeWidgetId)
    val launcher = CatalogFactory.launcherById(config.activeLauncherId)
    val dockOptions = listOf("شیشه‌ای شناور", "کپسول تاریک", "مینیمال شفاف", "کلاسیک پوکو", "حاشیه‌نورانی")
    val folderOptions = listOf("شبکه‌ای مدرن", "کارت شیشه‌ای", "حباب گرد", "اسکویرکل")
    val transitionOptions = listOf("لغزش ابریشمی", "مکعب سه‌بعدی", "عمق‌دار", "پراکندگی نرم")
    val badgeOptions = listOf("عددی هوشمند", "نقطه رنگی", "حلقه نورانی", "بدون نشان")

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_launcher_1798407442196)
    } else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 7.5f)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_launcher_1798407442196,
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF0A0E17).copy(alpha = 0.88f),
                                    Color(0xFF0A0E17).copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "۵۰۰ لانچر • ۳۵۰۰ آیتم فعال",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = launcher.nameFa,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "سبک: ${launcher.categoryFa} • شبکه ${toPersianDigits(config.gridCols)}×${toPersianDigits(config.gridRows)} • مصرف بهینه",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Quick Category Counters
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    QuickStatChip("۵۰۰ لانچر", Icons.Rounded.DashboardCustomize, MaterialTheme.colorScheme.primary) {
                        onNavigateCatalog(CatalogKind.LAUNCHERS)
                    }
                }
                item {
                    QuickStatChip("۵۰۰ تم", Icons.Rounded.Palette, MaterialTheme.colorScheme.secondary) {
                        onNavigateCatalog(CatalogKind.THEMES)
                    }
                }
                item {
                    QuickStatChip("۵۰۰ تصویر", Icons.Rounded.Wallpaper, Color(0xFF34D399)) {
                        onNavigateCatalog(CatalogKind.WALLPAPERS)
                    }
                }
                item {
                    QuickStatChip("۵۰۰ آیکون", Icons.Rounded.AutoAwesome, Color(0xFFA78BFA)) {
                        onNavigateCatalog(CatalogKind.ICONS)
                    }
                }
                item {
                    QuickStatChip("۵۰۰ ویجت", Icons.Rounded.Widgets, Color(0xFFFB923C)) {
                        onNavigateCatalog(CatalogKind.WIDGETS)
                    }
                }
                item {
                    QuickStatChip("۵۰۰ کیبورد", Icons.Rounded.Keyboard, Color(0xFFFB7185)) {
                        onNavigateKeyboard()
                    }
                }
            }
        }

        // Live Interactive Poco Phone Preview
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("پیش‌نمایش زنده لانچر پوکو", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "تم #${toPersianDigits(config.activeThemeId)} • تصویر #${toPersianDigits(config.activeWallpaperId)} • آیکون #${toPersianDigits(config.activeIconPackId)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                "زنده و روان",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LivePocoPhonePreview(
                        config = config,
                        wallpaper = wallpaper,
                        iconPack = iconPack,
                        widget = widget,
                        telemetry = telemetry
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val nextId = Random.nextInt(1, CatalogFactory.CATALOG_SIZE + 1)
                                onApplyPreset(CatalogFactory.launcherById(nextId))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("shuffle_launcher_button")
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("لانچر تصادفی")
                        }
                        OutlinedButton(
                            onClick = {
                                val shareBody = """
                                    پوکو استودیو — تنظیمات لانچر من
                                    لانچر: ${launcher.nameFa} (#${launcher.id})
                                    تم: #${config.activeThemeId} | تصویر زمینه: #${config.activeWallpaperId}
                                    پک آیکون: #${config.activeIconPackId} | ویجت: #${config.activeWidgetId}
                                    شبکه: ${config.gridCols}x${config.gridRows} | داک: ${config.dockStyle}
                                    پوشه: ${config.folderStyle} | انیمیشن: ${config.transitionStyle}
                                """.trimIndent()
                                ExportUtils.shareText(context, "اشتراک‌گذاری لانچر Poco Studio", shareBody)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_launcher_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("اشتراک‌گذاری")
                        }
                    }
                }
            }
        }

        // Complete Launcher Customization Editor
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("ویرایش تمام قسمت‌های لانچر", style = MaterialTheme.typography.titleMedium)
                    }

                    // Grid Columns Slider
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("تعداد ستون‌های صفحه خانه", style = MaterialTheme.typography.bodyMedium)
                            Text(toPersianDigits(config.gridCols), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = config.gridCols.toFloat(),
                            onValueChange = { v ->
                                val cols = v.toInt().coerceIn(3, 5)
                                if (cols != config.gridCols) {
                                    onUpdateConfig({ it.copy(gridCols = cols) }, "تغییر ستون‌ها به $cols")
                                }
                            },
                            valueRange = 3f..5f,
                            steps = 1
                        )
                    }

                    // Icon Size Slider
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("اندازه آیکون‌ها", style = MaterialTheme.typography.bodyMedium)
                            Text("${toPersianDigits(config.iconSizeDp)} dp", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = config.iconSizeDp.toFloat(),
                            onValueChange = { v ->
                                val s = v.toInt().coerceIn(40, 64)
                                onUpdateConfig({ it.copy(iconSizeDp = s) }, null)
                            },
                            valueRange = 40f..64f
                        )
                    }

                    // Dock Style Chips
                    Text("سبک نوار داک", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dockOptions) { option ->
                            FilterChip(
                                selected = config.dockStyle == option,
                                onClick = { onUpdateConfig({ it.copy(dockStyle = option) }, "سبک داک: $option") },
                                label = { Text(option) }
                            )
                        }
                    }

                    // Folder Style Chips
                    Text("سبک پوشه‌ها", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(folderOptions) { option ->
                            FilterChip(
                                selected = config.folderStyle == option,
                                onClick = { onUpdateConfig({ it.copy(folderStyle = option) }, "سبک پوشه: $option") },
                                label = { Text(option) }
                            )
                        }
                    }

                    // Transition Style Chips
                    Text("انیمیشن جابه‌جایی صفحات", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(transitionOptions) { option ->
                            FilterChip(
                                selected = config.transitionStyle == option,
                                onClick = { onUpdateConfig({ it.copy(transitionStyle = option) }, "انیمیشن: $option") },
                                label = { Text(option) }
                            )
                        }
                    }

                    // Badge Style Chips
                    Text("سبک نشان اعلان‌ها", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(badgeOptions) { option ->
                            FilterChip(
                                selected = config.badgeStyle == option,
                                onClick = { onUpdateConfig({ it.copy(badgeStyle = option) }, "نشان اعلان: $option") },
                                label = { Text(option) }
                            )
                        }
                    }

                    // Switches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("نمایش نام برنامه‌ها", style = MaterialTheme.typography.bodyLarge)
                            Text("فعال یا مخفی کردن برچسب زیر آیکون‌ها", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = config.showLabels,
                            onCheckedChange = { checked ->
                                onUpdateConfig({ it.copy(showLabels = checked) }, "نمایش برچسب: $checked")
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.BatterySaver, contentDescription = null, tint = Color(0xFF34D399))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("بهینه‌سازی مصرف باتری", style = MaterialTheme.typography.bodyLarge)
                                Text("کاهش پردازش گرافیکی برای شارژدهی بیشتر", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = config.batterySaverEnabled,
                            onCheckedChange = { checked ->
                                onUpdateConfig({ it.copy(batterySaverEnabled = checked) }, "ذخیره باتری: $checked")
                            }
                        )
                    }
                }
            }
        }

        // Featured Launchers Quick Pick
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("منتخب ۵۰۰ لانچر اصلی", style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = { onNavigateCatalog(CatalogKind.LAUNCHERS) },
                    colors = ButtonDefaults.textButtonColors(),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("مشاهده همه ۵۰۰")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(CatalogFactory.launchers.take(16)) { item ->
                    val isActive = item.id == config.activeLauncherId
                    Card(
                        onClick = { onApplyPreset(item) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = if (isActive) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                        modifier = Modifier.width(164.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "#${toPersianDigits(item.id)} • ${item.categoryFa}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(item.nameFa, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "شبکه ${toPersianDigits(item.gridCols)}×${toPersianDigits(item.gridRows)} • ${item.dockStyle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun QuickStatChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
