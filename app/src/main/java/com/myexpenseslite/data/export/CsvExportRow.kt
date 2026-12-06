package com.myexpenseslite.data.export

import java.time.LocalDate
import java.time.LocalTime

data class CsvExportRow(
    val date: LocalDate,
    val time: LocalTime? = null,
    val type: String,
    val amountMinor: Long,
    val category: String,
    val account: String,
    val note: String? = null,
    val transferToAccount: String? = null,
)
