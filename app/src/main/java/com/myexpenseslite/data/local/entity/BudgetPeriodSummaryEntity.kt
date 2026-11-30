package com.myexpenseslite.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "budget_period_summaries")
data class BudgetPeriodSummaryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val budgetId: Long,
    val categoryId: Long,
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val periodLabel: String,
    val baseMinor: Long,
    val rolloverMinor: Long,
    val availableMinor: Long,
    val spentMinor: Long,
    val remainingMinor: Long,
)
