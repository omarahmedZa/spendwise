package com.myexpenseslite.data.local.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `transactions` ADD COLUMN `recurringRuleId` INTEGER")
        db.execSQL("ALTER TABLE `transactions` ADD COLUMN `recurringScheduledDate` INTEGER")
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_recurringRuleId_recurringScheduledDate` " +
                "ON `transactions` (`recurringRuleId`, `recurringScheduledDate`)"
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `categories` ADD COLUMN `icon` TEXT")
    }
}
