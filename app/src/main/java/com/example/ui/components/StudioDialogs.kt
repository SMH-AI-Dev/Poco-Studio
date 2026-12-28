package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CatalogFactory
import com.example.data.local.FavoriteItemEntity
import com.example.model.CatalogKind
import com.example.model.LauncherConfig
import com.example.model.RecentHistoryItem
import com.example.ui.LocalStudioStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.util.ExportUtils
import com.example.util.ImportCodeResult
import com.example.util.SetupShareCode

@Composable
fun ShareSetupCodeDialog(
    title: String,
    code: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalStudioStrings.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (s.isEn) "Share this compact code with others so they can import your exact setup in one tap."
                    else "این کد فشرده را با دیگران به اشتراک بگذارید تا دقیقاً همین چیدمان یا تم را با یک لمس وارد کنند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = code,
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Poco Studio Code", code))
                            Toast.makeText(
                                context,
                                if (s.isEn) "Code copied!" else "کد کپی شد!",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_share_code_btn")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (s.isEn) "Copy" else "کپی", maxLines = 1)
                    }
                    Button(
                        onClick = { ExportUtils.shareText(context, title, code) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("system_share_code_btn")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (s.isEn) "Share" else "ارسال", maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (s.isEn) "Close" else "بستن")
            }
        }
    )
}

@Composable
fun ImportSetupCodeDialog(
    onDismiss: () -> Unit,
    onImportResult: (ImportCodeResult) -> Unit
) {
    val context = LocalContext.current
    val s = LocalStudioStrings.current
    var codeText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (s.isEn) "Import Setup or Theme Code" else "ورود کد چیدمان یا تم")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (s.isEn) "Paste a POCO-PROFILE: or POCO-THEME: code below to apply it immediately."
                    else "یک کد POCO-PROFILE: یا POCO-THEME: را اینجا بچسبانید تا فوراً اعمال و ذخیره شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = codeText,
                    onValueChange = {
                        codeText = it
                        errorMsg = null
                    },
                    label = { Text(if (s.isEn) "Share code" else "کد اشتراک‌گذاری") },
                    placeholder = { Text("POCO-PROFILE:... / POCO-THEME:...") },
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { err -> { Text(err) } },
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("import_code_input")
                )
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clipText = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                        if (clipText.isNotBlank()) {
                            codeText = clipText
                            errorMsg = null
                        } else {
                            errorMsg = if (s.isEn) "Clipboard is empty" else "حافظه موقت خالی است"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paste_import_code_btn")
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (s.isEn) "Paste from Clipboard" else "چسباندن از حافظه موقت")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val result = SetupShareCode.decode(codeText)
                    if (result is ImportCodeResult.Invalid) {
                        errorMsg = if (s.isEn) result.messageEn else result.messageFa
                    } else {
                        onImportResult(result)
                    }
                },
                modifier = Modifier.testTag("confirm_import_code_btn")
            ) {
                Text(if (s.isEn) "Import" else "ورود و اعمال")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (s.isEn) "Cancel" else "انصراف")
            }
        }
    )
}

@Composable
fun FavoritesHubSheetContent(
    favorites: List<FavoriteItemEntity>,
    recents: List<RecentHistoryItem>,
    config: LauncherConfig,
    onApplyItem: (CatalogKind, Int, String) -> Unit,
    onToggleFavorite: (CatalogKind, Int, String) -> Unit,
    onClearRecents: () -> Unit
) {
    val s = LocalStudioStrings.current
    var hubTab by remember { mutableStateOf(0) } // 0 = Favorites, 1 = Recent

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (s.isEn) "Favorites & Recent Hub" else "مرکز منتخب‌ها و تاریخچه اخیر",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (hubTab == 1 && recents.isNotEmpty()) {
                IconButton(
                    onClick = onClearRecents,
                    modifier = Modifier.testTag("clear_recents_btn")
                ) {
                    Icon(
                        Icons.Rounded.DeleteSweep,
                        contentDescription = if (s.isEn) "Clear recent history" else "پاک کردن تاریخچه",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = hubTab == 0,
                onClick = { hubTab = 0 },
                label = {
                    Text(
                        if (s.isEn) "Favorites (${favorites.size})" else "منتخب‌ها (${s.num(favorites.size)})"
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("hub_tab_favorites")
            )
            FilterChip(
                selected = hubTab == 1,
                onClick = { hubTab = 1 },
                label = {
                    Text(
                        if (s.isEn) "Recent (${recents.size})" else "اخیر (${s.num(recents.size)})"
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("hub_tab_recent")
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp, max = 420.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hubTab == 0) {
                if (favorites.isEmpty()) {
                    item {
                        HubEmptyCard(
                            icon = Icons.Rounded.Favorite,
                            title = if (s.isEn) "No favorites saved yet" else "هنوز مورد منتخبی ذخیره نشده",
                            subtitle = if (s.isEn) "Tap the heart icon on any of the 3,500 items to pin it here."
                            else "روی آیکون قلب هر یک از ۳۵۰۰ آیتم بزنید تا اینجا پین شود."
                        )
                    }
                } else {
                    items(favorites, key = { "${it.kind}_${it.itemId}" }) { fav ->
                        val kind = CatalogKind.entries.firstOrNull { it.name == fav.kind } ?: return@items
                        val title = resolveItemTitle(kind, fav.itemId, s.isEn)
                        val isActive = isKindItemActive(config, kind, fav.itemId)
                        HubItemRow(
                            kind = kind,
                            itemId = fav.itemId,
                            title = title,
                            isActive = isActive,
                            showRemoveFav = true,
                            onApply = { onApplyItem(kind, fav.itemId, title) },
                            onRemoveFav = { onToggleFavorite(kind, fav.itemId, title) }
                        )
                    }
                }
            } else {
                if (recents.isEmpty()) {
                    item {
                        HubEmptyCard(
                            icon = Icons.Rounded.History,
                            title = if (s.isEn) "No recent items yet" else "تاریخچه اخیر هنوز خالی است",
                            subtitle = if (s.isEn) "Launchers, themes, wallpapers, icons, widgets, and sounds you apply appear here."
                            else "لانچر، تم، تصویر زمینه، آیکون، ویجت و صداهایی که اعمال می‌کنید اینجا ثبت می‌شوند."
                        )
                    }
                } else {
                    items(recents, key = { "rec_${it.kind.name}_${it.itemId}" }) { rec ->
                        val isActive = isKindItemActive(config, rec.kind, rec.itemId)
                        HubItemRow(
                            kind = rec.kind,
                            itemId = rec.itemId,
                            title = rec.name,
                            isActive = isActive,
                            showRemoveFav = false,
                            onApply = { onApplyItem(rec.kind, rec.itemId, rec.name) },
                            onRemoveFav = {}
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HubItemRow(
    kind: CatalogKind,
    itemId: Int,
    title: String,
    isActive: Boolean,
    showRemoveFav: Boolean,
    onApply: () -> Unit,
    onRemoveFav: () -> Unit
) {
    val s = LocalStudioStrings.current
    val (icon, tint) = kindIconAndTint(kind)
    Card(
        onClick = onApply,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        ),
        border = if (isActive) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${if (s.isEn) kind.labelEn else kind.labelFa} • #${s.num(itemId)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isActive) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = s.activeLabel,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (showRemoveFav) {
                IconButton(onClick = onRemoveFav) {
                    Icon(
                        Icons.Rounded.Favorite,
                        contentDescription = if (s.isEn) "Remove favorite" else "حذف از منتخب‌ها",
                        tint = Color(0xFFFF4D6D),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HubEmptyCard(icon: ImageVector, title: String, subtitle: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun isKindItemActive(config: LauncherConfig, kind: CatalogKind, itemId: Int): Boolean = when (kind) {
    CatalogKind.LAUNCHERS -> config.activeLauncherId == itemId
    CatalogKind.THEMES -> config.activeThemeId == itemId
    CatalogKind.WALLPAPERS -> config.activeWallpaperId == itemId
    CatalogKind.ICONS -> config.activeIconPackId == itemId
    CatalogKind.WIDGETS -> config.activeWidgetId == itemId
    CatalogKind.SOUNDS -> config.activeSoundId == itemId
}

private fun kindIconAndTint(kind: CatalogKind): Pair<ImageVector, Color> = when (kind) {
    CatalogKind.LAUNCHERS -> Icons.Rounded.Home to Color(0xFFFFD600)
    CatalogKind.THEMES -> Icons.Rounded.Palette to Color(0xFF00E5FF)
    CatalogKind.WALLPAPERS -> Icons.Rounded.Wallpaper to Color(0xFF34D399)
    CatalogKind.ICONS -> Icons.Rounded.AutoAwesome to Color(0xFFA78BFA)
    CatalogKind.WIDGETS -> Icons.Rounded.Widgets to Color(0xFFFB923C)
    CatalogKind.SOUNDS -> Icons.Rounded.GraphicEq to Color(0xFFFB7185)
}

private fun resolveItemTitle(kind: CatalogKind, itemId: Int, isEn: Boolean): String = when (kind) {
    CatalogKind.LAUNCHERS -> CatalogFactory.launcherById(itemId).let { if (isEn) it.nameEn else it.nameFa }
    CatalogKind.THEMES -> CatalogFactory.themeById(itemId).let { if (isEn) it.nameEn else it.nameFa }
    CatalogKind.WALLPAPERS -> CatalogFactory.wallpaperById(itemId).let { if (isEn) it.nameEn else it.nameFa }
    CatalogKind.ICONS -> CatalogFactory.iconPackById(itemId).let { if (isEn) it.nameEn else it.nameFa }
    CatalogKind.WIDGETS -> CatalogFactory.widgetById(itemId).let { if (isEn) it.nameEn else it.nameFa }
    CatalogKind.SOUNDS -> CatalogFactory.soundById(itemId).let { if (isEn) it.nameEn else it.nameFa }
}
