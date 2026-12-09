// File: app/src/main/java/com/quillora/novelwriter/data/export/PdfExporter.kt
// Android PdfDocument manuscript writer with line-wrapped pagination.

package com.quillora.novelwriter.data.export

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import com.quillora.novelwriter.domain.model.ExportContent
import java.io.OutputStream

internal object PdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 48f

    fun write(content: ExportContent, output: OutputStream) {
        val document = PdfDocument()
        val bodyPaint = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            typeface = Typeface.SERIF
            isAntiAlias = true
        }
        val headingPaint = Paint(bodyPaint).apply {
            textSize = 14f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val titlePaint = Paint(bodyPaint).apply {
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }

        val contentWidth = (PAGE_WIDTH - 2 * MARGIN).toInt()
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas
        var y = MARGIN + titlePaint.textSize

        fun breakPage() {
            document.finishPage(page)
            pageNumber++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            canvas = page.canvas
            y = MARGIN + bodyPaint.textSize
        }

        fun drawText(text: String, paint: Paint, spacingExtra: Float) {
            if (text.isBlank()) {
                y += paint.textSize
                return
            }
            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, android.text.TextPaint(paint), contentWidth)
                .build()
            for (lineIndex in 0 until layout.lineCount) {
                if (y > PAGE_HEIGHT - MARGIN) {
                    breakPage()
                }
                val line = text.substring(layout.getLineStart(lineIndex), layout.getLineEnd(lineIndex))
                canvas.drawText(line, MARGIN, y, paint)
                y += paint.textSize + spacingExtra
            }
        }

        drawText(content.book.title, titlePaint, 4f)
        if (content.book.author.isNotBlank()) {
            drawText(content.book.author, bodyPaint, 6f)
        }
        y += bodyPaint.textSize

        var currentPartId: String? = null
        content.chapters.forEach { chapter ->
            if (chapter.partId != currentPartId) {
                currentPartId = chapter.partId
                chapter.partId?.let { partId ->
                    content.parts.firstOrNull { it.id == partId }?.let { part ->
                        y += bodyPaint.textSize
                        drawText(part.title, headingPaint, 4f)
                    }
                }
            }
            y += bodyPaint.textSize * 0.5f
            drawText(chapter.title, headingPaint, 4f)
            val scenes = content.scenesByChapter[chapter.id].orEmpty()
            scenes.forEach { scene ->
                val body = scene.content.trim()
                if (body.isNotBlank()) {
                    drawText(body, bodyPaint, 2f)
                    y += bodyPaint.textSize * 0.5f
                }
            }
        }

        document.finishPage(page)
        document.writeTo(output)
        document.close()
    }
}
