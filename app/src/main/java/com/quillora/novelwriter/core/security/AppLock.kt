// File: app/src/main/java/com/quillora/novelwriter/core/security/AppLock.kt
// Process-wide lock state and PIN hashing (SHA-256 with an app salt).

package com.quillora.novelwriter.core.security

import kotlinx.coroutines.flow.MutableStateFlow
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/** Locked until a PIN is entered (when PIN lock is enabled). */
@Singleton
class AppLockState @Inject constructor() {
    val locked = MutableStateFlow(false)
}

object PinHasher {
    private const val SALT = "quillora-pin-v1:"

    fun hash(pin: String): String = MessageDigest.getInstance("SHA-256")
        .digest((SALT + pin).toByteArray(Charsets.UTF_8))
        .joinToString(separator = "") { byte -> "%02x".format(byte) }
}
