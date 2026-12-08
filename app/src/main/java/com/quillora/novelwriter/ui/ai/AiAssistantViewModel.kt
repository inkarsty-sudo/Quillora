// File: app/src/main/java/com/quillora/novelwriter/ui/ai/AiAssistantViewModel.kt
// AI assistant state: provider/key selection, prompt presets, streaming output and scene insert.

package com.quillora.novelwriter.ui.ai

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.navigation.AiAssistantRoute
import com.quillora.novelwriter.domain.model.AiProvider
import com.quillora.novelwriter.domain.model.Scene
import com.quillora.novelwriter.domain.usecase.ClearAiKeyUseCase
import com.quillora.novelwriter.domain.usecase.GetAiKeyUseCase
import com.quillora.novelwriter.domain.usecase.ObserveSceneUseCase
import com.quillora.novelwriter.domain.usecase.SaveAiKeyUseCase
import com.quillora.novelwriter.domain.usecase.SaveSceneContentUseCase
import com.quillora.novelwriter.domain.usecase.StreamAiCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiAssistantViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeSceneUseCase: ObserveSceneUseCase,
    private val streamAiCompletionUseCase: StreamAiCompletionUseCase,
    private val saveAiKeyUseCase: SaveAiKeyUseCase,
    private val getAiKeyUseCase: GetAiKeyUseCase,
    private val clearAiKeyUseCase: ClearAiKeyUseCase,
    private val saveSceneContentUseCase: SaveSceneContentUseCase,
) : ViewModel() {

    val sceneId: String = savedStateHandle.toRoute<AiAssistantRoute>().sceneId

    sealed interface UiState {
        data object Loading : UiState
        data class Success(val scene: Scene) : UiState
        data class Error(val messageRes: Int) : UiState
    }

    enum class Preset(val systemPrompt: String, val instruction: String) {
        CONTINUE(
            systemPrompt = "You are a skilled novelist. Continue the scene exactly where it stops, " +
                "keeping the same point of view, tense and style. Output only the continuation prose.",
            instruction = "Continue this scene:",
        ),
        IMPROVE(
            systemPrompt = "You are a meticulous fiction editor. Improve the prose for clarity, rhythm " +
                "and vividness while preserving meaning and voice. Output only the improved prose.",
            instruction = "Improve this prose:",
        ),
        BRAINSTORM(
            systemPrompt = "You are a creative story consultant. Suggest five concrete, surprising " +
                "directions for what could happen next, each in one sentence.",
            instruction = "Suggest what could happen next in this scene:",
        ),
        DESCRIBE(
            systemPrompt = "You are a novelist known for immersive sensory detail. Rewrite the passage " +
                "with richer setting and sensory description. Output only the rewritten prose.",
            instruction = "Add sensory description to this passage:",
        ),
    }

    val uiState: StateFlow<UiState> = observeSceneUseCase(sceneId)
        .map { scene ->
            if (scene == null) {
                UiState.Error(R.string.error_generic) as UiState
            } else {
                UiState.Success(scene) as UiState
            }
        }
        .catch { emit(UiState.Error(R.string.error_generic)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    val provider = MutableStateFlow(AiProvider.OPENAI)
    val model = MutableStateFlow(AiProvider.OPENAI.defaultModel)
    val baseUrl = MutableStateFlow(AiProvider.OPENAI.defaultBaseUrl)
    val customPrompt = MutableStateFlow("")
    val response = MutableStateFlow("")
    val streaming = MutableStateFlow(false)
    val hasKey = MutableStateFlow(false)
    val errorRes = MutableStateFlow<Int?>(null)

    private var streamJob: Job? = null

    init {
        refreshKeyState()
    }

    fun setProvider(newProvider: AiProvider) {
        provider.value = newProvider
        model.value = newProvider.defaultModel
        baseUrl.value = newProvider.defaultBaseUrl
        refreshKeyState()
    }

    private fun refreshKeyState() {
        viewModelScope.launch {
            hasKey.value = getAiKeyUseCase(provider.value)?.isNotBlank() == true
        }
    }

    fun saveKey(apiKey: String) {
        viewModelScope.launch {
            saveAiKeyUseCase(provider.value, apiKey)
            refreshKeyState()
        }
    }

    fun clearKey() {
        viewModelScope.launch {
            clearAiKeyUseCase(provider.value)
            refreshKeyState()
        }
    }

    fun runPreset(preset: Preset) {
        val scene = (uiState.value as? UiState.Success)?.scene ?: return
        val prompt = buildString {
            appendLine(preset.instruction)
            appendLine()
            append(scene.content)
            if (customPrompt.value.isNotBlank()) {
                appendLine()
                appendLine()
                append(customPrompt.value.trim())
            }
        }
        startStream(preset.systemPrompt, prompt)
    }

    fun runCustomPrompt() {
        val scene = (uiState.value as? UiState.Success)?.scene ?: return
        val instruction = customPrompt.value.trim()
        if (instruction.isEmpty()) return
        val prompt = buildString {
            appendLine(instruction)
            appendLine()
            append(scene.content)
        }
        startStream(
            systemPrompt = "You are a helpful writing assistant working inside a novel-writing app. " +
                "Follow the instruction for the provided scene text.",
            userPrompt = prompt,
        )
    }

    private fun startStream(systemPrompt: String, userPrompt: String) {
        streamJob?.cancel()
        response.value = ""
        errorRes.value = null
        streamJob = viewModelScope.launch {
            val key = getAiKeyUseCase(provider.value)
            if (key.isNullOrBlank()) {
                errorRes.value = R.string.ai_missing_key
                return@launch
            }
            streaming.value = true
            try {
                streamAiCompletionUseCase(
                    provider = provider.value,
                    apiKey = key,
                    baseUrl = baseUrl.value,
                    model = model.value.trim(),
                    systemPrompt = systemPrompt,
                    userPrompt = userPrompt,
                ).collect { delta ->
                    response.value += delta
                }
            } catch (error: Exception) {
                errorRes.value = R.string.ai_error
            } finally {
                streaming.value = false
            }
        }
    }

    fun stopStream() {
        streamJob?.cancel()
        streaming.value = false
    }

    fun insertIntoScene() {
        val scene = (uiState.value as? UiState.Success)?.scene ?: return
        val output = response.value.trim()
        if (output.isEmpty()) return
        viewModelScope.launch {
            val merged = scene.content.trimEnd() + "\n\n" + output
            saveSceneContentUseCase(sceneId, merged)
        }
    }
}
