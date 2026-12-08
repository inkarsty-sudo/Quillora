// File: app/src/main/java/com/quillora/novelwriter/domain/repository/StatsRepository.kt
// Contract for word-count aggregates and writing session logs.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.domain.model.WritingLog
import kotlinx.coroutines.flow.Flow

interface StatsRepository {
    fun observeTotalWordCount(): Flow<Int>
    fun observeChapterWordCount(chapterId: String): Flow<Int>
    fun observeBookWordCount(bookId: String): Flow<Int>
    fun observeWritingLogs(): Flow<List<WritingLog>>
    fun observeWritingLogSum(startDate: String, endDate: String): Flow<Int>
    suspend fun logWritingSession(log: WritingLog)
}
