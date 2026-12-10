// File: app/src/main/java/com/quillora/novelwriter/domain/repository/BackupRepository.kt
// Contract for creating and restoring full ZIP backups of the database and attachments.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.FileEntry

interface BackupRepository {
    /** Writes a ZIP with the SQLite database and attachments into the backups folder. */
    suspend fun createBackup(): FileEntry

    /** Restores the database and attachments from [entry]; the app must restart afterwards. */
    suspend fun restoreBackup(entry: FileEntry): Boolean
    suspend fun importBackup(uri: android.net.Uri): Boolean
}
