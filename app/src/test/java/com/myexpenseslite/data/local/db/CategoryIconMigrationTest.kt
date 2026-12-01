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
class CategoryIconMigrationTest {

    @Test
    fun migration2To3_addsIconColumnWithNullDefault() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration-2-3-test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                    override fun onCreate(db: SupportSQLiteDatabase) {}
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )

        val db = helper.writableDatabase
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `categories` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`parentId` INTEGER, " +
                "`isArchived` INTEGER NOT NULL)"
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_categories_parentId` ON `categories` (`parentId`)")
        db.execSQL("INSERT INTO `categories` (`name`, `parentId`, `isArchived`) VALUES ('Food', NULL, 0)")

        MIGRATION_2_3.migrate(db)

        db.query("SELECT name, icon FROM `categories`").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Food", cursor.getString(0))
            assertTrue(cursor.isNull(1))
        }

        helper.close()
        context.deleteDatabase(dbName)
    }
}