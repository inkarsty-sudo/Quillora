// File: app/src/main/java/com/quillora/novelwriter/ui/plot/PlotGridViewModel.kt
// Scene-by-scene plot grid state and story-structure template application.

package com.quillora.novelwriter.ui.plot

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.PlotGridRoute
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.Location
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.model.StructureTemplate
import com.quillora.novelwriter.domain.usecase.CreateSceneUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookScenesUseCase
import com.quillora.novelwriter.domain.usecase.ObserveCharactersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveChaptersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveLocationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlotGridViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeBookScenesUseCase: ObserveBookScenesUseCase,
    observeChaptersUseCase: ObserveChaptersUseCase,
    observeCharactersUseCase: ObserveCharactersUseCase,
    observeLocationsUseCase: ObserveLocationsUseCase,
    private val createSceneUseCase: CreateSceneUseCase,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<PlotGridRoute>().bookId

    data class Row(
        val scene: Scene,
        val chapterTitle: String,
        val povName: String?,
        val locationName: String?,
    )

    sealed interface UiState {
        data object Loading : UiState
        data class Success(val rows: List<Row>) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    val uiState: StateFlow<UiState> = combine(
        observeBookScenesUseCase(bookId),
        observeChaptersUseCase(bookId),
        observeCharactersUseCase(bookId),
        observeLocationsUseCase(bookId),
    ) { scenes, chapters, characters, locations ->
        val chaptersById = chapters.associateBy { it.id }
        val charactersById = characters.associateBy { it.id }
        val locationsById = locations.associateBy { it.id }
        UiState.Success(
            rows = scenes
                .filter { !it.boneyard }
                .sortedWith(compareBy({ chaptersById[it.chapterId]?.orderIndex ?: 0 }, { it.orderIndex }))
                .map { scene ->
                    Row(
                        scene = scene,
                        chapterTitle = chaptersById[scene.chapterId]?.title ?: "",
                        povName = scene.povCharacterId?.let { charactersById[it]?.name },
                        locationName = scene.locationId?.let { locationsById[it]?.name },
                    )
                },
        ) as UiState
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    /**
     * Appends the beats of [template] as scene skeletons in the last chapter
     * (or the first chapter when the book has none yet ordered).
     */
    fun applyTemplate(template: StructureTemplate, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val state = uiState.value as? UiState.Success ?: return@launch
            val chapterId = state.rows.lastOrNull()?.scene?.chapterId
                ?: return@launch
            template.beats.forEach { (title, summary) ->
                createSceneUseCase(
                    chapterId = chapterId,
                    title = title,
                    content = "",
                    notes = summary,
                )
            }
            onDone()
        }
    }
}
