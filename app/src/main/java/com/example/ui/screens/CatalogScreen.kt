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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogFactory
import com.example.data.local.CustomThemeEntity
import com.example.data.local.FavoriteItemEntity
import com.example.model.CatalogKind
import com.example.model.DeviceTelemetry
import com.example.model.LauncherConfig
import com.example.model.LauncherPreset
import com.example.model.SoundPreset
import com.example.ui.components.AppIconTile
import com.example.ui.components.WallpaperCanvas
import com.example.ui.components.WidgetPreviewCard
import com.example.ui.components.parseHexColor
import com.example.ui.components.toPersianDigits
import com.example.util.ExportUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    selectedKind: CatalogKind,
    onSelectKind: (CatalogKind) -> Unit,
    config: LauncherConfig,
    telemetry: DeviceTelemetry,
    favorites: List<FavoriteItemEntity>,
    customThemes: List<CustomThemeEntity>,
    onApplyLauncher: (LauncherPreset) -> Unit,
    onApplyTheme: (Int, String) -> Unit,
    onApplyCustomTheme: (CustomThemeEntity) -> Unit,
    onDeleteCustomTheme: (String) -> Unit,
    onCreateCustomTheme: (String, String, String, String, String, Int, Int, Boolean, String) -> Unit,
    onApplyWallpaper: (Int, String) -> Unit,
    onApplyIconPack: (Int, String) -> Unit,
    onApplyWidget: (Int, String) -> Unit,
    onPlaySound: (SoundPreset) -> Unit,
    onToggleFavorite: (CatalogKind, Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("همه") }
    var onlyFavorites by remember { mutableStateOf(false) }
    var showCreateThemeSheet by remember { mutableStateOf(false) }

    val favSet = remember(favorites, selectedKind) {
        favorites.filter { it.kind == selectedKind.name }.map { it.itemId }.toSet()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 6 Catalog Tabs (500 each = 3,000 items!)
            ScrollableTabRow(
                selectedTabIndex = CatalogKind.entries.indexOf(selectedKind),
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                CatalogKind.entries.forEach { kind ->
                    Tab(
                        selected = selectedKind == kind,
                        onClick = { onSelectKind(kind) },
                        text = {
                            Text(
                                "${kind.labelFa} (${toPersianDigits(kind.count)})",
                                fontWeight = if (selectedKind == kind) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            // Search & Filter Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("جستجو در ۵۰۰ ${selectedKind.labelFa}...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("catalog_search_input")
                    )
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = { onlyFavorites = !onlyFavorites },
                        label = { Text("منتخب") },
                        leadingIcon = {
                            Icon(
                                if (onlyFavorites) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CatalogFactory.categoryFiltersFa) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }

            // Dynamic List of 500 Items
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedKind == CatalogKind.THEMES && customThemes.isNotEmpty() && !onlyFavorites) {
                    item {
                        Text(
                            "تم‌های سفارشی ساخته‌شده توسط شما (${toPersianDigits(customThemes.size)})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(customThemes, key = { it.id }) { theme ->
                        Card(
                            onClick = { onApplyCustomTheme(theme) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(parseHexColor(theme.primaryHex))
                                        .border(3.dp, parseHexColor(theme.secondaryHex), CircleShape)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(theme.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${theme.primaryHex} • ${theme.secondaryHex}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    ExportUtils.shareText(
                                        context,
                                        "اشتراک تم Poco Studio",
                                        "تم سفارشی: ${theme.name}\nرنگ اصلی: ${theme.primaryHex}\nرنگ مکمل: ${theme.secondaryHex}\nپس‌زمینه: ${theme.backgroundHex}"
                                    )
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share))
                                }
                                IconButton(onClick = { onDeleteCustomTheme(theme.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "حذف تم", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                val q = searchQuery.trim().lowercase()
                when (selectedKind) {
                    CatalogKind.LAUNCHERS -> {
                        val filtered = CatalogFactory.launchers.filter { item ->
                            (selectedCategory == "همه" || item.categoryFa == selectedCategory) &&
                                (!onlyFavorites || item.id in favSet) &&
                                (q.isEmpty() || item.nameFa.lowercase().contains(q) || item.nameEn.lowercase().contains(q) || item.id.toString() == q)
                        }
                        items(filtered, key = { it.id }) { item ->
                            val isActive = config.activeLauncherId == item.id
                            val isFav = item.id in favSet
                            Card(
                                onClick = { onApplyLauncher(item) },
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
                                    AppIconTile(
                                        icon = Icons.Rounded.Home,
                                        pack = CatalogFactory.iconPackById(item.iconPackId),
                                        sizeDp = 46.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.nameFa, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${item.categoryFa} • شبکه ${toPersianDigits(item.gridCols)}×${toPersianDigits(item.gridRows)} • ${item.dockStyle}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    if (isActive) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "فعال", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { onToggleFavorite(CatalogKind.LAUNCHERS, item.id, item.nameFa) }) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = stringResource(R.string.cd_favorite),
                                            tint = if (isFav) Color(0xFFFF4D6D) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    CatalogKind.THEMES -> {
                        val filtered = CatalogFactory.themes.filter { item ->
                            (selectedCategory == "همه" || item.categoryFa == selectedCategory) &&
                                (!onlyFavorites || item.id in favSet) &&
                                (q.isEmpty() || item.nameFa.lowercase().contains(q) || item.nameEn.lowercase().contains(q) || item.id.toString() == q)
                        }
                        items(filtered, key = { it.id }) { item ->
                            val isActive = config.activeThemeId == item.id
                            val isFav = item.id in favSet
                            Card(
                                onClick = { onApplyTheme(item.id, item.nameFa) },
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
                                    Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                                        Box(Modifier.size(34.dp).clip(CircleShape).background(parseHexColor(item.primaryHex)))
                                        Box(Modifier.size(34.dp).clip(CircleShape).background(parseHexColor(item.secondaryHex)).border(2.dp, MaterialTheme.colorScheme.surface, CircleShape))
                                        Box(Modifier.size(34.dp).clip(CircleShape).background(parseHexColor(item.backgroundHex)).border(2.dp, MaterialTheme.colorScheme.surface, CircleShape))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.nameFa, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${item.categoryFa} • ${if (item.darkVariant) "تاریک" else "روشن"} • گردی ${toPersianDigits(item.cornerRadius)}dp",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onToggleFavorite(CatalogKind.THEMES, item.id, item.nameFa) }) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = stringResource(R.string.cd_favorite),
                                            tint = if (isFav) Color(0xFFFF4D6D) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    CatalogKind.WALLPAPERS -> {
                        val filtered = CatalogFactory.wallpapers.filter { item ->
                            (selectedCategory == "همه" || item.categoryFa == selectedCategory) &&
                                (!onlyFavorites || item.id in favSet) &&
                                (q.isEmpty() || item.nameFa.lowercase().contains(q) || item.id.toString() == q)
                        }
                        items(filtered.chunked(2), key = { it.first().id }) { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { wall ->
                                    val isActive = config.activeWallpaperId == wall.id
                                    val isFav = wall.id in favSet
                                    Card(
                                        onClick = { onApplyWallpaper(wall.id, wall.nameFa) },
                                        shape = RoundedCornerShape(18.dp),
                                        border = if (isActive) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(0.85f)) {
                                            WallpaperCanvas(preset = wall, modifier = Modifier.fillMaxSize())
                                            Row(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(4.dp)
                                            ) {
                                                IconButton(onClick = { onToggleFavorite(CatalogKind.WALLPAPERS, wall.id, wall.nameFa) }) {
                                                    Icon(
                                                        if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                        contentDescription = stringResource(R.string.cd_favorite),
                                                        tint = if (isFav) Color(0xFFFF4D6D) else Color.White
                                                    )
                                                }
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .fillMaxWidth()
                                                    .background(Color.Black.copy(alpha = 0.45f))
                                                    .padding(8.dp)
                                            ) {
                                                Text(wall.nameFa, color = Color.White, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                                Text(wall.categoryFa, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    CatalogKind.ICONS -> {
                        val filtered = CatalogFactory.iconPacks.filter { item ->
                            (selectedCategory == "همه" || item.categoryFa == selectedCategory) &&
                                (!onlyFavorites || item.id in favSet) &&
                                (q.isEmpty() || item.nameFa.lowercase().contains(q) || item.id.toString() == q)
                        }
                        items(filtered, key = { it.id }) { pack ->
                            val isActive = config.activeIconPackId == pack.id
                            val isFav = pack.id in favSet
                            Card(
                                onClick = { onApplyIconPack(pack.id, pack.nameFa) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                border = if (isActive) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppIconTile(Icons.Rounded.Apps, pack = pack, sizeDp = 44.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pack.nameFa, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                        Text(
                                            "${pack.shape.labelFa} • ${pack.renderStyle.labelFa} • ${pack.categoryFa}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onToggleFavorite(CatalogKind.ICONS, pack.id, pack.nameFa) }) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = stringResource(R.string.cd_favorite),
                                            tint = if (isFav) Color(0xFFFF4D6D) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    CatalogKind.WIDGETS -> {
                        val filtered = CatalogFactory.widgets.filter { item ->
                            (selectedCategory == "همه" || item.categoryFa == selectedCategory) &&
                                (!onlyFavorites || item.id in favSet) &&
                                (q.isEmpty() || item.nameFa.lowercase().contains(q) || item.id.toString() == q)
                        }
                        items(filtered, key = { it.id }) { widget ->
                            val isActive = config.activeWidgetId == widget.id
                            val isFav = widget.id in favSet
                            Card(
                                onClick = { onApplyWidget(widget.id, widget.nameFa) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                border = if (isActive) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(widget.nameFa, style = MaterialTheme.typography.titleSmall)
                                            Text("${widget.type.labelFa} • ${widget.categoryFa}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { onToggleFavorite(CatalogKind.WIDGETS, widget.id, widget.nameFa) }) {
                                            Icon(
                                                if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = stringResource(R.string.cd_favorite),
                                                tint = if (isFav) Color(0xFFFF4D6D) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    WidgetPreviewCard(widget = widget, telemetry = telemetry, modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }

                    CatalogKind.SOUNDS -> {
                        val filtered = CatalogFactory.sounds.filter { item ->
                            (selectedCategory == "همه" || item.categoryFa == selectedCategory) &&
                                (!onlyFavorites || item.id in favSet) &&
                                (q.isEmpty() || item.nameFa.lowercase().contains(q) || item.id.toString() == q)
                        }
                        items(filtered, key = { it.id }) { sound ->
                            val isActive = config.activeSoundId == sound.id
                            val isFav = sound.id in favSet
                            Card(
                                onClick = { onPlaySound(sound) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                ),
                                border = if (isActive) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sound.nameFa, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${sound.waveType.labelFa} • ${toPersianDigits(sound.frequencyHz)}Hz • ${toPersianDigits(sound.durationMs)}ms",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onPlaySound(sound) }) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play_sound), tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { onToggleFavorite(CatalogKind.SOUNDS, sound.id, sound.nameFa) }) {
                                        Icon(
                                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = stringResource(R.string.cd_favorite),
                                            tint = if (isFav) Color(0xFFFF4D6D) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // FAB to Create Custom Theme
        FloatingActionButton(
            onClick = { showCreateThemeSheet = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("create_theme_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_create_theme))
        }
    }

    if (showCreateThemeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCreateThemeSheet = false },
            sheetState = sheetState
        ) {
            CustomThemeCreatorContent(
                onSave = { name, primary, secondary, surface, bg, radius, blur, isDark, note ->
                    onCreateCustomTheme(name, primary, secondary, surface, bg, radius, blur, isDark, note)
                    showCreateThemeSheet = false
                }
            )
        }
    }
}

@Composable
private fun CustomThemeCreatorContent(
    onSave: (String, String, String, String, String, Int, Int, Boolean, String) -> Unit
) {
    var name by remember { mutableStateOf("تم طلایی پوکو من") }
    var primaryHex by remember { mutableStateOf("#FFD600") }
    var secondaryHex by remember { mutableStateOf("#00E5FF") }
    var darkVariant by remember { mutableStateOf(true) }
    var radius by remember { mutableFloatStateOf(20f) }
    var blur by remember { mutableFloatStateOf(55f) }
    var note by remember { mutableStateOf("") }

    val primaryPalette = listOf("#FFD600", "#00E5FF", "#34D399", "#A78BFA", "#FB7185", "#FB923C", "#38BDF8", "#F43F5E")
    val surfaceHex = if (darkVariant) "#111827" else "#FFFFFF"
    val bgHex = if (darkVariant) "#0A0E17" else "#F5F7FB"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("ساخت تم دلخواه جدید", style = MaterialTheme.typography.headlineMedium)

        // Live swatch preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(radius.toInt().dp))
                .background(parseHexColor(bgHex))
                .border(2.dp, parseHexColor(primaryHex), RoundedCornerShape(radius.toInt().dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(parseHexColor(primaryHex)))
                Box(Modifier.size(24.dp).clip(CircleShape).background(parseHexColor(secondaryHex)))
                Text(
                    name.ifBlank { "پیش‌نمایش تم" },
                    color = if (darkVariant) Color.White else Color(0xFF0F172A),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("نام تم") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("رنگ اصلی", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(primaryPalette) { hex ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(if (primaryHex == hex) 3.dp else 1.dp, if (primaryHex == hex) Color.White else Color.Transparent, CircleShape)
                        .clickable { primaryHex = hex }
                )
            }
        }

        Text("رنگ مکمل", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(primaryPalette.reversed()) { hex ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(hex))
                        .border(if (secondaryHex == hex) 3.dp else 1.dp, if (secondaryHex == hex) Color.White else Color.Transparent, CircleShape)
                        .clickable { secondaryHex = hex }
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("حالت تاریک (AMOLED / شب)", style = MaterialTheme.typography.bodyLarge)
            Switch(checked = darkVariant, onCheckedChange = { darkVariant = it })
        }

        Column {
            Text("میزان گردی گوشه‌ها: ${toPersianDigits(radius.toInt())} dp", style = MaterialTheme.typography.bodyMedium)
            Slider(value = radius, onValueChange = { radius = it }, valueRange = 8f..32f)
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("توضیحات طراح (اختیاری)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                onSave(name, primaryHex, secondaryHex, surfaceHex, bgHex, radius.toInt(), blur.toInt(), darkVariant, note)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_custom_theme_button")
        ) {
            Text("ذخیره و اعمال تم سفارشی")
        }
        Spacer(Modifier.height(20.dp))
    }
}
