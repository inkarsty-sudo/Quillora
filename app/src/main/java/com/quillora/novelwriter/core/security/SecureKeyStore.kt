// File: app/src/main/java/com/quillora/novelwriter/core/security/SecureKeyStore.kt
// Stores BYOK AI API keys ONLY in EncryptedSharedPreferences backed by the Android Keystore.

package com.quillora.novelwriter.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureKeyStore @Inject constructor(
    @ApplicationContext context: Context,
) {

    private val preferences: SharedPreferences = run {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            PREFERENCES_FILE_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    fun saveKey(providerId: String, apiKey: String) {
        preferences.edit().putString(keyName(providerId), apiKey).apply()
    }

    fun getKey(providerId: String): String? =
        preferences.getString(keyName(providerId), null)

    fun clearKey(providerId: String) {
        preferences.edit().remove(keyName(providerId)).apply()
    }

    fun clearAll() {
        preferences.edit().clear().apply()
    }

    private fun keyName(providerId: String): String =
        "api_key_" + providerId.trim().lowercase()

    private companion object {
        const val PREFERENCES_FILE_NAME = "quillora_secure_keys"
    }
}
