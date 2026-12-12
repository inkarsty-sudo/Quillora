// File: app/src/main/java/com/quillora/novelwriter/data/preferences/UserPreferences.kt
// DataStore instance and preference keys for user-level settings.

package com.quillora.novelwriter.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "quillora_user_prefs")

object UserPreferenceKeys {
    val THEME = stringPreferencesKey("app_theme")
    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    val FOCUS_MODE_ENABLED = booleanPreferencesKey("focus_mode_enabled")
    val LAST_WRITING_DATE = stringPreferencesKey("last_writing_date")
    val EDITOR_FONT_FAMILY = stringPreferencesKey("editor_font_family")
    val EDITOR_FONT_SIZE = floatPreferencesKey("editor_font_size")
    val EDITOR_LINE_HEIGHT = floatPreferencesKey("editor_line_height")
    val EDITOR_MARGIN = intPreferencesKey("editor_margin")
    val EDITOR_TYPEWRITER = booleanPreferencesKey("editor_typewriter")
    val EDITOR_FOCUS_HIGHLIGHT = booleanPreferencesKey("editor_focus_highlight")
    val EDITOR_SMART_PUNCTUATION = booleanPreferencesKey("editor_smart_punctuation")
    val PIN_LOCK_ENABLED = booleanPreferencesKey("pin_lock_enabled")
    val PIN_HASH = stringPreferencesKey("pin_hash")
    val APP_DESIGN = stringPreferencesKey("app_design")
    val ACCENT_COLOR = intPreferencesKey("accent_color")
    val PINNED_RESEARCH = stringSetPreferencesKey("pinned_research_ids")
    val APP_ICON = stringPreferencesKey("app_icon")
    val LAST_SCENE_ID = stringPreferencesKey("last_scene_id")
    val PEN_NAME = stringPreferencesKey("pen_name")
    val ONLINE_SPELL_SERVICES = booleanPreferencesKey("online_spell_services")
    val AI_SERVICES = booleanPreferencesKey("ai_services")
    val UPDATES_SERVICES = booleanPreferencesKey("updates_services")
}
