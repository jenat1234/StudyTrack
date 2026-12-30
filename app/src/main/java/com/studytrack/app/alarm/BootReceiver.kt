package com.studytrack.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.studytrack.app.data.local.StudyTrackDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in SUPPORTED_ACTIONS) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = StudyTrackDatabase.getInstance(context)
                val scheduler = AlarmScheduler(context)
                val futureReminders = db.reminderDao().getFutureEnabledReminders(System.currentTimeMillis())
                scheduler.scheduleAll(futureReminders)
                val allExams = db.examDao().getAllExams()
                scheduler.scheduleAllExamAlarms(allExams)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED
        )
    }
}
