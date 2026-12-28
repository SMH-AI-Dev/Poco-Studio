package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DarkModePreference
import com.example.model.KeyVisualStyle
import com.example.model.KeyboardEditorState
import com.example.model.KeyboardSnippet
import com.example.model.LauncherConfig
import com.example.model.LauncherProfile
import com.example.model.NotificationSettings
import com.example.model.RecentHistoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "poco_studio_prefs")

class StudioPreferencesStore(private val context: Context) {

    private object Keys {
        val ACTIVE_LAUNCHER = intPreferencesKey("active_launcher_id")
        val ACTIVE_THEME = intPreferencesKey("active_theme_id")
        val ACTIVE_WALLPAPER = intPreferencesKey("active_wallpaper_id")
        val ACTIVE_ICON = intPreferencesKey("active_icon_pack_id")
        val ACTIVE_WIDGET = intPreferencesKey("active_widget_id")
        val ACTIVE_SOUND = intPreferencesKey("active_sound_id")
        val ACTIVE_KEYBOARD = intPreferencesKey("active_keyboard_id")
        val GRID_COLS = intPreferencesKey("grid_cols")
        val GRID_ROWS = intPreferencesKey("grid_rows")
        val ICON_SIZE = intPreferencesKey("icon_size_dp")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val DOCK_STYLE = stringPreferencesKey("dock_style")
        val FOLDER_STYLE = stringPreferencesKey("folder_style")
        val TRANSITION_STYLE = stringPreferencesKey("transition_style")
        val BADGE_STYLE = stringPreferencesKey("badge_style")
        val DARK_MODE = stringPreferencesKey("dark_mode_pref")
        val LANGUAGE = stringPreferencesKey("language_code")
        val AUTO_BACKUP = booleanPreferencesKey("auto_backup")
        val BATTERY_SAVER = booleanPreferencesKey("battery_saver")
        val LAST_SYNC_MS = longPreferencesKey("last_sync_ms")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val SAVED_PROFILES_JSON = stringPreferencesKey("saved_profiles_json")
        val SOUND_VOLUME_PCT = intPreferencesKey("sound_volume_pct")
        val SOUND_PITCH_PCT = intPreferencesKey("sound_pitch_pct")
        val RECENT_HISTORY_JSON = stringPreferencesKey("recent_history_json")
        val KB_SNIPPETS_JSON = stringPreferencesKey("kb_snippets_json")

        // Keyboard Editor
        val KB_NAME = stringPreferencesKey("kb_name")
        val KB_STYLE = stringPreferencesKey("kb_style")
        val KB_BG = stringPreferencesKey("kb_bg")
        val KB_KEY = stringPreferencesKey("kb_key")
        val KB_ACCENT = stringPreferencesKey("kb_accent")
        val KB_TEXT = stringPreferencesKey("kb_text")
        val KB_BORDER = stringPreferencesKey("kb_border")
        val KB_HEIGHT = intPreferencesKey("kb_height")
        val KB_GAP = intPreferencesKey("kb_gap")
        val KB_RADIUS = intPreferencesKey("kb_radius")
        val KB_FONT_PCT = intPreferencesKey("kb_font_pct")
        val KB_NUM_ROW = booleanPreferencesKey("kb_num_row")
        val KB_SOUND = booleanPreferencesKey("kb_sound")
        val KB_HAPTIC = booleanPreferencesKey("kb_haptic")
        val KB_PERSIAN = booleanPreferencesKey("kb_persian")

        // Notifications
        val NOTIF_DOTS = booleanPreferencesKey("notif_dots")
        val NOTIF_NUMERIC = booleanPreferencesKey("notif_numeric")
        val NOTIF_BANNER = booleanPreferencesKey("notif_banner")
        val NOTIF_LOCK = booleanPreferencesKey("notif_lock")
        val NOTIF_QUIET = booleanPreferencesKey("notif_quiet")
        val NOTIF_Q_START = intPreferencesKey("notif_q_start")
        val NOTIF_Q_END = intPreferencesKey("notif_q_end")
        val NOTIF_THEMES = booleanPreferencesKey("notif_themes")
        val NOTIF_BACKUP = booleanPreferencesKey("notif_backup")
        val NOTIF_EDGE = booleanPreferencesKey("notif_edge")
    }

    val launcherConfigFlow: Flow<LauncherConfig> = context.studioDataStore.data.map { prefs ->
        val darkRaw = prefs[Keys.DARK_MODE] ?: DarkModePreference.DARK.name
        val darkMode = DarkModePreference.entries.firstOrNull { it.name == darkRaw } ?: DarkModePreference.DARK
        LauncherConfig(
            activeLauncherId = prefs[Keys.ACTIVE_LAUNCHER] ?: 1,
            activeThemeId = prefs[Keys.ACTIVE_THEME] ?: 1,
            activeWallpaperId = prefs[Keys.ACTIVE_WALLPAPER] ?: 1,
            activeIconPackId = prefs[Keys.ACTIVE_ICON] ?: 1,
            activeWidgetId = prefs[Keys.ACTIVE_WIDGET] ?: 1,
            activeSoundId = prefs[Keys.ACTIVE_SOUND] ?: 1,
            activeKeyboardId = prefs[Keys.ACTIVE_KEYBOARD] ?: 1,
            gridCols = prefs[Keys.GRID_COLS] ?: 4,
            gridRows = prefs[Keys.GRID_ROWS] ?: 5,
            iconSizeDp = prefs[Keys.ICON_SIZE] ?: 52,
            showLabels = prefs[Keys.SHOW_LABELS] ?: true,
            dockStyle = prefs[Keys.DOCK_STYLE] ?: "شیشه‌ای شناور",
            folderStyle = prefs[Keys.FOLDER_STYLE] ?: "شبکه‌ای مدرن",
            transitionStyle = prefs[Keys.TRANSITION_STYLE] ?: "لغزش ابریشمی",
            badgeStyle = prefs[Keys.BADGE_STYLE] ?: "عددی هوشمند",
            darkModePreference = darkMode,
            languageCode = prefs[Keys.LANGUAGE] ?: "fa",
            autoBackupEnabled = prefs[Keys.AUTO_BACKUP] ?: true,
            batterySaverEnabled = prefs[Keys.BATTERY_SAVER] ?: false
        )
    }

    val keyboardStateFlow: Flow<KeyboardEditorState> = context.studioDataStore.data.map { prefs ->
        val styleRaw = prefs[Keys.KB_STYLE] ?: KeyVisualStyle.GLASS.name
        val style = KeyVisualStyle.entries.firstOrNull { it.name == styleRaw } ?: KeyVisualStyle.GLASS
        KeyboardEditorState(
            presetId = prefs[Keys.ACTIVE_KEYBOARD] ?: 1,
            name = prefs[Keys.KB_NAME] ?: "کیبورد شیشه‌ای پوکو پرو",
            visualStyle = style,
            backgroundHex = prefs[Keys.KB_BG] ?: "#0E1525",
            keyHex = prefs[Keys.KB_KEY] ?: "#1D2840",
            accentKeyHex = prefs[Keys.KB_ACCENT] ?: "#FFD600",
            textHex = prefs[Keys.KB_TEXT] ?: "#F8FAFC",
            borderHex = prefs[Keys.KB_BORDER] ?: "#334155",
            heightDp = prefs[Keys.KB_HEIGHT] ?: 250,
            keyGapDp = prefs[Keys.KB_GAP] ?: 5,
            cornerRadiusDp = prefs[Keys.KB_RADIUS] ?: 10,
            fontScalePct = prefs[Keys.KB_FONT_PCT] ?: 100,
            showNumberRow = prefs[Keys.KB_NUM_ROW] ?: true,
            soundEnabled = prefs[Keys.KB_SOUND] ?: true,
            hapticEnabled = prefs[Keys.KB_HAPTIC] ?: true,
            persianLayout = prefs[Keys.KB_PERSIAN] ?: true
        )
    }

    val notificationSettingsFlow: Flow<NotificationSettings> = context.studioDataStore.data.map { prefs ->
        NotificationSettings(
            badgeDotsEnabled = prefs[Keys.NOTIF_DOTS] ?: true,
            numericBadgeEnabled = prefs[Keys.NOTIF_NUMERIC] ?: true,
            floatingBannerEnabled = prefs[Keys.NOTIF_BANNER] ?: true,
            lockPreviewEnabled = prefs[Keys.NOTIF_LOCK] ?: false,
            quietHoursEnabled = prefs[Keys.NOTIF_QUIET] ?: true,
            quietStartHour = prefs[Keys.NOTIF_Q_START] ?: 23,
            quietEndHour = prefs[Keys.NOTIF_Q_END] ?: 7,
            themeUpdateAlerts = prefs[Keys.NOTIF_THEMES] ?: true,
            backupStatusAlerts = prefs[Keys.NOTIF_BACKUP] ?: true,
            edgePulseVisual = prefs[Keys.NOTIF_EDGE] ?: true
        )
    }

    val lastSyncMsFlow: Flow<Long> = context.studioDataStore.data.map { it[Keys.LAST_SYNC_MS] ?: 0L }
    val onboardingDoneFlow: Flow<Boolean> = context.studioDataStore.data.map { it[Keys.ONBOARDING_DONE] ?: false }
    val savedProfilesFlow: Flow<List<LauncherProfile>> = context.studioDataStore.data.map { prefs ->
        LauncherProfile.decodeList(prefs[Keys.SAVED_PROFILES_JSON])
    }
    val soundVolumePctFlow: Flow<Int> = context.studioDataStore.data.map { it[Keys.SOUND_VOLUME_PCT] ?: 80 }
    val soundPitchPctFlow: Flow<Int> = context.studioDataStore.data.map { it[Keys.SOUND_PITCH_PCT] ?: 100 }
    val recentHistoryFlow: Flow<List<RecentHistoryItem>> = context.studioDataStore.data.map { prefs ->
        RecentHistoryItem.decodeList(prefs[Keys.RECENT_HISTORY_JSON])
    }
    val keyboardSnippetsFlow: Flow<List<KeyboardSnippet>> = context.studioDataStore.data.map { prefs ->
        KeyboardSnippet.decodeWithStarters(prefs[Keys.KB_SNIPPETS_JSON])
    }

    suspend fun saveLauncherConfig(config: LauncherConfig) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_LAUNCHER] = config.activeLauncherId
            prefs[Keys.ACTIVE_THEME] = config.activeThemeId
            prefs[Keys.ACTIVE_WALLPAPER] = config.activeWallpaperId
            prefs[Keys.ACTIVE_ICON] = config.activeIconPackId
            prefs[Keys.ACTIVE_WIDGET] = config.activeWidgetId
            prefs[Keys.ACTIVE_SOUND] = config.activeSoundId
            prefs[Keys.ACTIVE_KEYBOARD] = config.activeKeyboardId
            prefs[Keys.GRID_COLS] = config.gridCols
            prefs[Keys.GRID_ROWS] = config.gridRows
            prefs[Keys.ICON_SIZE] = config.iconSizeDp
            prefs[Keys.SHOW_LABELS] = config.showLabels
            prefs[Keys.DOCK_STYLE] = config.dockStyle
            prefs[Keys.FOLDER_STYLE] = config.folderStyle
            prefs[Keys.TRANSITION_STYLE] = config.transitionStyle
            prefs[Keys.BADGE_STYLE] = config.badgeStyle
            prefs[Keys.DARK_MODE] = config.darkModePreference.name
            prefs[Keys.LANGUAGE] = config.languageCode
            prefs[Keys.AUTO_BACKUP] = config.autoBackupEnabled
            prefs[Keys.BATTERY_SAVER] = config.batterySaverEnabled
        }
    }

    suspend fun saveKeyboardState(state: KeyboardEditorState) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_KEYBOARD] = state.presetId
            prefs[Keys.KB_NAME] = state.name
            prefs[Keys.KB_STYLE] = state.visualStyle.name
            prefs[Keys.KB_BG] = state.backgroundHex
            prefs[Keys.KB_KEY] = state.keyHex
            prefs[Keys.KB_ACCENT] = state.accentKeyHex
            prefs[Keys.KB_TEXT] = state.textHex
            prefs[Keys.KB_BORDER] = state.borderHex
            prefs[Keys.KB_HEIGHT] = state.heightDp
            prefs[Keys.KB_GAP] = state.keyGapDp
            prefs[Keys.KB_RADIUS] = state.cornerRadiusDp
            prefs[Keys.KB_FONT_PCT] = state.fontScalePct
            prefs[Keys.KB_NUM_ROW] = state.showNumberRow
            prefs[Keys.KB_SOUND] = state.soundEnabled
            prefs[Keys.KB_HAPTIC] = state.hapticEnabled
            prefs[Keys.KB_PERSIAN] = state.persianLayout
        }
    }

    suspend fun saveNotificationSettings(settings: NotificationSettings) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.NOTIF_DOTS] = settings.badgeDotsEnabled
            prefs[Keys.NOTIF_NUMERIC] = settings.numericBadgeEnabled
            prefs[Keys.NOTIF_BANNER] = settings.floatingBannerEnabled
            prefs[Keys.NOTIF_LOCK] = settings.lockPreviewEnabled
            prefs[Keys.NOTIF_QUIET] = settings.quietHoursEnabled
            prefs[Keys.NOTIF_Q_START] = settings.quietStartHour
            prefs[Keys.NOTIF_Q_END] = settings.quietEndHour
            prefs[Keys.NOTIF_THEMES] = settings.themeUpdateAlerts
            prefs[Keys.NOTIF_BACKUP] = settings.backupStatusAlerts
            prefs[Keys.NOTIF_EDGE] = settings.edgePulseVisual
        }
    }

    suspend fun setLastSyncMs(ms: Long) {
        context.studioDataStore.edit { prefs -> prefs[Keys.LAST_SYNC_MS] = ms }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.studioDataStore.edit { prefs -> prefs[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun saveProfiles(profiles: List<LauncherProfile>) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SAVED_PROFILES_JSON] = LauncherProfile.encodeList(profiles)
        }
    }

    suspend fun setSoundVolumePct(pct: Int) {
        context.studioDataStore.edit { prefs -> prefs[Keys.SOUND_VOLUME_PCT] = pct.coerceIn(0, 100) }
    }

    suspend fun setSoundPitchPct(pct: Int) {
        context.studioDataStore.edit { prefs -> prefs[Keys.SOUND_PITCH_PCT] = pct.coerceIn(50, 200) }
    }

    suspend fun saveRecentHistory(items: List<RecentHistoryItem>) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.RECENT_HISTORY_JSON] = RecentHistoryItem.encodeList(items)
        }
    }

    suspend fun saveKeyboardSnippets(items: List<KeyboardSnippet>) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.KB_SNIPPETS_JSON] = KeyboardSnippet.encodeCustomList(items)
        }
    }
}
