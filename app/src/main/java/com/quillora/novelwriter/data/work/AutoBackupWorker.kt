// File: app/src/main/java/com/quillora/novelwriter/data/work/AutoBackupWorker.kt
// Daily periodic worker that writes a ZIP backup and prunes old ones, keeping the newest seven.

package com.quillora.novelwriter.data.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.quillora.novelwriter.core.files.QuilloraStorage
import com.quillora.novelwriter.data.backup.BackupArchive
import java.util.concurrent.TimeUnit

class AutoBackupWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val archive = BackupArchive(applicationContext)
            val file = archive.createBackupFile()
            pruneOldBackups()
            if (file.exists()) Result.success() else Result.retry()
        } catch (error: Exception) {
            Result.failure()
        }
    }

    private fun pruneOldBackups() {
        val backups = QuilloraStorage.backupsDir(applicationContext)
            .listFiles { file -> file.isFile && file.name.startsWith("quillora_backup_") }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()
        backups.drop(KEEP_COUNT).forEach { it.delete() }
    }

    companion object {
        const val UNIQUE_WORK_NAME = "quillora_auto_backup"
        private const val KEEP_COUNT = 7

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(24, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
