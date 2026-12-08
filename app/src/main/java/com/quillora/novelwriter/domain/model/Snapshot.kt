// File: app/src/main/java/com/quillora/novelwriter/domain/model/Snapshot.kt
// Domain model for a point-in-time snapshot of scene content.

package com.quillora.novelwriter.domain.model

data class Snapshot(
    val id: String,
    val sceneId: String,
    val title: String,
    val content: String,
    val createdAt: Long,
)
