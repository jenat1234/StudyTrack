package com.studytrack.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.studytrack.app.data.local.StudyTrackDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.abs

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(AlarmScheduler.EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = StudyTrackDatabase.getInstance(context)
                val details = db.reminderDao().getReminderWithDetails(reminderId) ?: return@launch
                val reminder = details.reminder

                if (!reminder.isEnabled || reminder.isCompleted) {
                    return@launch
                }

                // Prevent duplicate notifications for the same scheduled occurrence
                val lastNotified = reminder.lastNotifiedAtMillis
                if (lastNotified != null && abs(lastNotified - reminder.scheduledAtMillis) < 60_000L) {
                    return@launch
                }

                val subjectName = details.subject?.name ?: context.getString(com.studytrack.app.R.string.app_name)
                val chapterName = details.chapter?.name ?: ""

                db.reminderDao().markNotified(reminderId, System.currentTimeMillis())

                NotificationHelper.showStudyReminderNotification(
                    context = context,
                    reminderId = reminderId,
                    subjectName = subjectName,
                    chapterName = chapterName,
                    note = reminder.note
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
