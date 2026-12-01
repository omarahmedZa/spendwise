package com.myexpenseslite.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.TemplateDefaultAction
import com.myexpenseslite.domain.model.TemplateRepeatPlan
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate

@Entity(tableName = "templates")
data class TemplateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val type: TransactionType,
    val amountMinor: Long,
    val accountId: Long,
    val categoryId: Long? = null,
    val transferToAccountId: Long? = null,
    val note: String? = null,
    val defaultAction: TemplateDefaultAction = TemplateDefaultAction.SAVE,
    val repeatPlan: TemplateRepeatPlan = TemplateRepeatPlan.NONE,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val frequency: RecurrenceFrequency? = null,
    val lastGeneratedDate: LocalDate? = null,
    val isActive: Boolean = true,
)
