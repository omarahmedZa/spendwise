package com.myexpenseslite.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun SpendwiseTheme(
    settings: ThemeSettings = ThemeSettings(),
    content: @Composable () -> Unit,
) {
    val darkTheme = when (settings.mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val glass = settings.style == ThemeStyle.LIQUID_GLASS
    val colorScheme = when {
        glass && darkTheme -> glassDarkScheme(settings.palette)
        glass -> glassLightScheme(settings.palette)
        darkTheme -> materialDarkScheme(settings.palette)
        else -> materialLightScheme(settings.palette)
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            if (activity != null) {
                WindowCompat.getInsetsController(activity.window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = SpendwiseTypography) {
        if (glass) {
            Box(modifier = Modifier.fillMaxSize()) {
                GlassBackground(palette = settings.palette, dark = darkTheme)
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent,
                    contentColor = colorScheme.onBackground,
                ) {
                    content()
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                content()
            }
        }
    }
}

private fun materialLightScheme(palette: ThemePalette) = lightColorScheme(
    primary = palette.lightPrimary,
    onPrimary = Color.White,
    primaryContainer = palette.lightContainer,
    onPrimaryContainer = palette.darkContainer,
    secondary = palette.lightPrimary,
    onSecondary = Color.White,
    secondaryContainer = palette.lightContainer,
    onSecondaryContainer = palette.darkContainer,
    tertiary = palette.accent,
    onTertiary = Color(0xFF2C1800),
    tertiaryContainer = palette.lightContainer,
    onTertiaryContainer = palette.darkContainer,
    background = Color.White,
    onBackground = Color(0xFF171D1B),
    surface = Color.White,
    onSurface = Color(0xFF171D1B),
    surfaceVariant = Color(0xFFF0F5F2),
    onSurfaceVariant = Color(0xFF3F4945),
    outline = Color(0xFF6F7975),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7FAF8),
    surfaceContainer = Color(0xFFF1F6F3),
    surfaceContainerHigh = Color(0xFFEBF1EE),
    surfaceContainerHighest = Color(0xFFE5ECE9),
    surfaceDim = Color(0xFFD8E0DC),
    surfaceBright = Color.White,
)

private fun materialDarkScheme(palette: ThemePalette) = darkColorScheme(
    primary = palette.darkPrimary,
    onPrimary = Color(0xFF00201A),
    primaryContainer = palette.darkContainer,
    onPrimaryContainer = palette.lightContainer,
    secondary = palette.darkPrimary,
    onSecondary = Color(0xFF00201A),
    secondaryContainer = palette.darkContainer,
    onSecondaryContainer = palette.lightContainer,
    tertiary = palette.accent,
    onTertiary = Color(0xFF2C1800),
    tertiaryContainer = palette.darkContainer,
    onTertiaryContainer = palette.lightContainer,
    background = Color(0xFF0F1513),
    onBackground = Color(0xFFDEE4E0),
    surface = Color(0xFF0F1513),
    onSurface = Color(0xFFDEE4E0),
    surfaceVariant = Color(0xFF1A2320),
    onSurfaceVariant = Color(0xFFBFC9C4),
    outline = Color(0xFF89938F),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    surfaceContainerLowest = Color(0xFF0A0F0D),
    surfaceContainerLow = Color(0xFF131A17),
    surfaceContainer = Color(0xFF171F1B),
    surfaceContainerHigh = Color(0xFF202824),
    surfaceContainerHighest = Color(0xFF2A332E),
    surfaceDim = Color(0xFF0A0F0D),
    surfaceBright = Color(0xFF333C37),
)

private fun glassLightScheme(palette: ThemePalette) = lightColorScheme(
    primary = palette.lightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color.White.copy(alpha = 0.62f),
    onPrimaryContainer = palette.darkContainer,
    secondary = palette.lightPrimary,
    onSecondary = Color.White,
    secondaryContainer = Color.White.copy(alpha = 0.54f),
    onSecondaryContainer = palette.darkContainer,
    tertiary = palette.accent,
    onTertiary = Color(0xFF2C1800),
    tertiaryContainer = Color.White.copy(alpha = 0.52f),
    onTertiaryContainer = Color(0xFF2C1800),
    background = Color.Transparent,
    onBackground = Color(0xFF17211D),
    surface = Color.White.copy(alpha = 0.2f),
    onSurface = Color(0xFF17211D),
    surfaceVariant = Color.White.copy(alpha = 0.26f),
    onSurfaceVariant = Color(0xFF3F4A45),
    outline = Color(0xFF6F7975).copy(alpha = 0.5f),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    surfaceContainerLowest = Color.White.copy(alpha = 0.2f),
    surfaceContainerLow = Color.White.copy(alpha = 0.4f),
    surfaceContainer = Color.White.copy(alpha = 0.5f),
    surfaceContainerHigh = Color.White.copy(alpha = 0.62f),
    surfaceContainerHighest = Color.White.copy(alpha = 0.72f),
    surfaceDim = Color.White.copy(alpha = 0.3f),
    surfaceBright = Color.White,
)

private fun glassDarkScheme(palette: ThemePalette) = darkColorScheme(
    primary = palette.darkPrimary,
    onPrimary = Color(0xFF04100C),
    primaryContainer = Color.White.copy(alpha = 0.16f),
    onPrimaryContainer = Color(0xFFF1FAF5),
    secondary = palette.darkPrimary,
    onSecondary = Color(0xFF04100C),
    secondaryContainer = Color.White.copy(alpha = 0.12f),
    onSecondaryContainer = Color(0xFFF1FAF5),
    tertiary = palette.accent,
    onTertiary = Color(0xFF2C1800),
    tertiaryContainer = Color.White.copy(alpha = 0.12f),
    onTertiaryContainer = Color(0xFFF1FAF5),
    background = Color.Transparent,
    onBackground = Color(0xFFF1FAF5),
    surface = Color.White.copy(alpha = 0.08f),
    onSurface = Color(0xFFF1FAF5),
    surfaceVariant = Color.White.copy(alpha = 0.1f),
    onSurfaceVariant = Color(0xFFD4E2DB),
    outline = Color.White.copy(alpha = 0.28f),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    surfaceContainerLowest = Color.White.copy(alpha = 0.05f),
    surfaceContainerLow = Color.White.copy(alpha = 0.08f),
    surfaceContainer = Color.White.copy(alpha = 0.11f),
    surfaceContainerHigh = Color.White.copy(alpha = 0.15f),
    surfaceContainerHighest = Color.White.copy(alpha = 0.2f),
    surfaceDim = Color.Black.copy(alpha = 0.16f),
    surfaceBright = Color.White.copy(alpha = 0.26f),
)
