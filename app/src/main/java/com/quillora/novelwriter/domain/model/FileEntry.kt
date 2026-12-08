// File: app/src/main/java/com/quillora/novelwriter/domain/model/FileEntry.kt
// Domain model for a file in the internal Quillora folders, plus share info.

package com.quillora.novelwriter.domain.model

import android.net.Uri

enum class FileCategory {
    BACKUPS,
    EXPORTS,
    AVATARS,
    RESEARCH,
    INBOX,
}

data class FileEntry(
    val name: String,
    val absolutePath: String,
    val sizeBytes: Long,
    val lastModified: Long,
    val category: FileCategory,
)

data class FileShareInfo(
    val uri: Uri,
    val mimeType: String,
)

data class StorageInfo(
    val usedBytes: Long,
    val freeBytes: Long,
)
