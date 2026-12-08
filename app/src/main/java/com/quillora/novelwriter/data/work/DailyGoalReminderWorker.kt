// File: app/src/main/java/com/quillora/novelwriter/data/work/DailyGoalReminderWorker.kt
// Posts the daily writing-goal reminder notification; scheduled from notification settings (Phase 7).

package com.quillora.novelwriter.data.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.quillora.novelwriter.core.notifications.NotificationHelper

class DailyGoalReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        NotificationHelper.showWritingReminder(applicationContext)
        return Result.success()
    }

    companion object {
        const val UNIQUE_WORK_NAME = "quillora_daily_goal_reminder"
    }
}
