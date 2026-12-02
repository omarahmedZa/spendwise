package com.myexpenseslite.data.export

import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class CsvExporterTest {

    private val exporter = CsvExporter()

    private val transactionsFixture = listOf(
        CsvExportRow(
            date = LocalDate.of(2026, 11, 30),
            time = LocalTime.of(14, 30),
            type = "EXPENSE",
            amountMinor = 4500L,
            category = "Groceries",
            account = "Cash",
        )
    )

    @Test
    fun `csv export includes header and transaction rows`() {
        val csv = exporter.export(transactionsFixture)
        assertTrue(csv.lineSequence().first().contains("date,type,amount_minor,category,account,time"))
        assertTrue(csv.contains("2026-11-30,EXPENSE,4500,Groceries,Cash,14:30"))
    }
}
