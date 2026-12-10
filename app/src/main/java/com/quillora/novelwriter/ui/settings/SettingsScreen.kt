// File: app/src/main/java/com/quillora/novelwriter/ui/settings/SettingsScreen.kt
// Settings hub: appearance, files, AI keys, auto-backup facts and about information.

package com.quillora.novelwriter.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.ui.components.WaveTopBar
import com.quillora.novelwriter.ui.lock.LockViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenFiles: () -> Unit,
    onOpenAiKeys: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    lockViewModel: LockViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val state = uiState
    val context = androidx.compose.ui.platform.LocalContext.current

    Scaffold(
        topBar = {
            WaveTopBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.editor_back),
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            com.quillora.novelwriter.ui.components.SectionLabel(
                text = stringResource(R.string.settings_section_appearance),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
            )
            SettingsRow(
                title = stringResource(R.string.settings_appearance),
                subtitle = stringResource(R.string.settings_appearance_hint),
                onClick = onOpenAppearance,
            )
            com.quillora.novelwriter.ui.components.SectionLabel(
                text = stringResource(R.string.settings_section_data),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
            )
            SettingsRow(
                title = stringResource(R.string.settings_files),
                subtitle = stringResource(R.string.settings_files_hint),
                onClick = onOpenFiles,
            )
            SettingsRow(
                title = stringResource(R.string.settings_backup),
                subtitle = stringResource(R.string.settings_backup_hint),
                onClick = onOpenFiles,
            )
            var pinDialogOpen by remember { mutableStateOf(false) }
            val lockEnabled by lockViewModel.pinLockEnabled.collectAsStateWithLifecycle()
            com.quillora.novelwriter.ui.components.SectionLabel(
                text = stringResource(R.string.settings_section_privacy),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
            )
            SettingsRow(
                title = stringResource(R.string.settings_app_lock),
                subtitle = stringResource(
                    if (lockEnabled) {
                        R.string.settings_app_lock_on
                    } else {
                        R.string.settings_app_lock_hint
                    },
                ),
                onClick = { pinDialogOpen = true },
            )
            if (pinDialogOpen) {
                var newPin by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { pinDialogOpen = false },
                    title = { Text(stringResource(R.string.lock_set_pin)) },
                    text = {
                        Column {
                            Text(stringResource(R.string.lock_set_hint))
                            OutlinedTextField(
                                value = newPin,
                                onValueChange = { value ->
                                    newPin = value.filter { it.isDigit() }.take(8)
                                },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                ),
                                label = { Text(stringResource(R.string.lock_pin)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                            )
                            if (lockEnabled) {
                                TextButton(
                                    onClick = {
                                        lockViewModel.disablePin()
                                        pinDialogOpen = false
                                    },
                                    modifier = Modifier.padding(top = 8.dp),
                                ) {
                                    Text(stringResource(R.string.lock_disable))
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                if (newPin.length >= 4) {
                                    lockViewModel.setPin(newPin)
                                    pinDialogOpen = false
                                }
                            },
                            enabled = newPin.length >= 4,
                        ) {
                            Text(stringResource(R.string.save))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { pinDialogOpen = false }) {
                            Text(stringResource(R.string.cancel))
                        }
                    },
                )
            }
            com.quillora.novelwriter.ui.components.SectionLabel(
                text = stringResource(R.string.settings_section_ai),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
            )
            SettingsRow(
                title = stringResource(R.string.ai_keys_title),
                subtitle = stringResource(R.string.settings_keys_hint),
                onClick = onOpenAiKeys,
            )
            com.quillora.novelwriter.ui.components.SectionLabel(
                text = stringResource(R.string.update_section),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
            )
            val updateController = com.quillora.novelwriter.ui.components.rememberUpdateController()
            SettingsRow(
                title = stringResource(R.string.update_check_row),
                subtitle = stringResource(
                    R.string.update_current,
                    (state as? SettingsViewModel.UiState.Success)?.versionName ?: "",
                ),
                onClick = { updateController.check(context, silentUnlessUpdate = false) },
            )
            com.quillora.novelwriter.ui.components.UpdateDialog(
                controller = updateController,
                onDismiss = { updateController.dismiss() },
            )
            com.quillora.novelwriter.ui.components.SectionLabel(
                text = stringResource(R.string.settings_section_about),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = when (state) {
                            is SettingsViewModel.UiState.Success ->
                                stringResource(R.string.settings_version, state.versionName)
                            else -> stringResource(R.string.settings_version, "")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.settings_about_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = stringResource(R.string.settings_open),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
