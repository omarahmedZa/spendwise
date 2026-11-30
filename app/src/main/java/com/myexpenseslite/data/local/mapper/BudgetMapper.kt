package com.myexpenseslite.data.local.mapper

import com.myexpenseslite.data.local.entity.BudgetEntity
import com.myexpenseslite.domain.model.Budget
import com.myexpenseslite.domain.model.MoneyMinor

fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    categoryId = categoryId,
    amountMinor = MoneyMinor(amountMinor),
    periodType = periodType,
    startDate = startDate,
    endDate = endDate,
    rolloverMode = rolloverMode,
)

fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    categoryId = categoryId,
    amountMinor = amountMinor.cents,
    periodType = periodType,
    startDate = startDate,
    endDate = endDate,
    rolloverMode = rolloverMode,
)
