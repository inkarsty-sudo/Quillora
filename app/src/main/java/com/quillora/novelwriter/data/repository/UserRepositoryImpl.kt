// File: app/src/main/java/com/quillora/novelwriter/data/repository/UserRepositoryImpl.kt
// UserRepository backed by DataStore; all writes run on Dispatchers.IO.

package com.quillora.novelwriter.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import com.quillora.novelwriter.core.theme.AppTheme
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
}
