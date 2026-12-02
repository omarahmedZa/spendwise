package com.myexpenseslite.data.backup

import org.junit.Assert.assertEquals
import org.junit.Test

class BackupRetentionTest {

    @Test
    fun `retention keeps the newest files and ignores unrelated names`() {
        val names = listOf(
            "spendwise-backup-20261201-0200.zip",
            "spendwise-backup-20261202-0200.zip",
            "spendwise-backup-20261203-0200.zip",
            "manual-export.zip",
        )

        val delete = BackupRetention.namesToDelete(names, keep = 2)

        assertEquals(listOf("spendwise-backup-20261201-0200.zip"), delete)
    }

    @Test
    fun `retention of zero or less deletes every managed backup`() {
        val names = listOf(
            "spendwise-backup-20261201-0200.zip",
            "spendwise-backup-20261202-0200.zip",
        )

        val delete = BackupRetention.namesToDelete(names, keep = 0)

        assertEquals(names, delete)
    }
}
