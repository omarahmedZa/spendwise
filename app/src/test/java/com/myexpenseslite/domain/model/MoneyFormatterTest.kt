package com.myexpenseslite.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatterTest {
    @Test
    fun `formats USD with 2 decimals`() {
        assertEquals("10.50", MoneyFormatter.formatPlain(MoneyMinor(1050), CurrencyCatalog.get("USD")))
    }

    @Test
    fun `formats JPY with 0 decimals`() {
        assertEquals("1050", MoneyFormatter.formatPlain(MoneyMinor(1050), CurrencyCatalog.get("JPY")))
    }

    @Test
    fun `formats KWD with 3 decimals`() {
        assertEquals("10.500", MoneyFormatter.formatPlain(MoneyMinor(10500), CurrencyCatalog.get("KWD")))
    }

    @Test
    fun `parses amount using currency fraction digits`() {
        assertEquals(MoneyMinor(10500), MoneyFormatter.parseToMinor("10.500", CurrencyCatalog.get("KWD")))
    }
}
