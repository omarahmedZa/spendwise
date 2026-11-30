package com.myexpenseslite.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.RolloverMode
import java.time.LocalDate

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["categoryId"])],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val categoryId: Long,
    val amountMinor: Long,
    val periodType: BudgetPeriodType,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val rolloverMode: RolloverMode = RolloverMode.NONE,
)
