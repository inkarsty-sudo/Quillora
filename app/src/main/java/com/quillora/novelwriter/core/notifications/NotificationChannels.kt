// File: app/src/main/java/com/quillora/novelwriter/core/notifications/NotificationChannels.kt
// Creates the three mandatory notification channels once at app start.

package com.quillora.novelwriter.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.quillora.novelwriter.R

object NotificationChannels {

    const val WRITING_REMINDER = "writing_reminder"
    const val STREAK_ALERT = "streak_alert"
    const val BACKUP_SYNC = "backup_sync"

    fun create(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val writingReminder = NotificationChannel(
            WRITING_REMINDER,
            context.getString(R.string.channel_writing_reminder_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.channel_writing_reminder_desc)
        }

        val streakAlert = NotificationChannel(
            STREAK_ALERT,
            context.getString(R.string.channel_streak_alert_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.channel_streak_alert_desc)
        }

        val backupSync = NotificationChannel(
            BACKUP_SYNC,
            context.getString(R.string.channel_backup_sync_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = context.getString(R.string.channel_backup_sync_desc)
        }

        manager.createNotificationChannel(writingReminder)
        manager.createNotificationChannel(streakAlert)
        manager.createNotificationChannel(backupSync)
    }
}
