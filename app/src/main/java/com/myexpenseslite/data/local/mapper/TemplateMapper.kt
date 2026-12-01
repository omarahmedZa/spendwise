package com.myexpenseslite.data.local.mapper

import com.myexpenseslite.data.local.entity.TemplateEntity
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Template

fun TemplateEntity.toDomain(): Template = Template(
    id = id,
    title = title,
    type = type,
    amountMinor = MoneyMinor(amountMinor),
    accountId = accountId,
    categoryId = categoryId,
    transferToAccountId = transferToAccountId,
    note = note,
    defaultAction = defaultAction,
    repeatPlan = repeatPlan,
    startDate = startDate,
    endDate = endDate,
    frequency = frequency,
    lastGeneratedDate = lastGeneratedDate,
    isActive = isActive,
)

fun Template.toEntity(): TemplateEntity = TemplateEntity(
    id = id,
    title = title,
    type = type,
    amountMinor = amountMinor.cents,
    accountId = accountId,
    categoryId = categoryId,
    transferToAccountId = transferToAccountId,
    note = note,
    defaultAction = defaultAction,
    repeatPlan = repeatPlan,
    startDate = startDate,
    endDate = endDate,
    frequency = frequency,
    lastGeneratedDate = lastGeneratedDate,
    isActive = isActive,
)
