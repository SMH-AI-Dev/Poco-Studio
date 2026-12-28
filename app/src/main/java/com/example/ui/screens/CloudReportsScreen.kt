package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutGoogle
import com.example.data.cloud.CloudBackupSnapshot
import com.example.data.local.ActivityLogEntity
import com.example.data.local.CustomThemeEntity
import com.example.model.KeyboardEditorState
import com.example.model.LauncherConfig
import com.example.model.NotificationSettings
import com.example.ui.LocalStudioStrings
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.util.ExportFormat
import com.example.util.ExportUtils
import com.example.viewmodel.CloudBackupsUiState
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CloudReportsScreen(
    currentUser: FirebaseUser?,
    config: LauncherConfig,
    keyboard: KeyboardEditorState,
    notifications: NotificationSettings,
    customThemes: List<CustomThemeEntity>,
    favoriteCount: Int,
    activityLogs: List<ActivityLogEntity>,
    cloudBackupsState: CloudBackupsUiState,
    isSyncing: Boolean,
    isRestoring: Boolean,
    lastSyncMs: Long,
    onToggleAutoBackup: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onRestoreAll: () -> Unit,
    onRestoreSnapshot: (CloudBackupSnapshot) -> Unit,
    onExportDone: (String) -> Unit,
    onClearLogs: () -> Unit,
    onAuthMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalStudioStrings.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }
    var selectedFormat by remember { mutableStateOf(ExportFormat.JSON) }

    val exportPayload = remember(selectedFormat, config, keyboard, notifications, customThemes, activityLogs, favoriteCount) {
        ExportUtils.buildExport(
            format = selectedFormat,
            config = config,
            keyboard = keyboard,
            notifications = notifications,
            customThemes = customThemes,
            logs = activityLogs,
            favoriteCount = favoriteCount
        )
    }

    val saveDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(selectedFormat.mimeType)
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(exportPayload.toByteArray(Charsets.UTF_8))
                }
                onExportDone(selectedFormat.labelFa)
            } catch (e: Exception) {
                onAuthMessage("خطا در ذخیره فایل: ${e.localizedMessage ?: ""}")
            }
        }
    }

    val timeFmt = remember { SimpleDateFormat("HH:mm • yyyy/MM/dd", Locale.US) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Offline-first + Cloud Account Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (currentUser != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = if (currentUser != null) StatusSuccess else MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(s.cloudTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = StatusSuccess.copy(alpha = 0.16f)
                        ) {
                            Text(
                                s.offlineActiveBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusSuccess,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (currentUser == null) {
                        Text(
                            s.cloudSignInDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onAuthMessage("ورود با حساب گوگل موفق بود")
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        onAuthMessage(msg)
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isSigningIn = false }
                                )
                            },
                            enabled = !isSigningIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.AccountCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(s.googleSignInBtn)
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(currentUser.displayName ?: "کاربر گوگل", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        currentUser.email ?: currentUser.uid.take(10),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        signOutGoogle(credentialManager, scope) {
                                            onAuthMessage("از حساب گوگل خارج شدید (حالت آفلاین فعال)")
                                        }
                                    },
                                    modifier = Modifier.testTag("google_sign_out_button")
                                ) {
                                    Icon(Icons.Rounded.Logout, contentDescription = "خروج از حساب")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.autoBackupTitle, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    if (lastSyncMs > 0L) "${s.lastSyncPrefix}: ${timeFmt.format(Date(lastSyncMs))}"
                                    else s.autoBackupSub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = config.autoBackupEnabled, onCheckedChange = onToggleAutoBackup)
                        }

                        Button(
                            onClick = onSyncNow,
                            enabled = !isSyncing && !isRestoring,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sync_now_button")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(s.syncNowBtn)
                            }
                        }

                        OutlinedButton(
                            onClick = onRestoreAll,
                            enabled = !isSyncing && !isRestoring,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("restore_cloud_button")
                        ) {
                            if (isRestoring) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(s.restoreAllBtn)
                            }
                        }
                    }

                    // Honest Apple ID Platform Disclosure (no fake button)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StatusInfo.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, StatusInfo.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = StatusInfo, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                s.appleDisclosure,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Cloud Backups History (when signed in)
        if (currentUser != null) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text(s.cloudBackupsTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        when (cloudBackupsState) {
                            is CloudBackupsUiState.Loading -> {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            }
                            is CloudBackupsUiState.Error -> {
                                Text(cloudBackupsState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            is CloudBackupsUiState.Success -> {
                                if (cloudBackupsState.items.isEmpty()) {
                                    Text(
                                        s.cloudBackupsEmpty,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    cloudBackupsState.items.take(5).forEach { bk ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(bk.label, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(
                                                        "#${s.num(bk.launcherId.toInt())} • ${s.themeShort} #${s.num(bk.themeId.toInt())} • ${s.num(bk.customThemeCount.toInt())}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        bk.createdAt?.toDate()?.let { timeFmt.format(it) } ?: s.justNow,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                OutlinedButton(
                                                    onClick = { onRestoreSnapshot(bk) },
                                                    enabled = !isRestoring && !isSyncing,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("restore_snapshot_${bk.id}")
                                                ) {
                                                    Icon(Icons.Rounded.Restore, contentDescription = s.restoreBtn, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(s.restoreBtn, style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            CloudBackupsUiState.SignedOut -> Unit
                        }
                    }
                }
            }
        }

        // Multi-Format Export Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(s.exportTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExportFormat.entries.forEach { fmt ->
                            FilterChip(
                                selected = selectedFormat == fmt,
                                onClick = { selectedFormat = fmt },
                                label = { Text(fmt.labelFa) }
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = exportPayload.take(360),
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.bodySmall,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                saveDocumentLauncher.launch("poco_studio_backup.${selectedFormat.extension}")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_save_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${s.saveFormatPrefix} ${selectedFormat.labelFa}")
                        }
                        OutlinedButton(
                            onClick = {
                                ExportUtils.shareText(
                                    context,
                                    "Poco Studio ${selectedFormat.labelFa}",
                                    exportPayload
                                )
                                onExportDone(selectedFormat.labelFa)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.share)
                        }
                    }
                }
            }
        }

        // Advanced Activity Reports & Canvas Bar Chart
        item {
            val categoryCounts = remember(activityLogs) {
                activityLogs.groupingBy { it.category }.eachCount()
                    .entries.sortedByDescending { it.value }
                    .take(6)
            }
            val barColors = listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.secondary,
                Color(0xFF34D399),
                Color(0xFFA78BFA),
                Color(0xFFFB7185),
                Color(0xFFFB923C)
            )
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("${s.activityReportTitle} (${s.num(activityLogs.size)})", style = MaterialTheme.typography.titleMedium)
                        }
                        if (activityLogs.isNotEmpty()) {
                            IconButton(onClick = onClearLogs) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = s.clearLogsCd)
                            }
                        }
                    }

                    if (categoryCounts.isNotEmpty()) {
                        val maxVal = categoryCounts.maxOf { it.value }.coerceAtLeast(1)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .padding(horizontal = 4.dp)
                        ) {
                            val count = categoryCounts.size
                            val slotW = size.width / count
                            val barW = slotW * 0.56f
                            categoryCounts.forEachIndexed { idx, entry ->
                                val ratio = entry.value.toFloat() / maxVal.toFloat()
                                val barH = (size.height * 0.85f * ratio).coerceAtLeast(12f)
                                val left = idx * slotW + (slotW - barW) / 2f
                                drawRoundRect(
                                    color = barColors[idx % barColors.size],
                                    topLeft = Offset(left, size.height - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            categoryCounts.forEachIndexed { idx, entry ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        s.num(entry.value),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = barColors[idx % barColors.size],
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        if (s.isEn) entry.key.replaceFirstChar { it.uppercase() } else categoryLabelFa(entry.key),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            s.activityEmptySub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Recent Activity Timeline
        items(activityLogs.take(20), key = { it.id }) { log ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                categoryLabelFa(log.category).take(1),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.titleFa, style = MaterialTheme.typography.titleSmall)
                        Text(log.detailFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        timeFmt.format(Date(log.timestampMs)).take(5),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

private fun categoryLabelFa(raw: String): String = when (raw) {
    "launcher" -> "لانچر"
    "theme" -> "تم"
    "wallpaper" -> "تصویر"
    "icon" -> "آیکون"
    "widget" -> "ویجت"
    "sound" -> "صدا"
    "keyboard" -> "کیبورد"
    "favorite" -> "منتخب"
    "cloud" -> "ابر"
    "export" -> "خروجی"
    "notifications" -> "اعلان"
    "settings" -> "تنظیمات"
    else -> "سیستم"
}
