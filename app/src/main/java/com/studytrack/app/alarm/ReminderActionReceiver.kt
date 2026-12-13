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
        if (intent.action != ACTION_MARK_DONE) return
        val reminderId = intent.getLongExtra(AlarmScheduler.EXTRA_REMINDER_ID, -1L)
        if (reminderId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = StudyTrackDatabase.getInstance(context)
                db.reminderDao().setCompleted(
                    reminderId = reminderId,
                    completed = true,
                    completedAtMillis = System.currentTimeMillis()
                )
                AlarmScheduler(context).cancelReminder(reminderId)
                NotificationHelper.cancelNotification(context, reminderId)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_MARK_DONE = "com.studytrack.app.ACTION_MARK_DONE"
    }
}
