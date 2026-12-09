// File: app/src/main/java/com/quillora/novelwriter/ui/stats/StatsViewModel.kt
// Statistics state: per-book word totals, streaks and daily writing aggregates for the charts.

package com.quillora.novelwriter.ui.stats

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.StatsRoute
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.usecase.ObserveBookScenesUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookWordsUseCase
import com.quillora.novelwriter.domain.usecase.ObserveWritingLogsUseCase
import com.quillora.novelwriter.domain.usecase.UpdateBookUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeBookWordsUseCase: ObserveBookWordsUseCase,
    observeWritingLogsUseCase: ObserveWritingLogsUseCase,
    observeBookScenesUseCase: ObserveBookScenesUseCase,
    private val observeBookUseCase: ObserveBookUseCase,
    private val updateBookUseCase: UpdateBookUseCase,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<StatsRoute>().bookId

    data class DayStat(val date: String, val words: Int)

    data class Analytics(
        val echoWords: List<String>,
        val adverbCount: Int,
        val passiveCount: Int,
        val avgSentenceWords: Double,
    )

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val totalWords: Int,
            val todayWords: Int,
            val streakDays: Int,
            val bestDayWords: Int,
            val sessionCount: Int,
            val avgPerActiveDay: Int,
            val daily: List<DayStat>,
            val dailyGoal: Int,
            val heatmap: List<DayStat>,
            val analytics: Analytics,
            val deadlineAt: Long?,
            val targetWords: Int,
        ) : UiState

        data class Error(val messageRes: Int) : UiState
    }

    val uiState: StateFlow<UiState> = combine(
        observeBookWordsUseCase(bookId),
        observeWritingLogsUseCase(),
        observeBookScenesUseCase(bookId),
        observeBookUseCase(bookId),
    ) { totalWords, logs, bookScenes, book ->
        val sceneIds = bookScenes.map { it.id }.toSet()
        val bookLogs = logs.filter { it.sceneId in sceneIds }
        val wordsByDate = bookLogs.groupBy { it.date }.mapValues { entry -> entry.value.sumOf { it.wordCount } }

        val today = LocalDate.now()
        val last14 = (13 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong()).toString()
            DayStat(date = date, words = wordsByDate[date] ?: 0)
        }

        var streak = 0
        var cursor = today
        if ((wordsByDate[cursor.toString()] ?: 0) <= 0) {
            cursor = cursor.minusDays(1)
        }
        while ((wordsByDate[cursor.toString()] ?: 0) > 0) {
            streak++
            cursor = cursor.minusDays(1)
        }

        val activeDays = wordsByDate.values.count { it > 0 }
        val last28 = (27 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong()).toString()
            DayStat(date = date, words = wordsByDate[date] ?: 0)
        }
        UiState.Success(
            totalWords = totalWords,
            todayWords = wordsByDate[today.toString()] ?: 0,
            streakDays = streak,
            bestDayWords = wordsByDate.values.maxOrNull() ?: 0,
            sessionCount = bookLogs.size,
            avgPerActiveDay = if (activeDays > 0) wordsByDate.values.filter { it > 0 }.sum() / activeDays else 0,
            daily = last14,
            dailyGoal = book?.dailyGoal ?: 0,
            heatmap = last28,
            analytics = analyze(bookScenes),
            deadlineAt = book?.deadlineAt,
            targetWords = book?.targetWordCount ?: 0,
        ) as UiState
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    fun setDeadline(atEpochMillis: Long) {
        viewModelScope.launch {
            val book = observeBookUseCase(bookId).first() ?: return@launch
            updateBookUseCase(book.copy(deadlineAt = atEpochMillis))
        }
    }

    private fun analyze(scenes: List<Scene>): Analytics {
        val text = scenes.joinToString(" ") { it.content }
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        val sentences = text.split(Regex("[.!?]+")).filter { it.isNotBlank() }
        val adverbs = words.count {
            it.length > 4 && it.endsWith("ly", ignoreCase = true)
        }
        val passive = PASSIVE_REGEX.findAll(text).count()
        val echoes = words
            .map { it.lowercase().trim(*ECHO_TRIM_CHARS) }
            .filter { it.length >= 5 }
            .groupingBy { it }
            .eachCount()
            .filterValues { it >= 3 }
            .toList()
            .sortedByDescending { it.second }
            .take(5)
            .map { it.first }
        val avg = if (sentences.isNotEmpty()) {
            words.size.toDouble() / sentences.size
        } else {
            0.0
        }
        return Analytics(
            echoWords = echoes,
            adverbCount = adverbs,
            passiveCount = passive,
            avgSentenceWords = avg,
        )
    }

    companion object {
        private val PASSIVE_REGEX = Regex(
            "\\b(is|are|was|were|be|been|being)\\b\\s+[a-z]{2,}ed\\b",
            RegexOption.IGNORE_CASE,
        )
        private val ECHO_TRIM_CHARS = charArrayOf(
            ',', '.', '!', '?', ';', ':', '"', '\'', '(', ')',
        )
    }
}
