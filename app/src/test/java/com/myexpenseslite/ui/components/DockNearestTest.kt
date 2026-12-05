package com.myexpenseslite.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class DockNearestTest {

    @Test
    fun `left edge is the first tab and right edge is the last`() {
        assertEquals(0, nearestTabIndex(widthPx = 500f, tabCount = 5, xPx = 0f))
        assertEquals(4, nearestTabIndex(widthPx = 500f, tabCount = 5, xPx = 500f))
    }

    @Test
    fun `tab centres map to their index`() {
        repeat(5) { index ->
            val center = 500f * (index + 0.5f) / 5f
            assertEquals(index, nearestTabIndex(widthPx = 500f, tabCount = 5, xPx = center))
        }
    }

    @Test
    fun `outside the dock clamps to the edge tabs`() {
        assertEquals(0, nearestTabIndex(widthPx = 500f, tabCount = 5, xPx = -40f))
        assertEquals(4, nearestTabIndex(widthPx = 500f, tabCount = 5, xPx = 900f))
    }

    @Test
    fun `rtl mirrors both the mapping and the tab centres`() {
        assertEquals(0, nearestTabIndex(widthPx = 500f, tabCount = 5, xPx = 450f, rtl = true))
        assertEquals(4, nearestTabIndex(widthPx = 500f, tabCount = 5, xPx = 50f, rtl = true))
        assertEquals(450f, tabCenterX(widthPx = 500f, tabCount = 5, index = 0, rtl = true))
        assertEquals(50f, tabCenterX(widthPx = 500f, tabCount = 5, index = 4, rtl = true))
    }
}
