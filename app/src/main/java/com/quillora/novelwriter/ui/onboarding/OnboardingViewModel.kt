// File: app/src/main/java/com/quillora/novelwriter/ui/onboarding/OnboardingViewModel.kt
// Onboarding state: live theme selection and completion event.

package com.quillora.novelwriter.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.AppTheme
import com.quillora.novelwriter.domain.usecase.CompleteOnboardingUseCase
import com.quillora.novelwriter.domain.usecase.ObserveThemeUseCase
import com.quillora.novelwriter.domain.usecase.SetThemeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    observeThemeUseCase: ObserveThemeUseCase,
    private val setThemeUseCase: SetThemeUseCase,
    private val completeOnboardingUseCase: CompleteOnboardingUseCase,
) : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data class Success(val theme: AppTheme) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    sealed interface Event {
        data object OnboardingCompleted : Event
    }

    val uiState: StateFlow<UiState> = observeThemeUseCase()
        .map { theme -> UiState.Success(theme) as UiState }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    private val _events = MutableSharedFlow<Event>()
    val events: SharedFlow<Event> = _events.asSharedFlow()

    fun selectTheme(theme: AppTheme) {
        viewModelScope.launch { setThemeUseCase(theme) }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            completeOnboardingUseCase()
            _events.emit(Event.OnboardingCompleted)
        }
    }
}
