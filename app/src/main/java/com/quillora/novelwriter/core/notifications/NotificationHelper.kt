// File: app/src/main/java/com/quillora/novelwriter/core/notifications/NotificationHelper.kt
// Builds and posts all app notifications; checks POST_NOTIFICATIONS and fails silently when denied.

package com.quillora.novelwriter.core.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.quillora.novelwriter.MainActivity
import com.quillora.novelwriter.R

object NotificationHelper {

    private const val ID_WRITING_REMINDER = 1001
    private const val ID_STREAK_ALERT = 1002
    private const val ID_SPRINT_STARTED = 1003
    private const val ID_SPRINT_FINISHED = 1004

    fun showWritingReminder(context: Context) {
        post(
            context = context,
            id = ID_WRITING_REMINDER,
            channel = NotificationChannels.WRITING_REMINDER,
            title = context.getString(R.string.notification_writing_title),
            text = context.getString(R.string.notification_writing_text),
            deepLink = Uri.parse("quillora://today-goal"),
        )
    }

    fun showStreakAlert(context: Context) {
        post(
            context = context,
            id = ID_STREAK_ALERT,
            channel = NotificationChannels.STREAK_ALERT,
            title = context.getString(R.string.notification_streak_title),
            text = context.getString(R.string.notification_streak_text),
            deepLink = Uri.parse("quillora://today-goal"),
        )
    }

    fun showSprintStarted(context: Context, minutes: Long) {
        post(
            context = context,
            id = ID_SPRINT_STARTED,
            channel = NotificationChannels.WRITING_REMINDER,
            title = context.getString(R.string.notification_sprint_started_title),
            text = context.getString(R.string.notification_sprint_started_text, minutes),
            deepLink = Uri.parse("quillora://focus-mode"),
        )
    }

    fun showSprintFinished(context: Context) {
        post(
            context = context,
            id = ID_SPRINT_FINISHED,
            channel = NotificationChannels.WRITING_REMINDER,
            title = context.getString(R.string.notification_sprint_finished_title),
            text = context.getString(R.string.notification_sprint_finished_text),
            deepLink = Uri.parse("quillora://new-scene"),
        )
    }

    private fun post(
        context: Context,
        id: Int,
        channel: String,
        title: String,
        text: String,
        deepLink: Uri,
    ) {
        if (!canPostNotifications(context)) return

        val contentIntent = PendingIntent.getActivity(
            context,
            id,
            Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = deepLink
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification_quill)
            .setColor(ContextCompat.getColor(context, R.color.accent_amber))
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(id, notification)
    }

    private fun canPostNotifications(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
}
