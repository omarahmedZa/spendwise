package com.myexpenseslite.data.export

import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvImporterTest {

    private val importer = CsvImporter()

    @Test
    fun `parses the exported format including time`() {
        val csv = """
            date,type,amount_minor,category,account,time
            2026-12-01,EXPENSE,1250,Food,Main account,14:30
            2026-12-02,INCOME,50000,Salary,"Bank, main",09:00
        """.trimIndent()

        val result = importer.parse(csv)

        assertTrue(result.errors.isEmpty())
        assertEquals(2, result.rows.size)
        assertEquals(LocalDate.of(2026, 12, 1), result.rows[0].date)
        assertEquals(LocalTime.of(14, 30), result.rows[0].time)
        assertEquals(TransactionType.EXPENSE, result.rows[0].type)
        assertEquals("Food", result.rows[0].categoryName)
        assertEquals("Bank, main", result.rows[1].accountName)
    }

    @Test
    fun `accepts an older header without time`() {
        val csv = "date,type,amount_minor,category,account\n2026-12-01,EXPENSE,100,Food,Cash"

        val result = importer.parse(csv)

        assertTrue(result.errors.isEmpty())
        assertEquals(1, result.rows.size)
        assertEquals(null, result.rows.single().time)
    }

    @Test
    fun `skips invalid rows and transfers without a destination`() {
        val csv = """
            date,type,amount_minor,category,account,time
            not-a-date,EXPENSE,100,Food,Cash,
            2026-12-01,TRANSFER,100,,Cash,
            2026-12-01,EXPENSE,0,Food,Cash,
            2026-12-01,EXPENSE,100,Food,Cash,25:99
            2026-12-01,EXPENSE,100,Food,Cash,
        """.trimIndent()

        val result = importer.parse(csv)

        assertEquals(1, result.rows.size)
        assertEquals(4, result.errors.size)
    }

    @Test
    fun `reports a missing header`() {
        val result = importer.parse("foo,bar\n1,2")

        assertTrue(result.rows.isEmpty())
        assertEquals(1, result.errors.size)
    }
}
