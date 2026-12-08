// File: app/src/main/java/com/quillora/novelwriter/data/export/EpubExporter.kt
// Minimal EPUB 3 manuscript writer (container, OPF package, nav, XHTML sections).

package com.quillora.novelwriter.data.export

import com.quillora.novelwriter.domain.model.ExportContent
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

internal object EpubExporter {

    fun write(content: ExportContent, output: OutputStream, coverBytes: ByteArray? = null) {
        val sections = buildSections(content)
        val zip = ZipOutputStream(output)
        try {
            val mimetype = "application/epub+zip".toByteArray(Charsets.US_ASCII)
            val mimetypeEntry = ZipEntry("mimetype")
            mimetypeEntry.method = ZipEntry.STORED
            mimetypeEntry.size = mimetype.size.toLong()
            mimetypeEntry.crc = java.util.zip.CRC32().apply { update(mimetype) }.value
            zip.putNextEntry(mimetypeEntry)
            zip.write(mimetype)
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("META-INF/container.xml"))
            zip.write(containerXml().toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("OEBPS/content.opf"))
            zip.write(
                contentOpf(content, sections.size, hasCover = coverBytes != null)
                    .toByteArray(Charsets.UTF_8),
            )
            zip.closeEntry()

            if (coverBytes != null) {
                zip.putNextEntry(ZipEntry("OEBPS/cover.png"))
                zip.write(coverBytes)
                zip.closeEntry()

                zip.putNextEntry(ZipEntry("OEBPS/cover.xhtml"))
                zip.write(coverXhtml(content).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            zip.putNextEntry(ZipEntry("OEBPS/nav.xhtml"))
            zip.write(navXhtml(content, sections).toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("OEBPS/style.css"))
            zip.write(styleCss().toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            sections.forEachIndexed { index, section ->
                zip.putNextEntry(ZipEntry("OEBPS/section_${index + 1}.xhtml"))
                zip.write(sectionXhtml(section.title, section.body).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        } finally {
            zip.close()
        }
    }

    private data class Section(val title: String, val body: String)

    private fun buildSections(content: ExportContent): List<Section> {
        val sections = mutableListOf<Section>()
        var currentPartId: String? = null
        content.chapters.forEach { chapter ->
            if (chapter.partId != currentPartId) {
                currentPartId = chapter.partId
                chapter.partId?.let { partId ->
                    content.parts.firstOrNull { it.id == partId }?.let { part ->
                        sections += Section(title = part.title, body = "")
                    }
                }
            }
            val scenes = content.scenesByChapter[chapter.id].orEmpty()
            sections += Section(
                title = chapter.title,
                body = scenes.joinToString("\n\n***\n\n") { it.content.trim() },
            )
        }
        return sections
    }

    private fun containerXml(): String = """
        <?xml version="1.0" encoding="UTF-8"?>
        <container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
          <rootfiles>
            <rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/>
          </rootfiles>
        </container>
    """.trimIndent()

    private fun contentOpf(
        content: ExportContent,
        sectionCount: Int,
        hasCover: Boolean,
    ): String = buildString {
        appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        appendLine("""<package xmlns="http://www.idpf.org/2007/opf" version="3.0" unique-identifier="book-id">""")
        appendLine("""  <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">""")
        appendLine("""    <dc:identifier id="book-id">urn:uuid:${content.book.id}</dc:identifier>""")
        appendLine("""    <dc:title>${escapeXml(content.book.title)}</dc:title>""")
        if (content.book.author.isNotBlank()) {
            appendLine("""    <dc:creator>${escapeXml(content.book.author)}</dc:creator>""")
        }
        appendLine("""    <dc:language>und</dc:language>""")
        if (hasCover) {
            appendLine("""    <meta name="cover" content="cover-img"/>""")
        }
        appendLine("""  </metadata>""")
        appendLine("""  <manifest>""")
        appendLine("""    <item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/>""")
        appendLine("""    <item id="css" href="style.css" media-type="text/css"/>""")
        if (hasCover) {
            appendLine("""    <item id="cover-img" href="cover.png" media-type="image/png" properties="cover-image"/>""")
            appendLine("""    <item id="cover" href="cover.xhtml" media-type="application/xhtml+xml"/>""")
        }
        for (i in 1..sectionCount) {
            appendLine("""    <item id="section$i" href="section_$i.xhtml" media-type="application/xhtml+xml"/>""")
        }
        appendLine("""  </manifest>""")
        appendLine("""  <spine>""")
        if (hasCover) {
            appendLine("""    <itemref idref="cover"/>""")
        }
        for (i in 1..sectionCount) {
            appendLine("""    <itemref idref="section$i"/>""")
        }
        appendLine("""  </spine>""")
        appendLine("""</package>""")
    }

    private fun coverXhtml(content: ExportContent): String = buildString {
        appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        appendLine("""<!DOCTYPE html>""")
        appendLine("""<html xmlns="http://www.w3.org/1999/xhtml">""")
        appendLine("""<head><title>${escapeXml(content.book.title)}</title></head>""")
        appendLine("""<body style="margin:0;text-align:center;">""")
        appendLine("""<img src="cover.png" alt="${escapeXml(content.book.title)}" style="max-width:100%;max-height:100%;"/>""")
        appendLine("""</body></html>""")
    }

    private fun navXhtml(content: ExportContent, sections: List<Section>): String = buildString {
        appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        appendLine("""<!DOCTYPE html>""")
        appendLine("""<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">""")
        appendLine("""<head><title>${escapeXml(content.book.title)}</title><link rel="stylesheet" href="style.css"/></head>""")
        appendLine("""<body><nav epub:type="toc"><h1>${escapeXml(content.book.title)}</h1><ol>""")
        sections.forEachIndexed { index, section ->
            appendLine("""<li><a href="section_${index + 1}.xhtml">${escapeXml(section.title)}</a></li>""")
        }
        appendLine("""</ol></nav></body></html>""")
    }

    private fun sectionXhtml(title: String, body: String): String = buildString {
        appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        appendLine("""<!DOCTYPE html>""")
        appendLine("""<html xmlns="http://www.w3.org/1999/xhtml">""")
        appendLine("""<head><title>${escapeXml(title)}</title><link rel="stylesheet" href="style.css"/></head>""")
        appendLine("""<body>""")
        appendLine("""<h2>${escapeXml(title)}</h2>""")
        body.split("\n\n").filter { it.isNotBlank() }.forEach { paragraph ->
            if (paragraph.trim() == "***") {
                appendLine("""<p class="break">* * *</p>""")
            } else {
                appendLine("<p>${escapeXml(paragraph.trim()).replace("\n", "<br/>")}</p>")
            }
        }
        appendLine("""</body></html>""")
    }

    private fun styleCss(): String = """
        body { font-family: serif; line-height: 1.6; margin: 1.5em; }
        h2 { font-size: 1.3em; margin-top: 1.5em; }
        .break { text-align: center; margin: 1.5em 0; }
    """.trimIndent()

    private fun escapeXml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
