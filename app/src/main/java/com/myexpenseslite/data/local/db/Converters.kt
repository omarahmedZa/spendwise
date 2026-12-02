package com.myexpenseslite.data.local.db

import androidx.room.TypeConverter
import com.myexpenseslite.domain.model.BudgetPeriodType
import com.myexpenseslite.domain.model.RecurrenceFrequency
import com.myexpenseslite.domain.model.RolloverMode
import com.myexpenseslite.domain.model.TemplateDefaultAction
import com.myexpenseslite.domain.model.TemplateRepeatPlan
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate
import java.time.LocalTime

class Converters {
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun localDateToEpochDay(value: LocalDate?): Long? = value?.toEpochDay()

    @TypeConverter
    fun fromNanoOfDay(value: Long?): LocalTime? = value?.let(LocalTime::ofNanoOfDay)

    @TypeConverter
    fun localTimeToNanoOfDay(value: LocalTime?): Long? = value?.toNanoOfDay()

    @TypeConverter
    fun fromTransactionType(value: String?): TransactionType? = value?.let(TransactionType::valueOf)

    @TypeConverter
    fun transactionTypeToString(value: TransactionType?): String? = value?.name

    @TypeConverter
    fun fromBudgetPeriodType(value: String?): BudgetPeriodType? = value?.let(BudgetPeriodType::valueOf)

    @TypeConverter
    fun budgetPeriodTypeToString(value: BudgetPeriodType?): String? = value?.name

    @TypeConverter
    fun fromRolloverMode(value: String?): RolloverMode? = value?.let(RolloverMode::valueOf)

    @TypeConverter
    fun rolloverModeToString(value: RolloverMode?): String? = value?.name

    @TypeConverter
    fun fromRecurrenceFrequency(value: String?): RecurrenceFrequency? = value?.let(RecurrenceFrequency::valueOf)

    @TypeConverter
    fun recurrenceFrequencyToString(value: RecurrenceFrequency?): String? = value?.name

    @TypeConverter
    fun fromTemplateDefaultAction(value: String?): TemplateDefaultAction? = value?.let(TemplateDefaultAction::valueOf)

    @TypeConverter
    fun templateDefaultActionToString(value: TemplateDefaultAction?): String? = value?.name

    @TypeConverter
    fun fromTemplateRepeatPlan(value: String?): TemplateRepeatPlan? = value?.let(TemplateRepeatPlan::valueOf)

    @TypeConverter
    fun templateRepeatPlanToString(value: TemplateRepeatPlan?): String? = value?.name
}
