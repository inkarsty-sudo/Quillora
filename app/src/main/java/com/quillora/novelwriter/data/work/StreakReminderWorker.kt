// File: app/src/main/java/com/quillora/novelwriter/data/work/StreakReminderWorker.kt
// Posts a streak alert when no writing has been logged today; scheduled from settings (Phase 7).

package com.quillora.novelwriter.data.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.quillora.novelwriter.core.notifications.NotificationHelper
import com.quillora.novelwriter.data.preferences.UserPreferenceKeys
import com.quillora.novelwriter.data.preferences.userDataStore
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class StreakReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val lastWritingDate = applicationContext.userDataStore.data
            .first()[UserPreferenceKeys.LAST_WRITING_DATE]
        val today = LocalDate.now().toString()
        if (lastWritingDate != today) {
            NotificationHelper.showStreakAlert(applicationContext)
        }
        return Result.success()
    }

    companion object {
        const val UNIQUE_WORK_NAME = "quillora_streak_reminder"
    }
}
