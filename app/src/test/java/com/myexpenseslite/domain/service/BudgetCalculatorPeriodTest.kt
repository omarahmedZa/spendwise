package com.myexpenseslite.domain.service

import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RolloverMode
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BudgetCalculatorPeriodTest {
    private val calculator = BudgetCalculator()

    @Test
    fun `monthly period contains date and has inclusive end`() {
        val budget = monthlyBudget(start = LocalDate.of(2026, 11, 1), amount = 300_00)
        val period = calculator.periodFor(budget, LocalDate.of(2026, 11, 30))
        assertEquals(LocalDate.of(2026, 11, 1), period?.start)
        assertEquals(LocalDate.of(2026, 11, 30), period?.end)
    }

    @Test
    fun `custom range is inclusive`() {
        val budget = customBudget(start = LocalDate.of(2026, 11, 10), end = LocalDate.of(2026, 11, 20), amount = 100_00)
        assertNotNull(calculator.periodFor(budget, LocalDate.of(2026, 11, 20)))
        assertNull(calculator.periodFor(budget, LocalDate.of(2026, 11, 21)))
    }

    @Test
    fun `invalid custom range is rejected`() {
        assertFailsWith<IllegalArgumentException> {
            customBudget(start = LocalDate.of(2026, 11, 20), end = LocalDate.of(2026, 11, 10), amount = 100_00)
        }
    }

    @Test
    fun `preset period end is clipped to budget active end date`() {
        val budget = Budget(
            categoryId = 1L,
            amountMinor = MoneyMinor(300_00),
            periodType = BudgetPeriodType.MONTHLY,
            startDate = LocalDate.of(2026, 11, 1),
            endDate = LocalDate.of(2026, 11, 15),
            rolloverMode = RolloverMode.NONE,
        )

        val period = calculator.periodFor(budget, LocalDate.of(2026, 11, 10))

        assertEquals(LocalDate.of(2026, 11, 1), period?.start)
        assertEquals(LocalDate.of(2026, 11, 15), period?.end)
        assertNull(calculator.periodFor(budget, LocalDate.of(2026, 11, 16)))
    }

    private fun monthlyBudget(start: LocalDate, amount: Long): Budget = Budget(
        categoryId = 1L,
        amountMinor = MoneyMinor(amount),
        periodType = BudgetPeriodType.MONTHLY,
        startDate = start,
        endDate = null,
        rolloverMode = RolloverMode.NONE,
    )

    private fun customBudget(start: LocalDate, end: LocalDate, amount: Long): Budget = Budget(
        categoryId = 1L,
        amountMinor = MoneyMinor(amount),
        periodType = BudgetPeriodType.CUSTOM_RANGE,
        startDate = start,
        endDate = end,
        rolloverMode = RolloverMode.NONE,
    )

    private inline fun <reified T : Throwable> assertFailsWith(block: () -> Unit): T {
        try {
            block()
        } catch (e: Throwable) {
            if (e is T) return e
            throw AssertionError("Expected ${T::class.java.name} but got ${e.javaClass.name}", e)
        }
        throw AssertionError("Expected ${T::class.java.name} but no exception was thrown")
    }
}
