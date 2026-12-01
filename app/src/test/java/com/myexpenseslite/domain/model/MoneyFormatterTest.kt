package com.myexpenseslite.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    @Test
    fun `formats Long MIN_VALUE without malformed sign or digits`() {
        assertEquals(
            "-92233720368547758.08",
            MoneyFormatter.formatPlain(MoneyMinor(Long.MIN_VALUE), CurrencyCatalog.get("USD")),
        )
        assertEquals(
            "-9223372036854775808",
            MoneyFormatter.formatPlain(MoneyMinor(Long.MIN_VALUE), CurrencyCatalog.get("JPY")),
        )
    }

    @Test
    fun `formats negative and zero amounts`() {
        assertEquals("-10.50", MoneyFormatter.formatPlain(MoneyMinor(-1050), CurrencyCatalog.get("USD")))
        assertEquals("0.00", MoneyFormatter.formatPlain(MoneyMinor(0), CurrencyCatalog.get("USD")))
        assertEquals("0", MoneyFormatter.formatPlain(MoneyMinor(0), CurrencyCatalog.get("JPY")))
    }

    @Test
    fun `formats with symbol`() {
        val usd = CurrencyCatalog.get("USD")
        assertEquals("${usd.symbol}10.50", MoneyFormatter.formatWithSymbol(MoneyMinor(1050), usd))
    }

    @Test
    fun `parses zero-fraction currency amounts`() {
        val jpy = CurrencyCatalog.get("JPY")
        assertEquals(MoneyMinor(1050), MoneyFormatter.parseToMinor("1050", jpy))
        assertEquals(MoneyMinor(-1050), MoneyFormatter.parseToMinor("-1050", jpy))
        assertNull(MoneyFormatter.parseToMinor("10.50", jpy))
    }

    @Test
    fun `parses comma decimal separator`() {
        val usd = CurrencyCatalog.get("USD")
        assertEquals(MoneyMinor(1050), MoneyFormatter.parseToMinor("10,50", usd))
        assertEquals(MoneyMinor(-1050), MoneyFormatter.parseToMinor("-10,50", usd))
    }

    @Test
    fun `parses with sign and whitespace handling`() {
        val usd = CurrencyCatalog.get("USD")
        assertEquals(MoneyMinor(1050), MoneyFormatter.parseToMinor(" 10.50 ", usd))
        assertEquals(MoneyMinor(1050), MoneyFormatter.parseToMinor("+10.50", usd))
        assertEquals(MoneyMinor(-1050), MoneyFormatter.parseToMinor("-10.50", usd))
        assertEquals(MoneyMinor(1000), MoneyFormatter.parseToMinor("10", usd))
    }

    @Test
    fun `rejects invalid or over-precise input`() {
        val usd = CurrencyCatalog.get("USD")
        assertNull(MoneyFormatter.parseToMinor("", usd))
        assertNull(MoneyFormatter.parseToMinor("abc", usd))
        assertNull(MoneyFormatter.parseToMinor("10.999", usd))
        assertNull(MoneyFormatter.parseToMinor("1.2.3", usd))
        assertNull(MoneyFormatter.parseToMinor("--10.00", usd))
        assertNull(MoneyFormatter.parseToMinor(".", usd))
    }
}
