// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/BookEntity.kt
// Room entity for books; owner of the whole hierarchy (cascade root).

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.quillora.novelwriter.domain.model.BookStatus

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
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
