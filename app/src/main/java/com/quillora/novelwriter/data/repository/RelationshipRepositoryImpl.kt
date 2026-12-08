// File: app/src/main/java/com/quillora/novelwriter/data/repository/RelationshipRepositoryImpl.kt
// RelationshipRepository backed by the character relationship DAO.

package com.quillora.novelwriter.data.repository

import com.quillora.novelwriter.data.local.dao.CharacterRelationshipDao
import com.quillora.novelwriter.data.local.entity.CharacterRelationshipEntity
import com.quillora.novelwriter.domain.model.CharacterRelationship
import com.quillora.novelwriter.domain.repository.RelationshipRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RelationshipRepositoryImpl @Inject constructor(
    private val characterRelationshipDao: CharacterRelationshipDao,
) : RelationshipRepository {

    override fun observeRelationships(bookId: String): Flow<List<CharacterRelationship>> =
        characterRelationshipDao.observeForBook(bookId)
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun addRelationship(relationship: CharacterRelationship) {
        characterRelationshipDao.insert(relationship.toEntity())
    }

    override suspend fun deleteRelationship(id: String) {
        characterRelationshipDao.deleteById(id)
    }

    private fun CharacterRelationshipEntity.toDomain(): CharacterRelationship = CharacterRelationship(
        id = id,
        bookId = bookId,
        fromCharacterId = fromCharacterId,
        toCharacterId = toCharacterId,
        label = label,
    )

    private fun CharacterRelationship.toEntity(): CharacterRelationshipEntity =
        CharacterRelationshipEntity(
            id = id,
            bookId = bookId,
            fromCharacterId = fromCharacterId,
            toCharacterId = toCharacterId,
            label = label,
        )
}
