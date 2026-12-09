// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/SceneEntity.kt
// Room entity for scenes; POV/location references use SET NULL so deleting a character
// or location never deletes scenes, while scenes cascade with their chapter.

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.quillora.novelwriter.domain.model.SceneStatus

@Entity(
    tableName = "scenes",
    indices = [Index("chapterId"), Index("povCharacterId"), Index("locationId")],
    foreignKeys = [
        ForeignKey(
            entity = ChapterEntity::class,
            parentColumns = ["id"],
            childColumns = ["chapterId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["povCharacterId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = LocationEntity::class,
            parentColumns = ["id"],
            childColumns = ["locationId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class SceneEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val title: String,
    val content: String,
    val orderIndex: Int,
    val wordCount: Int,
    val notes: String,
    val updatedAt: Long,
    val povCharacterId: String?,
    val locationId: String?,
    val storyDate: String?,
    val storyTime: String?,
    val sceneStatus: SceneStatus,
    val goal: String?,
    val conflict: String?,
    val outcome: String?,
    val boneyard: Boolean = false,
    val participatingCharacterIds: String = "",
)
