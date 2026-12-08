// File: app/src/main/java/com/quillora/novelwriter/domain/model/CharacterRelationship.kt
// Directed labeled relationship between two characters of a book.

package com.quillora.novelwriter.domain.model

data class CharacterRelationship(
    val id: String,
    val bookId: String,
    val fromCharacterId: String,
    val toCharacterId: String,
    val label: String,
)
