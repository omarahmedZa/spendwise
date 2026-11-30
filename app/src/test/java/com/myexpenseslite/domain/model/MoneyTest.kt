package com.myexpenseslite.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyTest {
    @Test
    fun `money adds and subtracts in minor units`() {
        assertEquals(MoneyMinor(150), MoneyMinor(100) + MoneyMinor(50))
        assertEquals(MoneyMinor(50), MoneyMinor(100) - MoneyMinor(50))
    }

    @Test
    fun `money formats with two decimals for default currency`() {
        assertEquals("12.34", MoneyMinor(1234).formatPlain())
    }
}
