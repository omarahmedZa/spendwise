package com.myexpenseslite.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SpendwisePrimaryDark,
    onPrimary = SpendwiseOnPrimaryDark,
    primaryContainer = SpendwisePrimaryContainerDark,
    onPrimaryContainer = SpendwiseOnPrimaryContainerDark,
    secondary = SpendwiseSecondaryDark,
    onSecondary = SpendwiseOnSecondaryDark,
    secondaryContainer = SpendwiseSecondaryContainerDark,
    onSecondaryContainer = SpendwiseOnSecondaryContainerDark,
    tertiary = SpendwiseTertiaryDark,
    onTertiary = SpendwiseOnTertiaryDark,
    tertiaryContainer = SpendwiseTertiaryContainerDark,
    onTertiaryContainer = SpendwiseOnTertiaryContainerDark,
    background = SpendwiseBackgroundDark,
    onBackground = SpendwiseOnBackgroundDark,
    surface = SpendwiseSurfaceDark,
    onSurface = SpendwiseOnSurfaceDark,
    surfaceVariant = SpendwiseSurfaceVariantDark,
    onSurfaceVariant = SpendwiseOnSurfaceVariantDark,
    outline = SpendwiseOutlineDark,
    error = SpendwiseErrorDark,
    onError = SpendwiseOnErrorDark,
)

private val LightColorScheme = lightColorScheme(
    primary = SpendwisePrimaryLight,
    onPrimary = SpendwiseOnPrimaryLight,
    primaryContainer = SpendwisePrimaryContainerLight,
    onPrimaryContainer = SpendwiseOnPrimaryContainerLight,
    secondary = SpendwiseSecondaryLight,
    onSecondary = SpendwiseOnSecondaryLight,
    secondaryContainer = SpendwiseSecondaryContainerLight,
    onSecondaryContainer = SpendwiseOnSecondaryContainerLight,
    tertiary = SpendwiseTertiaryLight,
    onTertiary = SpendwiseOnTertiaryLight,
    tertiaryContainer = SpendwiseTertiaryContainerLight,
    onTertiaryContainer = SpendwiseOnTertiaryContainerLight,
    background = SpendwiseBackgroundLight,
    onBackground = SpendwiseOnBackgroundLight,
    surface = SpendwiseSurfaceLight,
    onSurface = SpendwiseOnSurfaceLight,
    surfaceVariant = SpendwiseSurfaceVariantLight,
    onSurfaceVariant = SpendwiseOnSurfaceVariantLight,
    outline = SpendwiseOutlineLight,
    error = SpendwiseErrorLight,
    onError = SpendwiseOnErrorLight,
)

@Composable
fun SpendwiseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SpendwiseTypography,
    ) {
        // Paint every screen with the active theme background so screens that
        // don't use a Scaffold/Surface never show the platform window color.
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            content()
        }
    }
}
