package com.studytrack.app.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.studytrack.app.alarm.AlarmScheduler
import com.studytrack.app.data.local.StudyTrackDatabase
import com.studytrack.app.data.local.entity.ChapterEntity
import com.studytrack.app.data.local.entity.ExamEntity
import com.studytrack.app.data.local.entity.ReminderEntity
import com.studytrack.app.data.local.entity.StudySessionEntity
import com.studytrack.app.data.local.entity.SubjectEntity
import com.studytrack.app.data.local.model.ChapterStatus
import com.studytrack.app.data.local.model.RepeatInterval
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class BackupManager(
    private val context: Context,
    private val database: StudyTrackDatabase,
    private val alarmScheduler: AlarmScheduler
) {

    suspend fun exportToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val subjects = database.subjectDao().getAllSubjects()
            val chapters = database.chapterDao().getAllChapters()
            val reminders = database.reminderDao().getAllReminders()
            val sessions = database.studySessionDao().getAllSessions()
            val exams = database.examDao().getAllExams()

            val root = JSONObject().apply {
                put("version", BACKUP_VERSION)
                put("exportedAtMillis", System.currentTimeMillis())

                put("subjects", JSONArray().apply {
                    subjects.forEach { s ->
                        put(JSONObject().apply {
                            put("id", s.id)
                            put("name", s.name)
                            put("colorHex", s.colorHex)
                            put("createdAtMillis", s.createdAtMillis)
                        })
                    }
                })

                put("chapters", JSONArray().apply {
                    chapters.forEach { c ->
                        put(JSONObject().apply {
                            put("id", c.id)
                            put("subjectId", c.subjectId)
                            put("name", c.name)
                            put("status", c.status.name)
                            put("sortOrder", c.sortOrder)
                            put("createdAtMillis", c.createdAtMillis)
                        })
                    }
                })

                put("reminders", JSONArray().apply {
                    reminders.forEach { r ->
                        put(JSONObject().apply {
                            put("id", r.id)
                            put("subjectId", r.subjectId)
                            put("chapterId", r.chapterId)
                            put("scheduledAtMillis", r.scheduledAtMillis)
                            put("note", r.note)
                            put("repeatInterval", r.repeatInterval.name)
                            put("isEnabled", r.isEnabled)
                            put("isCompleted", r.isCompleted)
                            put("completedAtMillis", r.completedAtMillis ?: JSONObject.NULL)
                            put("lastNotifiedAtMillis", r.lastNotifiedAtMillis ?: JSONObject.NULL)
                            put("createdAtMillis", r.createdAtMillis)
                        })
                    }
                })

                put("studySessions", JSONArray().apply {
                    sessions.forEach { ss ->
                        put(JSONObject().apply {
                            put("id", ss.id)
                            put("subjectId", ss.subjectId ?: JSONObject.NULL)
                            put("chapterId", ss.chapterId ?: JSONObject.NULL)
                            put("subjectNameSnapshot", ss.subjectNameSnapshot)
                            put("chapterNameSnapshot", ss.chapterNameSnapshot ?: JSONObject.NULL)
                            put("startedAtMillis", ss.startedAtMillis)
                            put("endedAtMillis", ss.endedAtMillis)
                            put("durationMinutes", ss.durationMinutes)
                        })
                    }
                })

                put("exams", JSONArray().apply {
                    exams.forEach { e ->
                        put(JSONObject().apply {
                            put("id", e.id)
                            put("name", e.name)
                            put("examDateEpochDay", e.examDateEpochDay)
                            put("notes", e.notes)
                            put("alarmEnabled", e.alarmEnabled)
                            put("alarmHour", e.alarmHour)
                            put("alarmMinute", e.alarmMinute)
                            put("alarmDaysBefore", e.alarmDaysBefore)
                            put("createdAtMillis", e.createdAtMillis)
                        })
                    }
                })
            }

            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(root.toString(2).toByteArray(Charsets.UTF_8))
            } ?: error("Unable to open destination file")
        }
    }

    suspend fun restoreFromUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val jsonText = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Unable to read backup file")

            val root = JSONObject(jsonText)
            val version = root.optInt("version", 0)
            require(version >= 1) { "Unsupported backup format" }

            val subjects = parseSubjects(root.optJSONArray("subjects") ?: JSONArray())
            val chapters = parseChapters(root.optJSONArray("chapters") ?: JSONArray())
            val reminders = parseReminders(root.optJSONArray("reminders") ?: JSONArray())
            val sessions = parseSessions(root.optJSONArray("studySessions") ?: JSONArray())
            val exams = parseExams(root.optJSONArray("exams") ?: JSONArray())

            val existingReminders = database.reminderDao().getAllReminders()
            existingReminders.forEach { alarmScheduler.cancelReminder(it.id) }

            database.withTransaction {
                database.reminderDao().deleteAll()
                database.studySessionDao().deleteAll()
                database.chapterDao().deleteAll()
                database.subjectDao().deleteAll()
                database.examDao().deleteAll()

                database.subjectDao().insertAll(subjects)
                database.chapterDao().insertAll(chapters)
                database.reminderDao().insertAll(reminders)
                database.studySessionDao().insertAll(sessions)
                database.examDao().insertAll(exams)
            }

            val futureReminders = database.reminderDao().getFutureEnabledReminders(System.currentTimeMillis())
            alarmScheduler.scheduleAll(futureReminders)
        }
    }

    private fun parseSubjects(array: JSONArray): List<SubjectEntity> = buildList {
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            add(
                SubjectEntity(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    colorHex = o.optLong("colorHex", 0xFF1565C0L),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            )
        }
    }

    private fun parseChapters(array: JSONArray): List<ChapterEntity> = buildList {
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            val status = runCatching {
                ChapterStatus.valueOf(o.optString("status", ChapterStatus.NOT_STARTED.name))
            }.getOrDefault(ChapterStatus.NOT_STARTED)
            add(
                ChapterEntity(
                    id = o.getLong("id"),
                    subjectId = o.getLong("subjectId"),
                    name = o.getString("name"),
                    status = status,
                    sortOrder = o.optInt("sortOrder", i),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            )
        }
    }

    private fun parseReminders(array: JSONArray): List<ReminderEntity> = buildList {
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            val repeat = runCatching {
                RepeatInterval.valueOf(o.optString("repeatInterval", RepeatInterval.ONCE.name))
            }.getOrDefault(RepeatInterval.ONCE)
            add(
                ReminderEntity(
                    id = o.getLong("id"),
                    subjectId = o.getLong("subjectId"),
                    chapterId = o.getLong("chapterId"),
                    scheduledAtMillis = o.getLong("scheduledAtMillis"),
                    note = o.optString("note", ""),
                    repeatInterval = repeat,
                    isEnabled = o.optBoolean("isEnabled", true),
                    isCompleted = o.optBoolean("isCompleted", false),
                    completedAtMillis = if (o.isNull("completedAtMillis")) null else o.getLong("completedAtMillis"),
                    lastNotifiedAtMillis = if (o.isNull("lastNotifiedAtMillis")) null else o.getLong("lastNotifiedAtMillis"),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            )
        }
    }

    private fun parseSessions(array: JSONArray): List<StudySessionEntity> = buildList {
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            add(
                StudySessionEntity(
                    id = o.getLong("id"),
                    subjectId = if (o.isNull("subjectId")) null else o.getLong("subjectId"),
                    chapterId = if (o.isNull("chapterId")) null else o.getLong("chapterId"),
                    subjectNameSnapshot = o.getString("subjectNameSnapshot"),
                    chapterNameSnapshot = if (o.isNull("chapterNameSnapshot")) null else o.getString("chapterNameSnapshot"),
                    startedAtMillis = o.getLong("startedAtMillis"),
                    endedAtMillis = o.getLong("endedAtMillis"),
                    durationMinutes = o.getInt("durationMinutes")
                )
            )
        }
    }

    private fun parseExams(array: JSONArray): List<ExamEntity> = buildList {
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            add(
                ExamEntity(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    examDateEpochDay = o.getLong("examDateEpochDay"),
                    notes = o.optString("notes", ""),
                    alarmEnabled = o.optBoolean("alarmEnabled", false),
                    alarmHour = o.optInt("alarmHour", 8),
                    alarmMinute = o.optInt("alarmMinute", 0),
                    alarmDaysBefore = o.optInt("alarmDaysBefore", 0),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                )
            )
        }
    }

    companion object {
        private const val BACKUP_VERSION = 2
    }
}
