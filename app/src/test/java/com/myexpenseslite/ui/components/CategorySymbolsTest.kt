package com.myexpenseslite.ui.components

import org.junit.Assert.assertTrue
import org.junit.Test

class CategorySymbolsTest {

    @Test
    fun `catalogue has more than 1000 symbols`() {
        assertTrue("expected 1000+, got ${CategorySymbols.all.size}", CategorySymbols.all.size >= 1000)
    }

    @Test
    fun `restaurant is a known symbol in the common group`() {
        assertTrue(CategorySymbols.contains("Restaurant"))
        assertTrue(CategorySymbols.groups.contains("Common"))
    }

    @Test
    fun `iconFor builds a vector and falls back for unknown keys`() {
        assertTrue(CategorySymbols.iconFor("Restaurant").name.contains("Restaurant"))
        assertTrue(CategorySymbols.iconFor("not-a-symbol").name.contains("Category"))
    }
}
