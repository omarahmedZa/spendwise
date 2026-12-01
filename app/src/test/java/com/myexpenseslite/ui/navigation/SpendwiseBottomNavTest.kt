package com.myexpenseslite.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class SpendwiseBottomNavTest {

    @Test
    fun bottomNav_exposesFiveTabsInOrder() {
        val labels = SpendwiseBottomTabs.items.map { it.label }
        assertEquals(
            listOf("Accounts", "Transactions", "Templates", "Budgets", "Settings"),
            labels,
        )
    }

    @Test
    fun bottomNav_routesMatchExpectedDestinations() {
        assertEquals(Routes.ACCOUNTS, SpendwiseBottomTabs.ACCOUNTS.route)
        assertEquals(Routes.TRANSACTIONS, SpendwiseBottomTabs.TRANSACTIONS.route)
        assertEquals(Routes.TEMPLATES, SpendwiseBottomTabs.TEMPLATES.route)
        assertEquals(Routes.BUDGET_OVERVIEW, SpendwiseBottomTabs.BUDGETS.route)
        assertEquals(Routes.SETTINGS, SpendwiseBottomTabs.SETTINGS.route)
    }

    @Test
    fun addExpenseRoute_includesAccountContext() {
        assertEquals("add_expense?accountId=42", Routes.addExpense(42L))
        assertEquals("add_expense?accountId=", Routes.addExpense(null))
    }
}
