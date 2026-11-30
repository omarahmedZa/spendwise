package com.myexpenseslite.data.local.mapper

import com.myexpenseslite.data.local.entity.AccountEntity
import com.myexpenseslite.domain.model.Account
import com.myexpenseslite.domain.model.MoneyMinor

fun AccountEntity.toDomain(): Account = Account(
    id = id,
    name = name,
    initialBalanceMinor = MoneyMinor(initialBalanceMinor),
    isArchived = isArchived,
)

fun Account.toEntity(): AccountEntity = AccountEntity(
    id = id,
    name = name,
    initialBalanceMinor = initialBalanceMinor.cents,
    isArchived = isArchived,
)
