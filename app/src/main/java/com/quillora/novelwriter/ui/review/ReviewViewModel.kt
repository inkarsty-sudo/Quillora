// File: app/src/main/java/com/quillora/novelwriter/ui/review/ReviewViewModel.kt
// Manuscript review: continuity + style reports over every scene of the book.

package com.quillora.novelwriter.ui.review

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.utils.ContinuityChecker
import com.quillora.novelwriter.core.utils.ProseAnalyzer
import com.quillora.novelwriter.domain.usecase.ObserveBookScenesUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookUseCase
import com.quillora.novelwriter.domain.usecase.ObserveCharactersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveWritingLogsUseCase
import com.quillora.novelwriter.core.navigation.ReviewRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class ReviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeBookUseCase: ObserveBookUseCase,
    observeBookScenesUseCase: ObserveBookScenesUseCase,
    observeCharactersUseCase: ObserveCharactersUseCase,
    observeWritingLogsUseCase: ObserveWritingLogsUseCase,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<ReviewRoute>().bookId

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val sceneCount: Int,
            val prose: ProseAnalyzer.Report,
            val continuity: ContinuityChecker.Report,
            val avgPerActiveDay: Int,
            val projectedFinish: String?,
            val presenceCount: Int,
            val forgotten: List<Pair<String, Int>>,
        ) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    val uiState: StateFlow<UiState> = combine(
        observeBookUseCase(bookId),
        observeBookScenesUseCase(bookId),
        observeWritingLogsUseCase(),
        observeCharactersUseCase(bookId),
    ) { book, scenes, logs, characters ->
        val fullText = scenes.joinToString("\n") { it.title + "\n" + it.content }
        val sceneIds = scenes.map { it.id }.toSet()
        val wordsByDate = logs.filter { it.sceneId in sceneIds }
            .groupBy { it.date }
            .mapValues { entry -> entry.value.sumOf { it.wordCount } }
        val activeDays = wordsByDate.values.count { it > 0 }
        val avgPerActiveDay = if (activeDays > 0) {
            wordsByDate.values.sum() / activeDays
        } else {
            0
        }
        val target = book?.targetWordCount ?: 0
        val totalWords = scenes.sumOf { it.wordCount }
        val remaining = target - totalWords
        val projectedFinish = if (remaining > 0 && avgPerActiveDay > 0) {
            val days = (remaining + avgPerActiveDay - 1) / avgPerActiveDay
            val millis = System.currentTimeMillis() + days * 24L * 60L * 60L * 1000L
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))
        } else {
            null
        }
        val appearances = HashMap<String, MutableList<Int>>()
        scenes.forEachIndexed { index, scene ->
            scene.participatingCharacterIds.forEach { characterId ->
                appearances.getOrPut(characterId) { mutableListOf() }.add(index)
            }
        }
        val lastIndex = maxOf(1, scenes.size - 1)
        val forgotten = appearances.entries
            .filter { it.value.size >= 2 }
            .mapNotNull { (characterId, indexes) ->
                val name = characters.firstOrNull { it.id == characterId }?.name
                    ?: return@mapNotNull null
                val lastPercent = (indexes.last() * 100) / lastIndex
                if (scenes.size >= 8 && lastPercent < 60) {
                    name to lastPercent
                } else {
                    null
                }
            }
            .sortedBy { it.second }
        UiState.Success(
            sceneCount = scenes.size,
            prose = ProseAnalyzer.analyze(fullText),
            continuity = ContinuityChecker.analyze(fullText),
            avgPerActiveDay = avgPerActiveDay,
            projectedFinish = projectedFinish,
            presenceCount = appearances.keys.size,
            forgotten = forgotten,
        ) as UiState
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )
}
