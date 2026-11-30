package com.myexpenseslite.data.local.mapper

import com.myexpenseslite.data.local.entity.RecurringRuleEntity
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.RecurringRule

fun RecurringRuleEntity.toDomain(): RecurringRule = RecurringRule(
    id = id,
    type = type,
    amountMinor = MoneyMinor(amountMinor),
    accountId = accountId,
    categoryId = categoryId,
    transferToAccountId = transferToAccountId,
    note = note,
    startDate = startDate,
    endDate = endDate,
    frequency = frequency,
    lastGeneratedDate = lastGeneratedDate,
    isActive = isActive,
)

fun RecurringRule.toEntity(): RecurringRuleEntity = RecurringRuleEntity(
    id = id,
    type = type,
    amountMinor = amountMinor.cents,
    accountId = accountId,
    categoryId = categoryId,
    transferToAccountId = transferToAccountId,
    note = note,
    startDate = startDate,
    endDate = endDate,
    frequency = frequency,
    lastGeneratedDate = lastGeneratedDate,
    isActive = isActive,
)
