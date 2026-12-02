package com.myexpenseslite.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate
import java.time.LocalTime

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["date"]),
        Index(value = ["categoryId"]),
        Index(value = ["accountId"]),
        Index(value = ["templateId", "templateScheduledDate"], unique = true),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: TransactionType,
    val amountMinor: Long,
    val date: LocalDate,
    val time: LocalTime? = null,
    val accountId: Long,
    val categoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val note: String? = null,
    val templateId: Long? = null,
    val templateScheduledDate: LocalDate? = null,
)
