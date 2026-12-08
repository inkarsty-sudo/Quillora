// File: app/src/main/java/com/quillora/novelwriter/data/repository/OutlineRepositoryImpl.kt
// OutlineRepository backed by Part/Chapter/Scene DAOs with transactional reordering.

package com.quillora.novelwriter.data.repository

import com.quillora.novelwriter.data.local.dao.ChapterDao
import com.quillora.novelwriter.data.local.dao.PartDao
import com.quillora.novelwriter.data.local.dao.SceneDao
import com.quillora.novelwriter.data.mapper.toDomain
import com.quillora.novelwriter.data.mapper.toEntity
import com.quillora.novelwriter.domain.model.Chapter
import com.quillora.novelwriter.domain.model.Part
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.repository.OutlineRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OutlineRepositoryImpl @Inject constructor(
    private val partDao: PartDao,
    private val chapterDao: ChapterDao,
    private val sceneDao: SceneDao,
) : OutlineRepository {

    override fun observeParts(bookId: String): Flow<List<Part>> =
        partDao.observeByBook(bookId).map { entities -> entities.map { it.toDomain() } }

    override fun observeChapters(bookId: String): Flow<List<Chapter>> =
        chapterDao.observeByBook(bookId).map { entities -> entities.map { it.toDomain() } }

    override fun observeChapter(id: String): Flow<Chapter?> =
        chapterDao.observeById(id).map { it?.toDomain() }

    override fun observeScenes(chapterId: String): Flow<List<Scene>> =
        sceneDao.observeByChapter(chapterId).map { entities -> entities.map { it.toDomain() } }

    override fun observeBookScenes(bookId: String): Flow<List<Scene>> =
        sceneDao.observeByBook(bookId).map { entities -> entities.map { it.toDomain() } }

    override fun observeScene(id: String): Flow<Scene?> =
        sceneDao.observeById(id).map { it?.toDomain() }

    override suspend fun getParts(bookId: String): List<Part> = withContext(Dispatchers.IO) {
        partDao.getAllByBook(bookId).map { it.toDomain() }
    }

    override suspend fun getChapters(bookId: String): List<Chapter> = withContext(Dispatchers.IO) {
        chapterDao.getAllByBook(bookId).map { it.toDomain() }
    }

    override suspend fun getScenes(chapterId: String): List<Scene> = withContext(Dispatchers.IO) {
        sceneDao.getAllByChapter(chapterId).map { it.toDomain() }
    }

    override suspend fun getScene(id: String): Scene? = withContext(Dispatchers.IO) {
        sceneDao.getById(id)?.toDomain()
    }

    override suspend fun createPart(part: Part) {
        withContext(Dispatchers.IO) { partDao.insert(part.toEntity()) }
    }

    override suspend fun updatePart(part: Part) {
        withContext(Dispatchers.IO) { partDao.update(part.toEntity()) }
    }

    override suspend fun deletePart(id: String) {
        withContext(Dispatchers.IO) { partDao.deleteById(id) }
    }

    override suspend fun reorderParts(orderedIds: List<String>) {
        withContext(Dispatchers.IO) { partDao.reorder(orderedIds) }
    }

    override suspend fun createChapter(chapter: Chapter) {
        withContext(Dispatchers.IO) { chapterDao.insert(chapter.toEntity()) }
    }

    override suspend fun updateChapter(chapter: Chapter) {
        withContext(Dispatchers.IO) { chapterDao.update(chapter.toEntity()) }
    }

    override suspend fun deleteChapter(id: String) {
        withContext(Dispatchers.IO) { chapterDao.deleteById(id) }
    }

    override suspend fun reorderChapters(orderedIds: List<String>) {
        withContext(Dispatchers.IO) { chapterDao.reorder(orderedIds) }
    }

    override suspend fun createScene(scene: Scene) {
        withContext(Dispatchers.IO) { sceneDao.insert(scene.toEntity()) }
    }

    override suspend fun updateScene(scene: Scene) {
        withContext(Dispatchers.IO) { sceneDao.update(scene.toEntity()) }
    }

    override suspend fun deleteScene(id: String) {
        withContext(Dispatchers.IO) { sceneDao.deleteById(id) }
    }

    override suspend fun reorderScenes(orderedIds: List<String>) {
        withContext(Dispatchers.IO) { sceneDao.reorder(orderedIds) }
    }
}
