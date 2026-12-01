package com.myexpenseslite.data.local.mapper

import com.myexpenseslite.data.local.entity.SavingsGoalEntity
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.SavingsGoal

fun SavingsGoalEntity.toDomain(): SavingsGoal = SavingsGoal(
    id = id,
    name = name,
    targetAmountMinor = MoneyMinor(targetAmountMinor),
    savedAmountMinor = MoneyMinor(savedAmountMinor),
    deadline = deadline,
    note = note,
)

fun SavingsGoal.toEntity(): SavingsGoalEntity = SavingsGoalEntity(
    id = id,
    name = name,
    targetAmountMinor = targetAmountMinor.cents,
    savedAmountMinor = savedAmountMinor.cents,
    deadline = deadline,
    note = note,
)
