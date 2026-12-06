package com.myexpenseslite.data.export

import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    fun `times keep their seconds through export and import`() {
        val rows = listOf(
            CsvExportRow(
                date = LocalDate.of(2026, 12, 6),
                time = LocalTime.of(9, 30, 45),
                type = TransactionType.EXPENSE.name,
                amountMinor = 100,
                category = "Food",
                account = "Main",
            ),
        )

        val parsed = importer.parse(exporter.export(rows))

        assertEquals(LocalTime.of(9, 30, 45), parsed.rows.single().time)
    }

    @Test
    fun `transfer_to is ignored on non-transfer rows`() {
        val csv = """
            date,type,amount_minor,category,account,time,note,transfer_to
            2026-12-06,EXPENSE,100,Food,Main,,,Savings
        """.trimIndent()

        val parsed = importer.parse(csv)

        assertEquals(1, parsed.rows.size)
        assertNull(parsed.rows.single().transferToAccountName)
    }

    @Test
    fun `currency metadata keeps original line numbers`() {
        val csv = """
            # spendwise_currency=USD
            date,type,amount_minor,category,account,time,note,transfer_to
            not-a-date,EXPENSE,100,Food,Main,,,
        """.trimIndent()

        val parsed = importer.parse(csv)

        assertTrue(parsed.errors.any { it.startsWith("Line 3:") })
    }

    @Test
    fun `reordered and spaced headers are detected after currency metadata`() {
        val csv = """
            # spendwise_currency=USD
            type,date ,amount_minor,category,account
            EXPENSE,2026-12-06,100,Food,Main
        """.trimIndent()

        val parsed = importer.parse(csv)

        assertEquals("USD", parsed.currencyCode)
        assertEquals(1, parsed.rows.size)
        assertEquals(TransactionType.EXPENSE, parsed.rows.single().type)
    }

    @Test
    fun `currency metadata is optional for older files`() {
        val csv = "date,type,amount_minor,category,account,time\n2026-12-06,EXPENSE,100,Food,Main,\n"

        val parsed = importer.parse(csv)

        assertNull(parsed.currencyCode)
        assertEquals(1, parsed.rows.size)
    }
}
