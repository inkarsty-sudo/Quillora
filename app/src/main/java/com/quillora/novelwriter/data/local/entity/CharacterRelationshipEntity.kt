// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/CharacterRelationshipEntity.kt
// Room entity for character-to-character relationships.

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "character_relationships",
    indices = [Index("bookId"), Index("fromCharacterId"), Index("toCharacterId")],
)
data class CharacterRelationshipEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val fromCharacterId: String,
    val toCharacterId: String,
    val label: String,
)
