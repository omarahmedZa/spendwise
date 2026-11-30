package com.myexpenseslite.data.export

import java.time.LocalDate

data class CsvExportRow(
    val date: LocalDate,
    val type: String,
    val amountMinor: Long,
    val category: String,
    val account: String,
)
