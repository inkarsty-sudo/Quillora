// File: app/src/main/java/com/quillora/novelwriter/data/backup/BackupRepositoryImpl.kt
// BackupRepository over BackupArchive, closing Room before restoring so files can be replaced.

package com.quillora.novelwriter.data.backup

import android.content.Context
import com.quillora.novelwriter.data.local.db.QuilloraDatabase
import com.quillora.novelwriter.domain.model.FileCategory
import com.quillora.novelwriter.domain.model.FileEntry
import com.quillora.novelwriter.domain.repository.BackupRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: QuilloraDatabase,
) : BackupRepository {

    override suspend fun createBackup(): FileEntry = withContext(Dispatchers.IO) {
        database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
        val file = BackupArchive(context).createBackupFile()
        file.toEntry()
    }

    override suspend fun restoreBackup(entry: FileEntry): Boolean = withContext(Dispatchers.IO) {
        val archive = File(entry.absolutePath)
        if (!archive.exists()) {
            return@withContext false
        }
        database.close()
        BackupArchive(context).restoreBackupFile(archive)
    }

    override suspend fun importBackup(uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val tmp = File(context.cacheDir, "quillora_import_backup.zip")
            val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            } != null
            if (!copied || !tmp.exists() || tmp.length() == 0L) {
                return@runCatching false
            }
            database.close()
            BackupArchive(context).restoreBackupFile(tmp)
        }.getOrDefault(false)
    }

    private fun File.toEntry(): FileEntry = FileEntry(
        name = name,
        absolutePath = absolutePath,
        sizeBytes = length(),
        lastModified = lastModified(),
        category = FileCategory.BACKUPS,
    )
}
