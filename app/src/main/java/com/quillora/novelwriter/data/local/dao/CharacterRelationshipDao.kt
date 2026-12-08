// File: app/src/main/java/com/quillora/novelwriter/data/local/dao/CharacterRelationshipDao.kt
// DAO for character relationships.

package com.quillora.novelwriter.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.quillora.novelwriter.data.local.entity.CharacterRelationshipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterRelationshipDao {
    @Query("SELECT * FROM character_relationships WHERE bookId = :bookId ORDER BY label ASC")
    fun observeForBook(bookId: String): Flow<List<CharacterRelationshipEntity>>

    @Insert
    suspend fun insert(relationship: CharacterRelationshipEntity)

    @Query("DELETE FROM character_relationships WHERE id = :id")
    suspend fun deleteById(id: String)
}
