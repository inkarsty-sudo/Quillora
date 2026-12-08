// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/CharacterEntity.kt
// Room entity for Story Bible characters; deleted with its book (CASCADE).

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "characters",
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
data class CharacterEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val name: String,
    val aliases: String?,
    val role: String,
    val age: Int?,
    val appearance: String,
    val traits: String,
    val backstory: String,
    val arc: String,
    val voiceNotes: String,
    val imageUri: String?,
    val isAlive: Boolean,
)
