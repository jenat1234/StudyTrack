package com.studytrack.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.studytrack.app.data.local.StudyTrackDatabase
import com.studytrack.app.util.DateTimeUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class ExamAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val examId = intent.getLongExtra(AlarmScheduler.EXTRA_EXAM_ID, -1L)
        if (examId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = StudyTrackDatabase.getInstance(context)
                val exam = db.examDao().getExamById(examId) ?: return@launch
                if (!exam.alarmEnabled) return@launch

                val examDateText = DateTimeUtils.formatMediumDate(LocalDate.ofEpochDay(exam.examDateEpochDay))
                NotificationHelper.showExamAlarmNotification(
                    context = context,
                    examId = exam.id,
                    examName = exam.name,
                    examDateText = examDateText,
                    daysBefore = exam.alarmDaysBefore,
                    notes = exam.notes
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
