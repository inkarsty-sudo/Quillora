// File: app/src/test/java/com/quillora/novelwriter/domain/usecase/OutlineUseCasesTest.kt
// In-memory repository tests: book > chapter > scene creation, word counting and reorder.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.domain.model.Chapter
import com.quillora.novelwriter.domain.model.ChapterStatus
import com.quillora.novelwriter.domain.model.Part
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.model.SceneStatus
import com.quillora.novelwriter.domain.repository.OutlineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class OutlineUseCasesTest {

    private class FakeOutlineRepository : OutlineRepository {
        val parts = MutableStateFlow<Map<String, Part>>(emptyMap())
        val chapters = MutableStateFlow<Map<String, Chapter>>(emptyMap())
        val scenes = MutableStateFlow<Map<String, Scene>>(emptyMap())

        override fun observeParts(bookId: String): Flow<List<Part>> =
            parts.map { map -> map.values.filter { it.bookId == bookId }.sortedBy { it.orderIndex } }

        override fun observeChapters(bookId: String): Flow<List<Chapter>> =
            chapters.map { map -> map.values.filter { it.bookId == bookId }.sortedBy { it.orderIndex } }

        override fun observeChapter(id: String): Flow<Chapter?> = chapters.map { it[id] }

        override fun observeScenes(chapterId: String): Flow<List<Scene>> =
            scenes.map { map -> map.values.filter { it.chapterId == chapterId }.sortedBy { it.orderIndex } }

        override fun observeScene(id: String): Flow<Scene?> = scenes.map { it[id] }

        override fun observeBookScenes(bookId: String): Flow<List<Scene>> =
            scenes.map { map ->
                map.values
                    .filter { scene ->
                        chapters.value.values.any { it.id == scene.chapterId && it.bookId == bookId }
                    }
                    .sortedBy { it.orderIndex }
            }

        override suspend fun getParts(bookId: String): List<Part> =
            parts.value.values.filter { it.bookId == bookId }.sortedBy { it.orderIndex }

        override suspend fun getChapters(bookId: String): List<Chapter> =
            chapters.value.values.filter { it.bookId == bookId }.sortedBy { it.orderIndex }

        override suspend fun getScenes(chapterId: String): List<Scene> =
            scenes.value.values.filter { it.chapterId == chapterId }.sortedBy { it.orderIndex }

        override suspend fun getScene(id: String): Scene? = scenes.value[id]

        override suspend fun createPart(part: Part) {
            parts.value = parts.value + (part.id to part)
        }

        override suspend fun updatePart(part: Part) {
            parts.value = parts.value + (part.id to part)
        }

        override suspend fun deletePart(id: String) {
            parts.value = parts.value - id
        }

        override suspend fun reorderParts(orderedIds: List<String>) {
            orderedIds.forEachIndexed { index, id ->
                parts.value[id]?.let { parts.value = parts.value + (id to it.copy(orderIndex = index)) }
            }
        }

        override suspend fun createChapter(chapter: Chapter) {
            chapters.value = chapters.value + (chapter.id to chapter)
        }

        override suspend fun updateChapter(chapter: Chapter) {
            chapters.value = chapters.value + (chapter.id to chapter)
        }

        override suspend fun deleteChapter(id: String) {
            chapters.value = chapters.value - id
        }

        override suspend fun reorderChapters(orderedIds: List<String>) {
            orderedIds.forEachIndexed { index, id ->
                chapters.value[id]?.let { chapters.value = chapters.value + (id to it.copy(orderIndex = index)) }
            }
        }

        override suspend fun createScene(scene: Scene) {
            scenes.value = scenes.value + (scene.id to scene)
        }

        override suspend fun updateScene(scene: Scene) {
            scenes.value = scenes.value + (scene.id to scene)
        }

        override suspend fun deleteScene(id: String) {
            scenes.value = scenes.value - id
        }

        override suspend fun reorderScenes(orderedIds: List<String>) {
            orderedIds.forEachIndexed { index, id ->
                scenes.value[id]?.let { scenes.value = scenes.value + (id to it.copy(orderIndex = index)) }
            }
        }
    }

    @Test
    fun `book chapter scene chain is created with metadata and word counts`() {
        runBlocking {
        val repository = FakeOutlineRepository()
        val createChapter = CreateChapterUseCase(repository)
        val createScene = CreateSceneUseCase(repository)

        val chapter = createChapter(
            bookId = "book-1",
            title = "Chapter One",
            partId = null,
            status = ChapterStatus.OUTLINE,
            beatType = "Inciting Incident",
        )
        assertEquals(0, chapter.orderIndex)

        val scene = createScene(
            chapterId = chapter.id,
            title = "Opening",
            content = "The quill trembled.  Ink fell.",
            notes = "Tight POV",
        )

        assertEquals(0, scene.orderIndex)
        assertEquals(5, scene.wordCount)
        assertEquals(SceneStatus.DRAFT, scene.sceneStatus)
        assertEquals("Tight POV", scene.notes)
        assertNotNull(repository.scenes.value[scene.id])
    
        }
    }

    @Test
    fun `order index grows and reorder persists order`() {
        runBlocking {
        val repository = FakeOutlineRepository()
        val createChapter = CreateChapterUseCase(repository)
        val reorderChapters = ReorderChaptersUseCase(repository)

        val first = createChapter(bookId = "book-1", title = "One")
        val second = createChapter(bookId = "book-1", title = "Two")
        val third = createChapter(bookId = "book-1", title = "Three")
        assertEquals(0, first.orderIndex)
        assertEquals(1, second.orderIndex)
        assertEquals(2, third.orderIndex)

        reorderChapters(listOf(third.id, first.id, second.id))

        val order = repository.getChapters("book-1").map { it.id }
        assertEquals(listOf(third.id, first.id, second.id), order)
    
        }
    }

    @Test
    fun `saving scene content recounts words and touches updatedAt`() {
        runBlocking {
        val repository = FakeOutlineRepository()
        val createScene = CreateSceneUseCase(repository)
        val saveSceneContent = SaveSceneContentUseCase(repository)

        val scene = createScene(chapterId = "chapter-1", title = "Draft", content = "one two")
        val saved = saveSceneContent(scene.id, "one two three four")

        assertNotNull(saved)
        assertEquals(4, saved.wordCount)
        assertTrue(saved.updatedAt >= scene.updatedAt)
    
        }
    }
}
