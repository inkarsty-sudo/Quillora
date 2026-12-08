// File: app/src/main/java/com/quillora/novelwriter/ui/settings/SettingsViewModel.kt
// Settings state: app version and feature facts for the hub screen.

package com.quillora.novelwriter.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {

    sealed interface UiState {
        data object Loading : UiState
        data class Success(val versionName: String) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        val version = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        }.getOrDefault("")
        _uiState.value = if (version.isBlank()) {
            UiState.Error(com.quillora.novelwriter.R.string.error_generic)
        } else {
            UiState.Success(versionName = version)
        }
    }
}
