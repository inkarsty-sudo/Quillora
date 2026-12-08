// File: app/src/main/java/com/quillora/novelwriter/data/local/entity/WritingLogEntity.kt
// Room entity for writing sessions; sceneId is a plain reference so logs survive scene deletion.

package com.quillora.novelwriter.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "writing_logs",
    indices = [Index("date")],
)
data class WritingLogEntity(
    @PrimaryKey val id: String,
    val date: String,
    val wordCount: Int,
    val durationMs: Long,
    val sceneId: String?,
)
