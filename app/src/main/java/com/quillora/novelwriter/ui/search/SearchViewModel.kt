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
import com.quillora.novelwriter.domain.usecase.SaveSceneContentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeBookScenesUseCase: ObserveBookScenesUseCase,
    observeChaptersUseCase: ObserveChaptersUseCase,
    private val saveSceneContentUseCase: SaveSceneContentUseCase,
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
    val regexEnabled = MutableStateFlow(false)
    val replacement = MutableStateFlow("")

    val uiState: StateFlow<UiState> = combine(
        query.debounce(SEARCH_DEBOUNCE_MS),
        observeBookScenesUseCase(bookId),
        observeChaptersUseCase(bookId),
        regexEnabled,
    ) { rawQuery, scenes, chapters, useRegex ->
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
                    useRegex = useRegex,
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

    /**
     * Replaces every occurrence of the current query across all scene contents
     * of the book. Returns the number of replacements via [onDone].
     */
    fun replaceAll(onDone: (Int) -> Unit = {}) {
        val pattern = query.value.trim()
        if (pattern.isEmpty()) {
            onDone(0)
            return
        }
        val regex = if (regexEnabled.value) {
            Regex(pattern, RegexOption.IGNORE_CASE)
        } else {
            Regex(Regex.escape(pattern), RegexOption.IGNORE_CASE)
        }
        viewModelScope.launch {
            var count = 0
            observeBookScenesUseCase(bookId).first().forEach { scene ->
                val updated = regex.replace(scene.content) { match ->
                    count++
                    replacement.value.replace("\\$0", match.value)
                        .replace("\$0", match.value)
                }
                if (updated != scene.content) {
                    saveSceneContentUseCase(scene.id, updated)
                }
            }
            onDone(count)
        }
    }

    private fun buildMatch(
        scene: Scene,
        chapterTitle: String,
        query: String,
        useRegex: Boolean,
    ): Match? {
        val regex = if (useRegex) {
            runCatching { Regex(query, RegexOption.IGNORE_CASE) }.getOrNull() ?: return null
        } else {
            Regex(Regex.escape(query), RegexOption.IGNORE_CASE)
        }
        val titleMatch = regex.find(scene.title)
        val contentMatch = regex.find(scene.content)
        if (titleMatch == null && contentMatch == null) return null
        return if (contentMatch != null) {
            val contentIndex = contentMatch.range.first
            val matchLen = contentMatch.value.length
            val start = (contentIndex - SNIPPET_RADIUS).coerceAtLeast(0)
            val end = (contentIndex + matchLen + SNIPPET_RADIUS).coerceAtMost(scene.content.length)
            Match(
                scene = scene,
                chapterTitle = chapterTitle,
                snippet = (if (start > 0) "…" else "") +
                    scene.content.substring(start, end).replace('\n', ' ') +
                    (if (end < scene.content.length) "…" else ""),
                matchStart = (contentIndex - start) + (if (start > 0) 1 else 0),
                matchEnd = (contentIndex - start) + (if (start > 0) 1 else 0) + matchLen,
            )
        } else {
            val titleRange = titleMatch?.range ?: return null
            Match(
                scene = scene,
                chapterTitle = chapterTitle,
                snippet = scene.title,
                matchStart = titleRange.first,
                matchEnd = titleRange.last + 1,
            )
        }
    }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
        const val SNIPPET_RADIUS = 40
    }
}
