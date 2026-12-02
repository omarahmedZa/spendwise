package com.myexpenseslite.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.presentation.account.AccountBalance
import com.myexpenseslite.presentation.account.AccountsUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AccountsContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val account = Account(
        id = 1L,
        name = "Checking",
        initialBalanceMinor = MoneyMinor(50_000L),
    )
    private val balance = AccountBalance(
        accountId = 1L,
        opening = MoneyMinor(50_000L),
        income = MoneyMinor(120_000L),
        expense = MoneyMinor(70_000L),
        transferredNet = MoneyMinor.ZERO,
        current = MoneyMinor(100_000L),
    )

    @Test
    fun expandedAccountShowsTheFullBalanceBreakdown() {
        composeContent()

        composeRule.onNodeWithText("Opening balance").assertDoesNotExist()

        composeRule.onNodeWithTag("account_row_1").performClick()

        composeRule.onNodeWithText("Opening balance").assertIsDisplayed()
        composeRule.onNodeWithText("Income").assertIsDisplayed()
        composeRule.onNodeWithText("Expenses").assertIsDisplayed()
        composeRule.onNodeWithText("Current balance").assertIsDisplayed()
        composeRule.onNodeWithText("Copy to clipboard").assertIsDisplayed()
        composeRule.onNodeWithText("Edit account").assertIsDisplayed()
    }

    @Test
    fun newAccountOpensTheEditorDialog() {
        composeContent(AccountsUiState(accounts = listOf(account), isEditorOpen = true))

        composeRule.onNodeWithText("New account").assertIsDisplayed()
        composeRule.onNodeWithText("Label").assertIsDisplayed()
        composeRule.onNodeWithText("Opening balance").assertIsDisplayed()
    }

    private fun composeContent(
        state: AccountsUiState = AccountsUiState(
            accounts = listOf(account),
            accountBalances = listOf(balance),
        ),
    ) {
        composeRule.setContent {
            AccountsContent(
                state = state,
                onNameChange = {},
                onBalanceChange = {},
                onSave = {},
                onCancel = {},
                onStartCreate = {},
                onEdit = {},
                onArchive = {},
                onUnarchive = {},
                onDelete = {},
            )
        }
    }
}
