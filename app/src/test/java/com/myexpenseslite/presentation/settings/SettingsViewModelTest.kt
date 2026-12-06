package com.myexpenseslite.presentation.settings

import android.content.Context
import com.myexpenseslite.data.local.db.AppDatabase
import com.myexpenseslite.data.backup.BackupFrequency
import com.myexpenseslite.data.backup.BackupIntervalUnit
import com.myexpenseslite.data.backup.BackupManager
import com.myexpenseslite.data.backup.BackupPreferences
import com.myexpenseslite.data.backup.BackupRunner
import com.myexpenseslite.data.backup.ScheduledBackupScheduler
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.SavingsGoal
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.model.TemplateDefaultAction
import com.myexpenseslite.domain.model.TemplateRepeatPlan
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.SavingsGoalRepository
import com.myexpenseslite.domain.repository.TemplateRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import java.io.File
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
    fun `currency change is locked when templates exist`() = runTest(dispatcher) {
        val vm = buildViewModel(
            templates = listOf(
                Template(
                    id = 1L,
                    title = "Rent",
                    type = TransactionType.EXPENSE,
                    amountMinor = MoneyMinor(100_00),
                    accountId = 1L,
                    defaultAction = TemplateDefaultAction.SAVE,
                    repeatPlan = TemplateRepeatPlan.NONE,
                )
            ),
        )
        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state.currencyChangeLocked)
        assertTrue(state.currencyChangeLockReason?.contains("templates") == true)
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
    fun `currency change is locked when only a savings goal exists`() = runTest(dispatcher) {
        val vm = buildViewModel(
            goals = listOf(
                SavingsGoal(name = "Holiday", targetAmountMinor = MoneyMinor(1000_00)),
            ),
        )
        advanceUntilIdle()

        assertTrue(vm.uiState.value.currencyChangeLocked)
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
        templates: List<Template> = emptyList(),
        goals: List<SavingsGoal> = emptyList(),
        currencyCode: String = "USD",
        userPreferencesRepository: UserPreferencesRepository? = null,
    ): SettingsViewModel {
        val context = mockk<Context>(relaxed = true)
        every { context.filesDir } returns File(System.getProperty("java.io.tmpdir"), "spendwise-settings-test")
        val backupPrefs = mockk<BackupPreferences>(relaxed = true).also {
            every { it.enabled } returns false
            every { it.frequency } returns BackupFrequency.DAILY
            every { it.customInterval } returns 3
            every { it.customUnit } returns BackupIntervalUnit.DAYS
            every { it.hour } returns 2
            every { it.minute } returns 0
            every { it.retention } returns 7
            every { it.lastBackupAtMillis } returns 0L
            every { it.lastBackupMessage } returns null
            every { it.lastBackupFailed } returns false
            every { it.folderUri } returns null
        }
        val prefs = userPreferencesRepository ?: mockk<UserPreferencesRepository>().also {
            every { it.getCurrencyCode() } returns currencyCode
            every { it.setCurrencyCode(any()) } just runs
        }

        return SettingsViewModel(
            transactionRepository = FakeTransactionRepository(transactions),
            accountRepository = FakeAccountRepository(accounts),
            categoryRepository = FakeCategoryRepository(),
            savingsGoalRepository = FakeSavingsGoalRepository(goals),
            budgetRepository = FakeBudgetRepository(budgets),
            templateRepository = FakeTemplateRepository(templates),
            database = mockk<AppDatabase>(relaxed = true),
            userPreferencesRepository = prefs,
            backupManager = mockk<BackupManager>(relaxed = true),
            backupPreferences = backupPrefs,
            backupRunner = mockk<BackupRunner>(relaxed = true),
            backupScheduler = mockk<ScheduledBackupScheduler>(relaxed = true),
            context = context,
        )
    }

    private class FakeSavingsGoalRepository(
        private val goals: List<SavingsGoal> = emptyList(),
    ) : SavingsGoalRepository {
        override fun observeGoals(): Flow<List<SavingsGoal>> = flowOf(goals)
        override suspend fun upsert(goal: SavingsGoal): Long = goal.id
        override suspend fun delete(goal: SavingsGoal) = Unit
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
        override suspend fun recordTemplateOccurrence(transaction: Transaction, templateId: Long, scheduledDate: LocalDate): Boolean = false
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

    private class FakeTemplateRepository(
        private val templates: List<Template> = emptyList(),
    ) : TemplateRepository {
        override fun observeTemplates(): Flow<List<Template>> = flowOf(templates)
        override fun observeActivePeriodicTemplates(): Flow<List<Template>> =
            flowOf(templates.filter { it.isActive && it.repeatPlan == TemplateRepeatPlan.PERIODIC })
        override suspend fun upsert(template: Template): Long = template.id
        override suspend fun delete(template: Template) = Unit
    }
}
