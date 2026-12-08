// File: app/src/androidTest/java/com/quillora/novelwriter/core/utils/MarkdownRendererTest.kt
// Tests for markdown styling and clickable mention links in the preview renderer.

package com.quillora.novelwriter.core.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownRendererTest {

    private val mentions = mapOf("maya chen" to "char-1")

    private fun render(content: String, onMentionClick: (String) -> Unit = {}) =
        MarkdownRenderer.toAnnotatedString(
            content = content,
            baseColor = Color.Black,
            headingColor = Color.Gray,
            quoteColor = Color.DarkGray,
            mentionColor = Color.Blue,
            mentions = mentions,
            onMentionClick = onMentionClick,
        )

    @Test
    fun headingsBoldAndItalic_areStyled() {
        val result = render("# Title\n**bold** and *italic*")
        assertEquals("# Title\n**bold** and *italic*".replace("# ", "").replace("**", "").replace("*", ""), result.text)
        val styles = result.spanStyles.map { it.item }
        assertTrue(styles.any { it.fontWeight == FontWeight.Bold && it.fontSize.value == 26f })
        assertTrue(styles.any { it.fontWeight == FontWeight.Bold })
        assertTrue(styles.any { it.fontStyle == FontStyle.Italic })
    }

    @Test
    fun mention_becomesClickableLink() {
        var clicked: String? = null
        val result = render("Hello @Maya Chen today") { clicked = it }
        assertTrue(result.text.contains("@Maya Chen"))
        val links = result.getLinkAnnotations(0, result.text.length)
        assertTrue(links.isNotEmpty())
        val listener = links.first().item.linkInteractionListener
        checkNotNull(listener)
        listener.onClick(links.first().item)
        assertEquals("char-1", clicked)
    }

    @Test
    fun unknownMention_staysPlain() {
        val result = render("Hello @Nobody here")
        assertTrue(result.getLinkAnnotations(0, result.text.length).isEmpty())
        assertEquals("Hello @Nobody here", result.text)
    }
}
