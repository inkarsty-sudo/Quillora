// File: app/src/main/java/com/quillora/novelwriter/domain/model/SceneComment.kt
// Inline comment anchored to a quoted passage of a scene.

package com.quillora.novelwriter.domain.model

data class SceneComment(
    val id: String,
    val sceneId: String,
    val anchorText: String,
    val text: String,
    val createdAt: Long,
)
