package com.myexpenseslite.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.myexpenseslite.MainActivity
import com.myexpenseslite.data.local.db.AppDatabase
import com.myexpenseslite.data.local.entity.AccountEntity
import com.myexpenseslite.data.local.entity.BudgetEntity
import com.myexpenseslite.data.local.entity.CategoryEntity
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.RolloverMode
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AddExpenseBudgetFeedbackTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createEmptyComposeRule()

    @Inject lateinit var database: AppDatabase
    @Inject lateinit var userPreferencesRepository: UserPreferencesRepository

    @Before
    fun setUp() {
        hiltRule.inject()
        userPreferencesRepository.setOnboardingCompleted("USD")
        runBlocking {
            database.clearAllTables()
            val accountId = database.accountDao().insert(
                AccountEntity(name = "Cash", initialBalanceMinor = 0L, isArchived = false)
            )
            val groceriesId = database.categoryDao().insert(
                CategoryEntity(name = "Groceries", parentId = null, isArchived = false)
            )
            val today = LocalDate.now()
            database.budgetDao().insert(
                BudgetEntity(
                    categoryId = groceriesId,
                    amountMinor = 80_00L,
                    periodType = BudgetPeriodType.MONTHLY,
                    startDate = today.withDayOfMonth(1),
                    endDate = null,
                    rolloverMode = RolloverMode.NONE,
                )
            )
            // accountId used by seed; transaction not needed
        }
    }

    @Test
    fun addExpense_showsLiveRemainingAndAllowsOverBudgetSave() {
        ActivityScenario.launch(MainActivity::class.java).use {
            // launch app, seed budget, open add expense, select Groceries, type 90.00
            composeRule.waitUntil(timeoutMillis = 10_000) {
                runCatching {
                    composeRule.onNodeWithContentDescription("Add actions").assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }
            composeRule.onNodeWithContentDescription("Add actions").performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                runCatching {
                    composeRule.onNodeWithText("Add expense", useUnmergedTree = true).assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }
            composeRule.onNodeWithText("Add expense", useUnmergedTree = true).performClick()

            composeRule.waitUntil(timeoutMillis = 10_000) {
                runCatching {
                    composeRule.onNodeWithContentDescription("Amount").assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }

            composeRule.onNodeWithContentDescription("Amount").performTextInput("90.00")

            composeRule.onNodeWithContentDescription("Category").performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                runCatching {
                    composeRule.onNodeWithText("Groceries").assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }
            composeRule.onNodeWithText("Groceries").performClick()

            composeRule.waitUntil(timeoutMillis = 5_000) {
                runCatching {
                    composeRule.onNodeWithText("After this expense").assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }
            composeRule.onNodeWithText("After this expense").assertIsDisplayed()
            composeRule.onNodeWithText("-10.00").assertIsDisplayed()
            composeRule.onNodeWithText("Save").performClick()
            composeRule.waitUntil(timeoutMillis = 10_000) {
                runCatching {
                    composeRule.onNodeWithText("Saved").assertIsDisplayed()
                    true
                }.getOrDefault(false)
            }
            composeRule.onNodeWithText("Saved").assertIsDisplayed() // or confirm navigation
        }
    }
}
