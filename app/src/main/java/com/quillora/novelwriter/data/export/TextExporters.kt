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

    /** HTML export with a front-matter title page (title, author, date, word count). */
    fun writeHtml(content: ExportContent, writer: Writer) {
        val generated = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            .format(java.util.Date())
        writer.appendLine("<!DOCTYPE html>")
        writer.appendLine("<html><head><meta charset=\"utf-8\">")
        writer.appendLine("<title>${escapeHtml(content.book.title)}</title>")
        writer.appendLine("<style>body{max-width:42em;margin:2em auto;font-family:serif;line-height:1.6;padding:0 1em}h1,h2{text-align:center}hr{margin:2em 0}</style>")
        writer.appendLine("</head><body>")
        writer.appendLine("<section class=\"front-matter\">")
        writer.appendLine("<h1>${escapeHtml(content.book.title)}</h1>")
        if (content.book.author.isNotBlank()) {
            writer.appendLine("<p style=\"text-align:center\"><em>${escapeHtml(content.book.author)}</em></p>")
        }
        writer.appendLine(
            "<p style=\"text-align:center\">$generated · " +
                "${content.scenesByChapter.values.sumOf { scenes -> scenes.sumOf { it.wordCount } }} words</p>",
        )
        writer.appendLine("</section><hr>")
        forEachSection(content) { heading, body ->
            writer.appendLine("<h2>${escapeHtml(heading)}</h2>")
            if (body.isNotBlank()) {
                body.split(Regex("\\n\\s*\\n")).forEach { para ->
                    if (para.trim() == "***") {
                        writer.appendLine("<p style=\"text-align:center\">* * *</p>")
                    } else {
                        writer.appendLine("<p>${escapeHtml(para).replace("\n", "<br>")}</p>")
                    }
                }
            }
        }
        writer.appendLine("</body></html>")
    }

    /** Minimal RTF 1.5 export with a title page, usable by Word and LibreOffice. */
    fun writeRtf(content: ExportContent, writer: Writer) {
        writer.append("{\\rtf1\\ansi\\deff0{\\fonttbl{\\f0 Georgia;}{\\f1 Courier New;}}")
        writer.append("\\f0\\fs28\\qc\\b " + rtfEscape(content.book.title) + "\\b0\\par\\par")
        if (content.book.author.isNotBlank()) {
            writer.append("\\fs22\\i " + rtfEscape(content.book.author) + "\\i0\\par")
        }
        writer.append("\\fs20\\ql " + rtfEscape("Generated " + java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())) + "\\par")
        writer.append("\\page ")
        forEachSection(content) { heading, body ->
            writer.append("\\fs26\\b " + rtfEscape(heading) + "\\b0\\par\\par")
            if (body.isNotBlank()) {
                body.split(Regex("\\n\\s*\\n")).forEach { para ->
                    if (para.trim() == "***") {
                        writer.append("\\fs22\\qc * * *\\ql\\par\\par")
                    } else {
                        writer.append("\\fs22 " + rtfEscape(para) + "\\par\\par")
                    }
                }
            }
        }
        writer.append("}")
    }

    private fun escapeHtml(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")

    private fun rtfEscape(value: String): String = buildString {
        value.forEach { ch ->
            when {
                ch == '\\' || ch == '{' || ch == '}' -> {
                    append('\\')
                    append(ch)
                }
                ch == '\n' -> append("\\line ")
                ch.code in 32..126 -> append(ch)
                else -> append("\\u").append(ch.code).append('?')
            }
        }
    }

    private inline fun forEachSection(
        content: ExportContent,
        emit: (heading: String, body: String) -> Unit,
    ) {
        var currentPartId: String? = null
        var chapterNumber = 0
        content.chapters.forEach { chapter ->
            if (chapter.partId != currentPartId) {
                currentPartId = chapter.partId
                chapter.partId?.let { partId ->
                    content.parts.firstOrNull { it.id == partId }?.let { part ->
                        emit(part.title, "")
                    }
                }
            }
            chapterNumber++
            val scenes = content.scenesByChapter[chapter.id].orEmpty()
            val body = scenes.joinToString("\n\n***\n\n") { it.content.trim() }
            emit("Chapter $chapterNumber: ${chapter.title}", body)
        }
    }
}
