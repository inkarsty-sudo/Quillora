// File: app/src/main/java/com/quillora/novelwriter/ui/appearance/AppearanceViewModel.kt
// Appearance state: exposes the active theme and applies theme changes.

package com.quillora.novelwriter.ui.appearance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.AppTheme
import com.quillora.novelwriter.domain.usecase.ObserveAccentColorUseCase
import com.quillora.novelwriter.domain.usecase.ObserveAppDesignUseCase
import com.quillora.novelwriter.domain.usecase.ObserveThemeUseCase
import com.quillora.novelwriter.domain.usecase.SetAccentColorUseCase
import com.quillora.novelwriter.domain.usecase.SetAppDesignUseCase
import com.quillora.novelwriter.domain.usecase.SetThemeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppearanceViewModel @Inject constructor(
    observeThemeUseCase: ObserveThemeUseCase,
    observeAppDesignUseCase: ObserveAppDesignUseCase,
    observeAccentColorUseCase: ObserveAccentColorUseCase,
    private val setThemeUseCase: SetThemeUseCase,
    private val setAppDesignUseCase: SetAppDesignUseCase,
    private val setAccentColorUseCase: SetAccentColorUseCase,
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

    fun selectTheme(theme: AppTheme) {
        viewModelScope.launch { setThemeUseCase(theme) }
    }

    fun setDesign(design: com.quillora.novelwriter.core.theme.AppDesign) {
        viewModelScope.launch { setAppDesignUseCase(design) }
    }

    fun setAccentColor(color: Int?) {
        viewModelScope.launch { setAccentColorUseCase(color) }
    }
}
