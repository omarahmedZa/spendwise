package com.myexpenseslite.data.local.mapper

import com.myexpenseslite.data.local.entity.BudgetPeriodSummaryEntity
import com.myexpenseslite.domain.model.BudgetPeriod
import com.myexpenseslite.domain.model.BudgetPeriodSummary
import com.myexpenseslite.domain.model.MoneyMinor

fun BudgetPeriodSummaryEntity.toDomain(): BudgetPeriodSummary = BudgetPeriodSummary(
    budgetId = budgetId,
    categoryId = categoryId,
    period = BudgetPeriod(
        start = periodStart,
        end = periodEnd,
        label = periodLabel,
    ),
    baseMinor = MoneyMinor(baseMinor),
    rolloverMinor = MoneyMinor(rolloverMinor),
    availableMinor = MoneyMinor(availableMinor),
    spentMinor = MoneyMinor(spentMinor),
    remainingMinor = MoneyMinor(remainingMinor),
)

fun BudgetPeriodSummary.toEntity(id: Long = 0L): BudgetPeriodSummaryEntity = BudgetPeriodSummaryEntity(
    id = id,
    budgetId = budgetId,
    categoryId = categoryId,
    periodStart = period.start,
    periodEnd = period.end,
    periodLabel = period.label,
    baseMinor = baseMinor.cents,
    rolloverMinor = rolloverMinor.cents,
    availableMinor = availableMinor.cents,
    spentMinor = spentMinor.cents,
    remainingMinor = remainingMinor.cents,
)
