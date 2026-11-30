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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetCalculatorTest {
    private val calculator = BudgetCalculator()
    private val catFood = 10L
    private val accountId = 1L
    private val novPeriod = BudgetPeriod(
        start = LocalDate.of(2026, 11, 1),
        end = LocalDate.of(2026, 11, 30),
        label = "Nov 2026",
    )
    private val decPeriod = BudgetPeriod(
        start = LocalDate.of(2026, 12, 1),
        end = LocalDate.of(2026, 12, 31),
        label = "Dec 2026",
    )

    @Test
    fun `expenses count transfers excluded refunds reduce spent`() {
        val txs = listOf(
            expense(catFood, 120_00, nov(10)),
            transfer(50_00, nov(11)),
            expense(catFood, -20_00, nov(12)), // refund/negative expense
            income(catFood, 999_00, nov(13)),
        )
        val summary = calculator.calculate(monthlyFoodBudget(300_00), novPeriod, txs)
        assertEquals(MoneyMinor(100_00), summary.spentMinor)
        assertEquals(MoneyMinor(200_00), summary.remainingMinor)
    }

    @Test
    fun `rollover both uses previous closing once`() {
        val prevClosing = MoneyMinor(-20_00)
        val summary = calculator.calculate(
            budget = budget(rollover = RolloverMode.BOTH, amount = 300_00),
            period = decPeriod,
            transactions = emptyList(),
            previousClosing = prevClosing,
        )
        assertEquals(MoneyMinor(280_00), summary.availableMinor) // 300 + (-20)
    }

    @Test
    fun `impact reports over budget but remainingAfter can be negative`() {
        val summary = BudgetPeriodSummary(
            budgetId = 1L,
            categoryId = catFood,
            period = novPeriod,
            baseMinor = MoneyMinor(300_00),
            rolloverMinor = MoneyMinor.ZERO,
            availableMinor = MoneyMinor(300_00),
            spentMinor = MoneyMinor(220_00),
            remainingMinor = MoneyMinor(80_00),
        )
        val impact = calculator.impact(summary, MoneyMinor(90_00))
        assertTrue(impact.isOverBudget)
        assertEquals(MoneyMinor(-10_00), impact.remainingAfter)
        assertEquals(MoneyMinor(10_00), impact.overBy)
    }

    private fun nov(day: Int): LocalDate = LocalDate.of(2026, 11, day)

    private fun monthlyFoodBudget(amount: Long): Budget = Budget(
        id = 1L,
        categoryId = catFood,
        amountMinor = MoneyMinor(amount),
        periodType = BudgetPeriodType.MONTHLY,
        startDate = LocalDate.of(2026, 11, 1),
        endDate = null,
        rolloverMode = RolloverMode.NONE,
    )

    private fun budget(rollover: RolloverMode, amount: Long): Budget = Budget(
        id = 2L,
        categoryId = catFood,
        amountMinor = MoneyMinor(amount),
        periodType = BudgetPeriodType.MONTHLY,
        startDate = LocalDate.of(2026, 12, 1),
        endDate = null,
        rolloverMode = rollover,
    )

    private fun expense(categoryId: Long, amount: Long, date: LocalDate): Transaction = Transaction(
        type = TransactionType.EXPENSE,
        amountMinor = MoneyMinor(amount),
        date = date,
        accountId = accountId,
        categoryId = categoryId,
    )

    private fun transfer(amount: Long, date: LocalDate): Transaction = Transaction(
        type = TransactionType.TRANSFER,
        amountMinor = MoneyMinor(amount),
        date = date,
        accountId = accountId,
        transferToAccountId = 2L,
    )

    private fun income(categoryId: Long, amount: Long, date: LocalDate): Transaction = Transaction(
        type = TransactionType.INCOME,
        amountMinor = MoneyMinor(amount),
        date = date,
        accountId = accountId,
        categoryId = categoryId,
    )
}
