// File: app/src/main/java/com/quillora/novelwriter/data/preferences/UserPreferences.kt
// DataStore instance and preference keys for user-level settings.

package com.quillora.novelwriter.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "quillora_user_prefs")

object UserPreferenceKeys {
    val THEME = stringPreferencesKey("app_theme")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val FOCUS_MODE_ENABLED = booleanPreferencesKey("focus_mode_enabled")
    val LAST_WRITING_DATE = stringPreferencesKey("last_writing_date")
}
