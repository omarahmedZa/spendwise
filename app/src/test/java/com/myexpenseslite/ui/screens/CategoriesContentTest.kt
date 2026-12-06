package com.myexpenseslite.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.presentation.category.CategoriesUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CategoriesContentTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val food = Category(id = 1L, name = "Food", icon = "Restaurant")
    private val groceries = Category(id = 2L, name = "Groceries", parentId = 1L, icon = "ShoppingCart")

    @Test
    fun childCategoriesStayHiddenUntilTheParentIsExpanded() {
        composeContent(CategoriesUiState(categories = listOf(food, groceries)))

        composeRule.onNodeWithText("Groceries").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Expand Food").performClick()

        composeRule.onNodeWithText("Groceries").assertIsDisplayed()
    }

    @Test
    fun grandchildrenRenderAfterExpandingEachLevel() {
        val coffee = Category(id = 3L, name = "Coffee", parentId = 2L, icon = "Coffee")
        composeContent(CategoriesUiState(categories = listOf(food, groceries, coffee)))

        composeRule.onNodeWithContentDescription("Expand Food").performClick()
        composeRule.onNodeWithContentDescription("Expand Groceries").performClick()

        composeRule.onNodeWithText("Coffee").assertIsDisplayed()
    }

    @Test
    fun rowMenuOffersSubcategoryForTheTappedCategory() {
        composeContent(CategoriesUiState(categories = listOf(food)))

        composeRule.onNodeWithContentDescription("Actions for Food").performClick()

        composeRule.onNodeWithText("Subcategory").assertIsDisplayed()
        composeRule.onNodeWithText("Edit").assertIsDisplayed()
        composeRule.onNodeWithText("Delete").assertIsDisplayed()
    }

    @Test
    fun newCategoryDialogShowsLabelAndSymbolPicker() {
        composeContent(
            CategoriesUiState(
                categories = listOf(food),
                isEditorOpen = true,
                nameInput = "",
            ),
        )

        composeRule.onNodeWithText("New category").assertIsDisplayed()
        composeRule.onNodeWithText("Label").assertIsDisplayed()
        composeRule.onNodeWithText("Symbol").performClick()

        composeRule.onNodeWithText("Select symbol").assertIsDisplayed()
        composeRule.onNodeWithText("Search symbols").assertIsDisplayed()
        composeRule.onNodeWithText("All").assertIsDisplayed()
    }

    private fun composeContent(state: CategoriesUiState) {
        composeRule.setContent {
            CategoriesContent(
                state = state,
                onBack = {},
                onStartCreate = {},
                onEdit = {},
                onNameChange = {},
                onParentChange = {},
                onIconChange = {},
                onSave = {},
                onCancel = {},
                onArchive = {},
                onUnarchive = {},
                onDelete = {},
            )
        }
    }
}
