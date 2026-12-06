package com.myexpenseslite.di

import android.content.Context
import androidx.room.Room
import com.myexpenseslite.data.local.dao.AccountDao
import com.myexpenseslite.data.local.dao.BudgetDao
import com.myexpenseslite.data.local.dao.CategoryDao
import com.myexpenseslite.data.local.dao.TemplateDao
import com.myexpenseslite.data.local.dao.TransactionDao
import com.myexpenseslite.data.local.db.AppDatabase
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.data.local.db.MIGRATION_1_2
import com.myexpenseslite.data.local.db.MIGRATION_2_3
import com.myexpenseslite.data.local.db.MIGRATION_3_4
import com.myexpenseslite.data.local.db.MIGRATION_4_5
import com.myexpenseslite.data.local.db.MIGRATION_5_6
import com.myexpenseslite.data.local.db.MIGRATION_6_7
import com.myexpenseslite.data.backup.BackupManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "spendwise.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .build()

    @Provides
    @Singleton
    fun provideBackupManager(
        @ApplicationContext context: Context,
        db: AppDatabase,
        preferences: UserPreferencesRepository,
    ): BackupManager = BackupManager(context, db, preferences)

    @Provides
    fun provideAccountDao(db: AppDatabase): AccountDao = db.accountDao()

    @Provides
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideTransactionDao(db: AppDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideTemplateDao(db: AppDatabase): TemplateDao = db.templateDao()

    @Provides
    fun provideBudgetDao(db: AppDatabase): BudgetDao = db.budgetDao()

    @Provides
    fun provideSavingsGoalDao(db: AppDatabase): com.myexpenseslite.data.local.dao.SavingsGoalDao = db.savingsGoalDao()
}
