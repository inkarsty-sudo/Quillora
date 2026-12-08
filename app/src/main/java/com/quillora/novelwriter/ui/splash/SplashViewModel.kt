// File: app/src/main/java/com/quillora/novelwriter/ui/splash/SplashViewModel.kt
// Splash state: reads whether onboarding was already completed.

package com.quillora.novelwriter.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.R
import com.quillora.novelwriter.domain.usecase.ObserveOnboardingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    observeOnboardingUseCase: ObserveOnboardingUseCase,
) : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data class Success(val onboardingCompleted: Boolean) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    val uiState: StateFlow<UiState> = observeOnboardingUseCase()
        .map { completed -> UiState.Success(completed) as UiState }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )
}
