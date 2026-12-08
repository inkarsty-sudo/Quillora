// File: app/src/main/java/com/quillora/novelwriter/domain/model/Chapter.kt
// Domain model for a chapter with optional part assignment and beat type.

package com.quillora.novelwriter.domain.model

enum class ChapterStatus {
    OUTLINE,
    DRAFT,
    REVISED,
    FINAL,
}

data class Chapter(
    val id: String,
    val bookId: String,
    val partId: String?,
    val title: String,
    val orderIndex: Int,
    val status: ChapterStatus,
    val beatType: String?,
)
