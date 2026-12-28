package com.example.util

import android.util.Base64
import com.example.data.local.CustomThemeEntity
import com.example.model.DarkModePreference
import com.example.model.LauncherProfile
import org.json.JSONObject

sealed interface ImportCodeResult {
    data class Profile(val profile: LauncherProfile) : ImportCodeResult
    data class Theme(
        val name: String,
        val primaryHex: String,
        val secondaryHex: String,
        val surfaceHex: String,
        val backgroundHex: String,
        val cornerRadius: Int,
        val blurStrength: Int,
        val darkVariant: Boolean,
        val note: String
    ) : ImportCodeResult

    data class Invalid(val messageFa: String, val messageEn: String) : ImportCodeResult
}

object SetupShareCode {
    private const val PROFILE_PREFIX = "POCO-PROFILE:"
    private const val THEME_PREFIX = "POCO-THEME:"
    private val HEX_REGEX = Regex("^#[0-9A-Fa-f]{6}$")

    fun encodeProfile(profile: LauncherProfile): String {
        val json = JSONObject().apply {
            put("v", 1)
            put("name", profile.name.take(40))
            put("l", profile.activeLauncherId)
            put("t", profile.activeThemeId)
            put("w", profile.activeWallpaperId)
            put("i", profile.activeIconPackId)
            put("g", profile.activeWidgetId)
            put("s", profile.activeSoundId)
            put("k", profile.activeKeyboardId)
            put("gc", profile.gridCols)
            put("gr", profile.gridRows)
            put("is", profile.iconSizeDp)
            put("lb", profile.showLabels)
            put("dk", profile.dockStyle)
            put("fd", profile.folderStyle)
            put("tr", profile.transitionStyle)
            put("bd", profile.badgeStyle)
            put("dm", profile.darkModePreference.name)
            put("bs", profile.batterySaverEnabled)
        }
        val b64 = Base64.encodeToString(
            json.toString().toByteArray(Charsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        return PROFILE_PREFIX + b64
    }

    fun encodeTheme(theme: CustomThemeEntity): String {
        val json = JSONObject().apply {
            put("v", 1)
            put("name", theme.name.take(40))
            put("p", sanitizeHex(theme.primaryHex, "#FFD600"))
            put("s", sanitizeHex(theme.secondaryHex, "#00E5FF"))
            put("sf", sanitizeHex(theme.surfaceHex, "#131A2A"))
            put("bg", sanitizeHex(theme.backgroundHex, "#0A0E17"))
            put("cr", theme.cornerRadius.coerceIn(8, 32))
            put("bl", theme.blurStrength.coerceIn(0, 100))
            put("dk", theme.darkVariant)
            put("nt", theme.authorNote.take(120))
        }
        val b64 = Base64.encodeToString(
            json.toString().toByteArray(Charsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        return THEME_PREFIX + b64
    }

    fun decode(rawInput: String): ImportCodeResult {
        val cleaned = rawInput.trim().replace("\n", "").replace(" ", "")
        if (cleaned.isEmpty()) {
            return ImportCodeResult.Invalid(
                messageFa = "لطفاً کد اشتراک‌گذاری را وارد کنید",
                messageEn = "Please enter a share code"
            )
        }
        return try {
            when {
                cleaned.startsWith(PROFILE_PREFIX) -> decodeProfile(cleaned.removePrefix(PROFILE_PREFIX))
                cleaned.startsWith(THEME_PREFIX) -> decodeTheme(cleaned.removePrefix(THEME_PREFIX))
                else -> ImportCodeResult.Invalid(
                    messageFa = "فرمت کد نامعتبر است (باید با POCO-PROFILE: یا POCO-THEME: شروع شود)",
                    messageEn = "Invalid format (must start with POCO-PROFILE: or POCO-THEME:)"
                )
            }
        } catch (_: Exception) {
            ImportCodeResult.Invalid(
                messageFa = "کد آسیب‌دیده یا ناقص است",
                messageEn = "Code is corrupted or incomplete"
            )
        }
    }

    private fun decodeProfile(b64: String): ImportCodeResult {
        val bytes = Base64.decode(b64, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val o = JSONObject(String(bytes, Charsets.UTF_8))
        val darkRaw = o.optString("dm", DarkModePreference.DARK.name)
        val dark = DarkModePreference.entries.firstOrNull { it.name == darkRaw } ?: DarkModePreference.DARK
        val profile = LauncherProfile(
            id = "imp_${System.currentTimeMillis()}",
            name = o.optString("name", "Imported Setup").trim().ifBlank { "Imported Setup" }.take(40),
            activeLauncherId = o.optInt("l", 1).coerceIn(1, 500),
            activeThemeId = o.optInt("t", 1).coerceIn(1, 500),
            activeWallpaperId = o.optInt("w", 1).coerceIn(1, 500),
            activeIconPackId = o.optInt("i", 1).coerceIn(1, 500),
            activeWidgetId = o.optInt("g", 1).coerceIn(1, 500),
            activeSoundId = o.optInt("s", 1).coerceIn(1, 500),
            activeKeyboardId = o.optInt("k", 1).coerceIn(1, 500),
            gridCols = o.optInt("gc", 4).coerceIn(3, 5),
            gridRows = o.optInt("gr", 5).coerceIn(4, 7),
            iconSizeDp = o.optInt("is", 52).coerceIn(40, 64),
            showLabels = o.optBoolean("lb", true),
            dockStyle = o.optString("dk", "شیشه‌ای شناور"),
            folderStyle = o.optString("fd", "شبکه‌ای مدرن"),
            transitionStyle = o.optString("tr", "لغزش ابریشمی"),
            badgeStyle = o.optString("bd", "عددی هوشمند"),
            darkModePreference = dark,
            batterySaverEnabled = o.optBoolean("bs", false)
        )
        return ImportCodeResult.Profile(profile)
    }

    private fun decodeTheme(b64: String): ImportCodeResult {
        val bytes = Base64.decode(b64, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val o = JSONObject(String(bytes, Charsets.UTF_8))
        val primary = o.optString("p", "#FFD600").trim().uppercase()
        val secondary = o.optString("s", "#00E5FF").trim().uppercase()
        if (!HEX_REGEX.matches(primary) || !HEX_REGEX.matches(secondary)) {
            return ImportCodeResult.Invalid(
                messageFa = "کد رنگ‌های داخل تم معتبر نیست",
                messageEn = "Theme color hex values are invalid"
            )
        }
        return ImportCodeResult.Theme(
            name = o.optString("name", "Imported Theme").trim().ifBlank { "Imported Theme" }.take(40),
            primaryHex = primary,
            secondaryHex = secondary,
            surfaceHex = sanitizeHex(o.optString("sf", "#131A2A"), "#131A2A"),
            backgroundHex = sanitizeHex(o.optString("bg", "#0A0E17"), "#0A0E17"),
            cornerRadius = o.optInt("cr", 20).coerceIn(8, 32),
            blurStrength = o.optInt("bl", 60).coerceIn(0, 100),
            darkVariant = o.optBoolean("dk", true),
            note = o.optString("nt", "").take(120)
        )
    }

    private fun sanitizeHex(raw: String, fallback: String): String {
        val up = raw.trim().uppercase()
        return if (HEX_REGEX.matches(up)) up else fallback
    }
}
