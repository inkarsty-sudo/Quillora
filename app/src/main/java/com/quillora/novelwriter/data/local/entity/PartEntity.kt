// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/PartEntity.kt
// Room entity for parts; deleted with its book (CASCADE).

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "parts",
    indices = [Index("bookId")],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class PartEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val title: String,
    val orderIndex: Int,
)
