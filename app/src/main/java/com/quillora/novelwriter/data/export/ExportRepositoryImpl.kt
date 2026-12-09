// File: app/src/main/java/com/quillora/novelwriter/data/export/ExportRepositoryImpl.kt
// ExportRepository over the format writers, saving into the private exports folder.

package com.quillora.novelwriter.data.export

import android.content.Context
import com.quillora.novelwriter.core.files.QuilloraStorage
import com.quillora.novelwriter.domain.model.ExportContent
import com.quillora.novelwriter.domain.model.ExportFormat
import com.quillora.novelwriter.domain.model.FileCategory
import com.quillora.novelwriter.domain.model.FileEntry
import com.quillora.novelwriter.domain.repository.ExportRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExportRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : ExportRepository {

    override suspend fun export(content: ExportContent, format: ExportFormat): FileEntry =
        withContext(Dispatchers.IO) {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val safeTitle = content.book.title
                .replace(Regex("[^A-Za-z0-9 _-]"), "")
                .trim()
                .replace(' ', '_')
                .ifBlank { "book" }
            val file = File(
                QuilloraStorage.exportsDir(context),
                "${safeTitle}_$timestamp.${format.fileExtension}",
            )
            FileOutputStream(file).use { output ->
                when (format) {
                    ExportFormat.TXT -> output.writer(Charsets.UTF_8).use { TextExporters.writeTxt(content, it) }
                    ExportFormat.MARKDOWN -> output.writer(Charsets.UTF_8).use { TextExporters.writeMarkdown(content, it) }
                    ExportFormat.HTML -> output.writer(Charsets.UTF_8).use { TextExporters.writeHtml(content, it) }
                    ExportFormat.RTF -> output.writer(Charsets.UTF_8).use { TextExporters.writeRtf(content, it) }
                    ExportFormat.DOCX -> DocxExporter.write(content, output)
                    ExportFormat.EPUB -> {
                        val coverBytes = runCatching {
                            context.resources
                                .openRawResource(com.quillora.novelwriter.R.drawable.ic_launcher_foreground)
                                .use { it.readBytes() }
                        }.getOrNull()
                        EpubExporter.write(content, output, coverBytes)
                    }
                    ExportFormat.PDF -> PdfExporter.write(content, output)
                }
            }
            FileEntry(
                name = file.name,
                absolutePath = file.absolutePath,
                sizeBytes = file.length(),
                lastModified = file.lastModified(),
                category = FileCategory.EXPORTS,
            )
        }
}
