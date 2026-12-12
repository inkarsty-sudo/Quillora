// File: app/src/main/java/com/quillora/novelwriter/data/repository/UserRepositoryImpl.kt
// UserRepository backed by DataStore; all writes run on Dispatchers.IO.

package com.quillora.novelwriter.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.quillora.novelwriter.core.theme.AppTheme
import com.quillora.novelwriter.domain.model.EditorFontFamily
import com.quillora.novelwriter.domain.model.EditorPrefs
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import com.quillora.novelwriter.domain.repository.UserRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : UserRepository {

    override val theme: Flow<AppTheme> =
        context.userDataStore.data.map { preferences ->
            AppTheme.fromKey(preferences[UserPreferenceKeys.THEME])
        }

    override suspend fun setTheme(theme: AppTheme) {
        withContext(Dispatchers.IO) {
            context.userDataStore.edit { preferences ->
                preferences[UserPreferenceKeys.THEME] = theme.storageKey
            }
        }
    }

    override val onboardingCompleted: Flow<Boolean> =
        context.userDataStore.data.map { preferences ->
            preferences[UserPreferenceKeys.ONBOARDING_COMPLETED] ?: false
        }

    override suspend fun setOnboardingCompleted() {
        withContext(Dispatchers.IO) {
            context.userDataStore.edit { preferences ->
                preferences[UserPreferenceKeys.ONBOARDING_COMPLETED] = true
            }
        }
    }

    override val focusModeEnabled: Flow<Boolean> =
        context.userDataStore.data.map { preferences ->
            preferences[UserPreferenceKeys.FOCUS_MODE_ENABLED] ?: false
        }

    override suspend fun setFocusModeEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.userDataStore.edit { preferences ->
                preferences[UserPreferenceKeys.FOCUS_MODE_ENABLED] = enabled
            }
        }
    }

    override val lastWritingDate: Flow<String?> =
        context.userDataStore.data.map { preferences ->
            preferences[UserPreferenceKeys.LAST_WRITING_DATE]
        }

    override suspend fun setLastWritingDate(date: String) {
        withContext(Dispatchers.IO) {
            context.userDataStore.edit { preferences ->
                preferences[UserPreferenceKeys.LAST_WRITING_DATE] = date
            }
        }
    }

    override val editorPrefs: Flow<EditorPrefs> =
        context.userDataStore.data.map { preferences ->
            EditorPrefs(
                fontFamily = preferences[UserPreferenceKeys.EDITOR_FONT_FAMILY]
                    ?.let { key -> EditorFontFamily.entries.firstOrNull { it.name == key } }
                    ?: EditorFontFamily.SERIF,
                fontSizeSp = preferences[UserPreferenceKeys.EDITOR_FONT_SIZE] ?: 18f,
                lineHeightSp = preferences[UserPreferenceKeys.EDITOR_LINE_HEIGHT] ?: 30f,
                marginDp = preferences[UserPreferenceKeys.EDITOR_MARGIN] ?: 16,
                typewriterScrolling = preferences[UserPreferenceKeys.EDITOR_TYPEWRITER] ?: false,
                focusHighlight = preferences[UserPreferenceKeys.EDITOR_FOCUS_HIGHLIGHT] ?: false,
                smartPunctuation = preferences[UserPreferenceKeys.EDITOR_SMART_PUNCTUATION] ?: true,
            )
        }

    override suspend fun setEditorPrefs(prefs: EditorPrefs) {
        withContext(Dispatchers.IO) {
            context.userDataStore.edit { preferences ->
                preferences[UserPreferenceKeys.EDITOR_FONT_FAMILY] = prefs.fontFamily.name
                preferences[UserPreferenceKeys.EDITOR_FONT_SIZE] = prefs.fontSizeSp
                preferences[UserPreferenceKeys.EDITOR_LINE_HEIGHT] = prefs.lineHeightSp
                preferences[UserPreferenceKeys.EDITOR_MARGIN] = prefs.marginDp
                preferences[UserPreferenceKeys.EDITOR_TYPEWRITER] = prefs.typewriterScrolling
                preferences[UserPreferenceKeys.EDITOR_FOCUS_HIGHLIGHT] = prefs.focusHighlight
                preferences[UserPreferenceKeys.EDITOR_SMART_PUNCTUATION] = prefs.smartPunctuation
            }
        }
    }

    override val pinLockEnabled: Flow<Boolean> =
        context.userDataStore.data.map { preferences ->
            preferences[UserPreferenceKeys.PIN_LOCK_ENABLED] ?: false
        }

    override val pinHash: Flow<String?> =
        context.userDataStore.data.map { preferences ->
            preferences[UserPreferenceKeys.PIN_HASH]
        }

    override suspend fun setPin(enabled: Boolean, hash: String?) {
        withContext(Dispatchers.IO) {
            context.userDataStore.edit { preferences ->
                preferences[UserPreferenceKeys.PIN_LOCK_ENABLED] = enabled
                if (hash == null) {
                    preferences.remove(UserPreferenceKeys.PIN_HASH)
                } else {
                    preferences[UserPreferenceKeys.PIN_HASH] = hash
                }
            }
        }
    }

    override val design: Flow<com.quillora.novelwriter.core.theme.AppDesign> =
        context.userDataStore.data.map { preferences ->
            preferences[UserPreferenceKeys.APP_DESIGN]
                ?.let { name ->
                    com.quillora.novelwriter.core.theme.AppDesign.entries
                        .firstOrNull { it.name == name }
                }
                ?: com.quillora.novelwriter.core.theme.AppDesign.CLASSIC
        }

    override suspend fun setDesign(design: com.quillora.novelwriter.core.theme.AppDesign) {
        withContext(Dispatchers.IO) {
            context.userDataStore.edit { preferences ->
                preferences[UserPreferenceKeys.APP_DESIGN] = design.name
            }
        }
    }

    override val accentColor: Flow<Int?> =
        context.userDataStore.data.map { preferences ->
            preferences[UserPreferenceKeys.ACCENT_COLOR]
        }

    override suspend fun setAccentColor(color: Int?) {
        withContext(Dispatchers.IO) {
            context.userDataStore.edit { preferences ->
                if (color == null) {
                    preferences.remove(UserPreferenceKeys.ACCENT_COLOR)
                } else {
                    preferences[UserPreferenceKeys.ACCENT_COLOR] = color
                }
            }
        }
    }

    override val pinnedResearchIds: Flow<Set<String>> =
        context.userDataStore.data.map { preferences ->
            preferences[UserPreferenceKeys.PINNED_RESEARCH] ?: emptySet()
        }

    override suspend fun setResearchPinned(id: String, pinned: Boolean) {
        withContext(Dispatchers.IO) {
            context.userDataStore.edit { preferences ->
                val current = preferences[UserPreferenceKeys.PINNED_RESEARCH] ?: emptySet()
                preferences[UserPreferenceKeys.PINNED_RESEARCH] =
                    if (pinned) current + id else current - id
            }
        }
    }
}
