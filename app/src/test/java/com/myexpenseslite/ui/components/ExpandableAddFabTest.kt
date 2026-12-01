package com.myexpenseslite.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ExpandableAddFabTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun fab_expandsToFourActions() {
        composeRule.setContent {
            ExpandableAddFab(
                onAddExpense = {},
                onAddIncome = {},
                onAddTransfer = {},
                onAddTransaction = {},
            )
        }

        composeRule.onNodeWithContentDescription("Add actions").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Add expense", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Add income", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Add transfer", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Add transaction", useUnmergedTree = true).assertIsDisplayed()
    }
}
