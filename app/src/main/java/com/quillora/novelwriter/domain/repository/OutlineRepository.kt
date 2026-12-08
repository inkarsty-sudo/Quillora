// File: app/src/main/java/com/quillora/novelwriter/domain/repository/OutlineRepository.kt
// Contract for the outline tree: parts, chapters and scenes with persistent ordering.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.Chapter
import com.quillora.novelwriter.domain.model.Part
import com.quillora.novelwriter.domain.model.Scene
import kotlinx.coroutines.flow.Flow

interface OutlineRepository {
    fun observeParts(bookId: String): Flow<List<Part>>
    fun observeChapters(bookId: String): Flow<List<Chapter>>
    fun observeChapter(id: String): Flow<Chapter?>
    fun observeScenes(chapterId: String): Flow<List<Scene>>
    fun observeBookScenes(bookId: String): Flow<List<Scene>>
    fun observeScene(id: String): Flow<Scene?>

    suspend fun getParts(bookId: String): List<Part>
    suspend fun getChapters(bookId: String): List<Chapter>
    suspend fun getScenes(chapterId: String): List<Scene>
    suspend fun getScene(id: String): Scene?

    suspend fun createPart(part: Part)
    suspend fun updatePart(part: Part)
    suspend fun deletePart(id: String)
    suspend fun reorderParts(orderedIds: List<String>)

    suspend fun createChapter(chapter: Chapter)
    suspend fun updateChapter(chapter: Chapter)
    suspend fun deleteChapter(id: String)
    suspend fun reorderChapters(orderedIds: List<String>)

    suspend fun createScene(scene: Scene)
    suspend fun updateScene(scene: Scene)
    suspend fun deleteScene(id: String)
    suspend fun reorderScenes(orderedIds: List<String>)
}
