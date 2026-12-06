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

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `templates` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`title` TEXT NOT NULL, " +
                "`type` TEXT NOT NULL, " +
                "`amountMinor` INTEGER NOT NULL, " +
                "`accountId` INTEGER NOT NULL, " +
                "`categoryId` INTEGER, " +
                "`transferToAccountId` INTEGER, " +
                "`note` TEXT, " +
                "`defaultAction` TEXT NOT NULL, " +
                "`repeatPlan` TEXT NOT NULL, " +
                "`startDate` INTEGER, " +
                "`endDate` INTEGER, " +
                "`frequency` TEXT, " +
                "`lastGeneratedDate` INTEGER, " +
                "`isActive` INTEGER NOT NULL)"
        )

        db.execSQL(
            "INSERT INTO `templates` (" +
                "`id`,`title`,`type`,`amountMinor`,`accountId`,`categoryId`,`transferToAccountId`,`note`," +
                "`defaultAction`,`repeatPlan`,`startDate`,`endDate`,`frequency`,`lastGeneratedDate`,`isActive`) " +
                "SELECT `id`, " +
                "CASE WHEN `note` IS NOT NULL AND trim(`note`) <> '' THEN `note` ELSE 'Recurring ' || lower(`type`) END, " +
                "`type`,`amountMinor`,`accountId`,`categoryId`,`transferToAccountId`,`note`," +
                "'SAVE','PERIODIC',`startDate`,`endDate`,`frequency`,`lastGeneratedDate`,`isActive` " +
                "FROM `recurring_rules`"
        )

        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `transactions_new` (" +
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
            "INSERT INTO `transactions_new` (" +
                "`id`,`type`,`amountMinor`,`date`,`accountId`,`categoryId`,`transferToAccountId`,`note`," +
                "`templateId`,`templateScheduledDate`) " +
                "SELECT `id`,`type`,`amountMinor`,`date`,`accountId`,`categoryId`,`transferToAccountId`,`note`," +
                "`recurringRuleId`,`recurringScheduledDate` " +
                "FROM `transactions`"
        )
        db.execSQL("DROP TABLE `transactions`")
        db.execSQL("ALTER TABLE `transactions_new` RENAME TO `transactions`")

        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_date` ON `transactions` (`date`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_categoryId` ON `transactions` (`categoryId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transactions_accountId` ON `transactions` (`accountId`)")
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_transactions_templateId_templateScheduledDate` " +
                "ON `transactions` (`templateId`, `templateScheduledDate`)"
        )

        db.execSQL("DROP TABLE IF EXISTS `recurring_rules`")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `transactions` ADD COLUMN `time` INTEGER")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `savings_goals` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`targetAmountMinor` INTEGER NOT NULL, " +
                "`savedAmountMinor` INTEGER NOT NULL, " +
                "`deadline` INTEGER, " +
                "`note` TEXT)"
        )
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS `budget_period_summaries`")
    }
}
