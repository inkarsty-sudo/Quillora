// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/LocationEntity.kt
// Room entity for Story Bible locations; deleted with its book (CASCADE).

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "locations",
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
data class LocationEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val name: String,
    val type: String?,
    val description: String,
    val climate: String?,
    val imageUri: String?,
)
