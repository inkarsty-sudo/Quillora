// File: app/src/main/java/com/quillora/novelwriter/domain/model/Book.kt
// Domain model for a novel with its writing status.

package com.quillora.novelwriter.domain.model

enum class BookStatus {
    PLANNING,
    WRITING,
    REVISING,
    COMPLETED,
}

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val genre: String,
    val description: String,
    val coverColor: Int,
    val coverImage: String? = null,
    val coverPattern: Int = -1,
    val targetWordCount: Int,
    val dailyGoal: Int,
    val status: BookStatus,
    val createdAt: Long,
    val updatedAt: Long,
    val deadlineAt: Long? = null,
)
