package com.myexpenseslite.ui.navigation

data class SpendwiseBottomTab(
    val route: String,
    val label: String,
)

object SpendwiseBottomTabs {
    val ACCOUNTS = SpendwiseBottomTab(Routes.ACCOUNTS, "Accounts")
    val TRANSACTIONS = SpendwiseBottomTab(Routes.TRANSACTIONS, "Transactions")
    val TEMPLATES = SpendwiseBottomTab(Routes.TEMPLATES, "Templates")
    val SETTINGS = SpendwiseBottomTab(Routes.SETTINGS, "Settings")

    val items = listOf(ACCOUNTS, TRANSACTIONS, TEMPLATES, SETTINGS)
}
