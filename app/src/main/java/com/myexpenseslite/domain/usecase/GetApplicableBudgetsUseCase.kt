package com.myexpenseslite.domain.usecase

import com.myexpenseslite.domain.model.ApplicableBudget
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriod
import com.myexpenseslite.domain.model.BudgetScope
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.domain.service.BudgetCalculator
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class GetApplicableBudgetsUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository,
    private val budgetCalculator: BudgetCalculator,
) {
    fun execute(
        categoryId: Long,
        date: LocalDate,
        excludeTransactionId: Long? = null,
    ): Flow<List<ApplicableBudget>> {
        return categoryRepository.observeCategory(categoryId).flatMapLatest { category ->
            if (category == null) return@flatMapLatest flowOf(emptyList())
            categoryRepository.observeAncestorChain(categoryId).flatMapLatest { ancestors ->
                val relevantCategories = listOf(category) + ancestors
                val budgetFlows = relevantCategories.map { cat ->
                    budgetRepository.observeBudgetsForCategory(cat.id).map { budgets -> cat to budgets }
                }
                if (budgetFlows.isEmpty()) return@flatMapLatest flowOf(emptyList())
                combine(budgetFlows) { pairs ->
                    pairs.flatMap { (cat, budgets) ->
                        budgets.mapNotNull { budget ->
                            val period = budgetCalculator.periodFor(budget, date) ?: return@mapNotNull null
                            ActiveBudget(category = cat, budget = budget, period = period)
                        }
                    }
                }.flatMapLatest { activeBudgets ->
                    if (activeBudgets.isEmpty()) return@flatMapLatest flowOf(emptyList())
                    val detailFlows = activeBudgets.map { active ->
                        observeApplicableBudget(active, categoryId, date, excludeTransactionId)
                    }
                    combine(detailFlows) { details ->
                        details.toList().sortedBy { it.scope.sortOrder() }
                    }
                }
            }
        }
    }

    private fun observeApplicableBudget(
        active: ActiveBudget,
        selectedCategoryId: Long,
        date: LocalDate,
        excludeTransactionId: Long?,
    ): Flow<ApplicableBudget> {
        return categoryRepository.observeSubtreeCategoryIds(active.budget.categoryId).flatMapLatest { subtreeIds ->
            transactionRepository.observeTransactionsByCategoryIdsAndDateRange(
                categoryIds = subtreeIds,
                start = active.budget.startDate,
                end = active.period.end,
            ).map { allTransactions ->
                val transactions = excludeTransactionId?.let { id ->
                    allTransactions.filterNot { it.id == id }
                } ?: allTransactions
                val summary = summaryWithRollover(active.budget, active.period, transactions, subtreeIds)
                ApplicableBudget(
                    budget = active.budget,
                    category = active.category,
                    scope = if (active.category.id == selectedCategoryId) {
                        BudgetScope.DIRECT
                    } else {
                        BudgetScope.ANCESTOR_ROLLUP
                    },
                    summary = summary,
                )
            }
        }
    }

    private fun summaryWithRollover(
        budget: Budget,
        targetPeriod: BudgetPeriod,
        transactions: List<com.myexpenseslite.domain.model.Transaction>,
        categoryIds: Set<Long>,
    ) = run {
        var previousClosing = MoneyMinor.ZERO
        var period = budgetCalculator.periodFor(budget, budget.startDate)
        var summary = budgetCalculator.calculate(budget, requireNotNull(period), transactions, previousClosing, categoryIds)
        while (period != null && period.start < targetPeriod.start) {
            previousClosing = summary.remainingMinor
            val nextDate = period.end.plusDays(1)
            period = budgetCalculator.periodFor(budget, nextDate)
            if (period == null) break
            summary = budgetCalculator.calculate(budget, period, transactions, previousClosing, categoryIds)
            if (period.start == targetPeriod.start) return@run summary
        }
        if (period != null && period.start == targetPeriod.start) summary
        else budgetCalculator.calculate(budget, targetPeriod, transactions, previousClosing, categoryIds)
    }

    private fun BudgetScope.sortOrder(): Int = when (this) {
        BudgetScope.DIRECT -> 0
        BudgetScope.ANCESTOR_ROLLUP -> 1
    }

    private data class ActiveBudget(
        val category: Category,
        val budget: Budget,
        val period: BudgetPeriod,
    )
}
