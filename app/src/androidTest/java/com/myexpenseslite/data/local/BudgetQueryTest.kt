package com.myexpenseslite.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.myexpenseslite.data.local.dao.TransactionDao
import com.myexpenseslite.data.local.db.AppDatabase
import com.myexpenseslite.data.local.entity.AccountEntity
import com.myexpenseslite.data.local.entity.CategoryEntity
import com.myexpenseslite.data.local.entity.TransactionEntity
import com.myexpenseslite.domain.model.TransactionType
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BudgetQueryTest {

    private lateinit var db: AppDatabase
    private lateinit var transactionDao: TransactionDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        transactionDao = db.transactionDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun transactionsForCategorySubtree_returnsDescendantExpensesInRange() = runTest {
        val accountId = db.accountDao().insert(
            AccountEntity(name = "Cash", initialBalanceMinor = 0L, isArchived = false)
        )
        val foodId = db.categoryDao().insert(
            CategoryEntity(name = "Food", parentId = null, isArchived = false)
        )
        val groceriesId = db.categoryDao().insert(
            CategoryEntity(name = "Groceries", parentId = foodId, isArchived = false)
        )

        db.transactionDao().insert(
            TransactionEntity(
                type = TransactionType.EXPENSE,
                amountMinor = 45_00L,
                date = LocalDate.of(2026, 11, 15),
                accountId = accountId,
                categoryId = groceriesId,
                transferToAccountId = null,
                note = "milk",
            )
        )

        val nov1 = LocalDate.of(2026, 11, 1)
        val nov30 = LocalDate.of(2026, 11, 30)
        val rows = transactionDao.transactionsForCategoriesInRange(
            categoryIds = listOf(foodId, groceriesId),
            start = nov1,
            end = nov30,
        ).first()

        assertEquals(1, rows.size)
        assertEquals(45_00L, rows[0].amountMinor)
        assertEquals(groceriesId, rows[0].categoryId)
    }
}
