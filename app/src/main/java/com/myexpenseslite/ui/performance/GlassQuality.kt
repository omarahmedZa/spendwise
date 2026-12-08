package com.myexpenseslite.ui.performance

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf

/** Runtime quality tier for the glass renderer. Higher tiers cost more GPU time. */
enum class GlassQuality(
    val captureScale: Float,
    val blurScale: Float,
) {
    FULL(1f, 1f),
    REDUCED(0.6f, 0.8f),
    MINIMAL(0.4f, 0.6f),
}

/**
 * Converts the observed 90th percentile frame time into a quality tier.
 * A tier change requires three consecutive samples so a single hitch does not flap the UI.
 */
class GlassQualityDecider(
    private val targetFrameMs: Float,
) {
    private var current = GlassQuality.FULL
    private var pending = GlassQuality.FULL
    private var pendingCount = 0

    fun decide(p90FrameMs: Float): GlassQuality {
        val next = when {
            p90FrameMs <= targetFrameMs * 1.15f -> GlassQuality.FULL
            p90FrameMs <= targetFrameMs * 1.55f -> GlassQuality.REDUCED
            else -> GlassQuality.MINIMAL
        }
        if (next == current) {
            pendingCount = 0
            return current
        }
        if (next != pending) {
            pending = next
            pendingCount = 1
        } else {
            pendingCount++
        }
        if (pendingCount >= 3) {
            current = next
            pendingCount = 0
        }
        return current
    }
}

val LocalGlassQuality = staticCompositionLocalOf { GlassQuality.FULL }

/** State-backed quality for draw-phase reads, so tier changes do not recompose whole pages. */
val LocalGlassQualityState = staticCompositionLocalOf<State<GlassQuality>> {
    mutableStateOf(GlassQuality.FULL)
}
