package com.myexpenseslite.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.myexpenseslite.ui.theme.LocalSpendwiseThemeSettings
import com.myexpenseslite.ui.theme.ThemeMode
import com.myexpenseslite.ui.theme.ThemeStyle

@Composable
fun isGlassTheme(): Boolean =
    LocalSpendwiseThemeSettings.current.style == ThemeStyle.LIQUID_GLASS

@Composable
fun isGlassDark(): Boolean {
    val theme = LocalSpendwiseThemeSettings.current
    return when (theme.mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
}

@Composable
fun glassPanelColor(): Color {
    val dark = isGlassDark()
    return MaterialTheme.colorScheme.surface.copy(alpha = if (dark) 0.80f else 0.74f)
}

@Composable
fun glassPanelBorderColor(): Color {
    val dark = isGlassDark()
    return if (dark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
    }
}

@Composable
fun glassCardColor(): Color {
    val dark = isGlassDark()
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val tinted = lerp(base, MaterialTheme.colorScheme.primary, if (dark) 0.07f else 0.05f)
    return tinted.copy(alpha = if (dark) 0.72f else 0.80f)
}

@Composable
fun glassBorderColor(): Color {
    val dark = isGlassDark()
    return if (dark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
    }
}

/**
 * A card that adopts the liquid glass language in the glass theme while remaining a solid,
 * readable Material card. Cards are passive content surfaces: they get translucency, a rim,
 * and a soft edge, not a second blur.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val glass = isGlassTheme()
    val defaultContainer = CardDefaults.cardColors().containerColor
    val container = when {
        !glass -> colors.containerColor
        colors.containerColor == defaultContainer -> glassCardColor()
        else -> colors.containerColor.copy(alpha = 0.88f)
    }
    Card(
        modifier = modifier,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = container,
            contentColor = colors.contentColor,
            disabledContainerColor = colors.disabledContainerColor,
            disabledContentColor = colors.disabledContentColor,
        ),
        elevation = elevation,
        border = border ?: if (glass) BorderStroke(1.dp, glassBorderColor()) else null,
        content = content,
    )
}

@Composable
fun GlassCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(20.dp),
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val glass = isGlassTheme()
    val defaultContainer = CardDefaults.cardColors().containerColor
    val container = when {
        !glass -> colors.containerColor
        colors.containerColor == defaultContainer -> glassCardColor()
        else -> colors.containerColor.copy(alpha = 0.88f)
    }
    Card(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = container,
            contentColor = colors.contentColor,
            disabledContainerColor = colors.disabledContainerColor,
            disabledContentColor = colors.disabledContentColor,
        ),
        elevation = elevation,
        border = border ?: if (glass) BorderStroke(1.dp, glassBorderColor()) else null,
        content = content,
    )
}

/**
 * A full-page glass sheet used by pre-shell pages (welcome, restore, setup). It floats over the
 * animated background with a rounded edge, like a large piece of glass.
 */
@Composable
fun GlassPageSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (!isGlassTheme()) {
        content()
        return
    }
    Surface(
        modifier = modifier.fillMaxSize().padding(10.dp),
        shape = RoundedCornerShape(28.dp),
        color = glassPanelColor(),
        border = BorderStroke(1.dp, glassBorderColor()),
        tonalElevation = 0.dp,
    ) {
        content()
    }
}
