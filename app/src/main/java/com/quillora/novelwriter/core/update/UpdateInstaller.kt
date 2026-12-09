// File: app/src/main/java/com/quillora/novelwriter/core/update/UpdateInstaller.kt
// Downloads the release APK to app storage and hands it to the Android installer.

package com.quillora.novelwriter.core.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

object UpdateInstaller {

    private const val APK_NAME = "quillora-update.apk"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.MINUTES)
            .build()
    }

    /** Downloads the APK to app-specific storage; returns the file or null on failure. */
    fun download(context: Context, url: String): File? {
        return runCatching {
            val dir = File(context.getExternalFilesDir(null), "updates").apply { mkdirs() }
            val target = File(dir, APK_NAME)
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body ?: return null
                target.outputStream().use { output ->
                    body.byteStream().copyTo(output)
                }
            }
            target
        }.getOrNull()
    }

    /** Fires the system installer for a downloaded APK. */
    fun install(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            context.packageName + ".fileprovider",
            file,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
