// File: app/src/main/java/com/quillora/novelwriter/domain/repository/FilesRepository.kt
// Contract for browsing and managing the internal filesDir/quillora folders.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.FileCategory
import com.quillora.novelwriter.domain.model.FileEntry
import com.quillora.novelwriter.domain.model.FileShareInfo
import com.quillora.novelwriter.domain.model.StorageInfo

interface FilesRepository {
    suspend fun listFiles(category: FileCategory): List<FileEntry>
    suspend fun deleteFile(entry: FileEntry): Boolean
    suspend fun getShareInfo(entry: FileEntry): FileShareInfo

    /** Copies an image from [sourceUri] into the private avatars directory and returns its path. */
    suspend fun saveAvatar(sourceUri: android.net.Uri): String

    suspend fun getStorageInfo(): StorageInfo
}
