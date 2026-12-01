package com.myexpenseslite.presentation.settings

import android.content.Context
import com.myexpenseslite.data.local.db.AppDatabase
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RecurringRule
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.RecurringRuleRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `currency change is locked when data exists and explanation is reported`() = runTest(dispatcher) {
        val vm = buildViewModel(
            accounts = listOf(Account(id = 1L, name = "Main")),
        )
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state.currencyChangeLocked)
        assertTrue(!state.currencyChangeLockReason.isNullOrBlank())
    }

    @Test
    fun `currency change is allowed when no data exists`() = runTest(dispatcher) {
        val vm = buildViewModel()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.currencyChangeLocked)
    }

    @Test
    fun `selecting currency updates prefs and state when unlocked`() = runTest(dispatcher) {
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "USD"
        every { prefs.setCurrencyCode(any()) } just runs

        val vm = buildViewModel(userPreferencesRepository = prefs)
        advanceUntilIdle()

        vm.onCurrencySelect("EUR")
        advanceUntilIdle()

        verify(exactly = 1) { prefs.setCurrencyCode("EUR") }
        assertEquals("EUR", vm.uiState.value.currencyCode)
        assertFalse(vm.uiState.value.currencyChangeLocked)
    }

    @Test
    fun `selecting currency is ignored when locked`() = runTest(dispatcher) {
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "USD"
        every { prefs.setCurrencyCode(any()) } just runs

        val vm = buildViewModel(
            accounts = listOf(Account(id = 1L, name = "Main")),
            userPreferencesRepository = prefs,
        )
        advanceUntilIdle()

        vm.onCurrencySelect("EUR")
        advanceUntilIdle()

        verify(exactly = 0) { prefs.setCurrencyCode(any()) }
        assertEquals("USD", vm.uiState.value.currencyCode)
        assertTrue(vm.uiState.value.currencyChangeLocked)
    }

    private fun buildViewModel(
        accounts: List<Account> = emptyList(),
        transactions: List<Transaction> = emptyList(),
        budgets: List<Budget> = emptyList(),
        recurringRules: List<RecurringRule> = emptyList(),
        currencyCode: String = "USD",
        userPreferencesRepository: UserPreferencesRepository? = null,
    ): SettingsViewModel {
        val context = mockk<Context>(relaxed = true)
        val database = mockk<AppDatabase>(relaxed = true)
        val prefs = userPreferencesRepository ?: mockk<UserPreferencesRepository>().also {
            every { it.getCurrencyCode() } returns currencyCode
            every { it.setCurrencyCode(any()) } just runs
        }

        return SettingsViewModel(
            transactionRepository = FakeTransactionRepository(transactions),
            accountRepository = FakeAccountRepository(accounts),
            categoryRepository = FakeCategoryRepository(),
            budgetRepository = FakeBudgetRepository(budgets),
            recurringRuleRepository = FakeRecurringRuleRepository(recurringRules),
            userPreferencesRepository = prefs,
            database = database,
            context = context,
        )
    }

    private class FakeAccountRepository(
        private val accounts: List<Account> = emptyList(),
    ) : AccountRepository {
        override fun observeAccounts(): Flow<List<Account>> = flowOf(accounts)
        override fun observeAccount(id: Long): Flow<Account?> = flowOf(accounts.firstOrNull { it.id == id })
        override suspend fun upsert(account: Account): Long = account.id
        override suspend fun delete(account: Account) = Unit
    }

    private class FakeTransactionRepository(
        private val transactions: List<Transaction> = emptyList(),
    ) : TransactionRepository {
        override fun observeById(id: Long): Flow<Transaction?> = flowOf(transactions.firstOrNull { it.id == id })
        override fun observeTransactions(): Flow<List<Transaction>> = flowOf(transactions)
        override fun observeTransactionsByCategoryIdsAndDateRange(categoryIds: Set<Long>, start: LocalDate, end: LocalDate): Flow<List<Transaction>> = flowOf(emptyList())
        override fun observeTransactionsForCategoriesInPeriod(categoryIds: Set<Long>, start: LocalDate, end: LocalDate): Flow<List<Transaction>> = flowOf(emptyList())
        override suspend fun upsert(transaction: Transaction): Long = transaction.id
        override suspend fun recordRecurringOccurrence(transaction: Transaction, recurringRuleId: Long, scheduledDate: LocalDate): Boolean = false
        override suspend fun delete(transaction: Transaction) = Unit
    }

    private class FakeCategoryRepository : CategoryRepository {
        override fun observeCategories(): Flow<List<com.myexpenseslite.domain.model.Category>> = flowOf(emptyList())
        override fun observeCategory(id: Long): Flow<com.myexpenseslite.domain.model.Category?> = flowOf(null)
        override fun observeAncestorChain(id: Long): Flow<List<com.myexpenseslite.domain.model.Category>> = flowOf(emptyList())
        override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> = flowOf(emptySet())
        override suspend fun upsert(category: com.myexpenseslite.domain.model.Category): Long = category.id
        override suspend fun delete(category: com.myexpenseslite.domain.model.Category) = Unit
    }

    private class FakeBudgetRepository(
        private val budgets: List<Budget> = emptyList(),
    ) : BudgetRepository {
        override fun observeBudgets(): Flow<List<Budget>> = flowOf(budgets)
        override fun observeBudgetsForCategory(categoryId: Long): Flow<List<Budget>> = flowOf(emptyList())
        override suspend fun upsert(budget: Budget): Long = budget.id
        override suspend fun delete(budget: Budget) = Unit
    }

    private class FakeRecurringRuleRepository(
        private val rules: List<RecurringRule> = emptyList(),
    ) : RecurringRuleRepository {
        override fun observeRecurringRules(): Flow<List<RecurringRule>> = flowOf(rules)
        override fun observeActiveRecurringRules(): Flow<List<RecurringRule>> = flowOf(rules.filter { it.isActive })
        override suspend fun upsert(rule: RecurringRule): Long = rule.id
        override suspend fun delete(rule: RecurringRule) = Unit
    }
}
