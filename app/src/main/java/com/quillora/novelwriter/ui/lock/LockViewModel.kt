// File: app/src/main/java/com/quillora/novelwriter/ui/lock/LockViewModel.kt
// PIN lock state: verification, enrollment and disabling of the app lock.

package com.quillora.novelwriter.ui.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quillora.novelwriter.core.security.AppLockState
import com.quillora.novelwriter.core.security.PinHasher
import com.quillora.novelwriter.domain.usecase.ObservePinHashUseCase
import com.quillora.novelwriter.domain.usecase.ObservePinLockUseCase
import com.quillora.novelwriter.domain.usecase.SetPinUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LockViewModel @Inject constructor(
    observePinLockUseCase: ObservePinLockUseCase,
    observePinHashUseCase: ObservePinHashUseCase,
    private val setPinUseCase: SetPinUseCase,
    private val appLockState: AppLockState,
) : ViewModel() {

    val pinLockEnabled: StateFlow<Boolean> = observePinLockUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    val locked: StateFlow<Boolean> = appLockState.locked

    private val pinHash: StateFlow<String?> = observePinHashUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    /** Returns true (and unlocks) when [pin] matches the stored hash. */
    fun unlock(pin: String): Boolean {
        val matches = pinHash.value != null && pinHash.value == PinHasher.hash(pin)
        if (matches) {
            appLockState.locked.value = false
        }
        return matches
    }

    /** Enrolls a new PIN and keeps the app unlocked. */
    fun setPin(pin: String) {
        viewModelScope.launch {
            setPinUseCase(enabled = true, hash = PinHasher.hash(pin))
            appLockState.locked.value = false
        }
    }

    /** Turns the PIN lock off entirely. */
    fun disablePin() {
        viewModelScope.launch {
            setPinUseCase(enabled = false, hash = null)
            appLockState.locked.value = false
        }
    }
}
