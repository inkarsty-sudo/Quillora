// File: app/src/main/java/com/quillora/novelwriter/core/files/QuilloraStorage.kt
// Owns the internal filesDir/quillora folder structure (backups, exports, avatars, research, inbox).

package com.quillora.novelwriter.core.files

import android.content.Context
import java.io.File

object QuilloraStorage {

    private const val ROOT = "quillora"

    fun createFolders(context: Context) {
        listOf(
            backupsDir(context),
            exportsDir(context),
            avatarsDir(context),
            researchDir(context),
            inboxDir(context),
        ).forEach { it.mkdirs() }
    }

    fun rootDir(context: Context): File = File(context.filesDir, ROOT)

    fun backupsDir(context: Context): File = File(rootDir(context), "backups")

    fun exportsDir(context: Context): File = File(rootDir(context), "exports")

    fun avatarsDir(context: Context): File = File(rootDir(context), "avatars")

    fun researchDir(context: Context): File = File(rootDir(context), "research")

    fun inboxDir(context: Context): File = File(rootDir(context), "inbox")
}
