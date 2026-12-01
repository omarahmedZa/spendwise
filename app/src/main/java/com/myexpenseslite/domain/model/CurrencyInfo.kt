package com.myexpenseslite.domain.model

data class CurrencyInfo(
    val code: String,
    val displayName: String,
    val symbol: String,
    val fractionDigits: Int,
)
