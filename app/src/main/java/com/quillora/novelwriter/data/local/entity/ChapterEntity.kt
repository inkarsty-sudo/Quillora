// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/ChapterEntity.kt
// Room entity for chapters; partId is nullable (ungrouped chapters) and cascades with its part.

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.quillora.novelwriter.domain.model.ChapterStatus

@Entity(
    tableName = "chapters",
    indices = [Index("bookId"), Index("partId")],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = PartEntity::class,
            parentColumns = ["id"],
            childColumns = ["partId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class ChapterEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val partId: String?,
    val title: String,
    val orderIndex: Int,
    val status: ChapterStatus,
    val beatType: String?,
)
