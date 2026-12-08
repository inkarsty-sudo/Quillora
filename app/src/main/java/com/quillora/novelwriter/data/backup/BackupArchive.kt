// File: app/src/main/java/com/quillora/novelwriter/data/backup/BackupArchive.kt
// ZIP archive creation and restoration of the SQLite database plus attachments.

package com.quillora.novelwriter.data.backup

import android.content.Context
import com.quillora.novelwriter.core.files.QuilloraStorage
import com.quillora.novelwriter.data.local.db.QuilloraDatabase
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

internal class BackupArchive(private val context: Context) {

    fun createBackupFile(): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val target = File(QuilloraStorage.backupsDir(context), "quillora_backup_$timestamp.zip")
        ZipOutputStream(FileOutputStream(target)).use { zip ->
            val dbFile = context.getDatabasePath(QuilloraDatabase.DATABASE_NAME)
            if (dbFile.exists()) {
                zip.addFile(dbFile, DATABASE_ENTRY)
                for (suffix in listOf("-wal", "-shm")) {
                    val sidecar = File(dbFile.path + suffix)
                    if (sidecar.exists()) {
                        zip.addFile(sidecar, DATABASE_ENTRY + suffix)
                    }
                }
            }
            for (dirName in listOf("avatars", "research", "inbox")) {
                val dir = File(QuilloraStorage.rootDir(context), dirName)
                dir.walkTopDown().filter { it.isFile }.forEach { file ->
                    val entryName = "$dirName/" + file.relativeTo(dir).path.replace(File.separatorChar, '/')
                    zip.addFile(file, entryName)
                }
            }
        }
        return target
    }

    fun restoreBackupFile(archive: File): Boolean {
        val dbFile = context.getDatabasePath(QuilloraDatabase.DATABASE_NAME)
        val tempDir = File(QuilloraStorage.rootDir(context), "restore_tmp")
        if (tempDir.exists()) {
            tempDir.deleteRecursively()
        }
        tempDir.mkdirs()
        var containsDatabase = false
        try {
            ZipInputStream(FileInputStream(archive)).use { zip ->
                var entry: ZipEntry? = zip.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (name.contains("..") || name.startsWith("/")) {
                        return false
                    }
                    val out = File(tempDir, name)
                    if (entry.isDirectory) {
                        out.mkdirs()
                    } else {
                        out.parentFile?.mkdirs()
                        FileOutputStream(out).use { zip.copyTo(it) }
                        if (name == DATABASE_ENTRY) {
                            containsDatabase = true
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
            if (!containsDatabase) {
                return false
            }
            dbFile.parentFile?.mkdirs()
            File(tempDir, DATABASE_ENTRY).copyTo(dbFile, overwrite = true)
            for (suffix in listOf("-wal", "-shm")) {
                val sidecar = File(dbFile.path + suffix)
                val restored = File(tempDir, DATABASE_ENTRY + suffix)
                if (restored.exists()) {
                    restored.copyTo(sidecar, overwrite = true)
                } else if (sidecar.exists()) {
                    sidecar.delete()
                }
            }
            for (dirName in listOf("avatars", "research", "inbox")) {
                val restoredDir = File(tempDir, dirName)
                val targetDir = File(QuilloraStorage.rootDir(context), dirName)
                if (restoredDir.exists()) {
                    targetDir.deleteRecursively()
                    restoredDir.copyRecursively(targetDir, overwrite = true)
                }
            }
            return true
        } finally {
            tempDir.deleteRecursively()
        }
    }

    private fun ZipOutputStream.addFile(file: File, entryName: String) {
        putNextEntry(ZipEntry(entryName))
        FileInputStream(file).use { it.copyTo(this) }
        closeEntry()
    }

    companion object {
        const val DATABASE_ENTRY = "quillora.db"
    }
}
