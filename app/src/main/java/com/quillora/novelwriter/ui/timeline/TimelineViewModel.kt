// File: app/src/main/java/com/quillora/novelwriter/ui/timeline/TimelineViewModel.kt
// Timeline state: book scenes in manuscript order with story dates, POV and chapter context.

package com.quillora.novelwriter.ui.timeline

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.TimelineRoute
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.usecase.ObserveBookScenesUseCase
import com.quillora.novelwriter.domain.usecase.ObserveChaptersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveCharactersUseCase
import com.quillora.novelwriter.domain.usecase.UpdateSceneUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimelineViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeBookScenesUseCase: ObserveBookScenesUseCase,
    observeChaptersUseCase: ObserveChaptersUseCase,
    observeCharactersUseCase: ObserveCharactersUseCase,
    private val updateSceneUseCase: UpdateSceneUseCase,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<TimelineRoute>().bookId

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val entries: List<Entry>,
        ) : UiState

        data class Error(val messageRes: Int) : UiState

        data class Entry(
            val scene: Scene,
            val chapterTitle: String,
            val povName: String?,
        )
    }

    val uiState: StateFlow<UiState> = combine(
        observeBookScenesUseCase(bookId),
        observeChaptersUseCase(bookId),
        observeCharactersUseCase(bookId),
    ) { scenes, chapters, characters ->
        val chaptersById = chapters.associateBy { it.id }
        val namesById = characters.associate { it.id to it.name }
        UiState.Success(
            entries = scenes.map { scene ->
                UiState.Entry(
                    scene = scene,
                    chapterTitle = chaptersById[scene.chapterId]?.title ?: "",
                    povName = scene.povCharacterId?.let { namesById[it] },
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

    fun updateStoryDate(sceneId: String, storyDate: String?) {
        viewModelScope.launch {
            val scene = observeBookScenesUseCase(bookId).first().firstOrNull { it.id == sceneId }
                ?: return@launch
            updateSceneUseCase(
                scene.copy(
                    storyDate = storyDate,
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }
}
