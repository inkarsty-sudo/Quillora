// File: app/src/main/java/com/quillora/novelwriter/ui/main/MainViewModel.kt
// Root ViewModel: exposes the active theme and turns share intents into inbox saves.

package com.quillora.novelwriter.ui.main

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.AppTheme
import com.quillora.novelwriter.domain.usecase.ObserveAccentColorUseCase
import com.quillora.novelwriter.domain.usecase.ObserveAppDesignUseCase
import com.quillora.novelwriter.domain.usecase.ObserveThemeUseCase
import com.quillora.novelwriter.domain.usecase.SaveShareToInboxUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    observeThemeUseCase: ObserveThemeUseCase,
    observeAppDesignUseCase: ObserveAppDesignUseCase,
    observeAccentColorUseCase: ObserveAccentColorUseCase,
    private val saveShareToInboxUseCase: SaveShareToInboxUseCase,
) : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val theme: AppTheme,
            val design: com.quillora.novelwriter.core.theme.AppDesign,
            val accentColor: Int?,
        ) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    val uiState: StateFlow<UiState> = combine(
        observeThemeUseCase(),
        observeAppDesignUseCase(),
        observeAccentColorUseCase(),
    ) { theme, design, accent ->
        UiState.Success(theme, design, accent) as UiState
    }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    private val _inboxEvents = MutableSharedFlow<Int>()
    val inboxEvents: SharedFlow<Int> = _inboxEvents.asSharedFlow()

    fun onShareReceived(text: String?, uris: List<Uri>) {
        viewModelScope.launch {
            val result = saveShareToInboxUseCase(text, uris)
            result.fold(
                onSuccess = { count ->
                    val messageRes = if (count > 0) {
                        R.string.inbox_saved
                    } else {
                        R.string.inbox_nothing_to_save
                    }
                    _inboxEvents.emit(messageRes)
                },
                onFailure = { _inboxEvents.emit(R.string.inbox_save_failed) },
            )
        }
    }
}
