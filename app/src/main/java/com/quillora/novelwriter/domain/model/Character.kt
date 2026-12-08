// File: app/src/main/java/com/quillora/novelwriter/domain/model/Character.kt
// Domain model for a Story Bible character.

package com.quillora.novelwriter.domain.model

data class Character(
    val id: String,
    val bookId: String,
    val name: String,
    val aliases: String?,
    val role: String,
    val age: Int?,
    val appearance: String,
    val traits: String,
    val backstory: String,
    val arc: String,
    val voiceNotes: String,
    val imageUri: String?,
    val isAlive: Boolean,
)
