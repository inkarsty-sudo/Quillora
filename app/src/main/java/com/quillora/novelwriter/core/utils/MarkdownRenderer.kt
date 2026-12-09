// File: app/src/main/java/com/quillora/novelwriter/core/utils/MarkdownRenderer.kt
// Converts light markdown (headings, bold, italic, quotes, @mentions) into styled AnnotatedString.

package com.quillora.novelwriter.core.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.sp

object MarkdownRenderer {

    /**
     * Renders [content] with light markdown styling. [mentions] maps lower-cased
     * character names to their ids; matching @Name tokens become clickable links
     * reported through [onMentionClick].
     */
    fun toAnnotatedString(
        content: String,
        baseColor: Color,
        headingColor: Color,
        quoteColor: Color,
        mentionColor: Color,
        mentions: Map<String, String>,
        onMentionClick: (String) -> Unit,
        locations: Map<String, String> = emptyMap(),
        onLocationClick: (String) -> Unit = {},
    ): AnnotatedString = buildAnnotatedString {
        content.lines().forEachIndexed { index, rawLine ->
            if (index > 0) append("\n")
            when {
                rawLine.startsWith("### ") -> {
                    pushStyle(SpanStyle(fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = headingColor))
                    appendInline(rawLine.substring(4), baseColor, quoteColor, mentionColor, mentions, onMentionClick, locations, onLocationClick)
                    pop()
                }
                rawLine.startsWith("## ") -> {
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, color = headingColor))
                    appendInline(rawLine.substring(3), baseColor, quoteColor, mentionColor, mentions, onMentionClick, locations, onLocationClick)
                    pop()
                }
                rawLine.startsWith("# ") -> {
                    pushStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, color = headingColor))
                    appendInline(rawLine.substring(2), baseColor, quoteColor, mentionColor, mentions, onMentionClick, locations, onLocationClick)
                    pop()
                }
                rawLine.startsWith("> ") -> {
                    pushStyle(SpanStyle(fontStyle = FontStyle.Italic, color = quoteColor))
                    appendInline(rawLine.substring(2), baseColor, quoteColor, mentionColor, mentions, onMentionClick, locations, onLocationClick)
                    pop()
                }
                else -> appendInline(rawLine, baseColor, quoteColor, mentionColor, mentions, onMentionClick, locations, onLocationClick)
            }
        }
    }

    private fun AnnotatedString.Builder.appendInline(
        line: String,
        baseColor: Color,
        quoteColor: Color,
        mentionColor: Color,
        mentions: Map<String, String>,
        onMentionClick: (String) -> Unit,
        locations: Map<String, String>,
        onLocationClick: (String) -> Unit,
    ) {
        var index = 0
        while (index < line.length) {
            val rest = line.substring(index)
            when {
                rest.startsWith("[[") && locations.isNotEmpty() -> {
                    val end = line.indexOf("]]", index + 2)
                    val label = if (end > index + 2) line.substring(index + 2, end) else ""
                    val id = locations[label.lowercase()]
                    if (end > index + 2 && id != null) {
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = id,
                                styles = TextLinkStyles(style = SpanStyle(color = mentionColor, textDecoration = TextDecoration.Underline)),
                                linkInteractionListener = LinkAnnotationListener(id, onLocationClick),
                            ),
                        ) {
                            append("[[")
                            append(label)
                            append("]]")
                        }
                        index = end + 2
                    } else {
                        append("[[")
                        index += 2
                    }
                }
                rest.startsWith("**") -> {
                    val end = line.indexOf("**", index + 2)
                    if (end > index + 2) {
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor))
                        append(line.substring(index + 2, end))
                        pop()
                        index = end + 2
                    } else {
                        append("**")
                        index += 2
                    }
                }
                rest.startsWith("*") -> {
                    val end = line.indexOf("*", index + 1)
                    if (end > index + 1) {
                        pushStyle(SpanStyle(fontStyle = FontStyle.Italic, color = baseColor))
                        append(line.substring(index + 1, end))
                        pop()
                        index = end + 1
                    } else {
                        append("*")
                        index += 1
                    }
                }
                line[index] == '@' && mentions.isNotEmpty() -> {
                    val matched = matchMention(line, index + 1, mentions)
                    if (matched != null) {
                        val (name, id) = matched
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = id,
                                styles = TextLinkStyles(style = SpanStyle(color = mentionColor, textDecoration = TextDecoration.Underline)),
                                linkInteractionListener = LinkAnnotationListener(id, onMentionClick),
                            ),
                        ) {
                            append("@")
                            append(name)
                        }
                        index += 1 + name.length
                    } else {
                        append("@")
                        index += 1
                    }
                }
                else -> {
                    append(line[index])
                    index += 1
                }
            }
        }
    }

    private fun matchMention(
        line: String,
        start: Int,
        mentions: Map<String, String>,
    ): Pair<String, String>? {
        val lowerLine = line.lowercase()
        var best: Pair<String, String>? = null
        for ((nameKey, id) in mentions) {
            if (lowerLine.startsWith(nameKey, start)) {
                val end = start + nameKey.length
                val boundaryOk = end >= line.length || !line[end].isLetterOrDigit()
                if (boundaryOk && (best == null || nameKey.length > best.first.length)) {
                    best = nameKey to id
                }
            }
        }
        return best?.let { (key, id) -> line.substring(start, start + key.length) to id }
    }
}

private class LinkAnnotationListener(
    private val id: String,
    private val onClick: (String) -> Unit,
) : androidx.compose.ui.text.LinkInteractionListener {
    override fun onClick(link: LinkAnnotation) {
        onClick(id)
    }
}
