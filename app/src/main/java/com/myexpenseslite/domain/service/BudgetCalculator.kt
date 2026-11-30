package com.myexpenseslite.domain.service

import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetImpact
import com.myexpenseslite.domain.model.BudgetPeriod
import com.myexpenseslite.domain.model.BudgetPeriodSummary
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import javax.inject.Inject

class BudgetCalculator @Inject constructor() {

    fun periodFor(budget: Budget, date: LocalDate): BudgetPeriod? {
        if (date.isBefore(budget.startDate)) return null
        budget.endDate?.let { if (date.isAfter(it)) return null }

        return when (budget.periodType) {
            BudgetPeriodType.CUSTOM_RANGE -> {
                val end = budget.endDate ?: return null
                BudgetPeriod(start = budget.startDate, end = end, label = customLabel(budget.startDate, end))
            }
            BudgetPeriodType.WEEKLY -> presetPeriod(budget, date, ChronoUnit.WEEKS)
            BudgetPeriodType.MONTHLY -> presetPeriod(budget, date, ChronoUnit.MONTHS)
            BudgetPeriodType.QUARTERLY -> quarterlyPeriod(budget, date)
            BudgetPeriodType.YEARLY -> presetPeriod(budget, date, ChronoUnit.YEARS)
        }
    }

    fun calculate(
        budget: Budget,
        period: BudgetPeriod,
        transactions: List<Transaction>,
        previousClosing: MoneyMinor = MoneyMinor.ZERO,
        categoryIds: Set<Long> = setOf(budget.categoryId),
    ): BudgetPeriodSummary {
        val spentMinor = transactions
            .asSequence()
            .filter { it.type == TransactionType.EXPENSE }
            .filter { it.categoryId in categoryIds }
            .filter { !it.date.isBefore(period.start) && !it.date.isAfter(period.end) }
            .fold(MoneyMinor.ZERO) { acc, tx -> acc + tx.amountMinor }

        val rolloverMinor = rolloverIn(budget.rolloverMode, previousClosing)
        val availableMinor = budget.amountMinor + rolloverMinor
        val remainingMinor = availableMinor - spentMinor

        return BudgetPeriodSummary(
            budgetId = budget.id,
            categoryId = budget.categoryId,
            period = period,
            baseMinor = budget.amountMinor,
            rolloverMinor = rolloverMinor,
            availableMinor = availableMinor,
            spentMinor = spentMinor,
            remainingMinor = remainingMinor,
        )
    }

    fun impact(summary: BudgetPeriodSummary, draftExpense: MoneyMinor): BudgetImpact {
        val remainingAfter = summary.remainingMinor - draftExpense
        val isOverBudget = remainingAfter.cents < 0
        val overBy = if (isOverBudget) MoneyMinor(-remainingAfter.cents) else MoneyMinor.ZERO
        return BudgetImpact(
            remainingNow = summary.remainingMinor,
            remainingAfter = remainingAfter,
            isOverBudget = isOverBudget,
            overBy = overBy,
        )
    }

    private fun rolloverIn(mode: RolloverMode, previousClosing: MoneyMinor): MoneyMinor {
        return when (mode) {
            RolloverMode.NONE -> MoneyMinor.ZERO
            RolloverMode.CARRY_UNUSED -> if (previousClosing.cents > 0) previousClosing else MoneyMinor.ZERO
            RolloverMode.CARRY_OVERSPEND -> if (previousClosing.cents < 0) previousClosing else MoneyMinor.ZERO
            RolloverMode.BOTH -> previousClosing
        }
    }

    private fun presetPeriod(budget: Budget, date: LocalDate, unit: ChronoUnit): BudgetPeriod {
        val n = periodIndex(budget.startDate, date, unit)
        val start = addUnits(budget.startDate, n, unit)
        val scheduledEnd = addUnits(budget.startDate, n + 1, unit).minusDays(1)
        val end = budget.endDate?.let { if (scheduledEnd.isAfter(it)) it else scheduledEnd } ?: scheduledEnd
        return BudgetPeriod(start = start, end = end, label = presetLabel(start, end, unit))
    }

    private fun quarterlyPeriod(budget: Budget, date: LocalDate): BudgetPeriod {
        val months = ChronoUnit.MONTHS.between(budget.startDate, date)
        var n = Math.floorDiv(months, 3)
        var start = budget.startDate.plusMonths(n * 3)
        var end = budget.startDate.plusMonths((n + 1) * 3).minusDays(1)
        if (date.isAfter(end)) {
            n += 1
            start = budget.startDate.plusMonths(n * 3)
            end = budget.startDate.plusMonths((n + 1) * 3).minusDays(1)
        }
        if (date.isBefore(start)) {
            n -= 1
            start = budget.startDate.plusMonths(n * 3)
            end = budget.startDate.plusMonths((n + 1) * 3).minusDays(1)
        }
        val clippedEnd = budget.endDate?.let { if (end.isAfter(it)) it else end } ?: end
        return BudgetPeriod(start = start, end = clippedEnd, label = presetLabel(start, clippedEnd, ChronoUnit.MONTHS, quarterly = true))
    }

    private fun periodIndex(startDate: LocalDate, date: LocalDate, unit: ChronoUnit): Long {
        var n = when (unit) {
            ChronoUnit.WEEKS -> ChronoUnit.WEEKS.between(startDate, date)
            ChronoUnit.MONTHS -> ChronoUnit.MONTHS.between(startDate, date)
            ChronoUnit.YEARS -> ChronoUnit.YEARS.between(startDate, date)
            else -> 0L
        }
        if (n < 0) n = 0
        var start = addUnits(startDate, n, unit)
        var end = addUnits(startDate, n + 1, unit).minusDays(1)
        while (date.isAfter(end)) {
            n += 1
            start = addUnits(startDate, n, unit)
            end = addUnits(startDate, n + 1, unit).minusDays(1)
        }
        while (date.isBefore(start)) {
            n -= 1
            start = addUnits(startDate, n, unit)
            end = addUnits(startDate, n + 1, unit).minusDays(1)
        }
        return n
    }

    private fun addUnits(startDate: LocalDate, n: Long, unit: ChronoUnit): LocalDate = when (unit) {
        ChronoUnit.WEEKS -> startDate.plusWeeks(n)
        ChronoUnit.MONTHS -> startDate.plusMonths(n)
        ChronoUnit.YEARS -> startDate.plusYears(n)
        else -> error("Unsupported unit: $unit")
    }

    private fun presetLabel(start: LocalDate, end: LocalDate, unit: ChronoUnit, quarterly: Boolean = false): String {
        return when {
            quarterly -> "Q${((start.monthValue - 1) / 3) + 1} ${start.year}"
            unit == ChronoUnit.MONTHS && start.dayOfMonth == 1 && end == start.plusMonths(1).minusDays(1) ->
                start.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.US))
            unit == ChronoUnit.YEARS && start.dayOfMonth == 1 && start.monthValue == 1 && end == start.plusYears(1).minusDays(1) ->
                start.year.toString()
            else -> "${start.format(ISO_LABEL)} – ${end.format(ISO_LABEL)}"
        }
    }

    private fun customLabel(start: LocalDate, end: LocalDate): String =
        "${start.format(ISO_LABEL)} – ${end.format(ISO_LABEL)}"

    private companion object {
        val ISO_LABEL: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    }
}
