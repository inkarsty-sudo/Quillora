// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/StatsUseCases.kt
// Statistics use cases: live word-count aggregates and writing session logging.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.domain.model.WritingLog
import com.quillora.novelwriter.domain.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

class ObserveTotalWordsUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    operator fun invoke(): Flow<Int> = statsRepository.observeTotalWordCount()
}

class ObserveBookWordsUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    operator fun invoke(bookId: String): Flow<Int> = statsRepository.observeBookWordCount(bookId)
}

class ObserveChapterWordsUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    operator fun invoke(chapterId: String): Flow<Int> = statsRepository.observeChapterWordCount(chapterId)
}

class ObserveWritingLogsUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    operator fun invoke(): Flow<List<WritingLog>> = statsRepository.observeWritingLogs()
}

class ObserveWritingLogSumUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    operator fun invoke(startDate: String, endDate: String): Flow<Int> =
        statsRepository.observeWritingLogSum(startDate, endDate)
}

class LogWritingSessionUseCase @Inject constructor(
    private val statsRepository: StatsRepository,
) {
    suspend operator fun invoke(
        wordCount: Int,
        durationMs: Long,
        sceneId: String? = null,
        date: String = LocalDate.now().toString(),
    ): WritingLog {
        val log = WritingLog(
            id = UUID.randomUUID().toString(),
            date = date,
            wordCount = wordCount,
            durationMs = durationMs,
            sceneId = sceneId,
        )
        statsRepository.logWritingSession(log)
        return log
    }
}
