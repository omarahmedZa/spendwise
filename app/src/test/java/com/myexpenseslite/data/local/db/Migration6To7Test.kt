package com.myexpenseslite.data.local.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Migration6To7Test {

    @Test
    fun migration6To7_dropsUnusedBudgetSummariesAndKeepsData() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration-6-7-test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(6) {
                    override fun onCreate(db: SupportSQLiteDatabase) {}
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build(),
        )
        val db = helper.writableDatabase
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `budget_period_summaries` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `budgetId` INTEGER NOT NULL)",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `accounts` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)",
        )
        db.execSQL("INSERT INTO `accounts` (`id`,`name`) VALUES (1,'Cash')")
        db.execSQL("INSERT INTO `budget_period_summaries` (`budgetId`) VALUES (1)")

        MIGRATION_6_7.migrate(db)

        var hasTable = false
        db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='budget_period_summaries'")
            .use { cursor -> hasTable = cursor.moveToFirst() }
        assertFalse(hasTable)
        db.query("SELECT name FROM `accounts` WHERE id = 1").use { cursor ->
            cursor.moveToFirst()
            assertEquals("Cash", cursor.getString(0))
        }

        helper.close()
        context.deleteDatabase(dbName)
    }
}
