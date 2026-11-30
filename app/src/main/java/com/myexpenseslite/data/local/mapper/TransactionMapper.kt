package com.myexpenseslite.data.local.mapper

import com.myexpenseslite.data.local.entity.TransactionEntity
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Transaction

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    type = type,
    amountMinor = MoneyMinor(amountMinor),
    date = date,
    accountId = accountId,
    categoryId = categoryId,
    transferToAccountId = transferToAccountId,
    note = note,
    recurringRuleId = recurringRuleId,
    recurringScheduledDate = recurringScheduledDate,
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    type = type,
    amountMinor = amountMinor.cents,
    date = date,
    accountId = accountId,
    categoryId = categoryId,
    transferToAccountId = transferToAccountId,
    note = note,
    recurringRuleId = recurringRuleId,
    recurringScheduledDate = recurringScheduledDate,
)
