// File: app/src/main/java/com/quillora/novelwriter/QuilloraApp.kt
// Application entry point: notification channels, internal folders, dynamic shortcuts.

package com.quillora.novelwriter

import android.app.Application
import com.quillora.novelwriter.core.files.QuilloraStorage
import com.quillora.novelwriter.core.notifications.NotificationChannels
import com.quillora.novelwriter.core.shortcuts.AppShortcuts
import com.quillora.novelwriter.data.work.AutoBackupWorker
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QuilloraApp : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.create(this)
        QuilloraStorage.createFolders(this)
        AppShortcuts.publish(this)
        AutoBackupWorker.schedule(this)
    }
}
