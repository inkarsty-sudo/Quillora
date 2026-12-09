// File: app/src/main/java/com/quillora/novelwriter/core/crash/CrashReporter.kt
// Captures uncaught exceptions to a local file and surfaces them in a dialog on the next launch.

package com.quillora.novelwriter.core.crash

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import com.quillora.novelwriter.R
import java.io.File

object CrashReporter {

    private const val TAG = "QuilloraCrash"
    private const val FILE_NAME = "last_crash.txt"

    /** Installs a handler that records uncaught exceptions before delegating to the system. */
    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val version = runCatching {
                    appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName
                }.getOrNull() ?: "unknown"
                val report = buildString {
                    appendLine("time: ${System.currentTimeMillis()}")
                    appendLine("device: ${Build.MANUFACTURER} ${Build.MODEL} (API ${Build.VERSION.SDK_INT})")
                    appendLine("app version: $version")
                    appendLine("thread: ${thread.name}")
                    appendLine(Log.getStackTraceString(throwable))
                }
                File(appContext.filesDir, FILE_NAME).writeText(report)
                Log.e(TAG, report)
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    /**
     * Shows the recorded crash report in a dialog when one exists.
     * Returns true when the dialog was shown and normal startup should be skipped.
     */
    fun showIfPresent(activity: Activity): Boolean {
        val file = File(activity.filesDir, FILE_NAME)
        if (!file.exists()) return false
        val report = runCatching { file.readText() }.getOrNull().orEmpty()
        if (report.isBlank()) {
            file.delete()
            return false
        }
        AlertDialog.Builder(activity)
            .setTitle(activity.getString(R.string.crash_title))
            .setMessage(activity.getString(R.string.crash_message) + "\n\n" + report.take(1800))
            .setPositiveButton(activity.getString(R.string.crash_copy)) { _, _ ->
                val clipboard = activity.getSystemService(ClipboardManager::class.java)
                clipboard?.setPrimaryClip(ClipData.newPlainText("Quillora crash report", report))
                Toast.makeText(activity, R.string.crash_copied, Toast.LENGTH_LONG).show()
            }
            .setNegativeButton(activity.getString(R.string.crash_restart)) { _, _ ->
                file.delete()
                activity.recreate()
            }
            .setCancelable(false)
            .show()
        return true
    }
}
