package com.myexpenseslite.ui.performance

import android.os.Handler
import android.os.Looper
import android.view.FrameMetrics
import android.view.Window
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Samples real frame durations with [FrameMetrics] and exposes a glass quality tier.
 *
 * FrameMetrics reports the total time spent producing a frame, unlike Choreographer vsync
 * timestamps which only measure the interval between callbacks. That distinction matters on
 * 120 Hz displays: a late frame can still arrive on the next vsync while taking far longer than
 * the 8.3 ms budget, and would otherwise leave the glass at FULL quality while the page janks.
 */
@Singleton
class FrameMonitor @Inject constructor() {
    private var decider = GlassQualityDecider(1000f / 60f)
    private val frames = ArrayDeque<Float>()
    private var running = false
    private var window: Window? = null
    private val handler = Handler(Looper.getMainLooper())

    private val _quality = MutableStateFlow(GlassQuality.FULL)
    val quality: StateFlow<GlassQuality> = _quality.asStateFlow()

    private val listener = Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
        if (!running) return@OnFrameMetricsAvailableListener
        val durationMs = metrics.getMetric(FrameMetrics.TOTAL_DURATION) / 1_000_000f
        frames.addLast(durationMs)
        if (frames.size > 60) frames.removeFirst()
        if (frames.size >= 20 && frames.size % 10 == 0) {
            val sorted = frames.sorted()
            val index = (sorted.size * 0.9f).toInt().coerceIn(0, sorted.lastIndex)
            _quality.value = decider.decide(sorted[index])
        }
    }

    fun updateTarget(refreshRate: Float) {
        if (refreshRate > 1f) decider = GlassQualityDecider(1000f / refreshRate)
    }

    fun start(window: Window) {
        if (running) return
        this.window = window
        running = true
        frames.clear()
        _quality.value = GlassQuality.FULL
        window.addOnFrameMetricsAvailableListener(listener, handler)
    }

    fun stop() {
        if (!running) return
        running = false
        window?.removeOnFrameMetricsAvailableListener(listener)
        window = null
    }
}
