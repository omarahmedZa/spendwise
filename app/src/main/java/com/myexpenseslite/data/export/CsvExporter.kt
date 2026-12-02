package com.myexpenseslite.data.export

class CsvExporter {

    fun export(rows: List<CsvExportRow>): String = exportTransactions(rows)

    fun exportTransactions(rows: List<CsvExportRow>): String {
        val sb = StringBuilder()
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
        const val HEADER = "date,type,amount_minor,category,account,time"
        private val TIME_FORMATTER = java.time.format.DateTimeFormatter.ofPattern("HH:mm")
    }
}
