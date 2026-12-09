// File: app/src/main/java/com/quillora/novelwriter/QuilloraApp.kt
// Application entry point: notification channels, internal folders, dynamic shortcuts.

package com.quillora.novelwriter

import android.app.Application
import android.util.Log
import com.quillora.novelwriter.core.crash.CrashReporter
import com.quillora.novelwriter.core.files.QuilloraStorage
import com.quillora.novelwriter.core.notifications.NotificationChannels
import com.quillora.novelwriter.core.shortcuts.AppShortcuts
import com.quillora.novelwriter.data.work.AutoBackupWorker
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QuilloraApp : Application() {

    override fun onCreate() {
        super.onCreate()
        CrashReporter.install(this)
        runCatching { NotificationChannels.create(this) }
            .onFailure { Log.e("QuilloraApp", "NotificationChannels failed", it) }
        runCatching { QuilloraStorage.createFolders(this) }
            .onFailure { Log.e("QuilloraApp", "Storage setup failed", it) }
        runCatching { AppShortcuts.publish(this) }
            .onFailure { Log.e("QuilloraApp", "Shortcuts publish failed", it) }
        runCatching { AutoBackupWorker.schedule(this) }
            .onFailure { Log.e("QuilloraApp", "WorkManager schedule failed", it) }
    }
}
