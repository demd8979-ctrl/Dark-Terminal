package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.local.AppThemeMode

@Immutable
data class DarkTerminalPalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val neonPrimary: Color,
    val neonSecondary: Color,
    val cyanAccent: Color,
    val borderMuted: Color,
    val borderBright: Color,
    val glowAlpha: Float,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val codeBg: Color
)

val LocalDarkTerminalPalette = staticCompositionLocalOf {
    DarkTerminalPalette(
        isDark = true,
        bg = ObsidianBg,
        surface = DeepForestSurface,
        cardSurface = CardDarkSurface,
        cardElevated = CardDarkElevated,
        neonPrimary = NeonGreen,
        neonSecondary = NeonGreenGlow,
        cyanAccent = ElectricCyan,
        borderMuted = NeonBorderMuted,
        borderBright = NeonBorderBright,
        glowAlpha = 0.25f,
        textPrimary = TextPrimaryDark,
        textSecondary = TextSecondaryDark,
        textMuted = TextMutedDark,
        codeBg = Color(0xFF020704)
    )
}

private val DarkNeonScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = Color(0xFF021208),
    secondary = ElectricCyan,
    onSecondary = Color(0xFF00141A),
    tertiary = NeonGreenGlow,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = DeepForestSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardDarkSurface,
    onSurfaceVariant = TextSecondaryDark,
    error = CrimsonError,
    onError = Color.White,
    outline = NeonBorderMuted
)

private val LightTerminalScheme = lightColorScheme(
    primary = LightNeonAccent,
    onPrimary = Color.White,
    secondary = LightCyanAccent,
    onSecondary = Color.White,
    tertiary = NeonGreenDim,
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightCardSurface,
    onSurfaceVariant = TextSecondaryLight,
    error = CrimsonError,
    onError = Color.White,
    outline = Color(0x66008F39)
)

@Composable
fun DarkTerminalTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK_NEON,
    content: @Composable () -> Unit
) {
    val isDark = themeMode != AppThemeMode.LIGHT
    val palette = when (themeMode) {
        AppThemeMode.DARK_NEON -> DarkTerminalPalette(
            isDark = true,
            bg = ObsidianBg,
            surface = DeepForestSurface,
            cardSurface = CardDarkSurface,
            cardElevated = CardDarkElevated,
            neonPrimary = NeonGreen,
            neonSecondary = NeonGreenGlow,
            cyanAccent = ElectricCyan,
            borderMuted = NeonBorderMuted,
            borderBright = NeonBorderBright,
            glowAlpha = 0.28f,
            textPrimary = TextPrimaryDark,
            textSecondary = TextSecondaryDark,
            textMuted = TextMutedDark,
            codeBg = Color(0xFF020704)
        )
        AppThemeMode.HIGH_CONTRAST -> DarkTerminalPalette(
            isDark = true,
            bg = Color(0xFF000000),
            surface = Color(0xFF040F08),
            cardSurface = Color(0xEE06170D),
            cardElevated = Color(0xFF0A2414),
            neonPrimary = Color(0xFF39FF14),
            neonSecondary = Color(0xFF00FF66),
            cyanAccent = Color(0xFF40F2FF),
            borderMuted = Color(0xAA39FF14),
            borderBright = Color(0xFF39FF14),
            glowAlpha = 0.42f,
            textPrimary = Color.White,
            textSecondary = Color(0xFFD6FFE5),
            textMuted = Color(0xFF9BE0B4),
            codeBg = Color(0xFF000402)
        )
        AppThemeMode.LIGHT -> DarkTerminalPalette(
            isDark = false,
            bg = LightBg,
            surface = LightSurface,
            cardSurface = LightCardSurface,
            cardElevated = Color(0xFFEAF9EF),
            neonPrimary = LightNeonAccent,
            neonSecondary = NeonGreenDim,
            cyanAccent = LightCyanAccent,
            borderMuted = Color(0x55008F39),
            borderBright = LightNeonAccent,
            glowAlpha = 0.14f,
            textPrimary = TextPrimaryLight,
            textSecondary = TextSecondaryLight,
            textMuted = Color(0xFF4E735B),
            codeBg = Color(0xFF0A1B11)
        )
    }

    val colorScheme = if (isDark) DarkNeonScheme else LightTerminalScheme

    CompositionLocalProvider(LocalDarkTerminalPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DarkTerminalTypography,
            content = content
        )
    }
}
