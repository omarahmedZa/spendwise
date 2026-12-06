package com.myexpenseslite.domain.usecase

import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.model.TemplateDefaultAction
import com.myexpenseslite.domain.model.TemplateRepeatPlan
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.domain.repository.AccountRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TemplateRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import java.time.LocalDate
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GenerateDueTemplateTransactionsUseCaseTest {

    @Test
    fun `template model has required fields and sensible defaults`() {
        val template = Template(
            title = "Rent",
            type = TransactionType.EXPENSE,
            amountMinor = MoneyMinor(100_00),
            accountId = 1L,
            categoryId = 2L,
            transferToAccountId = null,
            note = "Monthly rent",
            defaultAction = TemplateDefaultAction.SAVE,
            repeatPlan = TemplateRepeatPlan.PERIODIC,
        )

        assertEquals("Rent", template.title)
        assertEquals(TransactionType.EXPENSE, template.type)
        assertEquals(MoneyMinor(100_00), template.amountMinor)
        assertEquals(1L, template.accountId)
        assertEquals(2L, template.categoryId)
        assertNull(template.transferToAccountId)
        assertEquals("Monthly rent", template.note)
        assertEquals(TemplateDefaultAction.SAVE, template.defaultAction)
        assertEquals(TemplateRepeatPlan.PERIODIC, template.repeatPlan)
    }

    @Test
    fun `concurrent executions do not generate duplicate due transactions`() = runTest {
        val template = periodicTemplate()
        val templateRepo = FakeTemplateRepository(listOf(template))
        val txRepo = FakeTransactionRepository(templateRepo)
        val useCase = GenerateDueTemplateTransactionsUseCase(templateRepo, txRepo, FakeAccountRepository(), FakeCategoryRepository())

        val results = awaitAll(
            async { useCase.execute(LocalDate.of(2026, 11, 30)) },
            async { useCase.execute(LocalDate.of(2026, 11, 30)) },
        )

        assertEquals(1, txRepo.saved.size)
        assertEquals(1, results.sum())
        assertEquals(LocalDate.of(2026, 11, 1), txRepo.saved.single().date)
    }

    @Test
    fun `second execution after generation is dedupe-safe`() = runTest {
        val template = periodicTemplate()
        val templateRepo = FakeTemplateRepository(listOf(template))
        val txRepo = FakeTransactionRepository(templateRepo)
        val useCase = GenerateDueTemplateTransactionsUseCase(templateRepo, txRepo, FakeAccountRepository(), FakeCategoryRepository())

        val first = useCase.execute(LocalDate.of(2026, 11, 30))
        val second = useCase.execute(LocalDate.of(2026, 11, 30))

        assertEquals(1, first)
        assertEquals(0, second)
        assertEquals(1, txRepo.saved.size)
    }

    @Test
    fun `rerun after partial progress does not duplicate and advances template`() = runTest {
        val template = periodicTemplate()
        val templateRepo = FakeTemplateRepository(listOf(template))
        val txRepo = FakeTransactionRepository(templateRepo)
        txRepo.seed(
            Transaction(
                id = 1L,
                type = TransactionType.EXPENSE,
                amountMinor = MoneyMinor(10_00),
                date = LocalDate.of(2026, 11, 1),
                accountId = 1L,
                categoryId = 1L,
                templateId = 1L,
                templateScheduledDate = LocalDate.of(2026, 11, 1),
            )
        )
        val useCase = GenerateDueTemplateTransactionsUseCase(templateRepo, txRepo, FakeAccountRepository(), FakeCategoryRepository())

        val generated = useCase.execute(LocalDate.of(2026, 11, 30))

        assertEquals(0, generated)
        assertEquals(1, txRepo.saved.size)
        assertEquals(LocalDate.of(2026, 11, 1), templateRepo.current().single().lastGeneratedDate)
    }

    @Test
    fun `none repeat plan templates do not generate`() = runTest {
        val template = periodicTemplate().copy(repeatPlan = TemplateRepeatPlan.NONE)
        val templateRepo = FakeTemplateRepository(listOf(template))
        val txRepo = FakeTransactionRepository(templateRepo)
        val useCase = GenerateDueTemplateTransactionsUseCase(templateRepo, txRepo, FakeAccountRepository(), FakeCategoryRepository())

        val generated = useCase.execute(LocalDate.of(2026, 11, 30))

        assertEquals(0, generated)
        assertEquals(0, txRepo.saved.size)
    }

    private fun periodicTemplate(): Template = Template(
        id = 1L,
        title = "Monthly expense",
        type = TransactionType.EXPENSE,
        amountMinor = MoneyMinor(10_00),
        accountId = 1L,
        categoryId = 1L,
        defaultAction = TemplateDefaultAction.SAVE,
        repeatPlan = TemplateRepeatPlan.PERIODIC,
        startDate = LocalDate.of(2026, 11, 1),
        frequency = RecurrenceFrequency.MONTHLY,
        lastGeneratedDate = null,
        isActive = true,
    )

    @Test
    fun `archived account templates are skipped`() = runTest {
        val template = periodicTemplate()
        val templateRepo = FakeTemplateRepository(listOf(template))
        val txRepo = FakeTransactionRepository(templateRepo)
        val useCase = GenerateDueTemplateTransactionsUseCase(
            templateRepo,
            txRepo,
            FakeAccountRepository(listOf(Account(id = 1L, name = "Cash", isArchived = true))),
            FakeCategoryRepository(),
        )

        assertEquals(0, useCase.execute(LocalDate.of(2026, 11, 30)))
        assertEquals(0, txRepo.saved.size)
        assertEquals(LocalDate.of(2026, 11, 1), templateRepo.current().single().lastGeneratedDate)
    }

    @Test
    fun `archived category templates are skipped without a backlog`() = runTest {
        val template = periodicTemplate()
        val templateRepo = FakeTemplateRepository(listOf(template))
        val txRepo = FakeTransactionRepository(templateRepo)
        val useCase = GenerateDueTemplateTransactionsUseCase(
            templateRepo,
            txRepo,
            FakeAccountRepository(listOf(Account(id = 1L, name = "Cash"))),
            FakeCategoryRepository(listOf(Category(id = 1L, name = "Food", isArchived = true))),
        )

        assertEquals(0, useCase.execute(LocalDate.of(2026, 11, 30)))
        assertEquals(0, txRepo.saved.size)
        assertEquals(LocalDate.of(2026, 11, 1), templateRepo.current().single().lastGeneratedDate)
    }

    @Test
    fun `unarchiving resumes on the scheduled cadence without a backlog`() = runTest {
        val template = periodicTemplate()
        val templateRepo = FakeTemplateRepository(listOf(template))
        val txRepo = FakeTransactionRepository(templateRepo)
        GenerateDueTemplateTransactionsUseCase(
            templateRepo,
            txRepo,
            FakeAccountRepository(listOf(Account(id = 1L, name = "Cash"))),
            FakeCategoryRepository(listOf(Category(id = 1L, name = "Food", isArchived = true))),
        ).execute(LocalDate.of(2026, 11, 30))

        GenerateDueTemplateTransactionsUseCase(
            templateRepo,
            txRepo,
            FakeAccountRepository(listOf(Account(id = 1L, name = "Cash"))),
            FakeCategoryRepository(listOf(Category(id = 1L, name = "Food"))),
        ).execute(LocalDate.of(2026, 12, 15))

        assertEquals(listOf(LocalDate.of(2026, 12, 1)), txRepo.saved.map { it.date })
    }

    private class FakeCategoryRepository(
        private val categories: List<Category> = emptyList(),
    ) : CategoryRepository {
        override fun observeCategories(): Flow<List<Category>> = flowOf(categories)
        override fun observeCategory(id: Long): Flow<Category?> = flowOf(null)
        override fun observeAncestorChain(id: Long): Flow<List<Category>> = flowOf(emptyList())
        override fun observeSubtreeCategoryIds(id: Long): Flow<Set<Long>> = flowOf(emptySet())
        override suspend fun upsert(category: Category): Long = category.id
        override suspend fun delete(category: Category) = Unit
    }

    private class FakeTemplateRepository(initial: List<Template>) : TemplateRepository {
        private val state = MutableStateFlow(initial)
        fun current(): List<Template> = state.value
        override fun observeTemplates(): Flow<List<Template>> = state
        override fun observeActivePeriodicTemplates(): Flow<List<Template>> =
            state.map { templates -> templates.filter { it.isActive && it.repeatPlan == TemplateRepeatPlan.PERIODIC } }
        override suspend fun upsert(template: Template): Long {
            val id = if (template.id == 0L) (state.value.maxOfOrNull { it.id } ?: 0L) + 1 else template.id
            val saved = template.copy(id = id)
            state.value = state.value.filterNot { it.id == id } + saved
            return id
        }
        override suspend fun delete(template: Template) {
            state.value = state.value.filterNot { it.id == template.id }
        }
    }

    private class FakeTransactionRepository(
        private val templateRepo: FakeTemplateRepository,
    ) : TransactionRepository {
        val saved = mutableListOf<Transaction>()
        private val state = MutableStateFlow<List<Transaction>>(emptyList())

        fun seed(transaction: Transaction) {
            saved.add(transaction)
            state.value = saved.toList()
        }

        override fun observeById(id: Long): Flow<Transaction?> = state.map { it.firstOrNull { tx -> tx.id == id } }
        override fun observeTransactions(): Flow<List<Transaction>> = state
        override fun observeTransactionsByCategoryIdsAndDateRange(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = state.map { list ->
            list.filter { tx -> tx.categoryId in categoryIds && !tx.date.isBefore(start) && !tx.date.isAfter(end) }
        }
        override fun observeTransactionsForCategoriesInPeriod(
            categoryIds: Set<Long>,
            start: LocalDate,
            end: LocalDate,
        ): Flow<List<Transaction>> = observeTransactionsByCategoryIdsAndDateRange(categoryIds, start, end)
        override suspend fun upsert(transaction: Transaction): Long {
            val id = if (transaction.id == 0L) (saved.maxOfOrNull { it.id } ?: 0L) + 1 else transaction.id
            val tx = transaction.copy(id = id)
            saved.removeAll { it.id == id }
            saved.add(tx)
            state.value = saved.toList()
            return id
        }
        override suspend fun recordTemplateOccurrence(
            transaction: Transaction,
            templateId: Long,
            scheduledDate: LocalDate,
        ): Boolean {
            val existing = saved.any {
                it.templateId == templateId && it.templateScheduledDate == scheduledDate
            }
            if (!existing) {
                val id = (saved.maxOfOrNull { it.id } ?: 0L) + 1
                saved.add(transaction.copy(id = id))
                state.value = saved.toList()
            }
            val template = templateRepo.current().firstOrNull { it.id == templateId }
            if (template != null) {
                templateRepo.upsert(template.copy(lastGeneratedDate = scheduledDate))
            }
            return !existing
        }
        override suspend fun delete(transaction: Transaction) {
            saved.removeAll { it.id == transaction.id }
            state.value = saved.toList()
        }
    }
}

private class FakeAccountRepository(
    private val accounts: List<Account> = listOf(Account(id = 1L, name = "Cash")),
) : AccountRepository {
    override fun observeAccounts(): Flow<List<Account>> = flowOf(accounts)
    override fun observeAccount(id: Long): Flow<Account?> = flowOf(accounts.firstOrNull { it.id == id })
    override suspend fun upsert(account: Account): Long = account.id
    override suspend fun delete(account: Account) = Unit
}
