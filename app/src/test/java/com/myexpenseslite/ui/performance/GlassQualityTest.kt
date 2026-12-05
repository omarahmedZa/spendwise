package com.myexpenseslite.ui.performance

import org.junit.Assert.assertEquals
import org.junit.Test

class GlassQualityTest {

    @Test
    fun `smooth frames stay full quality`() {
        val decider = GlassQualityDecider(targetFrameMs = 16.67f)
        repeat(4) { decider.decide(10f) }
        assertEquals(GlassQuality.FULL, decider.decide(10f))
    }

    @Test
    fun `sustained slow frames reduce quality`() {
        val decider = GlassQualityDecider(targetFrameMs = 16.67f)
        assertEquals(GlassQuality.FULL, decider.decide(20f))
        assertEquals(GlassQuality.FULL, decider.decide(20f))
        assertEquals(GlassQuality.REDUCED, decider.decide(20f))
    }

    @Test
    fun `very slow frames reach minimal`() {
        val decider = GlassQualityDecider(targetFrameMs = 16.67f)
        repeat(3) { decider.decide(40f) }
        repeat(3) { decider.decide(40f) }
        assertEquals(GlassQuality.MINIMAL, decider.decide(40f))
    }

    @Test
    fun `recovery needs sustained good frames`() {
        val decider = GlassQualityDecider(targetFrameMs = 16.67f)
        repeat(3) { decider.decide(40f) }
        repeat(3) { decider.decide(8f) }
        assertEquals(GlassQuality.FULL, decider.decide(8f))
    }
}
