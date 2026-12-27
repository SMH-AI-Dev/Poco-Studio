package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.model.DarkModePreference

data class DynamicThemePalette(
    val primary: Color = PocoYellow,
    val secondary: Color = PocoCyan,
    val darkSurface: Color = ObsidianSurface,
    val darkBackground: Color = ObsidianBg,
    val cornerRadiusDp: Int = 20
)

private fun contrastOn(bg: Color): Color =
    if (bg.luminance() > 0.45f) Color(0xFF0A0E17) else Color(0xFFF8FAFC)

@Composable
fun PocoStudioTheme(
    darkModePreference: DarkModePreference = DarkModePreference.DARK,
    palette: DynamicThemePalette = DynamicThemePalette(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (darkModePreference) {
        DarkModePreference.SYSTEM -> systemDark
        DarkModePreference.LIGHT -> false
        DarkModePreference.DARK -> true
    }

    val colorScheme = if (useDark) {
        val bg = if (palette.darkBackground.luminance() < 0.25f) palette.darkBackground else ObsidianBg
        val surface = if (palette.darkSurface.luminance() < 0.30f) palette.darkSurface else ObsidianSurface
        val containerHigh = Color(
            red = (surface.red + 0.045f).coerceAtMost(1f),
            green = (surface.green + 0.045f).coerceAtMost(1f),
            blue = (surface.blue + 0.06f).coerceAtMost(1f),
            alpha = 1f
        )
        val containerHighest = Color(
            red = (surface.red + 0.09f).coerceAtMost(1f),
            green = (surface.green + 0.09f).coerceAtMost(1f),
            blue = (surface.blue + 0.11f).coerceAtMost(1f),
            alpha = 1f
        )
        darkColorScheme(
            primary = palette.primary,
            onPrimary = contrastOn(palette.primary),
            primaryContainer = palette.primary.copy(alpha = 0.18f),
            onPrimaryContainer = palette.primary,
            secondary = palette.secondary,
            onSecondary = contrastOn(palette.secondary),
            secondaryContainer = palette.secondary.copy(alpha = 0.16f),
            onSecondaryContainer = palette.secondary,
            tertiary = PocoTeal,
            onTertiary = Color(0xFF06201B),
            background = bg,
            onBackground = ObsidianTextPrimary,
            surface = surface,
            onSurface = ObsidianTextPrimary,
            surfaceVariant = containerHigh,
            onSurfaceVariant = ObsidianTextSecondary,
            surfaceContainerLowest = bg,
            surfaceContainerLow = surface,
            surfaceContainer = containerHigh,
            surfaceContainerHigh = containerHighest,
            surfaceContainerHighest = containerHighest,
            outline = ObsidianOutline,
            outlineVariant = ObsidianOutline.copy(alpha = 0.5f),
            error = StatusError,
            onError = Color.White
        )
    } else {
        val primaryLight = if (palette.primary.luminance() > 0.65f) {
            Color(
                red = (palette.primary.red * 0.72f),
                green = (palette.primary.green * 0.62f),
                blue = (palette.primary.blue * 0.55f),
                alpha = 1f
            )
        } else palette.primary
        val secondaryLight = if (palette.secondary.luminance() > 0.65f) {
            Color(
                red = (palette.secondary.red * 0.55f),
                green = (palette.secondary.green * 0.65f),
                blue = (palette.secondary.blue * 0.78f),
                alpha = 1f
            )
        } else palette.secondary
        lightColorScheme(
            primary = primaryLight,
            onPrimary = contrastOn(primaryLight),
            primaryContainer = palette.primary.copy(alpha = 0.22f),
            onPrimaryContainer = Color(0xFF1F1B00),
            secondary = secondaryLight,
            onSecondary = contrastOn(secondaryLight),
            secondaryContainer = palette.secondary.copy(alpha = 0.16f),
            onSecondaryContainer = Color(0xFF00363E),
            tertiary = Color(0xFF0F766E),
            onTertiary = Color.White,
            background = AlabasterBg,
            onBackground = AlabasterTextPrimary,
            surface = AlabasterSurface,
            onSurface = AlabasterTextPrimary,
            surfaceVariant = AlabasterSurfaceHigh,
            onSurfaceVariant = AlabasterTextSecondary,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = AlabasterSurface,
            surfaceContainer = AlabasterSurfaceHigh,
            surfaceContainerHigh = AlabasterSurfaceHighest,
            surfaceContainerHighest = AlabasterSurfaceHighest,
            outline = AlabasterOutline,
            outlineVariant = AlabasterOutline.copy(alpha = 0.5f),
            error = StatusError,
            onError = Color.White
        )
    }

    val radius = palette.cornerRadiusDp.coerceIn(8, 28)
    val shapes = Shapes(
        small = RoundedCornerShape((radius / 2).dp),
        medium = RoundedCornerShape(radius.dp),
        large = RoundedCornerShape((radius + 4).dp),
        extraLarge = RoundedCornerShape((radius + 8).dp)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PocoTypography,
        shapes = shapes,
        content = content
    )
}
