package com.myexpenseslite.ui.components

import com.myexpenseslite.domain.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategorySymbolsTest {

    @Test
    fun `catalogue includes core and extended material symbols`() {
        assertTrue("expected 2000+, got ${CategorySymbols.all.size}", CategorySymbols.all.size >= 2000)
        listOf("Home", "ShoppingCart", "Build", "Search", "Person", "Settings", "Restaurant").forEach {
            assertTrue("$it must be available", CategorySymbols.contains(it))
        }
    }

    @Test
    fun `lookup is case insensitive and iconFor canonicalizes keys`() {
        assertEquals("LocalCafe", CategorySymbols.find("localcafe")?.key)
        assertTrue(CategorySymbols.iconFor("localcafe").name.contains("LocalCafe"))
    }

    @Test
    fun `search matches labels, keys, and groups`() {
        val cafe = CategorySymbols.filter("cafe", null)
        assertTrue(cafe.any { it.key == "LocalCafe" })
        val coffee = CategorySymbols.filter("coffee", null)
        assertTrue(coffee.any { it.key == "Coffee" })

        val food = CategorySymbols.filter("", "Food & Drink")
        assertTrue(food.isNotEmpty())
        assertTrue(food.all { it.group == "Food & Drink" })
    }

    @Test
    fun `iconFor builds a vector and falls back for unknown keys`() {
        assertTrue(CategorySymbols.iconFor("Restaurant").name.contains("Restaurant"))
        assertTrue(CategorySymbols.iconFor("not-a-symbol").name.contains("Category"))
        assertTrue(CategorySymbols.iconFor(null).name.contains("Category"))
    }

    @Test
    fun `every default category icon resolves to a real symbol`() {
        val unresolved = Category.defaultIconsByName
            .filterValues { !CategorySymbols.contains(it) }
        assertTrue("unresolved defaults: $unresolved", unresolved.isEmpty())
    }
}
