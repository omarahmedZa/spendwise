package com.myexpenseslite.domain.model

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
}
