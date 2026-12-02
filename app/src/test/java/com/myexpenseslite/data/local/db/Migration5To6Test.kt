package com.myexpenseslite.data.local.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class Migration5To6Test {

    @Test
    fun migration5To6_addsNullableTimeAndPreservesRows() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration-5-6-test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(5) {
                    override fun onCreate(db: SupportSQLiteDatabase) {}
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )

        val db = helper.writableDatabase
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `transactions` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`type` TEXT NOT NULL, " +
                "`amountMinor` INTEGER NOT NULL, " +
                "`date` INTEGER NOT NULL, " +
                "`accountId` INTEGER NOT NULL, " +
                "`categoryId` INTEGER, " +
                "`transferToAccountId` INTEGER, " +
                "`note` TEXT, " +
                "`templateId` INTEGER, " +
                "`templateScheduledDate` INTEGER)"
        )
        db.execSQL(
            "INSERT INTO `transactions` " +
                "(`id`,`type`,`amountMinor`,`date`,`accountId`,`categoryId`,`note`) " +
                "VALUES (1,'EXPENSE',1000,20000,1,2,'Lunch')"
        )

        MIGRATION_5_6.migrate(db)

        var hasTimeColumn = false
        db.query("PRAGMA table_info(`transactions`)").use { cursor ->
            val nameIndex = cursor.getColumnIndex("name")
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIndex) == "time") hasTimeColumn = true
            }
        }
        assertTrue(hasTimeColumn)

        db.query("SELECT amountMinor, note, time FROM `transactions` WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(1000L, cursor.getLong(0))
            assertEquals("Lunch", cursor.getString(1))
            assertTrue(cursor.isNull(2))
        }

        helper.close()
        context.deleteDatabase(dbName)
    }
}
