// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/RelationshipUseCases.kt
// Use cases for character relationships.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.domain.model.CharacterRelationship
import com.quillora.novelwriter.domain.repository.RelationshipRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class ObserveRelationshipsUseCase @Inject constructor(
    private val relationshipRepository: RelationshipRepository,
) {
    operator fun invoke(bookId: String): Flow<List<CharacterRelationship>> =
        relationshipRepository.observeRelationships(bookId)
}

class AddRelationshipUseCase @Inject constructor(
    private val relationshipRepository: RelationshipRepository,
) {
    suspend operator fun invoke(
        bookId: String,
        fromCharacterId: String,
        toCharacterId: String,
        label: String,
    ) {
        relationshipRepository.addRelationship(
            CharacterRelationship(
                id = UUID.randomUUID().toString(),
                bookId = bookId,
                fromCharacterId = fromCharacterId,
                toCharacterId = toCharacterId,
                label = label,
            ),
        )
    }
}

class DeleteRelationshipUseCase @Inject constructor(
    private val relationshipRepository: RelationshipRepository,
) {
    suspend operator fun invoke(id: String) = relationshipRepository.deleteRelationship(id)
}
