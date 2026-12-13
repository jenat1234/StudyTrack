package com.studytrack.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.studytrack.app.R
import com.studytrack.app.data.local.StudyTrackDatabase
import com.studytrack.app.data.local.model.RepeatInterval
import com.studytrack.app.util.DateTimeUtils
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

                val subjectName = details.subject?.name ?: context.getString(R.string.app_name)
                val chapterName = details.chapter?.name ?: ""

                db.reminderDao().markNotified(reminderId, System.currentTimeMillis())

                NotificationHelper.showStudyReminderNotification(
                    context = context,
                    reminderId = reminderId,
                    subjectName = subjectName,
                    chapterName = chapterName,
                    note = reminder.note
                )

                // If repeating (Daily or Weekly), schedule the next occurrence automatically
                if (reminder.repeatInterval != RepeatInterval.ONCE) {
                    val currentLocal = DateTimeUtils.epochMillisToLocalDateTime(reminder.scheduledAtMillis)
                    val nextLocal = when (reminder.repeatInterval) {
                        RepeatInterval.DAILY -> currentLocal.plusDays(1)
                        RepeatInterval.WEEKLY -> currentLocal.plusWeeks(1)
                        RepeatInterval.ONCE -> currentLocal
                    }
                    val nextMillis = nextLocal.atZone(DateTimeUtils.localZone()).toInstant().toEpochMilli()
                    val nextReminder = reminder.copy(
                        scheduledAtMillis = nextMillis,
                        lastNotifiedAtMillis = null
                    )
                    db.reminderDao().update(nextReminder)
                    AlarmScheduler(context).scheduleReminder(nextReminder)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
