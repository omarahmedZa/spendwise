package com.myexpenseslite.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["date"]),
        Index(value = ["categoryId"]),
        Index(value = ["accountId"]),
        Index(value = ["recurringRuleId", "recurringScheduledDate"], unique = true),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: TransactionType,
    val amountMinor: Long,
    val date: LocalDate,
    val accountId: Long,
    val categoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val note: String? = null,
    val recurringRuleId: Long? = null,
    val recurringScheduledDate: LocalDate? = null,
)
