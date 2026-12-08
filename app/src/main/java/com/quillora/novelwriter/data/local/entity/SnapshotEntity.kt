// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/SnapshotEntity.kt
// Room entity for scene snapshots; deleted with its scene (CASCADE).

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "snapshots",
    indices = [Index("sceneId")],
    foreignKeys = [
        ForeignKey(
            entity = SceneEntity::class,
            parentColumns = ["id"],
            childColumns = ["sceneId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class SnapshotEntity(
    @PrimaryKey val id: String,
    val sceneId: String,
    val title: String,
    val content: String,
    val createdAt: Long,
)
