// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/ExportUseCases.kt
// Export and backup use cases: gather manuscript content, write exports, create and restore backups.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.domain.model.ExportContent
import com.quillora.novelwriter.domain.model.ExportFormat
import com.quillora.novelwriter.domain.model.FileEntry
import com.quillora.novelwriter.domain.repository.BackupRepository
import com.quillora.novelwriter.domain.repository.BookRepository
import com.quillora.novelwriter.domain.repository.ExportRepository
import com.quillora.novelwriter.domain.repository.OutlineRepository
import javax.inject.Inject

class GatherBookContentUseCase @Inject constructor(
    private val bookRepository: BookRepository,
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(bookId: String): ExportContent? {
        val book = bookRepository.getBook(bookId) ?: return null
        val parts = outlineRepository.getParts(bookId)
        val chapters = outlineRepository.getChapters(bookId)
        val scenesByChapter = chapters.associate { chapter ->
            chapter.id to outlineRepository.getScenes(chapter.id)
        }
        return ExportContent(
            book = book,
            parts = parts,
            chapters = chapters,
            scenesByChapter = scenesByChapter,
        )
    }
}

class ExportBookUseCase @Inject constructor(
    private val gatherBookContentUseCase: GatherBookContentUseCase,
    private val exportRepository: ExportRepository,
) {
    suspend operator fun invoke(bookId: String, format: ExportFormat): FileEntry? {
        val content = gatherBookContentUseCase(bookId) ?: return null
        return exportRepository.export(content, format)
    }
}

class CreateBackupUseCase @Inject constructor(
    private val backupRepository: BackupRepository,
) {
    suspend operator fun invoke(): FileEntry = backupRepository.createBackup()
}

class ImportBackupUseCase @Inject constructor(
    private val backupRepository: BackupRepository,
) {
    suspend operator fun invoke(uri: android.net.Uri): Boolean = backupRepository.importBackup(uri)
}

class RestoreBackupUseCase @Inject constructor(
    private val backupRepository: BackupRepository,
) {
    suspend operator fun invoke(entry: FileEntry): Boolean = backupRepository.restoreBackup(entry)
}
