// File: app/src/main/java/com/quillora/novelwriter/domain/model/EditorPrefs.kt
// Editor typography and behavior preferences shown in the editor settings sheet.

package com.quillora.novelwriter.domain.model

enum class EditorFontFamily {
    SERIF,
    SANS,
    MONO,
}

data class EditorPrefs(
    val fontFamily: EditorFontFamily = EditorFontFamily.SERIF,
    val fontSizeSp: Float = 18f,
    val lineHeightSp: Float = 30f,
    val marginDp: Int = 16,
    val typewriterScrolling: Boolean = false,
    val focusHighlight: Boolean = false,
    val smartPunctuation: Boolean = true,
)
