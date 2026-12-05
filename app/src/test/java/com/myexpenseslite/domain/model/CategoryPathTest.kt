package com.myexpenseslite.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryPathTest {

    @Test
    fun `parses a two level path`() {
        assertEquals(
            listOf("Food", "Restaurant"),
            CategoryPath.parse(" Food  >  Restaurant ").segments,
        )
    }

    @Test
    fun `parses three levels and drops blank segments`() {
        assertEquals(
            listOf("A", "B", "C"),
            CategoryPath.parse("A > > B > C").segments,
        )
    }

    @Test
    fun `collapses internal whitespace`() {
        assertEquals(
            listOf("Personal hygiene products"),
            CategoryPath.parse("Personal   hygiene \t products").segments,
        )
    }

    @Test
    fun `empty input has no segments`() {
        assertTrue(CategoryPath.parse("   ").segments.isEmpty())
    }
}
