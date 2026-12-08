// File: app/src/main/java/com/quillora/novelwriter/domain/repository/ResearchRepository.kt
// Contract for research vault CRUD.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.ResearchItem
import kotlinx.coroutines.flow.Flow

interface ResearchRepository {
    fun observeResearchItems(bookId: String): Flow<List<ResearchItem>>
    fun observeResearchItemsByScene(sceneId: String): Flow<List<ResearchItem>>
    suspend fun createResearchItem(item: ResearchItem)
    suspend fun updateResearchItem(item: ResearchItem)
    suspend fun deleteResearchItem(id: String)
}
