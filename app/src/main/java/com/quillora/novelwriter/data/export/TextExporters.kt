// File: app/src/main/java/com/quillora/novelwriter/data/export/TextExporters.kt
// Plain-text and Markdown manuscript writers.

package com.quillora.novelwriter.data.export

import com.quillora.novelwriter.domain.model.ExportContent
import java.io.Writer

internal object TextExporters {

    fun writeTxt(content: ExportContent, writer: Writer) {
        writer.appendLine(content.book.title)
        if (content.book.author.isNotBlank()) {
            writer.appendLine(content.book.author)
        }
        writer.appendLine()
        forEachSection(content) { heading, body ->
            writer.appendLine(heading)
            writer.appendLine()
            if (body.isNotBlank()) {
                writer.appendLine(body)
                writer.appendLine()
            }
        }
    }

    fun writeMarkdown(content: ExportContent, writer: Writer) {
        writer.appendLine("# ${content.book.title}")
        if (content.book.author.isNotBlank()) {
            writer.appendLine()
            writer.appendLine("*${content.book.author}*")
        }
        forEachSection(content) { heading, body ->
            writer.appendLine()
            writer.appendLine("## $heading")
            writer.appendLine()
            if (body.isNotBlank()) {
                writer.appendLine(body)
            }
        }
    }

    private inline fun forEachSection(
        content: ExportContent,
        emit: (heading: String, body: String) -> Unit,
    ) {
        var currentPartId: String? = null
        content.chapters.forEach { chapter ->
            if (chapter.partId != currentPartId) {
                currentPartId = chapter.partId
                chapter.partId?.let { partId ->
                    content.parts.firstOrNull { it.id == partId }?.let { part ->
                        emit(part.title, "")
                    }
                }
            }
            val scenes = content.scenesByChapter[chapter.id].orEmpty()
            val body = scenes.joinToString("\n\n") { it.content.trim() }
            emit(chapter.title, body)
        }
    }
}
