// File: app/src/main/java/com/quillora/novelwriter/domain/repository/BibleRepository.kt
// Contract for Story Bible CRUD: characters and locations.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.Location
import kotlinx.coroutines.flow.Flow

interface BibleRepository {
    fun observeCharacters(bookId: String): Flow<List<Character>>
    fun observeCharacter(id: String): Flow<Character?>
    suspend fun createCharacter(character: Character)
    suspend fun updateCharacter(character: Character)
    suspend fun deleteCharacter(id: String)

    fun observeLocations(bookId: String): Flow<List<Location>>
    fun observeLocation(id: String): Flow<Location?>
    suspend fun createLocation(location: Location)
    suspend fun updateLocation(location: Location)
    suspend fun deleteLocation(id: String)
}
