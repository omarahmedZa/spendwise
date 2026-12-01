package com.myexpenseslite.data.local.db

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TemplateMigration3To4Test {

    @Test
    fun migration3To4_migratesRecurringRulesToTemplatesAndPreservesIdempotency() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration-3-4-test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(3) {
                    override fun onCreate(db: SupportSQLiteDatabase) {}
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )

        val db = helper.writableDatabase
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `recurring_rules` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`type` TEXT NOT NULL, " +
                "`amountMinor` INTEGER NOT NULL, " +
                "`accountId` INTEGER NOT NULL, " +
                "`categoryId` INTEGER, " +
                "`transferToAccountId` INTEGER, " +
                "`note` TEXT, " +
                "`startDate` INTEGER NOT NULL, " +
                "`endDate` INTEGER, " +
                "`frequency` TEXT NOT NULL, " +
                "`lastGeneratedDate` INTEGER, " +
                "`isActive` INTEGER NOT NULL)"
        )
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
                "`recurringRuleId` INTEGER, " +
                "`recurringScheduledDate` INTEGER)"
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_recurringRuleId_recurringScheduledDate` " +
                "ON `transactions` (`recurringRuleId`, `recurringScheduledDate`)"
        )

        // Seed a recurring rule and a generated transaction linked to it.
        db.execSQL(
            "INSERT INTO `recurring_rules` " +
                "(`id`,`type`,`amountMinor`,`accountId`,`categoryId`,`transferToAccountId`,`note`,`startDate`,`endDate`,`frequency`,`lastGeneratedDate`,`isActive`) " +
                "VALUES (7,'EXPENSE',1000,1,2,NULL,'Rent',20000,NULL,'MONTHLY',20030,1)"
        )
        db.execSQL(
            "INSERT INTO `transactions` " +
                "(`id`,`type`,`amountMinor`,`date`,`accountId`,`categoryId`,`transferToAccountId`,`note`,`recurringRuleId`,`recurringScheduledDate`) " +
                "VALUES (11,'EXPENSE',1000,20000,1,2,NULL,'Rent',7,20000)"
        )

        MIGRATION_3_4.migrate(db)

        // recurring_rules migrated to templates with sensible defaults
        db.query("SELECT id,title,type,amountMinor,accountId,categoryId,transferToAccountId,note,defaultAction,repeatPlan,startDate,endDate,frequency,lastGeneratedDate,isActive FROM `templates`").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(7L, c.getLong(0))
            assertEquals("Rent", c.getString(1)) // title defaults from note
            assertEquals("EXPENSE", c.getString(2))
            assertEquals(1000L, c.getLong(3))
            assertEquals(1L, c.getLong(4))
            assertEquals(2L, c.getLong(5))
            assertTrue(c.isNull(6))
            assertEquals("Rent", c.getString(7))
            assertEquals("SAVE", c.getString(8)) // defaultAction sensible default
            assertEquals("PERIODIC", c.getString(9)) // repeatPlan sensible default
            assertEquals(20000L, c.getLong(10))
            assertTrue(c.isNull(11))
            assertEquals("MONTHLY", c.getString(12))
            assertEquals(20030L, c.getLong(13))
            assertEquals(1L, c.getLong(14))
            assertFalse(c.moveToNext())
        }

        // transaction linkage migrated to template columns
        db.query("SELECT templateId, templateScheduledDate FROM `transactions` WHERE id = 11").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(7L, c.getLong(0))
            assertEquals(20000L, c.getLong(1))
        }

        // idempotency unique key preserved on template linkage
        db.query(
            "SELECT name FROM sqlite_master WHERE type='index' AND name='index_transactions_templateId_templateScheduledDate'"
        ).use { c ->
            assertTrue(c.moveToFirst())
        }
        var uniqueViolation = false
        try {
            db.execSQL(
                "INSERT INTO `transactions` " +
                    "(`type`,`amountMinor`,`date`,`accountId`,`categoryId`,`transferToAccountId`,`note`,`templateId`,`templateScheduledDate`) " +
                    "VALUES ('EXPENSE',1000,20000,1,2,NULL,'Rent',7,20000)"
            )
        } catch (_: Throwable) {
            uniqueViolation = true
        }
        assertTrue(uniqueViolation)

        helper.close()
        context.deleteDatabase(dbName)
    }
}
