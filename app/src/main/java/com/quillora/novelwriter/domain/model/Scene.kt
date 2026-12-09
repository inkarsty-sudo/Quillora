// File: app/src/main/java/com/quillora/novelwriter/domain/model/Scene.kt
// Domain model for a scene: content, metadata (POV/location/story date) and goal-conflict-outcome.

package com.quillora.novelwriter.domain.model

enum class SceneStatus {
    IDEA,
    OUTLINED,
    FIRST_DRAFT,
    DRAFT,
    REVISED,
    POLISHED,
    FINAL,
}

data class Scene(
    val id: String,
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
    val participatingCharacterIds: List<String> = emptyList(),
)
