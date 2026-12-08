// File: app/src/main/java/com/quillora/novelwriter/data/files/FilesRepositoryImpl.kt
// FilesRepository over java.io.File + DocumentFile MIME resolution + FileProvider sharing.

package com.quillora.novelwriter.data.files

import android.content.Context
import android.os.StatFs
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import com.quillora.novelwriter.core.files.QuilloraStorage
import com.quillora.novelwriter.domain.model.FileCategory
import com.quillora.novelwriter.domain.model.FileEntry
import com.quillora.novelwriter.domain.model.FileShareInfo
import com.quillora.novelwriter.domain.model.StorageInfo
import com.quillora.novelwriter.domain.repository.FilesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : FilesRepository {

    override suspend fun listFiles(category: FileCategory): List<FileEntry> =
        withContext(Dispatchers.IO) {
            val dir = directoryFor(category)
            val files = dir.listFiles { file -> file.isFile } ?: emptyArray()
            files
                .map { file ->
                    FileEntry(
                        name = file.name,
                        absolutePath = file.absolutePath,
                        sizeBytes = file.length(),
                        lastModified = file.lastModified(),
                        category = category,
                    )
                }
                .sortedByDescending { it.lastModified }
        }

    override suspend fun deleteFile(entry: FileEntry): Boolean = withContext(Dispatchers.IO) {
        runCatching { File(entry.absolutePath).delete() }.getOrDefault(false)
    }

    override suspend fun getShareInfo(entry: FileEntry): FileShareInfo = withContext(Dispatchers.IO) {
        val file = File(entry.absolutePath)
        val uri = FileProvider.getUriForFile(
            context,
            context.packageName + ".fileprovider",
            file,
        )
        val mimeType = DocumentFile.fromFile(file).type ?: "application/octet-stream"
        FileShareInfo(uri = uri, mimeType = mimeType)
    }

    override suspend fun saveAvatar(sourceUri: android.net.Uri): String = withContext(Dispatchers.IO) {
        val dir = QuilloraStorage.avatarsDir(context)
        val target = File(dir, "avatar_${System.currentTimeMillis()}_${java.util.UUID.randomUUID()}.img")
        val input = context.contentResolver.openInputStream(sourceUri)
            ?: return@withContext ""
        input.use { source ->
            target.outputStream().use { output -> source.copyTo(output) }
        }
        target.absolutePath
    }

    override suspend fun getStorageInfo(): StorageInfo = withContext(Dispatchers.IO) {
        QuilloraStorage.createFolders(context)
        val used = QuilloraStorage.rootDir(context).walkTopDown().sumOf { it.length() }
        val stat = StatFs(context.filesDir.absolutePath)
        StorageInfo(usedBytes = used, freeBytes = stat.availableBytes)
    }

    private fun directoryFor(category: FileCategory): File {
        QuilloraStorage.createFolders(context)
        return when (category) {
            FileCategory.BACKUPS -> QuilloraStorage.backupsDir(context)
            FileCategory.EXPORTS -> QuilloraStorage.exportsDir(context)
            FileCategory.AVATARS -> QuilloraStorage.avatarsDir(context)
            FileCategory.RESEARCH -> QuilloraStorage.researchDir(context)
            FileCategory.INBOX -> QuilloraStorage.inboxDir(context)
        }
    }
}
