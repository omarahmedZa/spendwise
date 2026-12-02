package com.myexpenseslite.data.export

import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate
import java.time.LocalTime

data class CsvImportRow(
    val date: LocalDate,
    val time: LocalTime?,
    val type: TransactionType,
    val amountMinor: Long,
    val categoryName: String?,
    val accountName: String,
)

data class CsvImportResult(
    val rows: List<CsvImportRow>,
    val errors: List<String>,
)

class CsvImporter {

    fun parse(text: String): CsvImportResult {
        val records = parseCsv(text.removePrefix("\uFEFF"))
        if (records.isEmpty()) return CsvImportResult(emptyList(), listOf("The file is empty."))

        val header = records.first().map { it.trim().lowercase() }
        val dateIndex = header.indexOf("date")
        val typeIndex = header.indexOf("type")
        val amountIndex = header.indexOf("amount_minor")
        val categoryIndex = header.indexOf("category")
        val accountIndex = header.indexOf("account")
        val timeIndex = header.indexOf("time")

        if (dateIndex < 0 || typeIndex < 0 || amountIndex < 0 || categoryIndex < 0 || accountIndex < 0) {
            return CsvImportResult(
                emptyList(),
                listOf(
                    "The CSV needs date,type,amount_minor,category,account columns " +
                        "(and an optional time column).",
                ),
            )
        }

        val rows = mutableListOf<CsvImportRow>()
        val errors = mutableListOf<String>()
        records.drop(1).forEachIndexed { index, record ->
            val line = index + 2
            if (record.all { it.isBlank() }) return@forEachIndexed
            fun value(column: Int): String = record.getOrNull(column)?.trim().orEmpty()

            val date = runCatching { LocalDate.parse(value(dateIndex)) }.getOrNull()
            if (date == null) {
                errors += "Line $line: invalid date."
                return@forEachIndexed
            }
            val type = runCatching { TransactionType.valueOf(value(typeIndex).uppercase()) }.getOrNull()
            if (type == null) {
                errors += "Line $line: invalid transaction type."
                return@forEachIndexed
            }
            if (type == TransactionType.TRANSFER) {
                errors += "Line $line: transfers need a destination account and cannot be imported."
                return@forEachIndexed
            }
            val amount = value(amountIndex).toLongOrNull()?.takeIf { it > 0L }
            if (amount == null) {
                errors += "Line $line: amount_minor must be a positive integer."
                return@forEachIndexed
            }
            val account = value(accountIndex)
            if (account.isBlank()) {
                errors += "Line $line: account is required."
                return@forEachIndexed
            }
            val time = if (timeIndex >= 0) {
                value(timeIndex).takeIf { it.isNotEmpty() }?.let { raw ->
                    runCatching { LocalTime.parse(raw) }.getOrElse {
                        errors += "Line $line: invalid time."
                        return@forEachIndexed
                    }
                }
            } else {
                null
            }
            val category = value(categoryIndex).takeIf { it.isNotEmpty() }
            rows += CsvImportRow(
                date = date,
                time = time,
                type = type,
                amountMinor = amount,
                categoryName = category,
                accountName = account,
            )
        }
        return CsvImportResult(rows, errors)
    }

    private fun parseCsv(text: String): List<List<String>> {
        val records = mutableListOf<MutableList<String>>()
        var record = mutableListOf<String>()
        val cell = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                inQuotes && c == '"' && i + 1 < text.length && text[i + 1] == '"' -> {
                    cell.append('"')
                    i++
                }
                c == '"' -> inQuotes = !inQuotes
                !inQuotes && c == ',' -> {
                    record.add(cell.toString())
                    cell.clear()
                }
                !inQuotes && (c == '\n' || c == '\r') -> {
                    if (c == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                    record.add(cell.toString())
                    cell.clear()
                    if (record.any { it.isNotBlank() }) records.add(record)
                    record = mutableListOf()
                }
                else -> cell.append(c)
            }
            i++
        }
        if (cell.isNotEmpty() || record.isNotEmpty()) {
            record.add(cell.toString())
            if (record.any { it.isNotBlank() }) records.add(record)
        }
        return records
    }
}
