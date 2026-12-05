package com.myexpenseslite.ui.performance

import android.view.Choreographer
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Samples frame intervals with Choreographer and exposes a glass quality tier.
 * The renderer only lowers its capture resolution / blur; it never switches the glass off.
 */
@Singleton
class FrameMonitor @Inject constructor() {
    private var decider = GlassQualityDecider(1000f / 60f)
    private val frames = ArrayDeque<Float>()
    private var lastFrameNanos = 0L
    private var running = false

    private val _quality = MutableStateFlow(GlassQuality.FULL)
    val quality: StateFlow<GlassQuality> = _quality.asStateFlow()

    private val callback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            if (lastFrameNanos != 0L) {
                frames.addLast((frameTimeNanos - lastFrameNanos) / 1_000_000f)
                if (frames.size > 60) frames.removeFirst()
                if (frames.size >= 20 && frames.size % 10 == 0) {
                    val sorted = frames.sorted()
                    val index = (sorted.size * 0.9f).toInt().coerceIn(0, sorted.lastIndex)
                    _quality.value = decider.decide(sorted[index])
                }
            }
            lastFrameNanos = frameTimeNanos
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun updateTarget(refreshRate: Float) {
        if (refreshRate > 1f) decider = GlassQualityDecider(1000f / refreshRate)
    }

    fun start() {
        if (running) return
        running = true
        lastFrameNanos = 0L
        frames.clear()
        _quality.value = GlassQuality.FULL
        Choreographer.getInstance().postFrameCallback(callback)
    }

    fun stop() {
        if (!running) return
        running = false
        Choreographer.getInstance().removeFrameCallback(callback)
    }
}
