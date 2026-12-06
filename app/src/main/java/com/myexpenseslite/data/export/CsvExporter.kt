package com.myexpenseslite.data.export

class CsvExporter {

    fun export(rows: List<CsvExportRow>, currencyCode: String? = null): String =
        exportTransactions(rows, currencyCode)

    fun exportTransactions(rows: List<CsvExportRow>, currencyCode: String? = null): String {
        val sb = StringBuilder()
        if (!currencyCode.isNullOrBlank()) {
            sb.append(CURRENCY_PREFIX).append(currencyCode).append('\n')
        }
        sb.append(HEADER)
        for (row in rows) {
            sb.append('\n')
            sb.append(row.date.toString())
            sb.append(',')
            sb.append(escape(row.type))
            sb.append(',')
            sb.append(row.amountMinor.toString())
            sb.append(',')
            sb.append(escape(row.category))
            sb.append(',')
            sb.append(escape(row.account))
            sb.append(',')
            sb.append(row.time?.format(TIME_FORMATTER).orEmpty())
            sb.append(',')
            sb.append(escape(row.note.orEmpty()))
            sb.append(',')
            sb.append(escape(row.transferToAccount.orEmpty()))
        }
        sb.append('\n')
        return sb.toString()
    }

    private fun escape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') ||
            value.contains('\n') || value.contains('\r')
        if (!needsQuotes) return value
        return "\"" + value.replace("\"", "\"\"") + "\""
    }

    companion object {
        const val CURRENCY_PREFIX = "# spendwise_currency="
        const val HEADER = "date,type,amount_minor,category,account,time,note,transfer_to"
        private val TIME_FORMATTER = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
    }
}
