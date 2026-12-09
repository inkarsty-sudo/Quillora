// File: app/src/main/java/com/quillora/novelwriter/domain/usecase/UserPreferenceUseCases.kt
// Use cases for observing/setting the app theme and completing onboarding.

package com.quillora.novelwriter.domain.usecase

import com.quillora.novelwriter.core.theme.AppTheme
import com.quillora.novelwriter.domain.model.EditorPrefs
import com.quillora.novelwriter.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveThemeUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    operator fun invoke(): Flow<AppTheme> = userRepository.theme
}

class SetThemeUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(theme: AppTheme) = userRepository.setTheme(theme)
}

class ObserveOnboardingUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    operator fun invoke(): Flow<Boolean> = userRepository.onboardingCompleted
}

class ObserveEditorPrefsUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    operator fun invoke(): Flow<EditorPrefs> = userRepository.editorPrefs
}

class SetEditorPrefsUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(prefs: EditorPrefs) = userRepository.setEditorPrefs(prefs)
}

class CompleteOnboardingUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke() = userRepository.setOnboardingCompleted()
}

class ObservePinLockUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    operator fun invoke(): Flow<Boolean> = userRepository.pinLockEnabled
}

class ObservePinHashUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    operator fun invoke(): Flow<String?> = userRepository.pinHash
}

class SetPinUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(enabled: Boolean, hash: String?) =
        userRepository.setPin(enabled, hash)
}

class ObserveAppDesignUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    operator fun invoke(): Flow<com.quillora.novelwriter.core.theme.AppDesign> =
        userRepository.design
}

class SetAppDesignUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(design: com.quillora.novelwriter.core.theme.AppDesign) =
        userRepository.setDesign(design)
}

class ObserveAccentColorUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    operator fun invoke(): Flow<Int?> = userRepository.accentColor
}

class SetAccentColorUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(color: Int?) = userRepository.setAccentColor(color)
}
