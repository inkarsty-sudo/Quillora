// File: app/src/main/java/com/quillora/novelwriter/ui/ai/AiKeysScreen.kt
// BYOK API-key management, in the settings style: dark stage canvas, clean
// filled cards, Baloo 2 typography and cyan accents.

package com.quillora.novelwriter.ui.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.domain.model.AiProvider
import com.quillora.novelwriter.ui.settings.SettingsCardBox
import com.quillora.novelwriter.ui.settings.SettingsChip
import com.quillora.novelwriter.ui.settings.SettingsPrimaryButton
import com.quillora.novelwriter.ui.settings.SettingsScaffold
import com.quillora.novelwriter.ui.settings.SettingsSectionTitle
import com.quillora.novelwriter.ui.settings.settingsBody
import com.quillora.novelwriter.ui.settings.settingsCyan
import com.quillora.novelwriter.ui.settings.settingsDim

@Composable
fun AiKeysScreen(
    onBack: () -> Unit,
    viewModel: AiKeysViewModel = hiltViewModel(),
) {
    val provider by viewModel.provider.collectAsStateWithLifecycle()
    val hasKey by viewModel.hasKey.collectAsStateWithLifecycle()
    var keyInput by remember { mutableStateOf("") }
    var revealKey by remember { mutableStateOf(false) }
    var savedFlash by remember { mutableStateOf(false) }

    SettingsScaffold(title = stringResource(R.string.ai_keys_title), onBack = onBack) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsSectionTitle(text = stringResource(R.string.settings_section_ai))
            SettingsCardBox {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    AiProvider.entries.forEach { option ->
                        SettingsChip(
                            label = option.label,
                            selected = provider == option,
                            onClick = {
                                viewModel.setProvider(option)
                                keyInput = ""
                                savedFlash = false
                            },
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.ai_keys_body, provider.label),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = settingsBody,
                )
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = {
                        keyInput = it
                        savedFlash = false
                    },
                    label = { Text(stringResource(R.string.ai_key_field)) },
                    singleLine = true,
                    visualTransformation = if (revealKey) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row {
                    TextButton(onClick = { revealKey = !revealKey }) {
                        Text(
                            text = stringResource(
                                if (revealKey) R.string.ai_key_hide else R.string.ai_key_reveal,
                            ),
                            fontFamily = BalooFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = settingsCyan,
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (hasKey[provider] == true) {
                        TextButton(onClick = { viewModel.clearKey() }) {
                            Text(
                                text = stringResource(R.string.ai_key_clear),
                                fontFamily = BalooFamily,
                                fontWeight = FontWeight.SemiBold,
                                color = settingsDim,
                            )
                        }
                    }
                }
                SettingsPrimaryButton(
                    label = stringResource(R.string.dialog_save),
                    enabled = keyInput.isNotBlank(),
                    onClick = {
                        viewModel.saveKey(keyInput.trim())
                        keyInput = ""
                        savedFlash = true
                    },
                )
                if (savedFlash) {
                    Text(
                        text = stringResource(R.string.settings_key_saved),
                        fontFamily = BalooFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = settingsCyan,
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
