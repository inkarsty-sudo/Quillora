// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/ResearchItemEntity.kt
// Room entity for research items; scene link uses SET NULL so research survives scene deletion.

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.quillora.novelwriter.domain.model.ResearchType

@Entity(
    tableName = "research_items",
    indices = [Index("bookId"), Index("sceneId")],
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = SceneEntity::class,
            parentColumns = ["id"],
            childColumns = ["sceneId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class ResearchItemEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val sceneId: String?,
    val type: ResearchType,
    val title: String,
    val content: String?,
    val uri: String?,
    val createdAt: Long,
)
