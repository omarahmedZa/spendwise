package com.myexpenseslite.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SpendwiseLogo(
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
) {
    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.tertiary
    val ink = Color(0xFF0F1513)

    Canvas(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(ink),
    ) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = primary,
            topLeft = Offset(w * 0.2f, h * 0.36f),
            size = Size(w * 0.6f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.08f),
        )
        drawRoundRect(
            color = ink,
            topLeft = Offset(w * 0.58f, h * 0.46f),
            size = Size(w * 0.23f, h * 0.17f),
            cornerRadius = CornerRadius(w * 0.07f),
        )
        drawCircle(
            color = accent,
            radius = w * 0.04f,
            center = Offset(w * 0.69f, h * 0.545f),
        )
        drawRoundRect(
            color = ink.copy(alpha = 0.35f),
            topLeft = Offset(w * 0.3f, h * 0.43f),
            size = Size(w * 0.16f, h * 0.025f),
            cornerRadius = CornerRadius(w * 0.02f),
        )
    }
}
