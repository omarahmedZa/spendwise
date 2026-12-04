package com.myexpenseslite.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun GlassBackground(
    palette: ThemePalette,
    dark: Boolean,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
) {
    val drift1: Float
    val drift2: Float
    val drift3: Float
    if (animate) {
        val transition = rememberInfiniteTransition(label = "glass-background")
        drift1 = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(18_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "drift1",
        ).value
        drift2 = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(23_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "drift2",
        ).value
        drift3 = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(29_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "drift3",
        ).value
    } else {
        drift1 = 0.42f
        drift2 = 0.61f
        drift3 = 0.34f
    }

    val baseTop = if (dark) Color(0xFF07110E) else Color(0xFFF7FBFF)
    val baseBottom = if (dark) Color(0xFF111C18) else Color(0xFFEAF4F0)
    val primary = if (dark) palette.darkPrimary else palette.lightPrimary
    val accent = palette.accent

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(baseTop, baseBottom))),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            fun blob(color: Color, center: Offset, radius: Float) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = if (dark) 0.34f else 0.28f), Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
            }

            blob(
                color = primary,
                center = Offset(
                    x = size.width * (0.18f + 0.64f * drift1),
                    y = size.height * (0.12f + 0.18f * drift2),
                ),
                radius = size.minDimension * 0.62f,
            )
            blob(
                color = accent,
                center = Offset(
                    x = size.width * (0.18f + 0.22f * drift3),
                    y = size.height * (0.62f + 0.22f * drift1),
                ),
                radius = size.minDimension * 0.48f,
            )
            blob(
                color = primary,
                center = Offset(
                    x = size.width * (0.72f + 0.18f * drift2),
                    y = size.height * (0.66f + 0.2f * drift3),
                ),
                radius = size.minDimension * 0.56f,
            )
            // Keep text contrast stable while the color field drifts.
            drawRect(
                if (dark) {
                    Color.Black.copy(alpha = 0.14f)
                } else {
                    Color.White.copy(alpha = 0.22f)
                },
            )
        }
    }
}
