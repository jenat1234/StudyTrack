package com.studytrack.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.studytrack.app.data.local.StudyTrackDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(AlarmScheduler.EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = StudyTrackDatabase.getInstance(context)
                when (intent.action) {
                    ACTION_MARK_DONE -> {
                        db.reminderDao().setCompleted(
                            reminderId = reminderId,
                            completed = true,
                            completedAtMillis = System.currentTimeMillis()
                        )
                        AlarmScheduler(context).cancelReminder(reminderId)
                        NotificationHelper.cancelNotification(context, reminderId)
                    }
                    ACTION_SNOOZE -> {
                        val snoozeAt = System.currentTimeMillis() + 10 * 60_000L
                        val existing = db.reminderDao().getReminderById(reminderId)
                        if (existing != null) {
                            db.reminderDao().update(
                                existing.copy(
                                    scheduledAtMillis = snoozeAt,
                                    lastNotifiedAtMillis = null
                                )
                            )
                        }
                        AlarmScheduler(context).scheduleAtMillis(reminderId, snoozeAt)
                        NotificationHelper.cancelNotification(context, reminderId)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_DONE = "com.studytrack.app.ACTION_MARK_DONE"
        const val ACTION_SNOOZE = "com.studytrack.app.ACTION_SNOOZE"
    }
}
