package com.studytrack.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.studytrack.app.alarm.AlarmScheduler
import com.studytrack.app.data.local.StudyTrackDatabase
import java.util.concurrent.TimeUnit

class ReminderReconcileWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val db = StudyTrackDatabase.getInstance(applicationContext)
            val futureReminders = db.reminderDao().getFutureEnabledReminders(System.currentTimeMillis())
            AlarmScheduler(applicationContext).scheduleAll(futureReminders)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "studytrack_reminder_reconcile"

        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReminderReconcileWorker>(
                6, TimeUnit.HOURS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
