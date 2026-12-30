package com.studytrack.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.studytrack.app.data.local.entity.ExamEntity
import com.studytrack.app.data.local.entity.ReminderEntity
import java.time.LocalDate
import java.time.ZoneId

class AlarmScheduler(private val context: Context) {

    private val alarmManager: AlarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleReminder(reminder: ReminderEntity) {
        if (!reminder.isEnabled || reminder.isCompleted) {
            cancelReminder(reminder.id)
            return
        }
        val now = System.currentTimeMillis()
        if (reminder.scheduledAtMillis <= now) {
            return
        }
        scheduleAtMillis(reminder.id, reminder.scheduledAtMillis)
    }

    fun scheduleAtMillis(reminderId: Long, triggerAtMillis: Long) {
        val pendingIntent = buildPendingIntent(reminderId)
        setExactOrFallback(triggerAtMillis, pendingIntent)
    }

    fun cancelReminder(reminderId: Long) {
        val pendingIntent = buildPendingIntent(reminderId)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun scheduleAll(reminders: List<ReminderEntity>) {
        val now = System.currentTimeMillis()
        reminders.forEach { reminder ->
            if (reminder.isEnabled && !reminder.isCompleted && reminder.scheduledAtMillis > now) {
                scheduleReminder(reminder)
            } else {
                cancelReminder(reminder.id)
            }
        }
    }

    fun scheduleExamAlarm(exam: ExamEntity) {
        if (!exam.alarmEnabled) {
            cancelExamAlarm(exam.id)
            return
        }
        val triggerAtMillis = computeExamAlarmTriggerMillis(exam)
        val now = System.currentTimeMillis()
        if (triggerAtMillis <= now) {
            cancelExamAlarm(exam.id)
            return
        }
        val pendingIntent = buildExamPendingIntent(exam.id)
        setExactOrFallback(triggerAtMillis, pendingIntent)
    }

    fun cancelExamAlarm(examId: Long) {
        val pendingIntent = buildExamPendingIntent(examId)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun scheduleAllExamAlarms(exams: List<ExamEntity>) {
        val now = System.currentTimeMillis()
        exams.forEach { exam ->
            if (exam.alarmEnabled && computeExamAlarmTriggerMillis(exam) > now) {
                scheduleExamAlarm(exam)
            } else {
                cancelExamAlarm(exam.id)
            }
        }
    }

    private fun setExactOrFallback(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        try {
            if (canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun buildPendingIntent(reminderId: Long): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminderId)
        }
        val requestCode = (reminderId and 0x7FFFFFFFL).toInt()
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildExamPendingIntent(examId: Long): PendingIntent {
        val intent = Intent(context, ExamAlarmReceiver::class.java).apply {
            putExtra(EXTRA_EXAM_ID, examId)
        }
        val requestCode = EXAM_REQUEST_CODE_OFFSET + (examId and 0x3FFFFFL).toInt()
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_EXAM_ID = "extra_exam_id"
        private const val EXAM_REQUEST_CODE_OFFSET = 500_000

        fun computeExamAlarmTriggerMillis(exam: ExamEntity): Long {
            val examDate = LocalDate.ofEpochDay(exam.examDateEpochDay)
            val alarmDate = examDate.minusDays(exam.alarmDaysBefore.coerceAtLeast(0).toLong())
            return alarmDate
                .atTime(exam.alarmHour.coerceIn(0, 23), exam.alarmMinute.coerceIn(0, 59))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }
    }
}
