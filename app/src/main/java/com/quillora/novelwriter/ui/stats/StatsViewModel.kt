// File: app/src/main/java/com/quillora/novelwriter/ui/stats/StatsViewModel.kt
// Statistics state: per-book word totals, streaks and daily writing aggregates for the charts.

package com.quillora.novelwriter.ui.stats

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.StatsRoute
import com.quillora.novelwriter.domain.usecase.ObserveBookScenesUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookWordsUseCase
import com.quillora.novelwriter.domain.usecase.ObserveWritingLogsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeBookWordsUseCase: ObserveBookWordsUseCase,
    observeWritingLogsUseCase: ObserveWritingLogsUseCase,
    observeBookScenesUseCase: ObserveBookScenesUseCase,
    observeBookUseCase: ObserveBookUseCase,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<StatsRoute>().bookId

    data class DayStat(val date: String, val words: Int)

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
        UiState.Success(
            totalWords = totalWords,
            todayWords = wordsByDate[today.toString()] ?: 0,
            streakDays = streak,
            bestDayWords = wordsByDate.values.maxOrNull() ?: 0,
            sessionCount = bookLogs.size,
            avgPerActiveDay = if (activeDays > 0) wordsByDate.values.filter { it > 0 }.sum() / activeDays else 0,
            daily = last14,
            dailyGoal = book?.dailyGoal ?: 0,
        ) as UiState
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )
}
