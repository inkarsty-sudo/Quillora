// File: app/src/main/java/com/quillora/novelwriter/domain/repository/InboxRepository.kt
// Contract for saving shared content (text/images from other apps) into the Quillora inbox.

package com.quillora.novelwriter.domain.repository

import android.net.Uri

interface InboxRepository {
    suspend fun saveText(text: String): Result<String>
    suspend fun saveStream(source: Uri): Result<String>
}
