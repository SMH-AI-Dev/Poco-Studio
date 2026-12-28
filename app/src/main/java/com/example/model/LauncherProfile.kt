package com.example.model

import org.json.JSONArray
import org.json.JSONObject

data class LauncherProfile(
    val id: String,
    val name: String,
    val activeLauncherId: Int,
    val activeThemeId: Int,
    val activeWallpaperId: Int,
    val activeIconPackId: Int,
    val activeWidgetId: Int,
    val activeSoundId: Int,
    val activeKeyboardId: Int,
    val gridCols: Int,
    val gridRows: Int,
    val iconSizeDp: Int,
    val showLabels: Boolean,
    val dockStyle: String,
    val folderStyle: String,
    val transitionStyle: String,
    val badgeStyle: String,
    val darkModePreference: DarkModePreference,
    val batterySaverEnabled: Boolean,
    val createdAtMs: Long = System.currentTimeMillis()
) {
    companion object {
        fun fromConfig(id: String, name: String, config: LauncherConfig): LauncherProfile = LauncherProfile(
            id = id,
            name = name.trim().ifBlank { "My Profile" }.take(40),
            activeLauncherId = config.activeLauncherId,
            activeThemeId = config.activeThemeId,
            activeWallpaperId = config.activeWallpaperId,
            activeIconPackId = config.activeIconPackId,
            activeWidgetId = config.activeWidgetId,
            activeSoundId = config.activeSoundId,
            activeKeyboardId = config.activeKeyboardId,
            gridCols = config.gridCols,
            gridRows = config.gridRows,
            iconSizeDp = config.iconSizeDp,
            showLabels = config.showLabels,
            dockStyle = config.dockStyle,
            folderStyle = config.folderStyle,
            transitionStyle = config.transitionStyle,
            badgeStyle = config.badgeStyle,
            darkModePreference = config.darkModePreference,
            batterySaverEnabled = config.batterySaverEnabled
        )

        val starterProfiles: List<LauncherProfile> = listOf(
            LauncherProfile(
                id = "starter_gaming",
                name = "Poco Gaming Pro",
                activeLauncherId = 48,
                activeThemeId = 12,
                activeWallpaperId = 88,
                activeIconPackId = 36,
                activeWidgetId = 14,
                activeSoundId = 25,
                activeKeyboardId = 19,
                gridCols = 5,
                gridRows = 6,
                iconSizeDp = 48,
                showLabels = false,
                dockStyle = "حاشیه‌نورانی",
                folderStyle = "شبکه‌ای مدرن",
                transitionStyle = "مکعب سه‌بعدی",
                badgeStyle = "حلقه نورانی",
                darkModePreference = DarkModePreference.DARK,
                batterySaverEnabled = false
            ),
            LauncherProfile(
                id = "starter_minimal",
                name = "AMOLED Minimal",
                activeLauncherId = 7,
                activeThemeId = 3,
                activeWallpaperId = 21,
                activeIconPackId = 11,
                activeWidgetId = 4,
                activeSoundId = 8,
                activeKeyboardId = 5,
                gridCols = 4,
                gridRows = 5,
                iconSizeDp = 50,
                showLabels = true,
                dockStyle = "مینیمال شفاف",
                folderStyle = "حباب گرد",
                transitionStyle = "لغزش ابریشمی",
                badgeStyle = "نقطه رنگی",
                darkModePreference = DarkModePreference.DARK,
                batterySaverEnabled = true
            ),
            LauncherProfile(
                id = "starter_gold",
                name = "Golden Studio",
                activeLauncherId = 1,
                activeThemeId = 1,
                activeWallpaperId = 1,
                activeIconPackId = 1,
                activeWidgetId = 1,
                activeSoundId = 1,
                activeKeyboardId = 1,
                gridCols = 4,
                gridRows = 5,
                iconSizeDp = 54,
                showLabels = true,
                dockStyle = "شیشه‌ای شناور",
                folderStyle = "کارت شیشه‌ای",
                transitionStyle = "عمق‌دار",
                badgeStyle = "عددی هوشمند",
                darkModePreference = DarkModePreference.DARK,
                batterySaverEnabled = false
            )
        )

        fun encodeList(list: List<LauncherProfile>): String {
            val arr = JSONArray()
            list.forEach { p ->
                arr.put(JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("activeLauncherId", p.activeLauncherId)
                    put("activeThemeId", p.activeThemeId)
                    put("activeWallpaperId", p.activeWallpaperId)
                    put("activeIconPackId", p.activeIconPackId)
                    put("activeWidgetId", p.activeWidgetId)
                    put("activeSoundId", p.activeSoundId)
                    put("activeKeyboardId", p.activeKeyboardId)
                    put("gridCols", p.gridCols)
                    put("gridRows", p.gridRows)
                    put("iconSizeDp", p.iconSizeDp)
                    put("showLabels", p.showLabels)
                    put("dockStyle", p.dockStyle)
                    put("folderStyle", p.folderStyle)
                    put("transitionStyle", p.transitionStyle)
                    put("badgeStyle", p.badgeStyle)
                    put("darkModePreference", p.darkModePreference.name)
                    put("batterySaverEnabled", p.batterySaverEnabled)
                    put("createdAtMs", p.createdAtMs)
                })
            }
            return arr.toString()
        }

        fun decodeList(raw: String?): List<LauncherProfile> {
            if (raw.isNullOrBlank()) return starterProfiles
            return try {
                val arr = JSONArray(raw)
                val out = mutableListOf<LauncherProfile>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val darkName = o.optString("darkModePreference", DarkModePreference.DARK.name)
                    val dark = DarkModePreference.entries.firstOrNull { it.name == darkName } ?: DarkModePreference.DARK
                    out.add(
                        LauncherProfile(
                            id = o.optString("id", "prof_$i"),
                            name = o.optString("name", "Profile"),
                            activeLauncherId = o.optInt("activeLauncherId", 1).coerceIn(1, 500),
                            activeThemeId = o.optInt("activeThemeId", 1).coerceIn(1, 500),
                            activeWallpaperId = o.optInt("activeWallpaperId", 1).coerceIn(1, 500),
                            activeIconPackId = o.optInt("activeIconPackId", 1).coerceIn(1, 500),
                            activeWidgetId = o.optInt("activeWidgetId", 1).coerceIn(1, 500),
                            activeSoundId = o.optInt("activeSoundId", 1).coerceIn(1, 500),
                            activeKeyboardId = o.optInt("activeKeyboardId", 1).coerceIn(1, 500),
                            gridCols = o.optInt("gridCols", 4).coerceIn(3, 5),
                            gridRows = o.optInt("gridRows", 5).coerceIn(4, 7),
                            iconSizeDp = o.optInt("iconSizeDp", 52).coerceIn(40, 64),
                            showLabels = o.optBoolean("showLabels", true),
                            dockStyle = o.optString("dockStyle", "شیشه‌ای شناور"),
                            folderStyle = o.optString("folderStyle", "شبکه‌ای مدرن"),
                            transitionStyle = o.optString("transitionStyle", "لغزش ابریشمی"),
                            badgeStyle = o.optString("badgeStyle", "عددی هوشمند"),
                            darkModePreference = dark,
                            batterySaverEnabled = o.optBoolean("batterySaverEnabled", false),
                            createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                        )
                    )
                }
                if (out.isEmpty()) starterProfiles else out
            } catch (_: Exception) {
                starterProfiles
            }
        }
    }
}
