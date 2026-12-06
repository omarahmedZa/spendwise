package com.myexpenseslite.data.export

import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CsvRoundTripTest {

    private val exporter = CsvExporter()
    private val importer = CsvImporter()

    @Test
    fun `export and import preserve currency, notes, transfer destinations, and full paths`() {
        val rows = listOf(
            CsvExportRow(
                date = LocalDate.of(2026, 12, 6),
                time = LocalTime.of(9, 30),
                type = TransactionType.EXPENSE.name,
                amountMinor = 1250,
                category = "Food > Restaurant",
                account = "Main account",
                note = "Coffee + snack, 50% off",
            ),
            CsvExportRow(
                date = LocalDate.of(2026, 12, 6),
                type = TransactionType.TRANSFER.name,
                amountMinor = 5000,
                category = "",
                account = "Main account",
                note = "Move to savings",
                transferToAccount = "Savings",
            ),
        )

        val parsed = importer.parse(exporter.export(rows, "EUR"))

        assertEquals("EUR", parsed.currencyCode)
        assertEquals(2, parsed.rows.size)
        val expense = parsed.rows[0]
        assertEquals("Food > Restaurant", expense.categoryName)
        assertEquals("Coffee + snack, 50% off", expense.note)
        val transfer = parsed.rows[1]
        assertEquals(TransactionType.TRANSFER, transfer.type)
        assertEquals("Savings", transfer.transferToAccountName)
        assertNull(transfer.categoryName)
    }

    @Test
    fun `currency metadata is optional for older files`() {
        val csv = "date,type,amount_minor,category,account,time\n2026-12-06,EXPENSE,100,Food,Main,\n"

        val parsed = importer.parse(csv)

        assertNull(parsed.currencyCode)
        assertEquals(1, parsed.rows.size)
    }
}
