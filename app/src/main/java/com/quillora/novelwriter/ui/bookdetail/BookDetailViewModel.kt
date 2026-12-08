// File: app/src/main/java/com/quillora/novelwriter/ui/bookdetail/BookDetailViewModel.kt
// Book structure state: parts/chapters/scenes rows, expansion, CRUD and drag-reorder persistence.

package com.quillora.novelwriter.ui.bookdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.BookDetailRoute
import com.quillora.novelwriter.core.utils.WordCounter
import com.quillora.novelwriter.domain.model.Book
import com.quillora.novelwriter.domain.model.Chapter
import com.quillora.novelwriter.domain.model.ChapterStatus
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.Location
import com.quillora.novelwriter.domain.model.Part
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.usecase.CreateChapterUseCase
import com.quillora.novelwriter.domain.usecase.CreatePartUseCase
import com.quillora.novelwriter.domain.usecase.CreateSceneUseCase
import com.quillora.novelwriter.domain.usecase.DeleteChapterUseCase
import com.quillora.novelwriter.domain.usecase.DeletePartUseCase
import com.quillora.novelwriter.domain.usecase.DeleteSceneUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookScenesUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookUseCase
import com.quillora.novelwriter.domain.usecase.ObserveChaptersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveCharactersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveLocationsUseCase
import com.quillora.novelwriter.domain.usecase.ObservePartsUseCase
import com.quillora.novelwriter.domain.usecase.ObserveScenesUseCase
import com.quillora.novelwriter.domain.usecase.ReorderChaptersUseCase
import com.quillora.novelwriter.domain.usecase.ReorderPartsUseCase
import com.quillora.novelwriter.domain.usecase.ReorderScenesUseCase
import com.quillora.novelwriter.domain.usecase.UpdateChapterUseCase
import com.quillora.novelwriter.domain.usecase.UpdatePartUseCase
import com.quillora.novelwriter.domain.usecase.UpdateSceneUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface OutlineRow {
    data class PartRow(val part: Part, val chapterCount: Int) : OutlineRow
    data class ChapterRow(val chapter: Chapter, val sceneCount: Int) : OutlineRow
    data class SceneRow(val scene: Scene) : OutlineRow
}

@HiltViewModel
class BookDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeBookUseCase: ObserveBookUseCase,
    observePartsUseCase: ObservePartsUseCase,
    observeChaptersUseCase: ObserveChaptersUseCase,
    observeScenesForBook: ObserveBookScenesUseCase,
    observeCharactersUseCase: ObserveCharactersUseCase,
    observeLocationsUseCase: ObserveLocationsUseCase,
    private val createPartUseCase: CreatePartUseCase,
    private val createChapterUseCase: CreateChapterUseCase,
    private val createSceneUseCase: CreateSceneUseCase,
    private val updatePartUseCase: UpdatePartUseCase,
    private val updateBookUseCase: com.quillora.novelwriter.domain.usecase.UpdateBookUseCase,
    private val updateChapterUseCase: UpdateChapterUseCase,
    private val updateSceneUseCase: UpdateSceneUseCase,
    private val deletePartUseCase: DeletePartUseCase,
    private val deleteChapterUseCase: DeleteChapterUseCase,
    private val deleteSceneUseCase: DeleteSceneUseCase,
    private val reorderPartsUseCase: ReorderPartsUseCase,
    private val reorderChaptersUseCase: ReorderChaptersUseCase,
    private val reorderScenesUseCase: ReorderScenesUseCase,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<BookDetailRoute>().bookId

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val book: Book,
            val rows: List<OutlineRow>,
            val scenesByChapter: Map<String, List<Scene>>,
            val characterNames: Map<String, String>,
            val locationNames: Map<String, String>,
            val corkboardMode: Boolean,
        ) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    private val expandedParts = MutableStateFlow<Set<String>>(emptySet())
    private val expandedChapters = MutableStateFlow<Set<String>>(emptySet())
    private val corkboardMode = MutableStateFlow(false)

    val uiState: StateFlow<UiState> = combine(
        observeBookUseCase(bookId),
        observePartsUseCase(bookId),
        observeChaptersUseCase(bookId),
        observeScenesForBook(bookId),
        combine(
            observeCharactersUseCase(bookId),
            observeLocationsUseCase(bookId),
            combine(expandedParts, expandedChapters, corkboardMode) { parts, chapters, corkboard ->
                Triple(parts, chapters, corkboard)
            },
        ) { characters, locations, expansion ->
            Quintuple(characters, locations, expansion.first, expansion.second, expansion.third)
        },
    ) { book, parts, chapters, scenes, meta ->
        if (book == null) {
            UiState.Error(R.string.error_generic) as UiState
        } else {
            val scenesByChapter = scenes.groupBy { it.chapterId }
            UiState.Success(
                book = book,
                rows = buildRows(parts, chapters, scenesByChapter, meta.expandedParts, meta.expandedChapters),
                scenesByChapter = scenesByChapter,
                characterNames = meta.characters.associate { it.id to it.name },
                locationNames = meta.locations.associate { it.id to it.name },
                corkboardMode = meta.corkboard,
            ) as UiState
        }
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    private fun buildRows(
        parts: List<Part>,
        chapters: List<Chapter>,
        scenesByChapter: Map<String, List<Scene>>,
        expandedParts: Set<String>,
        expandedChapters: Set<String>,
    ): List<OutlineRow> {
        val rows = mutableListOf<OutlineRow>()
        parts.forEach { part ->
            rows += OutlineRow.PartRow(
                part = part,
                chapterCount = chapters.count { it.partId == part.id },
            )
            if (part.id in expandedParts) {
                chapters.filter { it.partId == part.id }.forEach { chapter ->
                    rows += chapterRows(chapter, scenesByChapter, expandedChapters)
                }
            }
        }
        chapters.filter { it.partId == null }.forEach { chapter ->
            rows += chapterRows(chapter, scenesByChapter, expandedChapters)
        }
        return rows
    }

    private fun chapterRows(
        chapter: Chapter,
        scenesByChapter: Map<String, List<Scene>>,
        expandedChapters: Set<String>,
    ): List<OutlineRow> {
        val scenes = scenesByChapter[chapter.id].orEmpty()
        val list = mutableListOf<OutlineRow>(OutlineRow.ChapterRow(chapter = chapter, sceneCount = scenes.size))
        if (chapter.id in expandedChapters) {
            list += scenes.map { OutlineRow.SceneRow(scene = it) }
        }
        return list
    }

    fun chapterIdOfScene(sceneId: String): String? =
        (uiState.value as? UiState.Success)?.scenesByChapter
            ?.entries
            ?.firstOrNull { entry -> entry.value.any { scene -> scene.id == sceneId } }
            ?.key

    fun togglePart(partId: String) {
        expandedParts.value = if (partId in expandedParts.value) {
            expandedParts.value - partId
        } else {
            expandedParts.value + partId
        }
    }

    fun toggleChapter(chapterId: String) {
        expandedChapters.value = if (chapterId in expandedChapters.value) {
            expandedChapters.value - chapterId
        } else {
            expandedChapters.value + chapterId
        }
    }

    fun isPartExpanded(partId: String): Boolean = partId in expandedParts.value

    fun isChapterExpanded(chapterId: String): Boolean = chapterId in expandedChapters.value

    fun setCorkboardMode(enabled: Boolean) {
        corkboardMode.value = enabled
    }

    fun addPart(title: String) {
        viewModelScope.launch { createPartUseCase(bookId, title) }
    }

    fun addChapter(title: String, partId: String?, status: ChapterStatus, beatType: String?) {
        viewModelScope.launch {
            createChapterUseCase(bookId = bookId, title = title, partId = partId, status = status, beatType = beatType)
        }
    }

    fun addScene(chapterId: String, title: String) {
        viewModelScope.launch { createSceneUseCase(chapterId = chapterId, title = title) }
    }

    fun updateBook(book: com.quillora.novelwriter.domain.model.Book) {
        viewModelScope.launch { updateBookUseCase(book) }
    }

    fun updatePart(part: Part) {
        viewModelScope.launch { updatePartUseCase(part) }
    }

    fun updateChapter(chapter: Chapter) {
        viewModelScope.launch { updateChapterUseCase(chapter) }
    }

    fun updateScene(scene: Scene) {
        viewModelScope.launch {
            updateSceneUseCase(
                scene.copy(wordCount = WordCounter.countWords(scene.content))
            )
        }
    }

    fun deletePart(id: String) {
        viewModelScope.launch { deletePartUseCase(id) }
    }

    fun deleteChapter(id: String) {
        viewModelScope.launch { deleteChapterUseCase(id) }
    }

    fun deleteScene(id: String) {
        viewModelScope.launch { deleteSceneUseCase(id) }
    }

    fun onPartMove(fromId: String, toId: String) {
        val current = (uiState.value as? UiState.Success)?.rows ?: return
        val partIds = current.filterIsInstance<OutlineRow.PartRow>().map { it.part.id }
        val reordered = partIds.applyMove(fromId, toId) ?: return
        viewModelScope.launch { reorderPartsUseCase(reordered) }
    }

    fun onChapterMove(fromId: String, toId: String) {
        val state = uiState.value as? UiState.Success ?: return
        val chapters = state.rows.filterIsInstance<OutlineRow.ChapterRow>().map { it.chapter }
        val from = chapters.firstOrNull { it.id == fromId } ?: return
        val to = chapters.firstOrNull { it.id == toId } ?: return
        if (from.partId != to.partId) return
        val scope = chapters.filter { it.partId == from.partId }.map { it.id }
        val reordered = scope.applyMove(fromId, toId) ?: return
        viewModelScope.launch { reorderChaptersUseCase(reordered) }
    }

    fun onSceneMove(fromId: String, toId: String) {
        val state = uiState.value as? UiState.Success ?: return
        val allScenes = state.scenesByChapter.values.flatten()
        val from = allScenes.firstOrNull { it.id == fromId } ?: return
        val to = allScenes.firstOrNull { it.id == toId } ?: return
        if (from.chapterId != to.chapterId) return
        val scope = state.scenesByChapter[from.chapterId].orEmpty().map { it.id }
        val reordered = scope.applyMove(fromId, toId) ?: return
        viewModelScope.launch { reorderScenesUseCase(reordered) }
    }
}

private fun List<String>.applyMove(fromId: String, toId: String): List<String>? {
    val fromIndex = indexOf(fromId)
    val toIndex = indexOf(toId)
    if (fromIndex < 0 || toIndex < 0 || fromIndex == toIndex) return null
    val mutable = toMutableList()
    mutable.add(toIndex, mutable.removeAt(fromIndex))
    return mutable
}

private data class Quintuple(
    val characters: List<Character>,
    val locations: List<Location>,
    val expandedParts: Set<String>,
    val expandedChapters: Set<String>,
    val corkboard: Boolean,
)
