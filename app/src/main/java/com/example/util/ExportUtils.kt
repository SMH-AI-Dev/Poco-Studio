package com.example.util

import android.content.Context
import android.content.Intent
import com.example.data.local.ActivityLogEntity
import com.example.data.local.CustomThemeEntity
import com.example.model.KeyboardEditorState
import com.example.model.LauncherConfig
import com.example.model.NotificationSettings
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExportFormat(val labelFa: String, val extension: String, val mimeType: String) {
    JSON("JSON", "json", "application/json"),
    CSV("CSV", "csv", "text/csv"),
    TXT("TXT", "txt", "text/plain")
}

object ExportUtils {

    fun buildExport(
        format: ExportFormat,
        config: LauncherConfig,
        keyboard: KeyboardEditorState,
        notifications: NotificationSettings,
        customThemes: List<CustomThemeEntity>,
        logs: List<ActivityLogEntity>,
        favoriteCount: Int
    ): String {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val nowStr = dateFmt.format(Date())
        return when (format) {
            ExportFormat.JSON -> {
                val root = JSONObject().apply {
                    put("app", "Poco Studio")
                    put("exportedAt", nowStr)
                    put("favoriteCount", favoriteCount)
                    put("launcher", JSONObject().apply {
                        put("launcherId", config.activeLauncherId)
                        put("themeId", config.activeThemeId)
                        put("wallpaperId", config.activeWallpaperId)
                        put("iconPackId", config.activeIconPackId)
                        put("widgetId", config.activeWidgetId)
                        put("soundId", config.activeSoundId)
                        put("grid", "${config.gridCols}x${config.gridRows}")
                        put("iconSizeDp", config.iconSizeDp)
                        put("dockStyle", config.dockStyle)
                        put("folderStyle", config.folderStyle)
                        put("transitionStyle", config.transitionStyle)
                        put("badgeStyle", config.badgeStyle)
                        put("darkMode", config.darkModePreference.name)
                        put("language", config.languageCode)
                        put("batterySaver", config.batterySaverEnabled)
                        put("autoBackup", config.autoBackupEnabled)
                    })
                    put("keyboard", JSONObject().apply {
                        put("presetId", keyboard.presetId)
                        put("name", keyboard.name)
                        put("style", keyboard.visualStyle.name)
                        put("backgroundHex", keyboard.backgroundHex)
                        put("keyHex", keyboard.keyHex)
                        put("accentKeyHex", keyboard.accentKeyHex)
                        put("textHex", keyboard.textHex)
                        put("heightDp", keyboard.heightDp)
                        put("persianLayout", keyboard.persianLayout)
                    })
                    put("notifications", JSONObject().apply {
                        put("badgeDots", notifications.badgeDotsEnabled)
                        put("numericBadge", notifications.numericBadgeEnabled)
                        put("floatingBanner", notifications.floatingBannerEnabled)
                        put("quietHours", notifications.quietHoursEnabled)
                    })
                    put("customThemes", JSONArray().apply {
                        customThemes.forEach { t ->
                            put(JSONObject().apply {
                                put("name", t.name)
                                put("primary", t.primaryHex)
                                put("secondary", t.secondaryHex)
                                put("surface", t.surfaceHex)
                                put("background", t.backgroundHex)
                                put("radius", t.cornerRadius)
                            })
                        }
                    })
                    put("activityLogCount", logs.size)
                }
                root.toString(2)
            }
            ExportFormat.CSV -> {
                val sb = StringBuilder()
                sb.appendLine("Section,Key,Value")
                sb.appendLine("Launcher,activeLauncherId,${config.activeLauncherId}")
                sb.appendLine("Launcher,activeThemeId,${config.activeThemeId}")
                sb.appendLine("Launcher,activeWallpaperId,${config.activeWallpaperId}")
                sb.appendLine("Launcher,activeIconPackId,${config.activeIconPackId}")
                sb.appendLine("Launcher,activeWidgetId,${config.activeWidgetId}")
                sb.appendLine("Launcher,activeSoundId,${config.activeSoundId}")
                sb.appendLine("Launcher,grid,${config.gridCols}x${config.gridRows}")
                sb.appendLine("Launcher,darkMode,${config.darkModePreference.name}")
                sb.appendLine("Keyboard,name,\"${keyboard.name.replace("\"", "'")}\"")
                sb.appendLine("Keyboard,accentHex,${keyboard.accentKeyHex}")
                sb.appendLine("Summary,customThemes,${customThemes.size}")
                sb.appendLine("Summary,favorites,$favoriteCount")
                logs.take(50).forEach { log ->
                    sb.appendLine("Activity,${log.category},\"${log.titleFa.replace("\"", "'")} (${dateFmt.format(Date(log.timestampMs))})\"")
                }
                sb.toString()
            }
            ExportFormat.TXT -> {
                buildString {
                    appendLine("=== گزارش و پشتیبان استودیو لانچر پوکو (Poco Studio) ===")
                    appendLine("تاریخ خروجی: $nowStr")
                    appendLine()
                    appendLine("لانچر فعال: #${config.activeLauncherId} (${config.gridCols}x${config.gridRows})")
                    appendLine("تم فعال: #${config.activeThemeId} | تصویر زمینه: #${config.activeWallpaperId}")
                    appendLine("آیکون فعال: #${config.activeIconPackId} | ویجت: #${config.activeWidgetId}")
                    appendLine("کیبورد فعال: ${keyboard.name} (#${keyboard.presetId})")
                    appendLine("تعداد تم‌های سفارشی: ${customThemes.size}")
                    appendLine("تعداد علاقه‌مندی‌ها: $favoriteCount")
                    appendLine("حالت تاریک/روشن: ${config.darkModePreference.labelFa}")
                    appendLine("بهینه‌سازی باتری: ${if (config.batterySaverEnabled) "فعال" else "غیرفعال"}")
                    appendLine()
                    appendLine("--- آخرین فعالیت‌ها ---")
                    logs.take(15).forEach { log ->
                        appendLine("• [${log.category}] ${log.titleFa} — ${log.detailFa}")
                    }
                }
            }
        }
    }

    fun shareText(context: Context, title: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
