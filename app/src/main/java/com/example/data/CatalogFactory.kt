package com.example.data

import com.example.model.IconPackPreset
import com.example.model.IconRenderStyle
import com.example.model.IconShapeStyle
import com.example.model.KeyVisualStyle
import com.example.model.KeyboardPreset
import com.example.model.LauncherPreset
import com.example.model.SoundPreset
import com.example.model.SoundWaveType
import com.example.model.ThemePreset
import com.example.model.WallpaperPreset
import com.example.model.WallpaperStyle
import com.example.model.WidgetPreset
import com.example.model.WidgetType
import com.example.ui.components.hslToHex
import com.example.ui.components.toPersianDigits

/**
 * Deterministic procedural catalog factory supplying EXACTLY 500 distinct,
 * aesthetically harmonized presets in EVERY category (3,500 total items)
 * with near-zero APK size and instant lazy loading.
 */
object CatalogFactory {

    const val CATALOG_SIZE = 500

    private val categoriesFa = listOf(
        "پوکو کلاسیک", "امولد لوکس", "سایبرپانک", "مینیمال", "شیشه‌ای",
        "طبیعت و آرامش", "متریال یو", "گیمینگ", "ایران مدرن", "نئون"
    )
    private val categoriesEn = listOf(
        "Poco Classic", "AMOLED Lux", "Cyberpunk", "Minimal", "Glassmorphism",
        "Nature Calm", "Material You", "Gaming", "Modern Persia", "Neon"
    )
    private val adjectivesFa = listOf(
        "الکتریک", "طلوع", "کریستال", "ابریشم", "تیتانیوم", "زمرد", "کهکشان", "طلایی", "یاقوت", "فیروزه",
        "شب‌تاب", "مهتاب", "سایه", "درخشان", "آسمانی", "نقره‌ای", "اوریون", "اطلس", "موج", "آکوآ",
        "آتشین", "سرداب", "آینه", "پلاسما", "برنز"
    )
    private val adjectivesEn = listOf(
        "Electric", "Dawn", "Crystal", "Silk", "Titanium", "Emerald", "Galaxy", "Gold", "Ruby", "Turquoise",
        "Firefly", "Moon", "Shadow", "Radiant", "Sky", "Silver", "Orion", "Atlas", "Wave", "Aqua",
        "Blaze", "Frost", "Mirror", "Plasma", "Bronze"
    )
    private val dockStyles = listOf("شیشه‌ای شناور", "کپسول تاریک", "مینیمال شفاف", "کلاسیک پوکو", "حاشیه‌نورانی")
    private val folderStyles = listOf("شبکه‌ای مدرن", "کارت شیشه‌ای", "حباب گرد", "اسکویرکل", "بازشو تمام‌صفحه")
    private val transitionStyles = listOf("لغزش ابریشمی", "مکعب سه‌بعدی", "عمق‌دار", "پراکندگی نرم", "موج پوکو")
    private val badgeStyles = listOf("عددی هوشمند", "نقطه رنگی", "حلقه نورانی", "مینیمال", "بدون نشان")

    private val baseHues = listOf(48f, 188f, 162f, 215f, 268f, 338f, 24f, 142f, 198f, 290f)

    val themes: List<ThemePreset> by lazy {
        List(CATALOG_SIZE) { index ->
            val id = index + 1
            val catIdx = index % categoriesFa.size
            val adjIdx = (index / categoriesFa.size) % adjectivesFa.size
            val hue = (baseHues[catIdx] + (index * 13.7f)) % 360f
            val secondaryHue = (hue + 145f + (index % 5) * 14f) % 360f
            val isDark = index % 5 != 4 // 80% sleek dark, 20% crisp light variants
            val primaryHex = when {
                id == 1 -> "#FFD600"
                id == 2 -> "#00E5FF"
                isDark -> hslToHex(hue, 0.88f, 0.60f)
                else -> hslToHex(hue, 0.78f, 0.44f)
            }
            val secondaryHex = when {
                id == 1 -> "#00E5FF"
                id == 2 -> "#F5B942"
                isDark -> hslToHex(secondaryHue, 0.82f, 0.58f)
                else -> hslToHex(secondaryHue, 0.70f, 0.42f)
            }
            val bgHex = when {
                id == 1 -> "#0A0E17"
                catIdx == 1 -> "#05070B" // pure AMOLED deep
                isDark -> hslToHex(hue, 0.28f, 0.07f + (index % 3) * 0.015f)
                else -> hslToHex(hue, 0.20f, 0.96f)
            }
            val surfaceHex = when {
                id == 1 -> "#111827"
                isDark -> hslToHex(hue, 0.25f, 0.12f + (index % 3) * 0.02f)
                else -> "#FFFFFF"
            }
            ThemePreset(
                id = id,
                nameFa = if (id == 1) "پوکو استودیو طلایی" else "${adjectivesFa[adjIdx]} ${categoriesFa[catIdx]} ${toPersianDigits(id)}",
                nameEn = if (id == 1) "Poco Studio Gold" else "${adjectivesEn[adjIdx]} ${categoriesEn[catIdx]} #$id",
                categoryFa = categoriesFa[catIdx],
                primaryHex = primaryHex,
                secondaryHex = secondaryHex,
                surfaceHex = surfaceHex,
                backgroundHex = bgHex,
                cornerRadius = 12 + (index % 5) * 4,
                blurStrength = 25 + (index % 8) * 10,
                darkVariant = isDark
            )
        }
    }

    val wallpapers: List<WallpaperPreset> by lazy {
        val styles = WallpaperStyle.entries
        List(CATALOG_SIZE) { index ->
            val id = index + 1
            val catIdx = index % categoriesFa.size
            val adjIdx = (index * 3 / categoriesFa.size) % adjectivesFa.size
            val hueA = (baseHues[catIdx] + index * 17.3f) % 360f
            val hueB = (hueA + 48f + (index % 7) * 18f) % 360f
            val hueC = (hueA + 165f + (index % 5) * 22f) % 360f
            WallpaperPreset(
                id = id,
                nameFa = if (id == 1) "افق شیشه‌ای پوکو" else "تصویر ${adjectivesFa[adjIdx]} ${toPersianDigits(id)}",
                nameEn = if (id == 1) "Poco Glass Horizon" else "${adjectivesEn[adjIdx]} Wall #$id",
                categoryFa = categoriesFa[catIdx],
                style = styles[index % styles.size],
                colorAHex = if (id == 1) "#0B0F1A" else hslToHex(hueA, 0.55f, 0.14f + (index % 3) * 0.05f),
                colorBHex = if (id == 1) "#FFD600" else hslToHex(hueB, 0.85f, 0.54f),
                colorCHex = if (id == 1) "#00E5FF" else hslToHex(hueC, 0.82f, 0.52f),
                angleDeg = ((index * 29) % 360).toFloat(),
                seed = index * 31 + 17
            )
        }
    }

    val iconPacks: List<IconPackPreset> by lazy {
        val shapes = IconShapeStyle.entries
        val renders = IconRenderStyle.entries
        List(CATALOG_SIZE) { index ->
            val id = index + 1
            val catIdx = index % categoriesFa.size
            val shape = shapes[index % shapes.size]
            val render = renders[(index / shapes.size) % renders.size]
            val hueA = (baseHues[catIdx] + index * 19.1f) % 360f
            val hueB = (hueA + 125f) % 360f
            IconPackPreset(
                id = id,
                nameFa = if (id == 1) "آیکون‌های کریستال پوکو" else "پک ${shape.labelFa} ${render.labelFa} ${toPersianDigits(id)}",
                nameEn = if (id == 1) "Poco Crystal Icons" else "${shape.name} ${render.name} #$id",
                categoryFa = categoriesFa[catIdx],
                shape = shape,
                renderStyle = render,
                primaryHex = if (id == 1) "#FFD600" else hslToHex(hueA, 0.86f, 0.58f),
                secondaryHex = if (id == 1) "#00E5FF" else hslToHex(hueB, 0.82f, 0.56f),
                cornerPct = when (shape) {
                    IconShapeStyle.CIRCLE -> 50
                    IconShapeStyle.SQUIRCLE -> 28 + (index % 10)
                    else -> 18 + (index % 16)
                },
                strokeDp = 1.2f + (index % 4) * 0.45f,
                glowEnabled = index % 3 == 0
            )
        }
    }

    val widgets: List<WidgetPreset> by lazy {
        val types = WidgetType.entries
        List(CATALOG_SIZE) { index ->
            val id = index + 1
            val catIdx = index % categoriesFa.size
            val type = types[index % types.size]
            val hue = (baseHues[catIdx] + index * 11.9f) % 360f
            WidgetPreset(
                id = id,
                nameFa = if (id == 1) "ساعت و تقویم هوشمند پوکو" else "ویجت ${type.labelFa} ${toPersianDigits(id)}",
                nameEn = if (id == 1) "Poco Smart Clock" else "${type.name} Widget #$id",
                categoryFa = categoriesFa[catIdx],
                type = type,
                accentHex = if (id == 1) "#FFD600" else hslToHex(hue, 0.86f, 0.60f),
                surfaceHex = hslToHex(hue, 0.25f, 0.12f + (index % 4) * 0.02f),
                cornerRadius = 14 + (index % 5) * 4,
                translucent = index % 2 == 0,
                compact = index % 3 == 2
            )
        }
    }

    val sounds: List<SoundPreset> by lazy {
        val waves = SoundWaveType.entries
        List(CATALOG_SIZE) { index ->
            val id = index + 1
            val catIdx = index % categoriesFa.size
            val wave = waves[index % waves.size]
            val baseFreq = when (wave) {
                SoundWaveType.THOCK -> 180 + (index * 7) % 240
                SoundWaveType.CLICK -> 680 + (index * 19) % 850
                SoundWaveType.CRYSTAL -> 920 + (index * 23) % 1200
                SoundWaveType.SINE -> 320 + (index * 11) % 520
                SoundWaveType.SOFT -> 260 + (index * 9) % 360
            }
            SoundPreset(
                id = id,
                nameFa = if (id == 1) "تاک مکانیکی پوکو" else "افکت ${wave.labelFa} ${toPersianDigits(id)}",
                nameEn = if (id == 1) "Poco Thock" else "${wave.name} SFX #$id",
                categoryFa = categoriesFa[catIdx],
                waveType = wave,
                frequencyHz = baseFreq,
                durationMs = 28 + (index % 7) * 14,
                harmonicMix = 0.15f + (index % 6) * 0.12f
            )
        }
    }

    val keyboards: List<KeyboardPreset> by lazy {
        val styles = KeyVisualStyle.entries
        List(CATALOG_SIZE) { index ->
            val id = index + 1
            val catIdx = index % categoriesFa.size
            val adjIdx = (index / categoriesFa.size) % adjectivesFa.size
            val style = styles[index % styles.size]
            val hue = (baseHues[catIdx] + index * 14.3f) % 360f
            val accentHue = (hue + 135f) % 360f
            val isDark = index % 5 != 3
            KeyboardPreset(
                id = id,
                nameFa = if (id == 1) "کیبورد شیشه‌ای پوکو پرو" else "کیبورد ${adjectivesFa[adjIdx]} ${style.labelFa} ${toPersianDigits(id)}",
                nameEn = if (id == 1) "Poco Glass Pro KB" else "${adjectivesEn[adjIdx]} ${style.name} KB #$id",
                categoryFa = categoriesFa[catIdx],
                visualStyle = style,
                backgroundHex = when {
                    id == 1 -> "#0E1525"
                    isDark -> hslToHex(hue, 0.30f, 0.08f + (index % 3) * 0.02f)
                    else -> hslToHex(hue, 0.16f, 0.93f)
                },
                keyHex = when {
                    id == 1 -> "#1D2840"
                    isDark -> hslToHex(hue, 0.28f, 0.17f + (index % 4) * 0.02f)
                    else -> "#FFFFFF"
                },
                accentKeyHex = if (id == 1) "#FFD600" else hslToHex(accentHue, 0.88f, if (isDark) 0.58f else 0.45f),
                textHex = if (isDark) "#F8FAFC" else "#0F172A",
                borderHex = if (style == KeyVisualStyle.RGB) hslToHex((hue + 90f) % 360f, 0.95f, 0.60f)
                else if (isDark) hslToHex(hue, 0.30f, 0.28f) else "#CBD5E1",
                heightDp = 225 + (index % 7) * 14,
                keyGapDp = 3 + (index % 5),
                cornerRadiusDp = when (style) {
                    KeyVisualStyle.PILL -> 20
                    KeyVisualStyle.FLAT -> 4 + (index % 4)
                    else -> 8 + (index % 8)
                },
                fontScalePct = 90 + (index % 5) * 6,
                showNumberRow = index % 4 != 3,
                persianLayout = true
            )
        }
    }

    val launchers: List<LauncherPreset> by lazy {
        List(CATALOG_SIZE) { index ->
            val id = index + 1
            val catIdx = index % categoriesFa.size
            val adjIdx = (index / categoriesFa.size) % adjectivesFa.size
            LauncherPreset(
                id = id,
                nameFa = if (id == 1) "لانچر پرچمدار پوکو" else "لانچر ${adjectivesFa[adjIdx]} ${categoriesFa[catIdx]} ${toPersianDigits(id)}",
                nameEn = if (id == 1) "Poco Flagship Launcher" else "${adjectivesEn[adjIdx]} ${categoriesEn[catIdx]} #$id",
                categoryFa = categoriesFa[catIdx],
                gridCols = 4 + (index % 3), // 4, 5, 6
                gridRows = 5 + (index % 3), // 5, 6, 7
                iconSizeDp = 44 + (index % 5) * 4,
                dockStyle = dockStyles[index % dockStyles.size],
                folderStyle = folderStyles[index % folderStyles.size],
                transitionStyle = transitionStyles[index % transitionStyles.size],
                badgeStyle = badgeStyles[index % badgeStyles.size],
                themeId = id,
                wallpaperId = id,
                iconPackId = id,
                widgetId = id,
                soundId = id,
                keyboardId = id,
                blurStrength = 20 + (index % 8) * 10,
                ultraBatteryFriendly = index % 3 == 0
            )
        }
    }

    val categoryFiltersFa: List<String> = listOf("همه") + categoriesFa

    fun launcherById(id: Int): LauncherPreset = launchers[(id - 1).coerceIn(0, CATALOG_SIZE - 1)]
    fun themeById(id: Int): ThemePreset = themes[(id - 1).coerceIn(0, CATALOG_SIZE - 1)]
    fun wallpaperById(id: Int): WallpaperPreset = wallpapers[(id - 1).coerceIn(0, CATALOG_SIZE - 1)]
    fun iconPackById(id: Int): IconPackPreset = iconPacks[(id - 1).coerceIn(0, CATALOG_SIZE - 1)]
    fun widgetById(id: Int): WidgetPreset = widgets[(id - 1).coerceIn(0, CATALOG_SIZE - 1)]
    fun soundById(id: Int): SoundPreset = sounds[(id - 1).coerceIn(0, CATALOG_SIZE - 1)]
    fun keyboardById(id: Int): KeyboardPreset = keyboards[(id - 1).coerceIn(0, CATALOG_SIZE - 1)]
}
