// File: app/src/main/java/com/quillora/novelwriter/domain/repository/RelationshipRepository.kt
// Contract for character-to-character relationships.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.CharacterRelationship
import kotlinx.coroutines.flow.Flow

interface RelationshipRepository {
    fun observeRelationships(bookId: String): Flow<List<CharacterRelationship>>
    suspend fun addRelationship(relationship: CharacterRelationship)
    suspend fun deleteRelationship(id: String)
}
