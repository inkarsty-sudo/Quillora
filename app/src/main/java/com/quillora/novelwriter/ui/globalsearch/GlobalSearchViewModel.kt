// File: app/src/main/java/com/quillora/novelwriter/ui/globalsearch/GlobalSearchViewModel.kt
// Search every book at once: scenes, characters and places.

package com.quillora.novelwriter.ui.globalsearch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.R
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.domain.model.Chapter
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.Location
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.usecase.ObserveBookScenesUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBooksUseCase
import com.quillora.novelwriter.domain.usecase.ObserveChaptersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveCharactersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveLocationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

private const val SEARCH_DEBOUNCE_MS = 250L
private const val SNIPPET_RADIUS = 48

@OptIn(FlowPreview::class)
@HiltViewModel
class GlobalSearchViewModel @Inject constructor(
    private val observeBooksUseCase: ObserveBooksUseCase,
    private val observeBookScenesUseCase: ObserveBookScenesUseCase,
    private val observeChaptersUseCase: ObserveChaptersUseCase,
    private val observeCharactersUseCase: ObserveCharactersUseCase,
    private val observeLocationsUseCase: ObserveLocationsUseCase,
) : ViewModel() {

    data class SceneHit(
        val sceneId: String,
        val bookId: String,
        val bookTitle: String,
        val chapterTitle: String,
        val sceneTitle: String,
        val snippet: String,
        val highlightStart: Int,
        val highlightEnd: Int,
    )

    data class EntityHit(
        val id: String,
        val bookId: String,
        val bookTitle: String,
        val name: String,
        val detail: String,
    )

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val query: String,
            val sceneHits: List<SceneHit>,
            val characterHits: List<EntityHit>,
            val locationHits: List<EntityHit>,
        ) : UiState

        data class Error(val messageRes: Int) : UiState
    }

    private data class LibraryData(
        val books: List<Book>,
        val scenes: List<Scene>,
        val chapters: List<Chapter>,
        val characters: List<Character>,
        val locations: List<Location>,
    )

    val query = MutableStateFlow("")

    val uiState: StateFlow<UiState> = combine(
        query.debounce(SEARCH_DEBOUNCE_MS),
        observeBooksUseCase(),
    ) { rawQuery, books ->
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) {
            UiState.Success(trimmed, emptyList(), emptyList(), emptyList()) as UiState
        } else {
            val data = LibraryData(
                books = books,
                scenes = books.flatMap { observeBookScenesUseCase(it.id).first() },
                chapters = books.flatMap { observeChaptersUseCase(it.id).first() },
                characters = books.flatMap { observeCharactersUseCase(it.id).first() },
                locations = books.flatMap { observeLocationsUseCase(it.id).first() },
            )
            buildSuccess(trimmed, data)
        }
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    private fun buildSuccess(q: String, data: LibraryData): UiState {
        val needle = q.lowercase()
        val chaptersById = data.chapters.associateBy { it.id }
        val booksById = data.books.associateBy { it.id }

        val sceneHits = data.scenes.mapNotNull { scene ->
            val chapter = chaptersById[scene.chapterId]
            val bookId = chapter?.bookId ?: ""
            val titleHit = scene.title.lowercase().contains(needle)
            val contentIndex = scene.content.lowercase().indexOf(needle)
            if (!titleHit && contentIndex < 0) return@mapNotNull null
            val snippet: String
            val highlightStart: Int
            val highlightEnd: Int
            if (contentIndex >= 0) {
                val start = (contentIndex - SNIPPET_RADIUS).coerceAtLeast(0)
                val end = (contentIndex + needle.length + SNIPPET_RADIUS)
                    .coerceAtMost(scene.content.length)
                snippet = (if (start > 0) "…" else "") +
                    scene.content.substring(start, end).replace('\n', ' ') +
                    (if (end < scene.content.length) "…" else "")
                highlightStart = contentIndex - start + if (start > 0) 1 else 0
                highlightEnd = highlightStart + q.length
            } else {
                snippet = scene.title
                highlightStart = 0
                highlightEnd = q.length.coerceAtMost(snippet.length)
            }
            SceneHit(
                sceneId = scene.id,
                bookId = bookId,
                bookTitle = booksById[bookId]?.title ?: "",
                chapterTitle = chapter?.title ?: "",
                sceneTitle = scene.title,
                snippet = snippet,
                highlightStart = highlightStart,
                highlightEnd = highlightEnd,
            )
        }

        val characterHits = data.characters
            .filter { c ->
                c.name.lowercase().contains(needle) ||
                    (c.aliases ?: "").lowercase().contains(needle) ||
                    c.role.lowercase().contains(needle) ||
                    c.traits.lowercase().contains(needle)
            }
            .map {
                EntityHit(
                    id = it.id,
                    bookId = it.bookId,
                    bookTitle = booksById[it.bookId]?.title ?: "",
                    name = it.name,
                    detail = it.role,
                )
            }

        val locationHits = data.locations
            .filter { l ->
                l.name.lowercase().contains(needle) ||
                    (l.type ?: "").lowercase().contains(needle) ||
                    l.description.lowercase().contains(needle)
            }
            .map {
                EntityHit(
                    id = it.id,
                    bookId = it.bookId,
                    bookTitle = booksById[it.bookId]?.title ?: "",
                    name = it.name,
                    detail = it.type ?: "",
                )
            }

        return UiState.Success(
            query = q,
            sceneHits = sceneHits,
            characterHits = characterHits,
            locationHits = locationHits,
        )
    }
}
