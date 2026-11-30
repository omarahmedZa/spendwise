package com.myexpenseslite.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate

@Entity(tableName = "recurring_rules")
data class RecurringRuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: TransactionType,
    val amountMinor: Long,
    val accountId: Long,
    val categoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val note: String? = null,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val frequency: RecurrenceFrequency,
    val lastGeneratedDate: LocalDate? = null,
    val isActive: Boolean = true,
)
