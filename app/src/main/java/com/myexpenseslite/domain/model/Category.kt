package com.myexpenseslite.domain.model

data class Category(
    val id: Long = 0L,
    val name: String,
    val parentId: Long? = null,
    val isArchived: Boolean = false,
)
