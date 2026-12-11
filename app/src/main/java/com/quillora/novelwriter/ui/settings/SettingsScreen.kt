// File: app/src/main/java/com/quillora/novelwriter/ui/settings/SettingsScreen.kt
// The settings hub — dark stage design: clean filled rows, Baloo 2 typography,
// cyan accents. Includes the optional online services toggles promised during
// onboarding (they gate online spell check, the AI assistant and update checks).

package com.quillora.novelwriter.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.datastore.preferences.core.edit
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quillora.novelwriter.R
import com.quillora.novelwriter.core.theme.BalooFamily
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import com.quillora.novelwriter.ui.lock.LockViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pinDialogOpen by remember { mutableStateOf(false) }
    val lockEnabled by lockViewModel.pinLockEnabled.collectAsStateWithLifecycle()

    var spellOn by remember { mutableStateOf(true) }
    var aiOn by remember { mutableStateOf(true) }
    var updatesOn by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val prefs = context.userDataStore.data.first()
        spellOn = prefs[UserPreferenceKeys.ONLINE_SPELL_SERVICES] ?: true
        aiOn = prefs[UserPreferenceKeys.AI_SERVICES] ?: true
        updatesOn = prefs[UserPreferenceKeys.UPDATES_SERVICES] ?: true
    }

    SettingsScaffold(title = stringResource(R.string.settings_title), onBack = onBack) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsSectionTitle(text = stringResource(R.string.settings_section_appearance))
            SettingsNavRow(
                title = stringResource(R.string.settings_appearance),
                subtitle = stringResource(R.string.settings_appearance_hint),
                icon = Icons.Default.Palette,
                onClick = onOpenAppearance,
            )

            SettingsSectionTitle(text = stringResource(R.string.settings_section_data))
            SettingsNavRow(
                title = stringResource(R.string.settings_files),
                subtitle = stringResource(R.string.settings_files_hint),
                icon = Icons.Default.Folder,
                onClick = onOpenFiles,
            )
            SettingsNavRow(
                title = stringResource(R.string.settings_backup),
                subtitle = stringResource(R.string.settings_backup_hint),
                icon = Icons.Default.Lock,
                onClick = onOpenFiles,
            )

            SettingsSectionTitle(text = stringResource(R.string.settings_section_privacy))
            SettingsNavRow(
                title = stringResource(R.string.settings_app_lock),
                subtitle = stringResource(
                    if (lockEnabled) {
                        R.string.settings_app_lock_on
                    } else {
                        R.string.settings_app_lock_hint
                    },
                ),
                icon = Icons.Default.Lock,
                onClick = { pinDialogOpen = true },
            )

            SettingsSectionTitle(text = stringResource(R.string.services_title))
            SettingsToggleRow(
                icon = Icons.Default.Edit,
                title = stringResource(R.string.services_spell_title),
                desc = stringResource(R.string.services_spell_desc),
                checked = spellOn,
                onCheckedChange = { enabled ->
                    spellOn = enabled
                    scope.launch {
                        context.userDataStore.edit { prefs ->
                            prefs[UserPreferenceKeys.ONLINE_SPELL_SERVICES] = enabled
                        }
                    }
                },
            )
            SettingsToggleRow(
                icon = Icons.Default.AutoAwesome,
                title = stringResource(R.string.services_ai_title),
                desc = stringResource(R.string.services_ai_desc),
                checked = aiOn,
                onCheckedChange = { enabled ->
                    aiOn = enabled
                    scope.launch {
                        context.userDataStore.edit { prefs ->
                            prefs[UserPreferenceKeys.AI_SERVICES] = enabled
                        }
                    }
                },
            )
            SettingsToggleRow(
                icon = Icons.Default.ShowChart,
                title = stringResource(R.string.services_updates_title),
                desc = stringResource(R.string.services_updates_desc),
                checked = updatesOn,
                onCheckedChange = { enabled ->
                    updatesOn = enabled
                    scope.launch {
                        context.userDataStore.edit { prefs ->
                            prefs[UserPreferenceKeys.UPDATES_SERVICES] = enabled
                        }
                    }
                },
            )

            SettingsSectionTitle(text = stringResource(R.string.settings_section_ai))
            SettingsNavRow(
                title = stringResource(R.string.ai_keys_title),
                subtitle = stringResource(R.string.settings_keys_hint),
                icon = Icons.Default.AutoAwesome,
                onClick = onOpenAiKeys,
            )

            SettingsSectionTitle(text = stringResource(R.string.update_section))
            val updateController = com.quillora.novelwriter.ui.components.rememberUpdateController()
            SettingsNavRow(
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

            SettingsSectionTitle(text = stringResource(R.string.settings_section_about))
            SettingsCardBox {
                Text(
                    text = stringResource(R.string.app_name),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = settingsInk,
                )
                Text(
                    text = stringResource(R.string.tagline),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = settingsCyan,
                )
                Text(
                    text = when (state) {
                        is SettingsViewModel.UiState.Success ->
                            stringResource(R.string.settings_version, state.versionName)
                        else -> stringResource(R.string.settings_version, "")
                    },
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = settingsBody,
                )
                Text(
                    text = stringResource(R.string.settings_about_body),
                    fontFamily = BalooFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = settingsDim,
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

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
}
