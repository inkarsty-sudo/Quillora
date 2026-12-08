// File: app/src/main/java/com/quillora/novelwriter/data/export/DocxExporter.kt
// Apache POI 5.2.5 DOCX manuscript writer.

package com.quillora.novelwriter.data.export

import com.quillora.novelwriter.domain.model.ExportContent
import org.apache.poi.xwpf.usermodel.ParagraphAlignment
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.OutputStream

internal object DocxExporter {

    fun write(content: ExportContent, output: OutputStream) {
        val document = XWPFDocument()
        try {
            val title = document.createParagraph()
            title.alignment = ParagraphAlignment.CENTER
            val titleRun = title.createRun()
            titleRun.setText(content.book.title)
            titleRun.setBold(true)
            titleRun.setFontSize(24)

            if (content.book.author.isNotBlank()) {
                val author = document.createParagraph()
                author.alignment = ParagraphAlignment.CENTER
                val authorRun = author.createRun()
                authorRun.setText(content.book.author)
                authorRun.setItalic(true)
                authorRun.setFontSize(12)
            }

            var currentPartId: String? = null
            content.chapters.forEach { chapter ->
                if (chapter.partId != currentPartId) {
                    currentPartId = chapter.partId
                    chapter.partId?.let { partId ->
                        content.parts.firstOrNull { it.id == partId }?.let { part ->
                            val partParagraph = document.createParagraph()
                            partParagraph.spacingBefore = 240
                            val partRun = partParagraph.createRun()
                            partRun.setText(part.title)
                            partRun.setBold(true)
                            partRun.setFontSize(18)
                        }
                    }
                }

                val chapterParagraph = document.createParagraph()
                chapterParagraph.spacingBefore = 200
                val chapterRun = chapterParagraph.createRun()
                chapterRun.setText(chapter.title)
                chapterRun.setBold(true)
                chapterRun.setFontSize(14)

                val scenes = content.scenesByChapter[chapter.id].orEmpty()
                scenes.forEach { scene ->
                    val bodyParagraph = document.createParagraph()
                    bodyParagraph.spacingAfter = 120
                    val bodyRun = bodyParagraph.createRun()
                    bodyRun.setText(scene.content.trim())
                    bodyRun.setFontSize(11)
                }
            }
            document.write(output)
        } finally {
            document.close()
        }
    }
}
