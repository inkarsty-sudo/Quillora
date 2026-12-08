// File: app/src/main/java/com/quillora/novelwriter/ui/search/SearchViewModel.kt
// Manuscript search state: debounced query across scene titles and content within one book.

package com.quillora.novelwriter.ui.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.SearchRoute
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.usecase.ObserveBookScenesUseCase
import com.quillora.novelwriter.domain.usecase.ObserveChaptersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeBookScenesUseCase: ObserveBookScenesUseCase,
    observeChaptersUseCase: ObserveChaptersUseCase,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<SearchRoute>().bookId

    data class Match(
        val scene: Scene,
        val chapterTitle: String,
        val snippet: String,
        val matchStart: Int,
        val matchEnd: Int,
    )

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val query: String,
            val matches: List<Match>,
        ) : UiState

        data class Error(val messageRes: Int) : UiState
    }

    val query = MutableStateFlow("")

    val uiState: StateFlow<UiState> = combine(
        query.debounce(SEARCH_DEBOUNCE_MS),
        observeBookScenesUseCase(bookId),
        observeChaptersUseCase(bookId),
    ) { rawQuery, scenes, chapters ->
        val chaptersById = chapters.associateBy { it.id }
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) {
            UiState.Success(query = "", matches = emptyList()) as UiState
        } else {
            val matches = scenes.mapNotNull { scene ->
                buildMatch(
                    scene = scene,
                    chapterTitle = chaptersById[scene.chapterId]?.title ?: "",
                    query = trimmed,
                )
            }
            UiState.Success(query = trimmed, matches = matches) as UiState
        }
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    private fun buildMatch(scene: Scene, chapterTitle: String, query: String): Match? {
        val titleHit = scene.title.contains(query, ignoreCase = true)
        val contentIndex = scene.content.indexOf(query, ignoreCase = true)
        if (!titleHit && contentIndex < 0) return null
        return if (contentIndex >= 0) {
            val start = (contentIndex - SNIPPET_RADIUS).coerceAtLeast(0)
            val end = (contentIndex + query.length + SNIPPET_RADIUS).coerceAtMost(scene.content.length)
            Match(
                scene = scene,
                chapterTitle = chapterTitle,
                snippet = (if (start > 0) "…" else "") +
                    scene.content.substring(start, end).replace('\n', ' ') +
                    (if (end < scene.content.length) "…" else ""),
                matchStart = (contentIndex - start) + (if (start > 0) 1 else 0),
                matchEnd = (contentIndex - start) + (if (start > 0) 1 else 0) + query.length,
            )
        } else {
            Match(
                scene = scene,
                chapterTitle = chapterTitle,
                snippet = scene.title,
                matchStart = scene.title.indexOf(query, ignoreCase = true),
                matchEnd = scene.title.indexOf(query, ignoreCase = true) + query.length,
            )
        }
    }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
        const val SNIPPET_RADIUS = 40
    }
}
