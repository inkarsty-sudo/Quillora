// File: app/src/main/java/com/quillora/novelwriter/core/utils/WordCounter.kt
// Single source of truth for word counting used by scenes, stats and the editor.

package com.quillora.novelwriter.core.utils

object WordCounter {

    private val whitespace = Regex("\\s+")

    fun countWords(content: String): Int {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return 0
        return trimmed.split(whitespace).size
    }
}
