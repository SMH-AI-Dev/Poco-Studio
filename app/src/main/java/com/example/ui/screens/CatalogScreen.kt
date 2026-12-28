package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tag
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.model.LauncherProfile
import com.example.model.RecentHistoryItem
import com.example.model.SoundPreset
import com.example.model.WallpaperPreset
import com.example.ui.LocalStudioStrings
import com.example.ui.components.AppIconTile
import com.example.ui.components.CustomThemeCreatorContent
import com.example.ui.components.FavoritesHubSheetContent
import com.example.ui.components.ImportSetupCodeDialog
import com.example.ui.components.JumpToNumberDialog
import com.example.ui.components.ShareSetupCodeDialog
import com.example.ui.components.SoundStudioCard
import com.example.ui.components.WallpaperCanvas
import com.example.ui.components.WallpaperPreviewDialog
import com.example.ui.components.WidgetPreviewCard
import com.example.ui.components.parseHexColor
import com.example.util.ExportUtils
import com.example.util.ImportCodeResult
import com.example.util.SetupShareCode
import kotlinx.coroutines.launch

private enum class CatalogSortMode { DEFAULT, REVERSE, ALPHA }

private fun <T> List<T>.applyCatalogSort(
    mode: CatalogSortMode,
    keySelector: (T) -> String
): List<T> = when (mode) {
    CatalogSortMode.DEFAULT -> this
    CatalogSortMode.REVERSE -> reversed()
    CatalogSortMode.ALPHA -> sortedBy(keySelector)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    selectedKind: CatalogKind,
    onSelectKind: (CatalogKind) -> Unit,
    config: LauncherConfig,
    telemetry: DeviceTelemetry,
    favorites: List<FavoriteItemEntity>,
    recentHistory: List<RecentHistoryItem>,
    customThemes: List<CustomThemeEntity>,
    onApplyLauncher: (LauncherPreset) -> Unit,
    onApplyTheme: (Int, String) -> Unit,
    onApplyCustomTheme: (CustomThemeEntity) -> Unit,
    onDeleteCustomTheme: (String) -> Unit,
    onCreateCustomTheme: (String, String, String, String, String, Int, Int, Boolean, String) -> Unit,
    onUpdateCustomTheme: (String, String, String, String, String, String, Int, Int, Boolean, String) -> Unit,
    onImportProfile: (LauncherProfile) -> Unit,
    onApplyWallpaper: (Int, String) -> Unit,
    onApplyIconPack: (Int, String) -> Unit,
    onApplyWidget: (Int, String) -> Unit,
    onApplyHubItem: (CatalogKind, Int, String) -> Unit,
    onClearRecents: () -> Unit,
    onPlaySound: (SoundPreset) -> Unit,
    soundVolumePct: Int,
    soundPitchPct: Int,
    onSoundVolumeChange: (Int) -> Unit,
    onSoundPitchChange: (Int) -> Unit,
    onToggleFavorite: (CatalogKind, Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalStudioStrings.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("همه") }
    var onlyFavorites by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(CatalogSortMode.DEFAULT) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var showFavoritesHub by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var shareCodePair by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var editingTheme by remember { mutableStateOf<CustomThemeEntity?>(null) }
    var previewWallpaper by remember { mutableStateOf<WallpaperPreset?>(null) }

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
                    val kindLabel = if (s.isEn) kind.labelEn else kind.labelFa
                    Tab(
                        selected = selectedKind == kind,
                        onClick = { onSelectKind(kind) },
                        text = {
                            Text(
                                "$kindLabel (${s.num(kind.count)})",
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
                    val activeKindLabel = if (s.isEn) selectedKind.labelEn else selectedKind.labelFa
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("${s.searchIn500Prefix} $activeKindLabel...") },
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
                        label = { Text(s.favoritesOnly) },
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
                    item {
                        FilterChip(
                            selected = showFavoritesHub,
                            onClick = { showFavoritesHub = true },
                            label = {
                                Text(
                                    if (s.isEn) "Hub (${favorites.size + recentHistory.size})"
                                    else "هاب (${s.num(favorites.size + recentHistory.size)})",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("catalog_hub_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { showImportDialog = true },
                            label = { Text(if (s.isEn) "Import" else "ورود کد", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = { Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("catalog_import_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = sortMode != CatalogSortMode.DEFAULT,
                            onClick = {
                                sortMode = when (sortMode) {
                                    CatalogSortMode.DEFAULT -> CatalogSortMode.REVERSE
                                    CatalogSortMode.REVERSE -> CatalogSortMode.ALPHA
                                    CatalogSortMode.ALPHA -> CatalogSortMode.DEFAULT
                                }
                            },
                            label = {
                                Text(
                                    when (sortMode) {
                                        CatalogSortMode.DEFAULT -> if (s.isEn) "#1→500" else "#۱←۵۰۰"
                                        CatalogSortMode.REVERSE -> if (s.isEn) "#500→1" else "#۵۰۰←۱"
                                        CatalogSortMode.ALPHA -> if (s.isEn) "A–Z" else "الفبا"
                                    },
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("catalog_sort_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { showJumpDialog = true },
                            label = { Text(if (s.isEn) "Jump #" else "پرش #", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = { Icon(Icons.Rounded.Tag, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("catalog_jump_chip")
                        )
                    }
                    items(CatalogFactory.categoryFiltersFa) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(s.categoryChip(cat), style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }
            }

            // Dynamic List / 2-Column Visual Grid of 500 Items
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedKind == CatalogKind.THEMES && customThemes.isNotEmpty() && !onlyFavorites) {
                    item {
                        Text(
                            "${s.customThemesHeader} (${s.num(customThemes.size)})",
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
                                    Text(theme.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${theme.primaryHex} • ${theme.secondaryHex}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingTheme = theme
                                        showThemeSheet = true
                                    },
                                    modifier = Modifier.testTag("edit_custom_theme_${theme.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = s.editThemeCd, tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(
                                    onClick = {
                                        shareCodePair = (if (s.isEn) "Theme: ${theme.name}" else "کد تم: ${theme.name}") to
                                            SetupShareCode.encodeTheme(theme)
                                    },
                                    modifier = Modifier.testTag("share_code_theme_${theme.id}")
                                ) {
                                    Icon(Icons.Rounded.QrCode2, contentDescription = if (s.isEn) "Share theme code" else "کد اشتراک تم", tint = MaterialTheme.colorScheme.secondary)
                                }
                                IconButton(onClick = { onDeleteCustomTheme(theme.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = s.deleteThemeCd, tint = MaterialTheme.colorScheme.error)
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
                        }.applyCatalogSort(sortMode) { if (s.isEn) it.nameEn else it.nameFa }
                        items(filtered, key = { it.id }) { item ->
                            val isActive = config.activeLauncherId == item.id
                            val isFav = item.id in favSet
                            val title = if (s.isEn) item.nameEn else item.nameFa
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
                                        Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${s.categoryChip(item.categoryFa)} • ${s.num(item.gridCols)}×${s.num(item.gridRows)} • ${s.dockLabel(item.dockStyle)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                    if (isActive) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = s.activeLabel, tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { onToggleFavorite(CatalogKind.LAUNCHERS, item.id, title) }) {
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
                        }.applyCatalogSort(sortMode) { if (s.isEn) it.nameEn else it.nameFa }
                        items(filtered, key = { it.id }) { item ->
                            val isActive = config.activeThemeId == item.id
                            val isFav = item.id in favSet
                            val title = if (s.isEn) item.nameEn else item.nameFa
                            Card(
                                onClick = { onApplyTheme(item.id, title) },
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
                                        Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${s.categoryChip(item.categoryFa)} • ${if (item.darkVariant) s.darkLabel else s.lightLabel} • ${s.radiusLabel} ${s.num(item.cornerRadius)}dp",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onToggleFavorite(CatalogKind.THEMES, item.id, title) }) {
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
                                (q.isEmpty() || item.nameFa.lowercase().contains(q) || item.nameEn.lowercase().contains(q) || item.id.toString() == q)
                        }.applyCatalogSort(sortMode) { if (s.isEn) it.nameEn else it.nameFa }
                        items(filtered.chunked(2), key = { it.first().id }) { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { wall ->
                                    val isActive = config.activeWallpaperId == wall.id
                                    val isFav = wall.id in favSet
                                    val title = if (s.isEn) wall.nameEn else wall.nameFa
                                    Card(
                                        onClick = { previewWallpaper = wall },
                                        shape = RoundedCornerShape(18.dp),
                                        border = if (isActive) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("wallpaper_card_${wall.id}")
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(0.76f)) {
                                            WallpaperCanvas(preset = wall, modifier = Modifier.fillMaxSize())
                                            if (isActive) {
                                                Surface(
                                                    shape = RoundedCornerShape(100.dp),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .padding(8.dp)
                                                ) {
                                                    Text(
                                                        s.activeLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = { onToggleFavorite(CatalogKind.WALLPAPERS, wall.id, title) },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(2.dp)
                                            ) {
                                                Icon(
                                                    if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                    contentDescription = stringResource(R.string.cd_favorite),
                                                    tint = if (isFav) Color(0xFFFF4D6D) else Color.White
                                                )
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .fillMaxWidth()
                                                    .background(Color.Black.copy(alpha = 0.52f))
                                                    .padding(9.dp)
                                            ) {
                                                Text(title, color = Color.White, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(
                                                    "${s.categoryChip(wall.categoryFa)} • ${s.tapToPreview}",
                                                    color = Color.White.copy(alpha = 0.80f),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1
                                                )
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
                                (q.isEmpty() || item.nameFa.lowercase().contains(q) || item.nameEn.lowercase().contains(q) || item.id.toString() == q)
                        }.applyCatalogSort(sortMode) { if (s.isEn) it.nameEn else it.nameFa }
                        items(filtered.chunked(2), key = { it.first().id }) { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { pack ->
                                    val isActive = config.activeIconPackId == pack.id
                                    val isFav = pack.id in favSet
                                    val title = if (s.isEn) pack.nameEn else pack.nameFa
                                    Card(
                                        onClick = { onApplyIconPack(pack.id, title) },
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                        ),
                                        border = if (isActive) BorderStroke(1.8.dp, MaterialTheme.colorScheme.primary) else null,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "#${s.num(pack.id)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                IconButton(
                                                    onClick = { onToggleFavorite(CatalogKind.ICONS, pack.id, title) },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(
                                                        if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                        contentDescription = stringResource(R.string.cd_favorite),
                                                        tint = if (isFav) Color(0xFFFF4D6D) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            // 2x2 live icon pack showcase
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    AppIconTile(Icons.Rounded.Call, pack = pack, sizeDp = 42.dp)
                                                    AppIconTile(Icons.Rounded.CameraAlt, pack = pack, sizeDp = 42.dp)
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    AppIconTile(Icons.Rounded.MusicNote, pack = pack, sizeDp = 42.dp)
                                                    AppIconTile(Icons.Rounded.Settings, pack = pack, sizeDp = 42.dp)
                                                }
                                            }

                                            Column {
                                                Text(
                                                    title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    if (s.isEn) "${pack.shape.name} • ${pack.renderStyle.name}"
                                                    else "${pack.shape.labelFa} • ${pack.renderStyle.labelFa}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    CatalogKind.WIDGETS -> {
                        val filtered = CatalogFactory.widgets.filter { item ->
                            (selectedCategory == "همه" || item.categoryFa == selectedCategory) &&
                                (!onlyFavorites || item.id in favSet) &&
                                (q.isEmpty() || item.nameFa.lowercase().contains(q) || item.nameEn.lowercase().contains(q) || item.id.toString() == q)
                        }.applyCatalogSort(sortMode) { if (s.isEn) it.nameEn else it.nameFa }
                        items(filtered, key = { it.id }) { widget ->
                            val isActive = config.activeWidgetId == widget.id
                            val isFav = widget.id in favSet
                            val title = if (s.isEn) widget.nameEn else widget.nameFa
                            Card(
                                onClick = { onApplyWidget(widget.id, title) },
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
                                            Text(title, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${if (s.isEn) widget.type.name else widget.type.labelFa} • ${s.categoryChip(widget.categoryFa)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onToggleFavorite(CatalogKind.WIDGETS, widget.id, title) }) {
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
                        val activeSound = CatalogFactory.soundById(config.activeSoundId)
                        item(key = "sound_studio_card") {
                            SoundStudioCard(
                                activeSound = activeSound,
                                volumePct = soundVolumePct,
                                pitchPct = soundPitchPct,
                                onVolumeChange = onSoundVolumeChange,
                                onPitchChange = onSoundPitchChange,
                                onTestPlay = { onPlaySound(activeSound) }
                            )
                        }
                        val filtered = CatalogFactory.sounds.filter { item ->
                            (selectedCategory == "همه" || item.categoryFa == selectedCategory) &&
                                (!onlyFavorites || item.id in favSet) &&
                                (q.isEmpty() || item.nameFa.lowercase().contains(q) || item.nameEn.lowercase().contains(q) || item.id.toString() == q)
                        }.applyCatalogSort(sortMode) { if (s.isEn) it.nameEn else it.nameFa }
                        items(filtered, key = { it.id }) { sound ->
                            val isActive = config.activeSoundId == sound.id
                            val isFav = sound.id in favSet
                            val title = if (s.isEn) sound.nameEn else sound.nameFa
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
                                        Text(title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${if (s.isEn) sound.waveType.name else sound.waveType.labelFa} • ${s.num(sound.frequencyHz)}Hz • ${s.num(sound.durationMs)}ms",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onPlaySound(sound) }) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play_sound), tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { onToggleFavorite(CatalogKind.SOUNDS, sound.id, title) }) {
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
            onClick = {
                editingTheme = null
                showThemeSheet = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("create_theme_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = s.createThemeTitle)
        }
    }

    // Create / Edit Custom Theme Sheet (with RGB sliders & Hex input)
    if (showThemeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                showThemeSheet = false
                editingTheme = null
            },
            sheetState = sheetState
        ) {
            CustomThemeCreatorContent(
                editingTheme = editingTheme,
                onSave = { existingId, name, primary, secondary, surface, bg, radius, blur, isDark, note ->
                    if (existingId != null) {
                        onUpdateCustomTheme(existingId, name, primary, secondary, surface, bg, radius, blur, isDark, note)
                    } else {
                        onCreateCustomTheme(name, primary, secondary, surface, bg, radius, blur, isDark, note)
                    }
                    showThemeSheet = false
                    editingTheme = null
                }
            )
        }
    }

    // Full-Screen Wallpaper Preview Dialog with real WallpaperManager Apply
    val wallToPreview = previewWallpaper
    if (wallToPreview != null) {
        val isFav = favorites.any { it.kind == CatalogKind.WALLPAPERS.name && it.itemId == wallToPreview.id }
        val wallTitle = if (s.isEn) wallToPreview.nameEn else wallToPreview.nameFa
        WallpaperPreviewDialog(
            preset = wallToPreview,
            isFavorite = isFav,
            onDismiss = { previewWallpaper = null },
            onToggleFavorite = { onToggleFavorite(CatalogKind.WALLPAPERS, wallToPreview.id, wallTitle) },
            onApplyToLauncherPreview = { onApplyWallpaper(wallToPreview.id, wallTitle) }
        )
    }

    if (showJumpDialog) {
        JumpToNumberDialog(
            maxNumber = CatalogFactory.CATALOG_SIZE,
            onDismiss = { showJumpDialog = false },
            onJump = { target ->
                showJumpDialog = false
                sortMode = CatalogSortMode.DEFAULT
                selectedCategory = "همه"
                onlyFavorites = false
                searchQuery = ""
                val isTwoCol = selectedKind == CatalogKind.WALLPAPERS || selectedKind == CatalogKind.ICONS
                val headerOffset = when {
                    selectedKind == CatalogKind.SOUNDS -> 1
                    selectedKind == CatalogKind.THEMES && customThemes.isNotEmpty() -> 1 + customThemes.size
                    else -> 0
                }
                val idx = headerOffset + if (isTwoCol) (target - 1) / 2 else (target - 1)
                scope.launch {
                    listState.animateScrollToItem(idx.coerceAtLeast(0))
                }
            }
        )
    }

    if (showFavoritesHub) {
        val hubSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFavoritesHub = false },
            sheetState = hubSheetState
        ) {
            FavoritesHubSheetContent(
                favorites = favorites,
                recents = recentHistory,
                config = config,
                onApplyItem = { kind, itemId, name ->
                    onApplyHubItem(kind, itemId, name)
                    showFavoritesHub = false
                },
                onToggleFavorite = onToggleFavorite,
                onClearRecents = onClearRecents
            )
        }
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
                    is ImportCodeResult.Theme -> onCreateCustomTheme(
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
