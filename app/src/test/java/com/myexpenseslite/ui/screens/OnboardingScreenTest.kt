package com.myexpenseslite.ui.screens

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.presentation.onboarding.OnboardingUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OnboardingScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun currencyPicker_filtersWhileTypingAndSurvivesTappingTheSearchField() {
        composeContent()

        composeRule.onNodeWithContentDescription("Currency selection").performClick()

        val search = composeRule.onNodeWithContentDescription("Currency search")
        search.assertIsDisplayed()
        search.performTextInput("eur")

        composeRule.onNodeWithText("EUR - Euro").assertIsDisplayed()
        // Only the selector field still shows USD; the filtered list must not.
        composeRule.onAllNodesWithText("USD - US Dollar").assertCountEquals(1)

        // Regression: tapping the search field again must not collapse the picker
        // or clear the query (which used to dismiss the keyboard on every touch).
        search.performClick()
        search.assertIsDisplayed()
        composeRule.onNodeWithText("EUR - Euro").assertIsDisplayed()
        composeRule.onNodeWithText("eur").assertIsDisplayed()
    }

    @Test
    fun currencyPicker_selectingACurrencyUpdatesTheSelectorAndClosesThePicker() {
        val state = composeContent()

        composeRule.onNodeWithContentDescription("Currency selection").performClick()
        composeRule.onNodeWithContentDescription("Currency search").performTextInput("jpy")
        composeRule.onNodeWithText("JPY - Japanese Yen").performClick()

        composeRule.onNodeWithContentDescription("Currency search").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Currency selection").assertIsDisplayed()
        composeRule.onNodeWithText("JPY - Japanese Yen").assertIsDisplayed()
        assert(state.value.currencyCode == "JPY")
    }

    private fun composeContent(): MutableState<OnboardingUiState> {
        val state = mutableStateOf(OnboardingUiState())
        composeRule.setContent {
            OnboardingContent(
                state = state.value,
                onCurrencySelect = { code ->
                    state.value = state.value.copy(currencyCode = code)
                },
                onCurrencySearchQueryChange = { query ->
                    state.value = state.value.copy(
                        currencySearchQuery = query,
                        availableCurrencies = CurrencyCatalog.search(query),
                    )
                },
                onAccountNameChange = { name ->
                    state.value = state.value.copy(accountName = name)
                },
                onInitialBalanceChange = { value ->
                    state.value = state.value.copy(initialBalanceInput = value)
                },
                onStarterCategoryChange = { index, name ->
                    state.value = state.value.copy(
                        starterCategories = state.value.starterCategories.toMutableList().also {
                            if (index in it.indices) it[index] = name
                        },
                    )
                },
                onRemoveStarterCategory = { index ->
                    state.value = state.value.copy(
                        starterCategories = state.value.starterCategories.toMutableList().also {
                            if (index in it.indices) it.removeAt(index)
                        },
                    )
                },
                onNewCategoryNameChange = { name ->
                    state.value = state.value.copy(newCategoryName = name)
                },
                onAddStarterCategory = {},
                onComplete = {},
            )
        }
        return state
    }
}
