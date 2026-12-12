// File: app/src/main/java/com/quillora/novelwriter/domain/repository/UserRepository.kt
// Contract for user-level preferences: theme, onboarding, focus mode and writing-day markers.

package com.quillora.novelwriter.domain.repository

import com.quillora.novelwriter.core.theme.AppTheme
import com.quillora.novelwriter.domain.model.EditorPrefs
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    val theme: Flow<AppTheme>
    suspend fun setTheme(theme: AppTheme)
    val onboardingCompleted: Flow<Boolean>
    suspend fun setOnboardingCompleted()
    val focusModeEnabled: Flow<Boolean>
    suspend fun setFocusModeEnabled(enabled: Boolean)
    val lastWritingDate: Flow<String?>
    suspend fun setLastWritingDate(date: String)
    val editorPrefs: Flow<EditorPrefs>
    suspend fun setEditorPrefs(prefs: EditorPrefs)
    val pinnedResearchIds: Flow<Set<String>>
    suspend fun setResearchPinned(id: String, pinned: Boolean)
    val pinLockEnabled: Flow<Boolean>
    val pinHash: Flow<String?>
    suspend fun setPin(enabled: Boolean, hash: String?)
    val design: Flow<com.quillora.novelwriter.core.theme.AppDesign>
    suspend fun setDesign(design: com.quillora.novelwriter.core.theme.AppDesign)
    val accentColor: Flow<Int?>
    suspend fun setAccentColor(color: Int?)
}
