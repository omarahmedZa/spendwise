package com.myexpenseslite.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyCatalogTest {
    @Test
    fun `catalog contains common ISO currencies`() {
        assertNotNull(CurrencyCatalog.get("USD"))
        assertNotNull(CurrencyCatalog.get("EUR"))
        assertNotNull(CurrencyCatalog.get("JPY"))
        assertTrue(CurrencyCatalog.all().size >= 150)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `get throws for unknown currency code`() {
        CurrencyCatalog.get("ZZZ")
    }

    @Test
    fun `search finds currencies by code name and is case insensitive`() {
        val usdByCode = CurrencyCatalog.search("usd")
        assertTrue(usdByCode.any { it.code == "USD" })

        val yenByName = CurrencyCatalog.search("yen")
        assertTrue(yenByName.any { it.code == "JPY" })

        val all = CurrencyCatalog.all()
        assertEquals(all, CurrencyCatalog.search(""))
        assertEquals(all, CurrencyCatalog.search("   "))
    }
}
