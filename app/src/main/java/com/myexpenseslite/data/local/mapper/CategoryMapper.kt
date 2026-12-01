package com.myexpenseslite.data.local.mapper

import com.myexpenseslite.data.local.entity.CategoryEntity
import com.myexpenseslite.domain.model.Category

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    parentId = parentId,
    isArchived = isArchived,
    icon = icon,
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    parentId = parentId,
    isArchived = isArchived,
    icon = icon,
)
