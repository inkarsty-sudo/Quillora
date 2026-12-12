// File: app/src/main/java/com/quillora/novelwriter/ui/research/ResearchViewModel.kt
// Research Vault state: typed research items with scene attachments and category filtering.

package com.quillora.novelwriter.ui.research

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.ResearchRoute
import com.quillora.novelwriter.domain.model.ResearchItem
import com.quillora.novelwriter.domain.model.ResearchType
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.usecase.CreateResearchItemUseCase
import com.quillora.novelwriter.domain.usecase.DeleteResearchItemUseCase
import com.quillora.novelwriter.domain.usecase.ObserveBookScenesUseCase
import com.quillora.novelwriter.domain.usecase.ObserveResearchItemsUseCase
import com.quillora.novelwriter.domain.usecase.UpdateResearchItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResearchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeResearchItemsUseCase: ObserveResearchItemsUseCase,
    observeBookScenesUseCase: ObserveBookScenesUseCase,
    private val createResearchItemUseCase: CreateResearchItemUseCase,
    private val updateResearchItemUseCase: UpdateResearchItemUseCase,
    private val deleteResearchItemUseCase: DeleteResearchItemUseCase,
    private val userRepository: com.quillora.novelwriter.domain.repository.UserRepository,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<ResearchRoute>().bookId

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val items: List<ResearchItem>,
            val scenes: List<Scene>,
            val filter: ResearchType?,
        ) : UiState

        data class Error(val messageRes: Int) : UiState
    }

    private val filter = MutableStateFlow<ResearchType?>(null)

    val uiState: StateFlow<UiState> = combine(
        observeResearchItemsUseCase(bookId),
        observeBookScenesUseCase(bookId),
        filter,
    ) { items, scenes, type ->
        val visible = if (type == null) items else items.filter { it.type == type }
        UiState.Success(
            items = visible.sortedByDescending { it.createdAt },
            scenes = scenes,
            filter = type,
        ) as UiState
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    val pinnedIds: StateFlow<Set<String>> = userRepository.pinnedResearchIds
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptySet(),
        )

    fun setResearchPinned(id: String, pinned: Boolean) {
        viewModelScope.launch {
            userRepository.setResearchPinned(id, pinned)
        }
    }

    fun setFilter(type: ResearchType?) {
        filter.value = type
    }

    fun createItem(
        type: ResearchType,
        title: String,
        content: String?,
        uri: String?,
        sceneId: String?,
    ) {
        viewModelScope.launch {
            createResearchItemUseCase(
                bookId = bookId,
                type = type,
                title = title,
                content = content,
                uri = uri,
                sceneId = sceneId,
            )
        }
    }

    fun updateItem(item: ResearchItem) {
        viewModelScope.launch { updateResearchItemUseCase(item) }
    }

    fun deleteItem(id: String) {
        viewModelScope.launch { deleteResearchItemUseCase(id) }
    }
}
