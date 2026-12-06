package com.myexpenseslite.data.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.myexpenseslite.data.local.db.AppDatabase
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
import org.junit.Before
import org.junit.Test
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

    private fun validDatabaseBytes(version: Int): ByteArray {
        val file = File(context.cacheDir, "valid-${System.nanoTime()}.db")
        val sqlite = SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            sqlite.execSQL("CREATE TABLE accounts (id INTEGER PRIMARY KEY)")
            sqlite.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY)")
            sqlite.execSQL("CREATE TABLE transactions (id INTEGER PRIMARY KEY)")
            sqlite.version = version
        } finally {
            sqlite.close()
        }
        val bytes = file.readBytes()
        file.delete()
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
