package com.example.model

enum class AppTab(val labelFa: String, val labelEn: String) {
    HOME("لانچر", "Launcher"),
    CATALOG("گالری ۵۰۰", "500 Packs"),
    KEYBOARD("کیبورد", "Keyboard"),
    CLOUD_REPORTS("ابر و گزارش", "Cloud"),
    ABOUT("درباره", "About")
}

enum class CatalogKind(val labelFa: String, val labelEn: String, val count: Int = 500) {
    LAUNCHERS("لانچرها", "Launchers"),
    THEMES("تم‌ها", "Themes"),
    WALLPAPERS("تصاویر", "Wallpapers"),
    ICONS("آیکون‌ها", "Icons"),
    WIDGETS("ویجت‌ها", "Widgets"),
    SOUNDS("صداها", "Sounds")
}

enum class DarkModePreference(val labelFa: String, val labelEn: String) {
    SYSTEM("خودکار", "Auto"),
    DARK("تاریک", "Dark"),
    LIGHT("روشن", "Light")
}

enum class WallpaperStyle {
    AURORA, MESH, RINGS, PRISM, WAVES, STARS, SILK, GRID
}

enum class IconShapeStyle(val labelFa: String) {
    SQUIRCLE("اسکویرکل"),
    CIRCLE("دایره‌ای"),
    TEARDROP("قطره‌ای"),
    HEXAGON("شش‌ضلعی"),
    PEBBLE("سنگ‌ریزه"),
    DIAMOND("الماسی"),
    SHIELD("سپری")
}

enum class IconRenderStyle(val labelFa: String) {
    GRADIENT("گرادیانی"),
    GLASS("شیشه‌ای"),
    OUTLINE("خطی"),
    DUOTONE("دورنگ"),
    NEON("نئون"),
    MINIMAL("مینیمال"),
    BEVEL("سه‌بعدی")
}

enum class WidgetType(val labelFa: String) {
    CLOCK_PERSIAN("ساعت فارسی"),
    CLOCK_CYBER("ساعت سایبر"),
    BATTERY_RAM("باتری و رم"),
    DATE_JALALI("تقویم شمسی"),
    QUICK_TOGGLES("کلیدهای سریع"),
    FOCUS_TIMER("تایمر تمرکز"),
    MUSIC_WAVE("موج موسیقی"),
    SYSTEM_STATUS("وضعیت سیستم")
}

enum class SoundWaveType(val labelFa: String) {
    SINE("نرم"),
    CLICK("کلیک"),
    THOCK("مکانیکی"),
    CRYSTAL("کریستالی"),
    SOFT("ابریشمی")
}

enum class KeyVisualStyle(val labelFa: String) {
    FLAT("تخت"),
    GLASS("شیشه‌ای"),
    MECHANICAL("مکانیکی"),
    RGB("نئون RGB"),
    PILL("کپسولی"),
    OUTLINE("خطی")
}

data class LauncherPreset(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val categoryFa: String,
    val gridCols: Int,
    val gridRows: Int,
    val iconSizeDp: Int,
    val dockStyle: String,
    val folderStyle: String,
    val transitionStyle: String,
    val badgeStyle: String,
    val themeId: Int,
    val wallpaperId: Int,
    val iconPackId: Int,
    val widgetId: Int,
    val soundId: Int,
    val keyboardId: Int,
    val blurStrength: Int,
    val ultraBatteryFriendly: Boolean
)

data class ThemePreset(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val categoryFa: String,
    val primaryHex: String,
    val secondaryHex: String,
    val surfaceHex: String,
    val backgroundHex: String,
    val cornerRadius: Int,
    val blurStrength: Int,
    val darkVariant: Boolean
)

data class WallpaperPreset(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val categoryFa: String,
    val style: WallpaperStyle,
    val colorAHex: String,
    val colorBHex: String,
    val colorCHex: String,
    val angleDeg: Float,
    val seed: Int
)

data class IconPackPreset(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val categoryFa: String,
    val shape: IconShapeStyle,
    val renderStyle: IconRenderStyle,
    val primaryHex: String,
    val secondaryHex: String,
    val cornerPct: Int,
    val strokeDp: Float,
    val glowEnabled: Boolean
)

data class WidgetPreset(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val categoryFa: String,
    val type: WidgetType,
    val accentHex: String,
    val surfaceHex: String,
    val cornerRadius: Int,
    val translucent: Boolean,
    val compact: Boolean
)

data class SoundPreset(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val categoryFa: String,
    val waveType: SoundWaveType,
    val frequencyHz: Int,
    val durationMs: Int,
    val harmonicMix: Float
)

data class KeyboardPreset(
    val id: Int,
    val nameFa: String,
    val nameEn: String,
    val categoryFa: String,
    val visualStyle: KeyVisualStyle,
    val backgroundHex: String,
    val keyHex: String,
    val accentKeyHex: String,
    val textHex: String,
    val borderHex: String,
    val heightDp: Int,
    val keyGapDp: Int,
    val cornerRadiusDp: Int,
    val fontScalePct: Int,
    val showNumberRow: Boolean,
    val persianLayout: Boolean
)

data class KeyboardEditorState(
    val presetId: Int = 1,
    val name: String = "پوکو کلاسیک",
    val visualStyle: KeyVisualStyle = KeyVisualStyle.GLASS,
    val backgroundHex: String = "#0E1525",
    val keyHex: String = "#1D2840",
    val accentKeyHex: String = "#FFD600",
    val textHex: String = "#F8FAFC",
    val borderHex: String = "#334155",
    val heightDp: Int = 250,
    val keyGapDp: Int = 5,
    val cornerRadiusDp: Int = 10,
    val fontScalePct: Int = 100,
    val showNumberRow: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val persianLayout: Boolean = true
)

data class LauncherConfig(
    val activeLauncherId: Int = 1,
    val activeThemeId: Int = 1,
    val activeWallpaperId: Int = 1,
    val activeIconPackId: Int = 1,
    val activeWidgetId: Int = 1,
    val activeSoundId: Int = 1,
    val activeKeyboardId: Int = 1,
    val gridCols: Int = 4,
    val gridRows: Int = 5,
    val iconSizeDp: Int = 52,
    val showLabels: Boolean = true,
    val dockStyle: String = "شیشه‌ای شناور",
    val folderStyle: String = "شبکه‌ای مدرن",
    val transitionStyle: String = "لغزش ابریشمی",
    val badgeStyle: String = "عددی هوشمند",
    val darkModePreference: DarkModePreference = DarkModePreference.DARK,
    val languageCode: String = "fa",
    val autoBackupEnabled: Boolean = true,
    val batterySaverEnabled: Boolean = false
)

data class NotificationSettings(
    val badgeDotsEnabled: Boolean = true,
    val numericBadgeEnabled: Boolean = true,
    val floatingBannerEnabled: Boolean = true,
    val lockPreviewEnabled: Boolean = false,
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 7,
    val themeUpdateAlerts: Boolean = true,
    val backupStatusAlerts: Boolean = true,
    val edgePulseVisual: Boolean = true
)

data class DeviceTelemetry(
    val batteryPct: Int = 82,
    val isCharging: Boolean = false,
    val ramUsedPct: Int = 48,
    val ramTotalGb: Float = 8.0f,
    val storageFreeGb: Float = 64.0f,
    val storageTotalGb: Float = 128.0f,
    val androidVersion: String = "Android",
    val jalaliDateFa: String = "۱۴۰۵/۱۰/۰۶",
    val timeText: String = "۱۲:۳۰"
)
