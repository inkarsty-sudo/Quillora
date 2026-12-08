// File: app/src/main/java/com/quillora/novelwriter/ui/bible/BibleViewModel.kt
// Story Bible state: characters and locations per book with avatar image copying.

package com.quillora.novelwriter.ui.bible

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.BibleRoute
import com.quillora.novelwriter.domain.model.Character
import com.quillora.novelwriter.domain.model.Location
import com.quillora.novelwriter.domain.usecase.CreateCharacterUseCase
import com.quillora.novelwriter.domain.usecase.CreateLocationUseCase
import com.quillora.novelwriter.domain.usecase.DeleteCharacterUseCase
import com.quillora.novelwriter.domain.usecase.DeleteLocationUseCase
import com.quillora.novelwriter.domain.usecase.ObserveCharactersUseCase
import com.quillora.novelwriter.domain.usecase.ObserveLocationsUseCase
import com.quillora.novelwriter.domain.usecase.SaveAvatarUseCase
import com.quillora.novelwriter.domain.usecase.UpdateCharacterUseCase
import com.quillora.novelwriter.domain.usecase.UpdateLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BibleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCharactersUseCase: ObserveCharactersUseCase,
    observeLocationsUseCase: ObserveLocationsUseCase,
    private val createCharacterUseCase: CreateCharacterUseCase,
    private val updateCharacterUseCase: UpdateCharacterUseCase,
    private val deleteCharacterUseCase: DeleteCharacterUseCase,
    private val createLocationUseCase: CreateLocationUseCase,
    private val updateLocationUseCase: UpdateLocationUseCase,
    private val deleteLocationUseCase: DeleteLocationUseCase,
    private val saveAvatarUseCase: SaveAvatarUseCase,
) : ViewModel() {

    val bookId: String = savedStateHandle.toRoute<BibleRoute>().bookId

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val characters: List<Character>,
            val locations: List<Location>,
        ) : UiState

        data class Error(val messageRes: Int) : UiState
    }

    val uiState: StateFlow<UiState> = combine(
        observeCharactersUseCase(bookId),
        observeLocationsUseCase(bookId),
    ) { characters, locations ->
        UiState.Success(characters = characters, locations = locations) as UiState
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    fun copyAvatar(source: Uri, onSaved: (String) -> Unit) {
        viewModelScope.launch {
            val path = saveAvatarUseCase(source)
            if (path.isNotEmpty()) onSaved(path)
        }
    }

    fun createCharacter(character: Character) {
        viewModelScope.launch {
            createCharacterUseCase(
                bookId = bookId,
                name = character.name,
                role = character.role,
                aliases = character.aliases,
                age = character.age,
                appearance = character.appearance,
                traits = character.traits,
                backstory = character.backstory,
                arc = character.arc,
                voiceNotes = character.voiceNotes,
                imageUri = character.imageUri,
            )
        }
    }

    fun updateCharacter(character: Character) {
        viewModelScope.launch { updateCharacterUseCase(character) }
    }

    fun deleteCharacter(id: String) {
        viewModelScope.launch { deleteCharacterUseCase(id) }
    }

    fun createLocation(location: Location) {
        viewModelScope.launch {
            createLocationUseCase(
                bookId = bookId,
                name = location.name,
                type = location.type,
                description = location.description,
                climate = location.climate,
                imageUri = location.imageUri,
            )
        }
    }

    fun updateLocation(location: Location) {
        viewModelScope.launch { updateLocationUseCase(location) }
    }

    fun deleteLocation(id: String) {
        viewModelScope.launch { deleteLocationUseCase(id) }
    }
}
