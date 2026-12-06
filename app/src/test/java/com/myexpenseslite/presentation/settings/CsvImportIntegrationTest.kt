package com.myexpenseslite.presentation.settings

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.myexpenseslite.data.backup.BackupManager
import com.myexpenseslite.data.backup.BackupPreferences
import com.myexpenseslite.data.backup.BackupRunner
import com.myexpenseslite.data.backup.RestoreRestartState
import com.myexpenseslite.data.backup.ScheduledBackupScheduler
import com.myexpenseslite.data.local.db.AppDatabase
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.data.repository.AccountRepositoryImpl
import com.myexpenseslite.data.repository.BudgetRepositoryImpl
import com.myexpenseslite.data.repository.CategoryRepositoryImpl
import com.myexpenseslite.data.repository.SavingsGoalRepositoryImpl
import com.myexpenseslite.data.repository.TemplateRepositoryImpl
import com.myexpenseslite.data.repository.TransactionRepositoryImpl
import io.mockk.mockk
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class CsvImportIntegrationTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var transactions: TransactionRepositoryImpl
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setUp() {
        RestoreRestartState.resetForTests()
        Dispatchers.setMain(dispatcher)
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = UserPreferencesRepository(context)
        val backupPrefs = BackupPreferences(context)
        transactions = TransactionRepositoryImpl(db.transactionDao())
        viewModel = SettingsViewModel(
            transactionRepository = transactions,
            accountRepository = AccountRepositoryImpl(db.accountDao()),
            categoryRepository = CategoryRepositoryImpl(db.categoryDao()),
            savingsGoalRepository = SavingsGoalRepositoryImpl(db.savingsGoalDao()),
            budgetRepository = BudgetRepositoryImpl(db.budgetDao()),
            templateRepository = TemplateRepositoryImpl(db.templateDao()),
            database = db,
            userPreferencesRepository = prefs,
            backupManager = BackupManager(context, db, prefs, "csv-import-test.db"),
            backupPreferences = backupPrefs,
            backupRunner = BackupRunner(context, BackupManager(context, db, prefs, "csv-import-test.db"), backupPrefs),
            backupScheduler = mockk<ScheduledBackupScheduler>(relaxed = true),
            context = context,
        )
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `importing the same CSV twice keeps one copy and reports duplicates`() = runTest(dispatcher) {
        val file = File(context.cacheDir, "duplicate-import-${System.nanoTime()}.csv")
        file.writeText(
            """
            # spendwise_currency=USD
            date,type,amount_minor,category,account,time,note,transfer_to
            2026-12-06,EXPENSE,1000,Food > Restaurant,Main account,09:30,Team lunch,
            """.trimIndent(),
        )

        viewModel.importCsv(Uri.fromFile(file))
        repeat(40) {
            if (!viewModel.uiState.value.isImporting && viewModel.uiState.value.message != null) return@repeat
            Thread.sleep(50)
            advanceUntilIdle()
        }
        viewModel.clearMessage()
        advanceUntilIdle()
        viewModel.importCsv(Uri.fromFile(file))
        repeat(40) {
            if (!viewModel.uiState.value.isImporting && viewModel.uiState.value.message != null) return@repeat
            Thread.sleep(50)
            advanceUntilIdle()
        }
        println("second: ${viewModel.uiState.value.message}")

        val rows = transactions.observeTransactions().first()
        assertEquals(viewModel.uiState.value.message, 1, rows.size)
        assertEquals(-1000L, rows.single().amountMinor.cents * -1)
        assertTrue(viewModel.uiState.value.message.orEmpty().contains("duplicate", ignoreCase = true))
        file.delete()
    }
}
