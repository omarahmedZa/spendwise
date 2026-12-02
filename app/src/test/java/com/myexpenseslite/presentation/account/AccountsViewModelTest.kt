package com.myexpenseslite.presentation.account

import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.TemplateRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AccountsViewModelTest {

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
    fun `account with a template cannot be deleted`() = runTest(dispatcher) {
        val account = Account(id = 1L, name = "Cash")
        val accountRepo = FakeAccountRepository(listOf(account))
        val template = Template(
            id = 1L,
            title = "Rent",
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(100_00),
            accountId = account.id,
        )
        val vm = AccountsViewModel(
            accountRepository = accountRepo,
            transactionRepository = FakeTransactionRepository(),
            templateRepository = FakeTemplateRepository(listOf(template)),
            userPreferencesRepository = prefs(),
        )
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.accountBalances.single().templateCount)

        vm.onDelete(account)
        advanceUntilIdle()

        assertEquals(1, accountRepo.accounts.size)
    }

    @Test
    fun `account without transactions or templates can be deleted`() = runTest(dispatcher) {
        val account = Account(id = 1L, name = "Cash")
        val accountRepo = FakeAccountRepository(listOf(account))
        val vm = AccountsViewModel(
            accountRepository = accountRepo,
            transactionRepository = FakeTransactionRepository(),
            templateRepository = FakeTemplateRepository(),
            userPreferencesRepository = prefs(),
        )
        advanceUntilIdle()

        vm.onDelete(account)
        advanceUntilIdle()

        assertTrue(accountRepo.accounts.isEmpty())
    }

    private fun prefs(): UserPreferencesRepository {
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "USD"
        return prefs
    }

    private class FakeAccountRepository(
        initial: List<Account>,
    ) : AccountRepository {
        val accounts = initial.toMutableList()
        override fun observeAccounts(): Flow<List<Account>> = flowOf(accounts.toList())
        override fun observeAccount(id: Long): Flow<Account?> = flowOf(accounts.firstOrNull { it.id == id })
        override suspend fun upsert(account: Account): Long = account.id
        override suspend fun delete(account: Account) {
            accounts.removeAll { it.id == account.id }
        }
    }

    private class FakeTransactionRepository : TransactionRepository {
        override fun observeById(id: Long): Flow<Transaction?> = flowOf(null)
        override fun observeTransactions(): Flow<List<Transaction>> = flowOf(emptyList())
        override fun observeTransactionsByCategoryIdsAndDateRange(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = flowOf(emptyList())
        override fun observeTransactionsForCategoriesInPeriod(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = flowOf(emptyList())
        override suspend fun upsert(transaction: Transaction): Long = transaction.id
        override suspend fun recordTemplateOccurrence(
            transaction: Transaction,
            templateId: Long,
            scheduledDate: LocalDate,
        ): Boolean = false
        override suspend fun delete(transaction: Transaction) = Unit
    }

    private class FakeTemplateRepository(
        private val templates: List<Template> = emptyList(),
    ) : TemplateRepository {
        override fun observeTemplates(): Flow<List<Template>> = flowOf(templates)
        override fun observeActivePeriodicTemplates(): Flow<List<Template>> = flowOf(emptyList())
        override suspend fun upsert(template: Template): Long = template.id
        override suspend fun delete(template: Template) = Unit
    }
}
