package com.example.ilactakip.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary            = Crimson,
    onPrimary          = Color.White,
    primaryContainer   = CrimsonDark,
    onPrimaryContainer = CrimsonLight,
    secondary          = Gold,
    onSecondary        = Color(0xFF2D0812),
    background         = DarkBg,
    onBackground       = Color(0xFFF0E8EA),
    surface            = DarkSurface,
    onSurface          = Color(0xFFE2D4D8),
    surfaceVariant     = DarkSurfaceAlt,
    onSurfaceVariant   = Color(0xFF9E8590),
    outline            = Crimson.copy(alpha = 0.28f),
    error              = Destructive,
    errorContainer     = Color(0xFF3B0A0A),
    onErrorContainer   = Color(0xFFFCA5A5),
)

private val LightColorScheme = lightColorScheme(
    primary            = Crimson,
    onPrimary          = Color.White,
    primaryContainer   = LightMuted,
    onPrimaryContainer = CrimsonDark,
    secondary          = GoldDark,
    onSecondary        = Color.White,
    background         = LightBg,
    onBackground       = LightText,
    surface            = LightSurface,
    onSurface          = LightText,
    surfaceVariant     = LightMuted,
    onSurfaceVariant   = LightMutedFg,
    outline            = LightBorder,
    error              = Destructive,
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Composable
fun IlacTakipTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT  -> false
        ThemeMode.DARK   -> true
    }
    MaterialTheme(
        colorScheme = if (isDark) DarkColorScheme else LightColorScheme,
        typography  = AppTypography,
        content     = content
    )
}