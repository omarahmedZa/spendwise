package com.myexpenseslite.data.export

import com.myexpenseslite.domain.model.Transaction
import java.time.temporal.ChronoUnit

/** Stable identity used to skip rows that are already present when the same CSV is imported again. */
object CsvImportFingerprint {
    fun of(transaction: Transaction): String = listOf(
        transaction.type.name,
        transaction.amountMinor.cents.toString(),
        transaction.date.toString(),
        transaction.time?.truncatedTo(ChronoUnit.SECONDS)?.toString().orEmpty(),
        transaction.accountId.toString(),
        transaction.categoryId?.toString().orEmpty(),
        transaction.transferToAccountId?.toString().orEmpty(),
        transaction.note.orEmpty(),
    ).joinToString("|")
}
