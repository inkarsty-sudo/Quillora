// File: app/src/main/java/com/quillora/novelwriter/domain/model/ExportFormat.kt
// Export formats and the gathered manuscript snapshot used by the exporters.

package com.quillora.novelwriter.domain.model

enum class ExportFormat(val fileExtension: String) {
    TXT("txt"),
    MARKDOWN("md"),
    HTML("html"),
    RTF("rtf"),
    DOCX("docx"),
    EPUB("epub"),
    PDF("pdf"),
}

data class ExportContent(
    val book: Book,
    val parts: List<Part>,
    val chapters: List<Chapter>,
    val scenesByChapter: Map<String, List<Scene>>,
)
