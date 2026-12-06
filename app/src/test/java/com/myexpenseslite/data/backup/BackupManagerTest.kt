package com.myexpenseslite.data.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import com.myexpenseslite.data.local.db.AppDatabase
import com.myexpenseslite.data.local.db.MIGRATION_1_2
import com.myexpenseslite.data.local.db.MIGRATION_2_3
import com.myexpenseslite.data.local.db.MIGRATION_3_4
import com.myexpenseslite.data.local.db.MIGRATION_4_5
import com.myexpenseslite.data.local.db.MIGRATION_5_6
import com.myexpenseslite.data.local.db.MIGRATION_6_7
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.json.JSONObject
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupManagerTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var dbFile: File
    private lateinit var walFile: File
    private lateinit var shmFile: File

    @Before
    fun setUp() {
        RestoreRestartState.resetForTests()
        context = ApplicationProvider.getApplicationContext()
        db = Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
            .allowMainThreadQueries()
            .build()
        // Ensure DB is created on disk.
        db.openHelper.writableDatabase
        dbFile = context.getDatabasePath(DB_NAME)
        walFile = File(dbFile.path + "-wal")
        shmFile = File(dbFile.path + "-shm")
    }

    @After
    fun tearDown() {
        if (db.isOpen) db.close()
        context.deleteDatabase(DB_NAME)
        File(dbFile.path + ".before-restore").delete()
        File(dbFile.path + "-wal.before-restore").delete()
        File(dbFile.path + "-shm.before-restore").delete()
        File(dbFile.path + ".restore-new").delete()
        File(dbFile.path + "-wal.restore-new").delete()
        File(dbFile.path + "-shm.restore-new").delete()
        RestoreRestartState.resetForTests()
    }

    @Test
    fun `restoreBackup rejects unsupported schema version`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val backupUri = writeBackupZip(
            schemaVersion = 999,
            dbBytes = "db".toByteArray(),
            walBytes = null,
            shmBytes = null,
        )

        val result = manager.restoreBackup(backupUri)

        assertTrue(result is BackupResult.Error)
        val message = (result as BackupResult.Error).message
        assertTrue(message.contains("Unsupported backup schema version 999"))
        assertTrue(db.isOpen)
        assertEquals(false, RestoreRestartState.isRestartRequired())
    }

    @Test
    fun `createBackup writes metadata and database entries`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val file = File(context.cacheDir, "created-backup-${System.nanoTime()}.zip")

        val result = manager.createBackup(file)

        assertTrue(result is BackupResult.Success)
        ZipFile(file).use { zip ->
            assertNotNull(zip.getEntry(BackupManager.METADATA_ENTRY))
            assertNotNull(zip.getEntry(BackupManager.DB_ENTRY))
        }
        file.delete()
    }

    @Test
    fun `restoreBackup migrates a real schema 6 database and preserves rows`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val backupUri = writeBackupZip(
            schemaVersion = 6,
            dbBytes = realV6DatabaseBytes(),
            walBytes = null,
            shmBytes = null,
        )

        val result = manager.restoreBackup(backupUri)

        assertTrue("$result", result is BackupResult.Success)
        val reopened = Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .allowMainThreadQueries()
            .build()
        reopened.openHelper.writableDatabase.query("SELECT name FROM accounts").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Cash", cursor.getString(0))
        }
        reopened.close()
    }

    @Test
    fun `restoreBackup accepts a valid older schema version`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val supported = db.openHelper.readableDatabase.version
        val backupUri = writeBackupZip(
            schemaVersion = supported - 1,
            dbBytes = validDatabaseBytes(supported - 1),
            walBytes = null,
            shmBytes = null,
        )

        val result = manager.restoreBackup(backupUri)

        assertTrue(result is BackupResult.Success)
        assertTrue(RestoreRestartState.isRestartRequired())
    }

    @Test
    fun `restoreBackup adopts the currency stored in the backup`() {
        val preferences = UserPreferencesRepository(context)
        preferences.setCurrencyCode("USD")
        val manager = BackupManager(context, db, preferences, DB_NAME)
        val supported = db.openHelper.readableDatabase.version
        val backupUri = writeBackupZip(
            schemaVersion = supported,
            dbBytes = validDatabaseBytes(supported),
            walBytes = null,
            shmBytes = null,
            currencyCode = "EUR",
        )

        val result = manager.restoreBackup(backupUri)

        assertTrue(result is BackupResult.Success)
        assertEquals("EUR", preferences.getCurrencyCode())
    }

    @Test
    fun `restoreBackup rejects an unknown currency code`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val supported = db.openHelper.readableDatabase.version
        val backupUri = writeBackupZip(
            schemaVersion = supported,
            dbBytes = validDatabaseBytes(supported),
            walBytes = null,
            shmBytes = null,
            currencyCode = "ZZZ",
        )

        val result = manager.restoreBackup(backupUri)

        assertTrue(result is BackupResult.Error)
        assertTrue((result as BackupResult.Error).message.contains("unsupported currency"))
        assertTrue(db.isOpen)
        assertEquals(false, RestoreRestartState.isRestartRequired())
    }

    @Test
    fun `successful restore keeps the rollback copy until startup cleanup`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val supported = db.openHelper.readableDatabase.version
        val backupUri = writeBackupZip(
            schemaVersion = supported,
            dbBytes = validDatabaseBytes(supported),
            walBytes = null,
            shmBytes = null,
        )

        assertTrue(manager.restoreBackup(backupUri) is BackupResult.Success)
        assertTrue(File(dbFile.path + ".before-restore").exists())
        assertTrue(File(dbFile.path + ".before-restore.ok").exists())

        manager.cleanupRestoreBackups()

        assertEquals(false, File(dbFile.path + ".before-restore").exists())
        assertEquals(false, File(dbFile.path + ".before-restore.ok").exists())
    }

    @Test
    fun `rollbackLastRestore refuses a missing main database copy`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val supported = db.openHelper.readableDatabase.version
        val backupUri = writeBackupZip(
            schemaVersion = supported,
            dbBytes = validDatabaseBytes(supported),
            walBytes = null,
            shmBytes = null,
        )
        assertTrue(manager.restoreBackup(backupUri) is BackupResult.Success)
        val liveDb = context.getDatabasePath(DB_NAME)
        val before = liveDb.readBytes()
        File(liveDb.path + ".before-restore").delete()
        File(liveDb.path + "-wal.before-restore").writeText("stale")

        assertEquals(false, manager.rollbackLastRestore())
        assertTrue(liveDb.exists())
        assertEquals(before.toList(), liveDb.readBytes().toList())
    }

    @Test
    fun `rollbackLastRestore refuses a corrupt main database copy`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val supported = db.openHelper.readableDatabase.version
        val backupUri = writeBackupZip(
            schemaVersion = supported,
            dbBytes = validDatabaseBytes(supported),
            walBytes = null,
            shmBytes = null,
        )
        assertTrue(manager.restoreBackup(backupUri) is BackupResult.Success)
        val liveDb = context.getDatabasePath(DB_NAME)
        val before = liveDb.readBytes()
        File(liveDb.path + ".before-restore").writeText("partial-copy")

        assertEquals(false, manager.rollbackLastRestore())
        assertEquals(before.toList(), liveDb.readBytes().toList())
    }

    @Test
    fun `rollbackLastRestore restores the previous currency`() {
        val preferences = UserPreferencesRepository(context)
        preferences.setCurrencyCode("USD")
        val manager = BackupManager(context, db, preferences, DB_NAME)
        val supported = db.openHelper.readableDatabase.version
        val backupUri = writeBackupZip(
            schemaVersion = supported,
            dbBytes = validDatabaseBytes(supported),
            walBytes = null,
            shmBytes = null,
            currencyCode = "EUR",
        )
        assertTrue(manager.restoreBackup(backupUri) is BackupResult.Success)
        assertEquals("EUR", preferences.getCurrencyCode())
        assertTrue(manager.rollbackLastRestore())
        assertEquals("USD", preferences.getCurrencyCode())
    }

    @Test
    fun `restoreBackup rejects an empty SQLite database`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val empty = File(context.cacheDir, "empty-${System.nanoTime()}.db")
        SQLiteDatabase.openOrCreateDatabase(empty, null).close()
        val backupUri = writeBackupZip(
            schemaVersion = db.openHelper.readableDatabase.version,
            dbBytes = empty.readBytes(),
            walBytes = null,
            shmBytes = null,
        )
        empty.delete()

        val result = manager.restoreBackup(backupUri)

        assertTrue(result is BackupResult.Error)
        assertTrue((result as BackupResult.Error).message.contains("invalid"))
        assertTrue(db.isOpen)
    }

    @Test
    fun `cleanup failure still consumes the rollback marker`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val supported = db.openHelper.readableDatabase.version
        val backupUri = writeBackupZip(
            schemaVersion = supported,
            dbBytes = validDatabaseBytes(supported),
            walBytes = null,
            shmBytes = null,
        )
        assertTrue(manager.restoreBackup(backupUri) is BackupResult.Success)
        val blocker = File(dbFile.path + "-shm.before-restore")
        blocker.deleteRecursively()
        assertTrue(blocker.mkdirs())
        File(blocker, "keep").writeText("x")

        assertThrows(Exception::class.java) { manager.cleanupRestoreBackups() }

        assertEquals(false, File(dbFile.path + ".before-restore.ok").exists())
        assertEquals(false, manager.rollbackLastRestore())
    }

    @Test
    fun `cleanupRestoreBackups removes restore working files too`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val working = File(dbFile.path + ".restore-new")
        working.writeText("partial")
        File(dbFile.path + ".before-restore").writeText("backup")

        manager.cleanupRestoreBackups()

        assertEquals(false, working.exists())
        assertEquals(false, File(dbFile.path + ".before-restore").exists())
    }

    @Test
    fun `restoreBackup rejects non-sqlite bytes before touching current data`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)
        val originalBytes = dbFile.readBytes()
        val backupUri = writeBackupZip(
            schemaVersion = db.openHelper.readableDatabase.version,
            dbBytes = "not-a-database".toByteArray(),
            walBytes = null,
            shmBytes = null,
        )

        val result = manager.restoreBackup(backupUri)

        assertTrue(result is BackupResult.Error)
        val message = (result as BackupResult.Error).message
        assertTrue(message.contains("Backup database is invalid"))
        assertTrue(db.isOpen)
        assertEquals(false, RestoreRestartState.isRestartRequired())
        assertEquals(originalBytes.toList(), dbFile.readBytes().toList())
    }

    @Test
    fun `restoreBackup rolls back db when mid-restore write fails`() {
        val manager = BackupManager(context, db, UserPreferencesRepository(context), DB_NAME)

        db.close()
        val originalDbBytes = dbFile.readBytes()
        db = Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
            .allowMainThreadQueries()
            .build()
        db.openHelper.writableDatabase

        // Ensure current WAL exists so backupCurrentFiles captures it.
        FileOutputStream(walFile).use { it.write("original-wal".toByteArray()) }
        val originalWalBytes = walFile.readBytes()

        // Force failure during restore write: restore-new temp path is a directory,
        // so FileOutputStream(tmp) fails after DB has already been replaced.
        val walRestoreNew = File(walFile.path + ".restore-new")
        walRestoreNew.deleteRecursively()
        assertTrue(walRestoreNew.mkdirs())

        val restoredDbBytes = validDatabaseBytes(db.openHelper.readableDatabase.version)
        val backupUri = writeBackupZip(
            schemaVersion = db.openHelper.readableDatabase.version,
            dbBytes = restoredDbBytes,
            walBytes = "restored-wal".toByteArray(),
            shmBytes = null,
        )

        val result = manager.restoreBackup(backupUri)

        assertTrue(result is BackupResult.Error)
        val message = (result as BackupResult.Error).message
        assertTrue(message.contains("Failed to restore backup"))
        assertTrue(message.contains("Previous database files were restored"))
        assertTrue(message.contains("Restart the app before using any data"))
        assertTrue(RestoreRestartState.isRestartRequired())

        // Original DB and WAL content should be restored.
        assertTrue(dbFile.exists())
        assertEquals(originalDbBytes.toList(), dbFile.readBytes().toList())
        assertTrue(walFile.exists())
        assertEquals(originalWalBytes.toList(), walFile.readBytes().toList())
    }

    private fun realV6DatabaseBytes(): ByteArray {
        val schema = listOf(
            File("schemas/com.myexpenseslite.data.local.db.AppDatabase/6.json"),
            File("../schemas/com.myexpenseslite.data.local.db.AppDatabase/6.json"),
            File("app/schemas/com.myexpenseslite.data.local.db.AppDatabase/6.json"),
        ).firstOrNull { it.exists() } ?: error("schema 6.json not found")
        val databaseJson = JSONObject(schema.readText()).getJSONObject("database")
        val file = File(context.cacheDir, "real-v6-${System.nanoTime()}.db")
        val sqlite = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            val entities = databaseJson.getJSONArray("entities")
            for (i in 0 until entities.length()) {
                val entity = entities.getJSONObject(i)
                val table = entity.getString("tableName")
                sqlite.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
                val indices = entity.optJSONArray("indices") ?: continue
                for (j in 0 until indices.length()) {
                    sqlite.execSQL(
                        indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table),
                    )
                }
            }
            sqlite.execSQL(
                "CREATE TABLE IF NOT EXISTS room_master_table " +
                    "(id INTEGER PRIMARY KEY, identity_hash TEXT NOT NULL)",
            )
            sqlite.execSQL(
                "INSERT INTO room_master_table (id, identity_hash) VALUES (42, ?)",
                arrayOf(databaseJson.getString("identityHash")),
            )
            sqlite.execSQL(
                "INSERT INTO accounts (name, initialBalanceMinor, isArchived) VALUES ('Cash', 12345, 0)",
            )
            sqlite.version = 6
        } finally {
            sqlite.close()
        }
        val bytes = file.readBytes()
        file.delete()
        return bytes
    }

    private fun validDatabaseBytes(version: Int): ByteArray {
        val name = "valid-${System.nanoTime()}.db"
        val database = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .allowMainThreadQueries()
            .build()
        database.openHelper.writableDatabase
        database.close()
        val file = context.getDatabasePath(name)
        val sqlite = SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE)
        try {
            sqlite.version = version
        } finally {
            sqlite.close()
        }
        val bytes = file.readBytes()
        context.deleteDatabase(name)
        return bytes
    }

    private fun writeBackupZip(
        schemaVersion: Int,
        dbBytes: ByteArray,
        walBytes: ByteArray?,
        shmBytes: ByteArray?,
        currencyCode: String? = null,
    ): Uri {
        val file = File.createTempFile("backup-test", ".zip", context.cacheDir)
        ZipOutputStream(FileOutputStream(file)).use { zip ->
            zip.putNextEntry(ZipEntry(BackupManager.METADATA_ENTRY))
            val currency = currencyCode?.let { ""","currencyCode":"$it"""" }.orEmpty()
            zip.write(
                """{"schemaVersion":$schemaVersion,"exportedAt":"2026-11-30T00:00:00Z"$currency}"""
                    .toByteArray(),
            )
            zip.closeEntry()

            zip.putNextEntry(ZipEntry(BackupManager.DB_ENTRY))
            zip.write(dbBytes)
            zip.closeEntry()

            if (walBytes != null) {
                zip.putNextEntry(ZipEntry(BackupManager.DB_WAL_ENTRY))
                zip.write(walBytes)
                zip.closeEntry()
            }
            if (shmBytes != null) {
                zip.putNextEntry(ZipEntry(BackupManager.DB_SHM_ENTRY))
                zip.write(shmBytes)
                zip.closeEntry()
            }
        }
        return Uri.fromFile(file)
    }

    companion object {
        private const val DB_NAME = "backup-test.db"
    }
}
