package com.myexpenseslite.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.myexpenseslite.data.local.dao.AccountDao
import com.myexpenseslite.data.local.dao.BudgetDao
import com.myexpenseslite.data.local.dao.CategoryDao
import com.myexpenseslite.data.local.dao.SavingsGoalDao
import com.myexpenseslite.data.local.dao.TemplateDao
import com.myexpenseslite.data.local.dao.TransactionDao
import com.myexpenseslite.data.local.entity.AccountEntity
import com.myexpenseslite.data.local.entity.BudgetEntity
import com.myexpenseslite.data.local.entity.BudgetPeriodSummaryEntity
import com.myexpenseslite.data.local.entity.CategoryEntity
import com.myexpenseslite.data.local.entity.SavingsGoalEntity
import com.myexpenseslite.data.local.entity.TemplateEntity
import com.myexpenseslite.data.local.entity.TransactionEntity

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        TemplateEntity::class,
        BudgetEntity::class,
        BudgetPeriodSummaryEntity::class,
        SavingsGoalEntity::class,
    ],
    version = 5,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun templateDao(): TemplateDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsGoalDao(): SavingsGoalDao
}
