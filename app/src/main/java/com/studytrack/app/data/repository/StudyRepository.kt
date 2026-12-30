package com.studytrack.app.data.repository

import androidx.room.withTransaction
import com.studytrack.app.alarm.AlarmScheduler
import com.studytrack.app.data.curriculum.HscScienceCurriculum
import com.studytrack.app.data.curriculum.HscScienceCurriculum.matchesSubjectName
import com.studytrack.app.data.local.StudyTrackDatabase
import com.studytrack.app.data.local.entity.ChapterEntity
import com.studytrack.app.data.local.entity.ExamEntity
import com.studytrack.app.data.local.entity.ReminderEntity
import com.studytrack.app.data.local.entity.StudySessionEntity
import com.studytrack.app.data.local.entity.SubjectEntity
import com.studytrack.app.data.local.model.ChapterStatus
import com.studytrack.app.data.local.model.ReminderWithDetails
import com.studytrack.app.data.local.model.RepeatInterval
import com.studytrack.app.data.local.model.SubjectWithChapters
import kotlinx.coroutines.flow.Flow

data class SeedResult(
    val addedSubjects: Int,
    val addedChapters: Int
)

class StudyRepository(
    private val database: StudyTrackDatabase,
    private val alarmScheduler: AlarmScheduler
) {
    private val subjectDao = database.subjectDao()
    private val chapterDao = database.chapterDao()
    private val reminderDao = database.reminderDao()
    private val sessionDao = database.studySessionDao()
    private val examDao = database.examDao()

    // Subjects
    fun observeSubjectsWithChapters(): Flow<List<SubjectWithChapters>> =
        subjectDao.observeSubjectsWithChapters()

    fun observeSubjectWithChapters(subjectId: Long): Flow<SubjectWithChapters?> =
        subjectDao.observeSubjectWithChapters(subjectId)

    suspend fun addSubject(name: String, colorHex: Long): Long {
        return subjectDao.insert(SubjectEntity(name = name.trim(), colorHex = colorHex))
    }

    suspend fun updateSubject(subject: SubjectEntity) {
        subjectDao.update(subject.copy(name = subject.name.trim()))
    }

    suspend fun deleteSubject(subject: SubjectEntity) {
        val allReminders = reminderDao.getAllReminders().filter { it.subjectId == subject.id }
        allReminders.forEach { alarmScheduler.cancelReminder(it.id) }
        subjectDao.delete(subject)
    }

    suspend fun addStarterSubjects() {
        seedHscScienceCurriculum()
    }

    suspend fun seedHscScienceCurriculum(): SeedResult {
        var addedSubjects = 0
        var addedChapters = 0

        database.withTransaction {
            val existingSubjects = subjectDao.getAllSubjects()

            HscScienceCurriculum.subjects.forEach { spec ->
                val matched = existingSubjects.firstOrNull { spec.matchesSubjectName(it.name) }
                val subjectId = if (matched != null) {
                    matched.id
                } else {
                    addedSubjects++
                    subjectDao.insert(SubjectEntity(name = spec.name, colorHex = spec.colorHex))
                }

                val existingChapters = chapterDao.getChaptersForSubject(subjectId)
                val existingChapterNames = existingChapters
                    .map { it.name.trim().lowercase() }
                    .toSet()

                var nextOrder = chapterDao.getNextSortOrder(subjectId)
                val chaptersToInsert = spec.chapters
                    .filter { chapterName ->
                        chapterName.trim().lowercase() !in existingChapterNames
                    }
                    .map { chapterName ->
                        ChapterEntity(
                            subjectId = subjectId,
                            name = chapterName,
                            status = ChapterStatus.NOT_STARTED,
                            sortOrder = nextOrder++
                        )
                    }

                if (chaptersToInsert.isNotEmpty()) {
                    chapterDao.insertAll(chaptersToInsert)
                    addedChapters += chaptersToInsert.size
                }
            }
        }

        return SeedResult(addedSubjects = addedSubjects, addedChapters = addedChapters)
    }

    // Chapters
    fun observeChaptersForSubject(subjectId: Long): Flow<List<ChapterEntity>> =
        chapterDao.observeChaptersForSubject(subjectId)

    suspend fun addChapter(subjectId: Long, name: String): Long {
        val nextOrder = chapterDao.getNextSortOrder(subjectId)
        return chapterDao.insert(
            ChapterEntity(
                subjectId = subjectId,
                name = name.trim(),
                status = ChapterStatus.NOT_STARTED,
                sortOrder = nextOrder
            )
        )
    }

    suspend fun updateChapter(chapter: ChapterEntity) {
        chapterDao.update(chapter.copy(name = chapter.name.trim()))
    }

    suspend fun updateChapterStatus(chapterId: Long, status: ChapterStatus) {
        chapterDao.updateStatus(chapterId, status)
    }

    suspend fun deleteChapter(chapter: ChapterEntity) {
        val chapterReminders = reminderDao.getAllReminders().filter { it.chapterId == chapter.id }
        chapterReminders.forEach { alarmScheduler.cancelReminder(it.id) }
        chapterDao.delete(chapter)
    }

    suspend fun moveChapter(chapters: List<ChapterEntity>, fromIndex: Int, toIndex: Int) {
        if (fromIndex !in chapters.indices || toIndex !in chapters.indices || fromIndex == toIndex) return
        val mutable = chapters.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        val reordered = mutable.mapIndexed { index, chapter ->
            chapter.copy(sortOrder = index)
        }
        chapterDao.updateAll(reordered)
    }

    // Reminders & Routine
    fun observeAllRemindersWithDetails(): Flow<List<ReminderWithDetails>> =
        reminderDao.observeAllRemindersWithDetails()

    suspend fun addReminder(
        subjectId: Long,
        chapterId: Long,
        scheduledAtMillis: Long,
        note: String,
        repeatInterval: RepeatInterval = RepeatInterval.ONCE
    ): Long {
        val entity = ReminderEntity(
            subjectId = subjectId,
            chapterId = chapterId,
            scheduledAtMillis = scheduledAtMillis,
            note = note.trim(),
            repeatInterval = repeatInterval,
            isEnabled = true,
            isCompleted = false
        )
        val id = reminderDao.insert(entity)
        alarmScheduler.scheduleReminder(entity.copy(id = id))
        return id
    }

    suspend fun updateReminder(reminder: ReminderEntity) {
        val updated = reminder.copy(
            note = reminder.note.trim(),
            lastNotifiedAtMillis = null
        )
        reminderDao.update(updated)
        if (updated.isEnabled && !updated.isCompleted) {
            alarmScheduler.scheduleReminder(updated)
        } else {
            alarmScheduler.cancelReminder(updated.id)
        }
    }

    suspend fun toggleReminderEnabled(reminder: ReminderEntity, enabled: Boolean) {
        reminderDao.setEnabled(reminder.id, enabled)
        if (enabled && !reminder.isCompleted) {
            alarmScheduler.scheduleReminder(reminder.copy(isEnabled = true))
        } else {
            alarmScheduler.cancelReminder(reminder.id)
        }
    }

    suspend fun markReminderCompleted(reminder: ReminderEntity, completed: Boolean) {
        val completedAt = if (completed) System.currentTimeMillis() else null
        reminderDao.setCompleted(reminder.id, completed, completedAt)
        if (completed) {
            alarmScheduler.cancelReminder(reminder.id)
        } else if (reminder.isEnabled) {
            alarmScheduler.scheduleReminder(reminder.copy(isCompleted = false))
        }
    }

    suspend fun deleteReminder(reminder: ReminderEntity) {
        alarmScheduler.cancelReminder(reminder.id)
        reminderDao.delete(reminder)
    }

    suspend fun reconcileAlarms() {
        val future = reminderDao.getFutureEnabledReminders(System.currentTimeMillis())
        alarmScheduler.scheduleAll(future)
        val exams = examDao.getAllExams()
        alarmScheduler.scheduleAllExamAlarms(exams)
    }

    // Study Sessions (Actual Study Time)
    fun observeAllSessions(): Flow<List<StudySessionEntity>> = sessionDao.observeAllSessions()

    suspend fun recordStudySession(
        subjectId: Long?,
        chapterId: Long?,
        subjectNameSnapshot: String,
        chapterNameSnapshot: String?,
        startedAtMillis: Long,
        endedAtMillis: Long,
        durationMinutes: Int
    ): Long {
        return sessionDao.insert(
            StudySessionEntity(
                subjectId = subjectId,
                chapterId = chapterId,
                subjectNameSnapshot = subjectNameSnapshot,
                chapterNameSnapshot = chapterNameSnapshot,
                startedAtMillis = startedAtMillis,
                endedAtMillis = endedAtMillis,
                durationMinutes = durationMinutes.coerceAtLeast(1)
            )
        )
    }

    suspend fun deleteStudySession(session: StudySessionEntity) {
        sessionDao.delete(session)
    }

    // Exams
    fun observeAllExams(): Flow<List<ExamEntity>> = examDao.observeAllExams()

    suspend fun addExam(
        name: String,
        examDateEpochDay: Long,
        notes: String,
        alarmEnabled: Boolean = false,
        alarmHour: Int = 8,
        alarmMinute: Int = 0,
        alarmDaysBefore: Int = 0
    ): Long {
        val entity = ExamEntity(
            name = name.trim(),
            examDateEpochDay = examDateEpochDay,
            notes = notes.trim(),
            alarmEnabled = alarmEnabled,
            alarmHour = alarmHour,
            alarmMinute = alarmMinute,
            alarmDaysBefore = alarmDaysBefore
        )
        val id = examDao.insert(entity)
        alarmScheduler.scheduleExamAlarm(entity.copy(id = id))
        return id
    }

    suspend fun updateExam(exam: ExamEntity) {
        val updated = exam.copy(name = exam.name.trim(), notes = exam.notes.trim())
        examDao.update(updated)
        alarmScheduler.scheduleExamAlarm(updated)
    }

    suspend fun deleteExam(exam: ExamEntity) {
        alarmScheduler.cancelExamAlarm(exam.id)
        examDao.delete(exam)
    }

    suspend fun runInTransaction(block: suspend () -> Unit) {
        database.withTransaction { block() }
    }
}
