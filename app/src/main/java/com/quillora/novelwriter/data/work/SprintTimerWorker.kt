// File: app/src/main/java/com/quillora/novelwriter/data/work/SprintTimerWorker.kt
// Fires the "sprint complete" notification after the configured sprint duration.

package com.quillora.novelwriter.data.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.quillora.novelwriter.core.notifications.NotificationHelper
import java.util.concurrent.TimeUnit

class SprintTimerWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        NotificationHelper.showSprintFinished(applicationContext)
        return Result.success()
    }

    companion object {
        const val UNIQUE_WORK_NAME = "quillora_sprint_timer"
        const val KEY_DURATION_MINUTES = "duration_minutes"
        private const val DEFAULT_DURATION_MINUTES = 25L

        fun enqueue(context: Context, durationMinutes: Long = DEFAULT_DURATION_MINUTES) {
            val request = OneTimeWorkRequestBuilder<SprintTimerWorker>()
                .setInitialDelay(durationMinutes, TimeUnit.MINUTES)
                .setInputData(workDataOf(KEY_DURATION_MINUTES to durationMinutes))
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork(UNIQUE_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
        }
    }
}
