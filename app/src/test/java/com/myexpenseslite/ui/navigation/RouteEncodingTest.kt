package com.myexpenseslite.ui.navigation

import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RouteEncodingTest {

    @Test
    fun `transaction note is encoded exactly once`() {
        val route = Routes.transactionForm(note = "Coffee + 50% off & more")

        assertTrue(route.contains("note=Coffee%20%2B%2050%25%20off%20%26%20more"))
    }
}
