// File: app/src/main/java/com/quillora/novelwriter/data/repository/BibleRepositoryImpl.kt
// BibleRepository backed by Character/Location DAOs.

package com.quillora.novelwriter.data.repository

import com.quillora.novelwriter.data.local.dao.CharacterDao
import com.quillora.novelwriter.data.local.dao.LocationDao
import com.quillora.novelwriter.data.mapper.toDomain
import com.quillora.novelwriter.data.mapper.toEntity
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.Location
import com.quillora.novelwriter.domain.repository.BibleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BibleRepositoryImpl @Inject constructor(
    private val characterDao: CharacterDao,
    private val locationDao: LocationDao,
) : BibleRepository {

    override fun observeCharacters(bookId: String): Flow<List<Character>> =
        characterDao.observeByBook(bookId).map { entities -> entities.map { it.toDomain() } }

    override fun observeCharacter(id: String): Flow<Character?> =
        characterDao.observeById(id).map { it?.toDomain() }

    override suspend fun createCharacter(character: Character) {
        withContext(Dispatchers.IO) { characterDao.insert(character.toEntity()) }
    }

    override suspend fun updateCharacter(character: Character) {
        withContext(Dispatchers.IO) { characterDao.update(character.toEntity()) }
    }

    override suspend fun deleteCharacter(id: String) {
        withContext(Dispatchers.IO) { characterDao.deleteById(id) }
    }

    override fun observeLocations(bookId: String): Flow<List<Location>> =
        locationDao.observeByBook(bookId).map { entities -> entities.map { it.toDomain() } }

    override fun observeLocation(id: String): Flow<Location?> =
        locationDao.observeById(id).map { it?.toDomain() }

    override suspend fun createLocation(location: Location) {
        withContext(Dispatchers.IO) { locationDao.insert(location.toEntity()) }
    }

    override suspend fun updateLocation(location: Location) {
        withContext(Dispatchers.IO) { locationDao.update(location.toEntity()) }
    }

    override suspend fun deleteLocation(id: String) {
        withContext(Dispatchers.IO) { locationDao.deleteById(id) }
    }
}
