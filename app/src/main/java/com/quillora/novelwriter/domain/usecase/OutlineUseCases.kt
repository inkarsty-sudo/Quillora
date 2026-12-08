// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/OutlineUseCases.kt
// Outline use cases: observe/create/update/delete for parts, chapters and scenes,
// auto-computed order indexes, persistent reordering and word-counted scene saves.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.core.utils.WordCounter
import com.quillora.novelwriter.domain.model.Chapter
import com.quillora.novelwriter.domain.model.ChapterStatus
import com.quillora.novelwriter.domain.model.Part
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.model.SceneStatus
import com.quillora.novelwriter.domain.repository.OutlineRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class ObservePartsUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    operator fun invoke(bookId: String): Flow<List<Part>> = outlineRepository.observeParts(bookId)
}

class ObserveChaptersUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    operator fun invoke(bookId: String): Flow<List<Chapter>> = outlineRepository.observeChapters(bookId)
}

class ObserveChapterUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    operator fun invoke(id: String): Flow<Chapter?> = outlineRepository.observeChapter(id)
}

class ObserveScenesUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    operator fun invoke(chapterId: String): Flow<List<Scene>> = outlineRepository.observeScenes(chapterId)
}

class ObserveBookScenesUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    operator fun invoke(bookId: String): Flow<List<Scene>> = outlineRepository.observeBookScenes(bookId)
}

class ObserveSceneUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    operator fun invoke(sceneId: String): Flow<Scene?> = outlineRepository.observeScene(sceneId)
}

class CreatePartUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(bookId: String, title: String): Part {
        val orderIndex = nextOrder(outlineRepository.getParts(bookId).map { it.orderIndex })
        val part = Part(
            id = UUID.randomUUID().toString(),
            bookId = bookId,
            title = title,
            orderIndex = orderIndex,
        )
        outlineRepository.createPart(part)
        return part
    }
}

class CreateChapterUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(
        bookId: String,
        title: String,
        partId: String? = null,
        status: ChapterStatus = ChapterStatus.OUTLINE,
        beatType: String? = null,
    ): Chapter {
        val orderIndex = nextOrder(outlineRepository.getChapters(bookId).map { it.orderIndex })
        val chapter = Chapter(
            id = UUID.randomUUID().toString(),
            bookId = bookId,
            partId = partId,
            title = title,
            orderIndex = orderIndex,
            status = status,
            beatType = beatType,
        )
        outlineRepository.createChapter(chapter)
        return chapter
    }
}

class CreateSceneUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(
        chapterId: String,
        title: String,
        content: String = "",
        notes: String = "",
    ): Scene {
        val orderIndex = nextOrder(outlineRepository.getScenes(chapterId).map { it.orderIndex })
        val scene = Scene(
            id = UUID.randomUUID().toString(),
            chapterId = chapterId,
            title = title,
            content = content,
            orderIndex = orderIndex,
            wordCount = WordCounter.countWords(content),
            notes = notes,
            updatedAt = System.currentTimeMillis(),
            povCharacterId = null,
            locationId = null,
            storyDate = null,
            storyTime = null,
            sceneStatus = SceneStatus.DRAFT,
            goal = null,
            conflict = null,
            outcome = null,
        )
        outlineRepository.createScene(scene)
        return scene
    }
}

class UpdatePartUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(part: Part) = outlineRepository.updatePart(part)
}

class UpdateChapterUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(chapter: Chapter) = outlineRepository.updateChapter(chapter)
}

class UpdateSceneUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(scene: Scene) {
        outlineRepository.updateScene(
            scene.copy(
                wordCount = WordCounter.countWords(scene.content),
                updatedAt = System.currentTimeMillis(),
            )
        )
    }
}

class SaveSceneContentUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(sceneId: String, content: String): Scene? {
        val scene = outlineRepository.getScene(sceneId) ?: return null
        val updated = scene.copy(
            content = content,
            wordCount = WordCounter.countWords(content),
            updatedAt = System.currentTimeMillis(),
        )
        outlineRepository.updateScene(updated)
        return updated
    }
}

class DeletePartUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(id: String) = outlineRepository.deletePart(id)
}

class DeleteChapterUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(id: String) = outlineRepository.deleteChapter(id)
}

class DeleteSceneUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(id: String) = outlineRepository.deleteScene(id)
}

class ReorderPartsUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(orderedIds: List<String>) = outlineRepository.reorderParts(orderedIds)
}

class ReorderChaptersUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(orderedIds: List<String>) = outlineRepository.reorderChapters(orderedIds)
}

class ReorderScenesUseCase @Inject constructor(
    private val outlineRepository: OutlineRepository,
) {
    suspend operator fun invoke(orderedIds: List<String>) = outlineRepository.reorderScenes(orderedIds)
}

private fun nextOrder(existing: List<Int>): Int =
    (existing.maxOrNull() ?: -1) + 1
