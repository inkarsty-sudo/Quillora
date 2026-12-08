// File: app/src/main/java/com/quillora/novelwriter/ui/ai/AiKeysViewModel.kt
// Standalone BYOK key management state for the Settings entry point.

package com.quillora.novelwriter.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.domain.model.AiProvider
import com.quillora.novelwriter.domain.usecase.ClearAiKeyUseCase
import com.quillora.novelwriter.domain.usecase.GetAiKeyUseCase
import com.quillora.novelwriter.domain.usecase.SaveAiKeyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiKeysViewModel @Inject constructor(
    private val saveAiKeyUseCase: SaveAiKeyUseCase,
    private val getAiKeyUseCase: GetAiKeyUseCase,
    private val clearAiKeyUseCase: ClearAiKeyUseCase,
) : ViewModel() {

    val provider = MutableStateFlow(AiProvider.OPENAI)
    private val _hasKey = MutableStateFlow(mapOf<AiProvider, Boolean>())
    val hasKey: StateFlow<Map<AiProvider, Boolean>> = _hasKey.asStateFlow()

    init {
        refreshAll()
    }

    fun setProvider(newProvider: AiProvider) {
        provider.value = newProvider
    }

    fun saveKey(apiKey: String) {
        viewModelScope.launch {
            saveAiKeyUseCase(provider.value, apiKey)
            refreshAll()
        }
    }

    fun clearKey() {
        viewModelScope.launch {
            clearAiKeyUseCase(provider.value)
            refreshAll()
        }
    }

    private fun refreshAll() {
        viewModelScope.launch {
            _hasKey.value = AiProvider.entries.associateWith { entry ->
                getAiKeyUseCase(entry)?.isNotBlank() == true
            }
        }
    }
}
