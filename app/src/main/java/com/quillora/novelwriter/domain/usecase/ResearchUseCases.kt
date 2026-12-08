// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/ResearchUseCases.kt
// Research vault use cases.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.domain.model.ResearchItem
import com.quillora.novelwriter.domain.model.ResearchType
import com.quillora.novelwriter.domain.repository.ResearchRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class ObserveResearchItemsUseCase @Inject constructor(
    private val researchRepository: ResearchRepository,
) {
    operator fun invoke(bookId: String): Flow<List<ResearchItem>> =
        researchRepository.observeResearchItems(bookId)
}

class ObserveSceneResearchItemsUseCase @Inject constructor(
    private val researchRepository: ResearchRepository,
) {
    operator fun invoke(sceneId: String): Flow<List<ResearchItem>> =
        researchRepository.observeResearchItemsByScene(sceneId)
}

class CreateResearchItemUseCase @Inject constructor(
    private val researchRepository: ResearchRepository,
) {
    suspend operator fun invoke(
        bookId: String,
        type: ResearchType,
        title: String,
        content: String? = null,
        uri: String? = null,
        sceneId: String? = null,
    ): ResearchItem {
        val item = ResearchItem(
            id = UUID.randomUUID().toString(),
            bookId = bookId,
            sceneId = sceneId,
            type = type,
            title = title,
            content = content,
            uri = uri,
            createdAt = System.currentTimeMillis(),
        )
        researchRepository.createResearchItem(item)
        return item
    }
}

class UpdateResearchItemUseCase @Inject constructor(
    private val researchRepository: ResearchRepository,
) {
    suspend operator fun invoke(item: ResearchItem) = researchRepository.updateResearchItem(item)
}

class DeleteResearchItemUseCase @Inject constructor(
    private val researchRepository: ResearchRepository,
) {
    suspend operator fun invoke(id: String) = researchRepository.deleteResearchItem(id)
}
