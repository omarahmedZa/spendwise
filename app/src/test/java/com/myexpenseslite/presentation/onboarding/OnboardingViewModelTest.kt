package com.myexpenseslite.presentation.onboarding

import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
class OnboardingViewModelTest {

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
    fun `completeOnboarding retries without duplicating seeded account and categories`() = runTest(dispatcher) {
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "USD"
        every { prefs.isOnboardingCompleted() } returns false
        every { prefs.setOnboardingCompleted(any()) } just runs

        val accountRepo = FakeAccountRepository(
            initialAccounts = listOf(Account(id = 1L, name = "Main account")),
        )
        val categoryRepo = FakeCategoryRepository(
            initialCategories = listOf(Category(id = 10L, name = "Food")),
        )

        val vm = OnboardingViewModel(prefs, accountRepo, categoryRepo)
        // Simulate interruption after partial seed: account+Food already exist, other categories missing.
        vm.onAccountNameChange("Main account")
        vm.completeOnboarding()
        advanceUntilIdle()

        assertEquals(1, accountRepo.accounts.size)
        assertEquals("Main account", accountRepo.accounts.single().name)
        assertEquals(
            listOf("Food", "Transport", "Housing", "Utilities", "Health"),
            categoryRepo.categories.map { it.name },
        )
        verify(exactly = 1) { prefs.setOnboardingCompleted("USD") }
        assertTrue(vm.uiState.value.completed)
    }

    @Test
    fun `completeOnboarding is no-op when onboarding already completed`() = runTest(dispatcher) {
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "USD"
        every { prefs.isOnboardingCompleted() } returns true

        val accountRepo = FakeAccountRepository()
        val categoryRepo = FakeCategoryRepository()
        val vm = OnboardingViewModel(prefs, accountRepo, categoryRepo)

        vm.completeOnboarding()
        advanceUntilIdle()

        assertTrue(accountRepo.accounts.isEmpty())
        assertTrue(categoryRepo.categories.isEmpty())
        verify(exactly = 0) { prefs.setOnboardingCompleted(any()) }
        assertTrue(vm.uiState.value.completed)
    }

    @Test
    fun `exposes full currency catalog and supports search`() = runTest(dispatcher) {
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "USD"

        val vm = OnboardingViewModel(prefs, FakeAccountRepository(), FakeCategoryRepository())
        val codes = vm.uiState.value.availableCurrencies.map { it.code }

        assertTrue(codes.contains("USD"))
        assertTrue(codes.contains("EUR"))
        assertTrue(codes.contains("JPY"))
        assertTrue(codes.contains("KWD"))
        assertTrue(codes.size >= 150)

        vm.onCurrencySearchQueryChange("kuwait")
        advanceUntilIdle()
        val filtered = vm.uiState.value.availableCurrencies
        assertTrue(filtered.any { it.code == "KWD" })
        assertTrue(filtered.none { it.code == "USD" })
    }

    @Test
    fun `completeOnboarding seeds main account with opening balance`() = runTest(dispatcher) {
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "USD"
        every { prefs.isOnboardingCompleted() } returns false
        every { prefs.setOnboardingCompleted(any()) } just runs

        val accountRepo = FakeAccountRepository()
        val categoryRepo = FakeCategoryRepository()
        val vm = OnboardingViewModel(prefs, accountRepo, categoryRepo)

        vm.onInitialBalanceChange("123.45")
        vm.completeOnboarding()
        advanceUntilIdle()

        assertEquals(1, accountRepo.accounts.size)
        assertEquals(MoneyMinor(12345), accountRepo.accounts.single().initialBalanceMinor)
    }

    @Test
    fun `completeOnboarding rejects invalid opening balance`() = runTest(dispatcher) {
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "USD"
        every { prefs.isOnboardingCompleted() } returns false

        val accountRepo = FakeAccountRepository()
        val categoryRepo = FakeCategoryRepository()
        val vm = OnboardingViewModel(prefs, accountRepo, categoryRepo)

        vm.onInitialBalanceChange("not-a-number")
        vm.completeOnboarding()
        advanceUntilIdle()

        assertTrue(accountRepo.accounts.isEmpty())
        assertFalse(vm.uiState.value.canComplete)
        assertEquals("Invalid amount", vm.uiState.value.balanceError)
    }

    @Test
    fun `completeOnboarding parses opening balance with selected currency fraction digits`() = runTest(dispatcher) {
        val prefs = mockk<UserPreferencesRepository>()
        every { prefs.getCurrencyCode() } returns "JPY"
        every { prefs.isOnboardingCompleted() } returns false
        every { prefs.setOnboardingCompleted(any()) } just runs

        val accountRepo = FakeAccountRepository()
        val categoryRepo = FakeCategoryRepository()
        val vm = OnboardingViewModel(prefs, accountRepo, categoryRepo)

        vm.onCurrencySelect("JPY")
        vm.onInitialBalanceChange("500")
        vm.completeOnboarding()
        advanceUntilIdle()

        assertEquals(MoneyMinor(500), accountRepo.accounts.single().initialBalanceMinor)
    }

    private class FakeAccountRepository(
        initialAccounts: List<Account> = emptyList(),
    ) : AccountRepository {
        val accounts = initialAccounts.toMutableList()
        private var nextId = (accounts.maxOfOrNull { it.id } ?: 0L) + 1L

        override fun observeAccounts(): Flow<List<Account>> = flowOf(accounts.toList())
        override fun observeAccount(id: Long): Flow<Account?> = flowOf(accounts.firstOrNull { it.id == id })
        override suspend fun upsert(account: Account): Long {
            val id = if (account.id == 0L) nextId++ else account.id
            val existing = accounts.indexOfFirst { it.id == id }
            val record = account.copy(id = id)
            if (existing >= 0) accounts[existing] = record else accounts.add(record)
            return id
        }
        override suspend fun delete(account: Account) { accounts.removeAll { it.id == account.id } }
    }

    private class FakeCategoryRepository(
        initialCategories: List<Category> = emptyList(),
    ) : CategoryRepository {
        val categories = initialCategories.toMutableList()
        private var nextId = (categories.maxOfOrNull { it.id } ?: 0L) + 1L

        override fun observeCategories(): Flow<List<Category>> = flowOf(categories.toList())
        override fun observeCategory(id: Long): Flow<Category?> = flowOf(categories.firstOrNull { it.id == id })
        override fun observeAncestorChain(id: Long): Flow<List<Category>> = flowOf(emptyList())
        override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> = flowOf(setOf(id))
        override suspend fun upsert(category: Category): Long {
            val id = if (category.id == 0L) nextId++ else category.id
            val existing = categories.indexOfFirst { it.id == id }
            val record = category.copy(id = id)
            if (existing >= 0) categories[existing] = record else categories.add(record)
            return id
        }
        override suspend fun delete(category: Category) { categories.removeAll { it.id == category.id } }
    }
}
