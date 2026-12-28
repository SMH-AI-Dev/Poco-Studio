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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.model.LauncherProfile
import com.example.ui.LocalStudioStrings
import com.example.ui.components.ImportSetupCodeDialog
import com.example.ui.components.LivePocoPhonePreview
import com.example.ui.components.ShareSetupCodeDialog
import com.example.ui.components.parseHexColor
import com.example.ui.components.toPersianDigits
import com.example.util.ExportUtils
import com.example.util.ImportCodeResult
import com.example.util.SetupShareCode
import kotlin.random.Random

@Composable
fun HomeScreen(
    config: LauncherConfig,
    telemetry: DeviceTelemetry,
    savedProfiles: List<LauncherProfile>,
    onApplyPreset: (LauncherPreset) -> Unit,
    onApplyProfile: (LauncherProfile) -> Unit,
    onSaveProfile: (String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onSmartShuffle: (String) -> Unit,
    onImportProfile: (LauncherProfile) -> Unit,
    onImportTheme: (String, String, String, String, String, Int, Int, Boolean, String) -> Unit,
    onUpdateConfig: ((LauncherConfig) -> LauncherConfig, String?) -> Unit,
    onNavigateCatalog: (CatalogKind) -> Unit,
    onNavigateKeyboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalStudioStrings.current
    var showSaveProfileDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var shareCodePair by remember { mutableStateOf<Pair<String, String>?>(null) }
    var newProfileName by remember { mutableStateOf("") }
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
                            text = s.heroBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (s.isEn) launcher.nameEn else launcher.nameFa,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${s.heroStylePrefix}: ${s.categoryChip(launcher.categoryFa)} • ${s.heroGridLabel} ${s.num(config.gridCols)}×${s.num(config.gridRows)} • ${s.heroOptimized}",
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
                    QuickStatChip(
                        if (s.isEn) "500 Launchers" else "۵۰۰ لانچر",
                        Icons.Rounded.DashboardCustomize,
                        MaterialTheme.colorScheme.primary
                    ) {
                        onNavigateCatalog(CatalogKind.LAUNCHERS)
                    }
                }
                item {
                    QuickStatChip(
                        if (s.isEn) "500 Themes" else "۵۰۰ تم",
                        Icons.Rounded.Palette,
                        MaterialTheme.colorScheme.secondary
                    ) {
                        onNavigateCatalog(CatalogKind.THEMES)
                    }
                }
                item {
                    QuickStatChip(
                        if (s.isEn) "500 Walls" else "۵۰۰ تصویر",
                        Icons.Rounded.Wallpaper,
                        Color(0xFF34D399)
                    ) {
                        onNavigateCatalog(CatalogKind.WALLPAPERS)
                    }
                }
                item {
                    QuickStatChip(
                        if (s.isEn) "500 Icons" else "۵۰۰ آیکون",
                        Icons.Rounded.AutoAwesome,
                        Color(0xFFA78BFA)
                    ) {
                        onNavigateCatalog(CatalogKind.ICONS)
                    }
                }
                item {
                    QuickStatChip(
                        if (s.isEn) "500 Widgets" else "۵۰۰ ویجت",
                        Icons.Rounded.Widgets,
                        Color(0xFFFB923C)
                    ) {
                        onNavigateCatalog(CatalogKind.WIDGETS)
                    }
                }
                item {
                    QuickStatChip(
                        if (s.isEn) "500 Keys" else "۵۰۰ کیبورد",
                        Icons.Rounded.Keyboard,
                        Color(0xFFFB7185)
                    ) {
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
                            Text(s.livePreviewTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${s.themeShort} #${s.num(config.activeThemeId)} • ${s.wallpaperShort} #${s.num(config.activeWallpaperId)} • ${s.iconShort} #${s.num(config.activeIconPackId)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                s.liveBadge,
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
                        telemetry = telemetry,
                        onQuickAction = { appName ->
                            android.widget.Toast.makeText(
                                context,
                                "${s.previewToastPrefix}: $appName",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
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
                            Text(s.randomLauncher, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val currentProfile = LauncherProfile.fromConfig(
                                    id = "cur",
                                    name = if (s.isEn) launcher.nameEn else launcher.nameFa,
                                    config = config
                                )
                                val shareCode = SetupShareCode.encodeProfile(currentProfile)
                                shareCodePair = (if (s.isEn) "Share Current Setup" else "اشتراک کد چیدمان فعلی") to shareCode
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_launcher_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (s.isEn) "Share Code" else "کد اشتراک", maxLines = 1)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onSmartShuffle("full") },
                                label = { Text(if (s.isEn) "Full Mix" else "ترکیب کامل") },
                                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.testTag("smart_shuffle_full")
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onSmartShuffle("oled") },
                                label = { Text(if (s.isEn) "OLED Night" else "شب OLED") },
                                leadingIcon = { Icon(Icons.Rounded.NightlightRound, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.testTag("smart_shuffle_oled")
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { onSmartShuffle("gaming") },
                                label = { Text(if (s.isEn) "Neon Gaming" else "گیمینگ نئون") },
                                leadingIcon = { Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.testTag("smart_shuffle_gaming")
                            )
                        }
                    }
                }
            }
        }

        // Saved Launcher Profiles (One-Tap Setup Switching)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (s.isEn) "Saved Setup Profiles" else "پروفایل‌های چیدمان سریع",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { showImportDialog = true },
                                modifier = Modifier.testTag("import_profile_open_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.Download,
                                    contentDescription = if (s.isEn) "Import setup code" else "ورود کد چیدمان",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    newProfileName = ""
                                    showSaveProfileDialog = true
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("save_profile_open_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (s.isEn) "Save" else "ذخیره", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(savedProfiles, key = { it.id }) { profile ->
                            val tPreset = remember(profile.activeThemeId) { CatalogFactory.themeById(profile.activeThemeId) }
                            val isActive = config.activeLauncherId == profile.activeLauncherId &&
                                config.activeThemeId == profile.activeThemeId &&
                                config.activeWallpaperId == profile.activeWallpaperId
                            Surface(
                                onClick = { onApplyProfile(profile) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isActive) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (isActive) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .width(214.dp)
                                    .testTag("profile_card_${profile.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        parseHexColor(tPreset.primaryHex),
                                                        parseHexColor(tPreset.secondaryHex)
                                                    )
                                                )
                                            )
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            profile.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            "${s.num(profile.gridCols)}×${s.num(profile.gridRows)} • #${s.num(profile.activeThemeId)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            shareCodePair = (if (s.isEn) "Share: ${profile.name}" else "اشتراک: ${profile.name}") to
                                                SetupShareCode.encodeProfile(profile)
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.QrCode2,
                                            contentDescription = if (s.isEn) "Share profile code" else "کد اشتراک پروفایل",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (!profile.id.startsWith("starter_")) {
                                        IconButton(
                                            onClick = { onDeleteProfile(profile.id) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Delete,
                                                contentDescription = if (s.isEn) "Delete profile" else "حذف پروفایل",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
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
                        Text(s.launcherEditorTitle, style = MaterialTheme.typography.titleMedium)
                    }

                    // Grid Columns Slider
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.gridColsLabel, style = MaterialTheme.typography.bodyMedium)
                            Text(s.num(config.gridCols), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = config.gridCols.toFloat(),
                            onValueChange = { v ->
                                val cols = v.toInt().coerceIn(3, 5)
                                if (cols != config.gridCols) {
                                    onUpdateConfig({ it.copy(gridCols = cols) }, "Grid columns: $cols")
                                }
                            },
                            valueRange = 3f..5f,
                            steps = 1
                        )
                    }

                    // Icon Size Slider
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.iconSizeLabel, style = MaterialTheme.typography.bodyMedium)
                            Text("${s.num(config.iconSizeDp)} dp", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = config.iconSizeDp.toFloat(),
                            onValueChange = { v ->
                                val sz = v.toInt().coerceIn(40, 64)
                                onUpdateConfig({ it.copy(iconSizeDp = sz) }, null)
                            },
                            valueRange = 40f..64f
                        )
                    }

                    // Dock Style Chips
                    Text(s.dockStyleTitle, style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dockOptions) { option ->
                            FilterChip(
                                selected = config.dockStyle == option,
                                onClick = { onUpdateConfig({ it.copy(dockStyle = option) }, "Dock: $option") },
                                label = { Text(s.dockLabel(option)) }
                            )
                        }
                    }

                    // Folder Style Chips
                    Text(s.folderStyleTitle, style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(folderOptions) { option ->
                            FilterChip(
                                selected = config.folderStyle == option,
                                onClick = { onUpdateConfig({ it.copy(folderStyle = option) }, "Folder: $option") },
                                label = { Text(s.folderLabel(option)) }
                            )
                        }
                    }

                    // Transition Style Chips
                    Text(s.transitionStyleTitle, style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(transitionOptions) { option ->
                            FilterChip(
                                selected = config.transitionStyle == option,
                                onClick = { onUpdateConfig({ it.copy(transitionStyle = option) }, "Transition: $option") },
                                label = { Text(s.transitionLabel(option)) }
                            )
                        }
                    }

                    // Badge Style Chips
                    Text(s.badgeStyleTitle, style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(badgeOptions) { option ->
                            FilterChip(
                                selected = config.badgeStyle == option,
                                onClick = { onUpdateConfig({ it.copy(badgeStyle = option) }, "Badge: $option") },
                                label = { Text(s.badgeLabel(option)) }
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
                            Text(s.showLabelsTitle, style = MaterialTheme.typography.bodyLarge)
                            Text(s.showLabelsSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = config.showLabels,
                            onCheckedChange = { checked ->
                                onUpdateConfig({ it.copy(showLabels = checked) }, "Labels: $checked")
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
                                Text(s.batterySaverTitle, style = MaterialTheme.typography.bodyLarge)
                                Text(s.batterySaverSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = config.batterySaverEnabled,
                            onCheckedChange = { checked ->
                                onUpdateConfig({ it.copy(batterySaverEnabled = checked) }, "Battery saver: $checked")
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
                Text(s.featuredLaunchersTitle, style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = { onNavigateCatalog(CatalogKind.LAUNCHERS) },
                    colors = ButtonDefaults.textButtonColors(),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(s.viewAll500)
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
                                text = "#${s.num(item.id)} • ${s.categoryChip(item.categoryFa)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(if (s.isEn) item.nameEn else item.nameFa, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "${s.heroGridLabel} ${s.num(item.gridCols)}×${s.num(item.gridRows)} • ${s.dockLabel(item.dockStyle)}",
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

    if (showSaveProfileDialog) {
        AlertDialog(
            onDismissRequest = { showSaveProfileDialog = false },
            title = {
                Text(if (s.isEn) "Save Current Launcher Profile" else "ذخیره پروفایل فعلی لانچر")
            },
            text = {
                OutlinedTextField(
                    value = newProfileName,
                    onValueChange = { newProfileName = it },
                    label = { Text(if (s.isEn) "Profile name" else "نام پروفایل") },
                    placeholder = { Text(if (s.isEn) "e.g., Night Minimal" else "مثلاً مینیمال شبانه") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveProfile(newProfileName)
                        showSaveProfileDialog = false
                    },
                    modifier = Modifier.testTag("save_profile_confirm_btn")
                ) {
                    Text(if (s.isEn) "Save" else "ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveProfileDialog = false }) {
                    Text(if (s.isEn) "Cancel" else "انصراف")
                }
            }
        )
    }

    val activeShare = shareCodePair
    if (activeShare != null) {
        ShareSetupCodeDialog(
            title = activeShare.first,
            code = activeShare.second,
            onDismiss = { shareCodePair = null }
        )
    }

    if (showImportDialog) {
        ImportSetupCodeDialog(
            onDismiss = { showImportDialog = false },
            onImportResult = { result ->
                when (result) {
                    is ImportCodeResult.Profile -> onImportProfile(result.profile)
                    is ImportCodeResult.Theme -> onImportTheme(
                        result.name,
                        result.primaryHex,
                        result.secondaryHex,
                        result.surfaceHex,
                        result.backgroundHex,
                        result.cornerRadius,
                        result.blurStrength,
                        result.darkVariant,
                        result.note
                    )
                    is ImportCodeResult.Invalid -> Unit
                }
                showImportDialog = false
            }
        )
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
