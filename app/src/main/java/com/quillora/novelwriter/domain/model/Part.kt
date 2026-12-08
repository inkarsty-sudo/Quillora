// File: app/src/main/java/com/quillora/novelwriter/domain/model/Part.kt
// Domain model for an optional part (act/section) grouping chapters.

package com.quillora.novelwriter.domain.model

data class Part(
    val id: String,
    val bookId: String,
    val title: String,
    val orderIndex: Int,
)
