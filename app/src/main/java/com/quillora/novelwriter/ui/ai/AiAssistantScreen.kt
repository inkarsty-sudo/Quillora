// File: app/src/main/java/com/quillora/novelwriter/ui/ai/AiAssistantScreen.kt
// BYOK AI assistant: provider/key management, preset actions and streaming output with scene insert.

package com.quillora.novelwriter.ui.ai

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.WaveTopBar
import com.quillora.novelwriter.ui.components.SparkleLoader
import com.quillora.novelwriter.domain.model.AiProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    onBack: () -> Unit,
    viewModel: AiAssistantViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val provider by viewModel.provider.collectAsStateWithLifecycle()
    val model by viewModel.model.collectAsStateWithLifecycle()
    val baseUrl by viewModel.baseUrl.collectAsStateWithLifecycle()
    val customPrompt by viewModel.customPrompt.collectAsStateWithLifecycle()
    val response by viewModel.response.collectAsStateWithLifecycle()
    val streaming by viewModel.streaming.collectAsStateWithLifecycle()
    val hasKey by viewModel.hasKey.collectAsStateWithLifecycle()
    val errorRes by viewModel.errorRes.collectAsStateWithLifecycle()
    var showKeys by remember { mutableStateOf(false) }
    val state = uiState

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(stringResource(R.string.ai_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.editor_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showKeys = true }) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = stringResource(R.string.ai_keys_title),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        when (state) {
            AiAssistantViewModel.UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    SparkleLoader()
                }
            }
            is AiAssistantViewModel.UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(state.messageRes),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            is AiAssistantViewModel.UiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        AiProvider.entries.forEach { option ->
                            FilterChip(
                                selected = provider == option,
                                onClick = { viewModel.setProvider(option) },
                                label = { Text(option.label) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = model,
                        onValueChange = { viewModel.model.value = it },
                        label = { Text(stringResource(R.string.ai_model)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = { viewModel.baseUrl.value = it },
                        label = { Text(stringResource(R.string.ai_base_url)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!hasKey) {
                        Text(
                            text = stringResource(R.string.ai_missing_key),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        AiAssistantViewModel.Preset.entries.forEach { preset ->
                            FilterChip(
                                selected = false,
                                enabled = !streaming,
                                onClick = { viewModel.runPreset(preset) },
                                label = { Text(stringResource(preset.labelRes())) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customPrompt,
                        onValueChange = { viewModel.customPrompt.value = it },
                        label = { Text(stringResource(R.string.ai_custom_prompt)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.runCustomPrompt() },
                            enabled = !streaming && customPrompt.isNotBlank(),
                        ) {
                            Text(stringResource(R.string.ai_run))
                        }
                        if (streaming) {
                            OutlinedButton(onClick = { viewModel.stopStream() }) {
                                Text(stringResource(R.string.ai_stop))
                            }
                        }
                    }
                    if (streaming) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.height(20.dp).width(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.ai_streaming),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                    errorRes?.let { messageRes ->
                        Text(
                            text = stringResource(messageRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    if (response.isNotBlank()) {
                        Text(
                            text = response,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.insertIntoScene() },
                                enabled = !streaming,
                            ) {
                                Text(stringResource(R.string.ai_insert_scene))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showKeys) {
        AiKeysDialog(
            provider = provider,
            hasKey = hasKey,
            onSave = { viewModel.saveKey(it) },
            onClear = { viewModel.clearKey() },
            onDismiss = { showKeys = false },
        )
    }
}

@Composable
private fun AiKeysDialog(
    provider: AiProvider,
    hasKey: Boolean,
    onSave: (String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    var keyInput by remember { mutableStateOf("") }
    var revealKey by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.ai_keys_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(
                        R.string.ai_keys_body,
                        provider.label,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = { Text(stringResource(R.string.ai_key_field)) },
                    singleLine = true,
                    visualTransformation = if (revealKey) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                TextButton(onClick = { revealKey = !revealKey }) {
                    Text(
                        stringResource(
                            if (revealKey) R.string.ai_key_hide else R.string.ai_key_reveal
                        ),
                    )
                }
                if (hasKey) {
                    TextButton(onClick = onClear) {
                        Text(stringResource(R.string.ai_key_clear))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = keyInput.isNotBlank(),
                onClick = {
                    onSave(keyInput.trim())
                    onDismiss()
                },
            ) {
                Text(stringResource(R.string.dialog_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

private fun AiAssistantViewModel.Preset.labelRes(): Int = when (this) {
    AiAssistantViewModel.Preset.CONTINUE -> R.string.ai_preset_continue
    AiAssistantViewModel.Preset.IMPROVE -> R.string.ai_preset_improve
    AiAssistantViewModel.Preset.BRAINSTORM -> R.string.ai_preset_brainstorm
    AiAssistantViewModel.Preset.DESCRIBE -> R.string.ai_preset_describe
}
