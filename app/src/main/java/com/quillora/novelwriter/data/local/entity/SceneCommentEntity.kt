// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/SceneCommentEntity.kt
// Room entity for inline scene comments anchored by quoted text.

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scene_comments",
    indices = [Index("sceneId")],
)
data class SceneCommentEntity(
    @PrimaryKey val id: String,
    val sceneId: String,
    val anchorText: String,
    val text: String,
    val createdAt: Long,
)
