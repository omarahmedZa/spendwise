package com.myexpenseslite.domain.usecase

import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriod
import com.myexpenseslite.domain.model.BudgetPeriodSummary
import com.myexpenseslite.domain.model.BudgetStatus
import com.myexpenseslite.domain.model.Category
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.repository.BudgetRepository
import com.myexpenseslite.domain.repository.CategoryRepository
import com.myexpenseslite.domain.repository.TransactionRepository
import com.myexpenseslite.domain.service.BudgetCalculator
import com.myexpenseslite.domain.model.BudgetOverviewItem
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveBudgetOverviewUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val budgetCalculator: BudgetCalculator,
) {
    fun execute(date: LocalDate): Flow<List<BudgetOverviewItem>> {
        return budgetRepository.observeBudgets().flatMapLatest { budgets ->
            if (budgets.isEmpty()) return@flatMapLatest flowOf(emptyList())
            val itemFlows = budgets.map { budget -> observeItem(budget, date) }
            combine(itemFlows) { items ->
                items.filterNotNull().sortedWith(
                    compareBy<BudgetOverviewItem> { it.status.sortOrder() }
                        .thenBy { it.category.name.lowercase() }
                        .thenBy { it.category.id },
                )
            }
        }
    }

    private fun observeItem(budget: Budget, date: LocalDate): Flow<BudgetOverviewItem?> {
        // Show future and ended budgets too. Use the current period when possible; for a
        // future budget show its first period, and for an ended budget show its final period.
        val fallbackDate = when {
            date.isBefore(budget.startDate) -> budget.startDate
            budget.endDate != null && date.isAfter(budget.endDate) -> budget.endDate
            else -> budget.startDate
        }
        val period = budgetCalculator.periodFor(budget, date)
            ?: budgetCalculator.periodFor(budget, fallbackDate)
            ?: return flowOf(null)
        return categoryRepository.observeCategory(budget.categoryId).flatMapLatest { category ->
            if (category == null) return@flatMapLatest flowOf(null)
            categoryRepository.observeSubtreeCategoryIds(budget.categoryId).flatMapLatest { subtreeIds ->
                transactionRepository.observeTransactionsByCategoryIdsAndDateRange(
                    categoryIds = subtreeIds,
                    start = budget.startDate,
                    end = period.end,
                ).map { transactions ->
                    val summary = summaryWithRollover(budget, period, transactions, subtreeIds)
                    BudgetOverviewItem(
                        budget = budget,
                        category = category,
                        period = summary.period,
                        baseMinor = summary.baseMinor,
                        rolloverInMinor = summary.rolloverMinor,
                        availableMinor = summary.availableMinor,
                        spentMinor = summary.spentMinor,
                        remainingMinor = summary.remainingMinor,
                        status = statusFor(summary),
                    )
                }
            }
        }
    }

    private fun summaryWithRollover(
        budget: Budget,
        targetPeriod: BudgetPeriod,
        transactions: List<com.myexpenseslite.domain.model.Transaction>,
        categoryIds: Set<Long>,
    ): BudgetPeriodSummary {
        var previousClosing = MoneyMinor.ZERO
        var period = budgetCalculator.periodFor(budget, budget.startDate)
        var summary = budgetCalculator.calculate(
            budget = budget,
            period = requireNotNull(period),
            transactions = transactions,
            previousClosing = previousClosing,
            categoryIds = categoryIds,
        )
        while (period != null && period.start < targetPeriod.start) {
            previousClosing = summary.remainingMinor
            val nextDate = period.end.plusDays(1)
            period = budgetCalculator.periodFor(budget, nextDate)
            if (period == null) break
            summary = budgetCalculator.calculate(budget, period, transactions, previousClosing, categoryIds)
            if (period.start == targetPeriod.start) return summary
        }
        return if (period != null && period.start == targetPeriod.start) {
            summary
        } else {
            budgetCalculator.calculate(budget, targetPeriod, transactions, previousClosing, categoryIds)
        }
    }

    private fun statusFor(summary: BudgetPeriodSummary): BudgetStatus {
        if (summary.remainingMinor.cents < 0) return BudgetStatus.OVER_BUDGET
        if (summary.spentMinor.cents == 0L && summary.rolloverMinor.cents == 0L) {
            return BudgetStatus.NO_ACTIVITY
        }
        val available = summary.availableMinor.cents
        if (available > 0 && summary.spentMinor.cents * 5 >= available * 4) {
            return BudgetStatus.NEAR_LIMIT
        }
        return BudgetStatus.ON_TRACK
    }

    private fun BudgetStatus.sortOrder(): Int = when (this) {
        BudgetStatus.OVER_BUDGET -> 0
        BudgetStatus.NEAR_LIMIT -> 1
        BudgetStatus.ON_TRACK -> 2
        BudgetStatus.NO_ACTIVITY -> 3
    }
}
