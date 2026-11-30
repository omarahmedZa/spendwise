package com.myexpenseslite.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.myexpenseslite.data.local.dao.AccountDao
import com.myexpenseslite.data.local.dao.BudgetDao
import com.myexpenseslite.data.local.dao.CategoryDao
import com.myexpenseslite.data.local.dao.RecurringRuleDao
import com.myexpenseslite.data.local.dao.TransactionDao
import com.myexpenseslite.data.local.entity.AccountEntity
import com.myexpenseslite.data.local.entity.BudgetEntity
import com.myexpenseslite.data.local.entity.BudgetPeriodSummaryEntity
import com.myexpenseslite.data.local.entity.CategoryEntity
import com.myexpenseslite.data.local.entity.RecurringRuleEntity
import com.myexpenseslite.data.local.entity.TransactionEntity

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        RecurringRuleEntity::class,
        BudgetEntity::class,
        BudgetPeriodSummaryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun recurringRuleDao(): RecurringRuleDao
    abstract fun budgetDao(): BudgetDao
}
