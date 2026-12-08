// File: app/src/main/java/com/quillora/novelwriter/data/repository/StatsRepositoryImpl.kt
// StatsRepository backed by Scene and WritingLog DAOs.

package com.quillora.novelwriter.data.repository

import com.quillora.novelwriter.data.local.dao.SceneDao
import com.quillora.novelwriter.data.local.dao.WritingLogDao
import com.quillora.novelwriter.data.mapper.toDomain
import com.quillora.novelwriter.data.mapper.toEntity
import com.quillora.novelwriter.domain.model.WritingLog
import com.quillora.novelwriter.domain.repository.StatsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatsRepositoryImpl @Inject constructor(
    private val sceneDao: SceneDao,
    private val writingLogDao: WritingLogDao,
) : StatsRepository {

    override fun observeTotalWordCount(): Flow<Int> = sceneDao.observeTotalWordCount()

    override fun observeChapterWordCount(chapterId: String): Flow<Int> =
        sceneDao.observeChapterWordCount(chapterId)

    override fun observeBookWordCount(bookId: String): Flow<Int> =
        sceneDao.observeBookWordCount(bookId)

    override fun observeWritingLogs(): Flow<List<WritingLog>> =
        writingLogDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeWritingLogSum(startDate: String, endDate: String): Flow<Int> =
        writingLogDao.observeWordSumBetween(startDate, endDate)

    override suspend fun logWritingSession(log: WritingLog) {
        withContext(Dispatchers.IO) { writingLogDao.insert(log.toEntity()) }
    }
}
