// File: app/src/main/java/com/quillora/novelwriter/data/repository/InboxRepositoryImpl.kt
// Saves shared text/streams into filesDir/quillora/inbox with collision-free timestamped names.

package com.quillora.novelwriter.data.repository

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import com.quillora.novelwriter.core.files.QuilloraStorage
import com.quillora.novelwriter.domain.repository.InboxRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InboxRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : InboxRepository {

    override suspend fun saveText(text: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            QuilloraStorage.createFolders(context)
            val name = "inbox_" + timestamp() + ".txt"
            File(QuilloraStorage.inboxDir(context), name).writeText(text)
            name
        }
    }

    override suspend fun saveStream(source: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            QuilloraStorage.createFolders(context)
            val displayName = sanitize(queryDisplayName(source))
            val name = "inbox_" + timestamp() + "_" + displayName
            val input = context.contentResolver.openInputStream(source)
                ?: throw IllegalStateException("Unable to open shared content")
            input.use { stream ->
                File(QuilloraStorage.inboxDir(context), name).outputStream().use { output ->
                    stream.copyTo(output)
                }
            }
            name
        }
    }

    private fun queryDisplayName(uri: Uri): String {
        var cursor: Cursor? = null
        return try {
            cursor = context.contentResolver.query(uri, null, null, null, null)
            val index = cursor?.getColumnIndex(OpenableColumns.DISPLAY_NAME) ?: -1
            if (cursor != null && index >= 0 && cursor.moveToFirst()) {
                cursor.getString(index) ?: DEFAULT_NAME
            } else {
                DEFAULT_NAME
            }
        } catch (security: SecurityException) {
            DEFAULT_NAME
        } finally {
            cursor?.close()
        }
    }

    private fun sanitize(name: String): String {
        val cleaned = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return cleaned.ifBlank { DEFAULT_NAME }
    }

    private fun timestamp(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.US).format(Date())

    private companion object {
        const val DEFAULT_NAME = "shared_file"
    }
}
