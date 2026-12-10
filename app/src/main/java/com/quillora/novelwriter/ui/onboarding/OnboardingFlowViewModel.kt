// File: app/src/main/java/com/quillora/novelwriter/ui/onboarding/OnboardingFlowViewModel.kt
// State for the guided setup flow: pen name, optional online services and
// backup import, then completing onboarding.

package com.quillora.novelwriter.ui.onboarding

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import com.quillora.novelwriter.domain.usecase.CompleteOnboardingUseCase
import com.quillora.novelwriter.domain.usecase.ImportBackupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServiceFlags(
    val onlineSpell: Boolean = true,
    val ai: Boolean = true,
    val updates: Boolean = true,
)

@HiltViewModel
class OnboardingFlowViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val completeOnboardingUseCase: CompleteOnboardingUseCase,
    private val importBackupUseCase: ImportBackupUseCase,
) : ViewModel() {

    var penName by mutableStateOf("")
        private set

    private val _services = MutableStateFlow(ServiceFlags())
    val services: StateFlow<ServiceFlags> = _services.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = context.userDataStore.data.first()
            penName = prefs[UserPreferenceKeys.PEN_NAME] ?: ""
            _services.value = ServiceFlags(
                onlineSpell = prefs[UserPreferenceKeys.ONLINE_SPELL_SERVICES] ?: true,
                ai = prefs[UserPreferenceKeys.AI_SERVICES] ?: true,
                updates = prefs[UserPreferenceKeys.UPDATES_SERVICES] ?: true,
            )
        }
    }

    fun updatePenName(value: String) {
        penName = value
        viewModelScope.launch {
            context.userDataStore.edit { it[UserPreferenceKeys.PEN_NAME] = value.trim() }
        }
    }

    fun setOnlineSpell(enabled: Boolean) = setService { it.copy(onlineSpell = enabled) }
    fun setAi(enabled: Boolean) = setService { it.copy(ai = enabled) }
    fun setUpdates(enabled: Boolean) = setService { it.copy(updates = enabled) }

    private fun setService(transform: (ServiceFlags) -> ServiceFlags) {
        _services.update(transform)
        val value = _services.value
        viewModelScope.launch {
            context.userDataStore.edit { prefs ->
                prefs[UserPreferenceKeys.ONLINE_SPELL_SERVICES] = value.onlineSpell
                prefs[UserPreferenceKeys.AI_SERVICES] = value.ai
                prefs[UserPreferenceKeys.UPDATES_SERVICES] = value.updates
            }
        }
    }

    fun importBackup(uri: Uri, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(importBackupUseCase(uri))
        }
    }

    fun complete() {
        viewModelScope.launch { completeOnboardingUseCase() }
    }
}
