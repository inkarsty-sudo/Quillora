// File: app/src/main/java/com/quillora/novelwriter/data/repository/ResearchRepositoryImpl.kt
// ResearchRepository backed by ResearchItemDao.

package com.quillora.novelwriter.data.repository

import com.quillora.novelwriter.data.local.dao.ResearchItemDao
import com.quillora.novelwriter.data.mapper.toDomain
import com.quillora.novelwriter.data.mapper.toEntity
import com.quillora.novelwriter.domain.model.ResearchItem
import com.quillora.novelwriter.domain.repository.ResearchRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ResearchRepositoryImpl @Inject constructor(
    private val researchItemDao: ResearchItemDao,
) : ResearchRepository {

    override fun observeResearchItems(bookId: String): Flow<List<ResearchItem>> =
        researchItemDao.observeByBook(bookId).map { entities -> entities.map { it.toDomain() } }

    override fun observeResearchItemsByScene(sceneId: String): Flow<List<ResearchItem>> =
        researchItemDao.observeByScene(sceneId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun createResearchItem(item: ResearchItem) {
        withContext(Dispatchers.IO) { researchItemDao.insert(item.toEntity()) }
    }

    override suspend fun updateResearchItem(item: ResearchItem) {
        withContext(Dispatchers.IO) { researchItemDao.update(item.toEntity()) }
    }

    override suspend fun deleteResearchItem(id: String) {
        withContext(Dispatchers.IO) { researchItemDao.deleteById(id) }
    }
}
