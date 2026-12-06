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
    val note: String? = null,
    val transferToAccountName: String? = null,
)

data class CsvImportResult(
    val rows: List<CsvImportRow>,
    val errors: List<String>,
    val currencyCode: String? = null,
)

class CsvImporter {

    fun parse(text: String): CsvImportResult {
        fun isHeaderRecord(record: List<String>): Boolean {
            val cells = record.map { it.trim().lowercase() }
            return REQUIRED_HEADERS.all { it in cells }
        }

        val normalized = text.removePrefix("\uFEFF")
        val lines = normalized.lines().toMutableList()
        val headerLine = lines.indexOfFirst { line ->
            runCatching { parseCsv(line).firstOrNull()?.let(::isHeaderRecord) == true }
                .getOrDefault(false)
        }
        val prefix = if (headerLine > 0) lines.take(headerLine).joinToString("\n") else ""
        val currencyCode = Regex("^\\s*#\\s*spendwise_currency=([A-Za-z]{3})\\s*$", RegexOption.MULTILINE)
            .find(prefix)
            ?.groupValues
            ?.get(1)
            ?.uppercase()
        if (headerLine > 0) {
            for (i in 0 until headerLine) {
                if (lines[i].isBlank() || lines[i].trimStart().startsWith("#")) lines[i] = ""
            }
        }
        val allRecords = parseCsv(lines.joinToString("\n"))
        val headerRecordIndex = allRecords.indexOfFirst { isHeaderRecord(it) }
        val lineOffset = if (headerLine >= 0) headerLine else headerRecordIndex.coerceAtLeast(0)
        val records = if (headerRecordIndex >= 0) allRecords.drop(headerRecordIndex) else allRecords
        if (records.isEmpty()) {
            return CsvImportResult(emptyList(), listOf("The file is empty."), currencyCode)
        }

        val header = records.first().map { it.trim().lowercase() }
        val dateIndex = header.indexOf("date")
        val typeIndex = header.indexOf("type")
        val amountIndex = header.indexOf("amount_minor")
        val categoryIndex = header.indexOf("category")
        val accountIndex = header.indexOf("account")
        val timeIndex = header.indexOf("time")
        val noteIndex = header.indexOf("note")
        val transferIndex = header.indexOf("transfer_to")

        if (dateIndex < 0 || typeIndex < 0 || amountIndex < 0 || categoryIndex < 0 || accountIndex < 0) {
            return CsvImportResult(
                emptyList(),
                listOf(
                    "The CSV needs date,type,amount_minor,category,account columns " +
                        "(with optional time, note, and transfer_to columns).",
                ),
                currencyCode,
            )
        }

        val rows = mutableListOf<CsvImportRow>()
        val errors = mutableListOf<String>()
        records.drop(1).forEachIndexed { index, record ->
            val line = index + lineOffset + 2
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
            val rawAmount = value(amountIndex).toLongOrNull()
            val amount = rawAmount?.takeIf { it != 0L && (it > 0L || type == TransactionType.EXPENSE) }
            if (amount == null) {
                errors += "Line $line: amount_minor must be non-zero and positive, " +
                    "except negative expense refunds."
                return@forEachIndexed
            }
            val account = value(accountIndex)
            if (account.isBlank()) {
                errors += "Line $line: account is required."
                return@forEachIndexed
            }
            val rawTransferTo = if (transferIndex >= 0) value(transferIndex).takeIf { it.isNotEmpty() } else null
            val transferTo = if (type == TransactionType.TRANSFER) rawTransferTo else null
            if (type == TransactionType.TRANSFER) {
                if (transferTo == null) {
                    errors += "Line $line: transfer_to is required for transfers."
                    return@forEachIndexed
                }
                if (transferTo.equals(account, ignoreCase = true)) {
                    errors += "Line $line: transfer_to must differ from account."
                    return@forEachIndexed
                }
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
            val category = if (type == TransactionType.TRANSFER) {
                null
            } else {
                value(categoryIndex).takeIf { it.isNotEmpty() }
            }
            rows += CsvImportRow(
                date = date,
                time = time,
                type = type,
                amountMinor = amount,
                categoryName = category,
                accountName = account,
                note = if (noteIndex >= 0) value(noteIndex).takeIf { it.isNotEmpty() } else null,
                transferToAccountName = transferTo,
            )
        }
        return CsvImportResult(rows, errors, currencyCode)
    }

    private companion object {
        val REQUIRED_HEADERS = listOf("date", "type", "amount_minor", "category", "account")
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
