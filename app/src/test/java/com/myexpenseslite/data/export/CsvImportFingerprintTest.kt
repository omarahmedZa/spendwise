package com.myexpenseslite.data.export

import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.Transaction
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CsvImportFingerprintTest {

    private val base = Transaction(
        type = TransactionType.EXPENSE,
        amountMinor = MoneyMinor(1250),
        date = LocalDate.of(2026, 12, 6),
        time = LocalTime.of(9, 30),
        accountId = 1L,
        categoryId = 2L,
        note = "Coffee",
    )

    @Test
    fun `identical rows share a fingerprint so re-imports are skipped`() {
        assertEquals(CsvImportFingerprint.of(base), CsvImportFingerprint.of(base.copy(id = 99L)))
    }

    @Test
    fun `second precision matches between stored and imported times`() {
        val withSeconds = base.copy(time = LocalTime.of(9, 30, 45))
        assertEquals(
            CsvImportFingerprint.of(withSeconds),
            CsvImportFingerprint.of(withSeconds.copy(id = 5L)),
        )
        assertNotEquals(CsvImportFingerprint.of(base), CsvImportFingerprint.of(withSeconds))
    }

    @Test
    fun `sub-second stored times match the second-precision CSV export`() {
        val stored = base.copy(time = LocalTime.of(9, 30, 45, 123_000_000))
        val imported = stored.copy(time = LocalTime.of(9, 30, 45))
        assertEquals(CsvImportFingerprint.of(stored), CsvImportFingerprint.of(imported))
    }

    @Test
    fun `any money-relevant field changes the fingerprint`() {
        assertNotEquals(CsvImportFingerprint.of(base), CsvImportFingerprint.of(base.copy(amountMinor = MoneyMinor(1251))))
        assertNotEquals(CsvImportFingerprint.of(base), CsvImportFingerprint.of(base.copy(note = "Tea")))
        assertNotEquals(CsvImportFingerprint.of(base), CsvImportFingerprint.of(base.copy(date = base.date.plusDays(1))))
    }
}
