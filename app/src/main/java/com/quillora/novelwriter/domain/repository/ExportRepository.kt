// File: app/src/main/java/com/quillora/novelwriter/domain/repository/ExportRepository.kt
// Contract for writing a manuscript snapshot to an export file in the private exports folder.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.ExportContent
import com.quillora.novelwriter.domain.model.ExportFormat
import com.quillora.novelwriter.domain.model.FileEntry

interface ExportRepository {
    suspend fun export(content: ExportContent, format: ExportFormat): FileEntry
}
