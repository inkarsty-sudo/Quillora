// File: app/src/main/java/com/quillora/novelwriter/domain/model/WritingLog.kt
// Domain model for one writing session (streaks and statistics source).

package com.quillora.novelwriter.domain.model

data class WritingLog(
    val id: String,
    val date: String,
    val wordCount: Int,
    val durationMs: Long,
    val sceneId: String?,
)
