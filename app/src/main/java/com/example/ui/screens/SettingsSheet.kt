package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.DarkModePreference
import com.example.model.LauncherConfig
import com.example.model.NotificationSettings
import com.example.ui.LocalStudioStrings
import com.example.ui.components.toPersianDigits

@Composable
fun SettingsSheetContent(
    config: LauncherConfig,
    notifications: NotificationSettings,
    onSetDarkMode: (DarkModePreference) -> Unit,
    onSetLanguage: (String) -> Unit,
    onUpdateConfig: ((LauncherConfig) -> LauncherConfig, String?) -> Unit,
    onUpdateNotifications: (NotificationSettings) -> Unit,
    onReplayOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalStudioStrings.current
    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifGranted = granted
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(s.settingsTitle, style = MaterialTheme.typography.headlineMedium)

        // Dark / Light / Auto
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(s.darkModeSection, style = MaterialTheme.typography.titleMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DarkModePreference.entries.forEach { mode ->
                FilterChip(
                    selected = config.darkModePreference == mode,
                    onClick = { onSetDarkMode(mode) },
                    label = { Text(if (s.isEn) mode.labelEn else mode.labelFa) }
                )
            }
        }

        // Language & RTL
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.width(8.dp))
            Text(s.languageSection, style = MaterialTheme.typography.titleMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = config.languageCode == "fa",
                onClick = { onSetLanguage("fa") },
                label = { Text("فارسی (RTL)") }
            )
            FilterChip(
                selected = config.languageCode == "en",
                onClick = { onSetLanguage("en") },
                label = { Text("English (LTR)") }
            )
        }

        HorizontalDivider()

        // Advanced Notifications
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(s.notificationsSection, style = MaterialTheme.typography.titleMedium)
        }

        if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(s.notifDisabledWarning, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Button(onClick = { permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                        Text(s.enableBtn)
                    }
                }
            }
        }

        SettingSwitch(s.notifBadgeDots, notifications.badgeDotsEnabled) {
            onUpdateNotifications(notifications.copy(badgeDotsEnabled = it))
        }
        SettingSwitch(s.notifNumeric, notifications.numericBadgeEnabled) {
            onUpdateNotifications(notifications.copy(numericBadgeEnabled = it))
        }
        SettingSwitch(s.notifFloatingBanner, notifications.floatingBannerEnabled) {
            onUpdateNotifications(notifications.copy(floatingBannerEnabled = it))
        }
        SettingSwitch(s.notifLockPreview, notifications.lockPreviewEnabled) {
            onUpdateNotifications(notifications.copy(lockPreviewEnabled = it))
        }
        SettingSwitch(s.notifEdgePulse, notifications.edgePulseVisual) {
            onUpdateNotifications(notifications.copy(edgePulseVisual = it))
        }
        SettingSwitch(s.notifThemeAlerts, notifications.themeUpdateAlerts) {
            onUpdateNotifications(notifications.copy(themeUpdateAlerts = it))
        }
        SettingSwitch(s.notifBackupAlerts, notifications.backupStatusAlerts) {
            onUpdateNotifications(notifications.copy(backupStatusAlerts = it))
        }
        SettingSwitch(s.notifQuietHours, notifications.quietHoursEnabled) {
            onUpdateNotifications(notifications.copy(quietHoursEnabled = it))
        }
        if (notifications.quietHoursEnabled) {
            Text(
                if (s.isEn) "Quiet hours: ${notifications.quietStartHour}:00 to ${notifications.quietEndHour}:00"
                else "شروع سکوت: ساعت ${toPersianDigits(notifications.quietStartHour)}:۰۰ تا ${toPersianDigits(notifications.quietEndHour)}:۰۰",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Slider(
                value = notifications.quietStartHour.toFloat(),
                onValueChange = { onUpdateNotifications(notifications.copy(quietStartHour = it.toInt())) },
                valueRange = 18f..23f,
                steps = 4
            )
        }

        HorizontalDivider()

        // Performance & Backup
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.width(8.dp))
            Text(s.perfSection, style = MaterialTheme.typography.titleMedium)
        }
        SettingSwitch(s.batterySaverSetting, config.batterySaverEnabled) { v ->
            onUpdateConfig({ it.copy(batterySaverEnabled = v) }, "Battery saver: $v")
        }
        SettingSwitch(s.autoBackupSetting, config.autoBackupEnabled) { v ->
            onUpdateConfig({ it.copy(autoBackupEnabled = v) }, "Auto backup: $v")
        }

        OutlinedButton(
            onClick = onReplayOnboarding,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(s.replayOnboarding)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SettingSwitch(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
