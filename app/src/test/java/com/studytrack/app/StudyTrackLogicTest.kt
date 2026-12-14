package com.studytrack.app

import com.studytrack.app.data.curriculum.HscScienceCurriculum
import com.studytrack.app.data.curriculum.HscScienceCurriculum.matchesSubjectName
import com.studytrack.app.data.local.entity.ChapterEntity
import com.studytrack.app.data.local.entity.SubjectEntity
import com.studytrack.app.data.local.model.ChapterStatus
import com.studytrack.app.data.local.model.SubjectWithChapters
import com.studytrack.app.util.DateTimeUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class StudyTrackLogicTest {

    @Test
    fun subjectProgressCalculation_isAccurate() {
        val subject = SubjectEntity(id = 1L, name = "Physics")
        val chapters = listOf(
            ChapterEntity(id = 1L, subjectId = 1L, name = "Vectors", status = ChapterStatus.COMPLETED, sortOrder = 0),
            ChapterEntity(id = 2L, subjectId = 1L, name = "Kinematics", status = ChapterStatus.IN_PROGRESS, sortOrder = 1),
            ChapterEntity(id = 3L, subjectId = 1L, name = "Dynamics", status = ChapterStatus.NOT_STARTED, sortOrder = 2),
            ChapterEntity(id = 4L, subjectId = 1L, name = "Work & Energy", status = ChapterStatus.COMPLETED, sortOrder = 3)
        )
        val model = SubjectWithChapters(subject = subject, chapters = chapters)

        assertEquals(4, model.totalCount)
        assertEquals(2, model.completedCount)
        assertEquals(1, model.inProgressCount)
        assertEquals(2, model.remainingCount)
        assertEquals(50, model.progressPercent)
        assertEquals(0.5f, model.progressFraction, 0.001f)
    }

    @Test
    fun examCountdown_calculatesRemainingDaysCorrectly() {
        val today = LocalDate.of(2026, 12, 13)
        val examInFiveDays = LocalDate.of(2026, 12, 18).toEpochDay()
        val examToday = today.toEpochDay()
        val pastExam = LocalDate.of(2026, 12, 10).toEpochDay()

        assertEquals(5L, DateTimeUtils.daysUntilExam(examInFiveDays, today))
        assertEquals(0L, DateTimeUtils.daysUntilExam(examToday, today))
        assertEquals(-3L, DateTimeUtils.daysUntilExam(pastExam, today))
    }

    @Test
    fun chapterStatus_cyclesInOrder() {
        assertEquals(ChapterStatus.IN_PROGRESS, ChapterStatus.NOT_STARTED.next())
        assertEquals(ChapterStatus.COMPLETED, ChapterStatus.IN_PROGRESS.next())
        assertEquals(ChapterStatus.NOT_STARTED, ChapterStatus.COMPLETED.next())
    }

    @Test
    fun combineAndSplitDateTime_roundTripsInLocalTimezone() {
        val date = LocalDate.of(2026, 12, 20)
        val time = LocalTime.of(18, 30)
        val millis = DateTimeUtils.combineDateAndTimeToMillis(date, time)
        val roundTrip = DateTimeUtils.epochMillisToLocalDateTime(millis)

        assertEquals(date, roundTrip.toLocalDate())
        assertEquals(time, roundTrip.toLocalTime())
    }

    @Test
    fun hscScienceCurriculum_containsAllSubjectsAndChapters() {
        val subjects = HscScienceCurriculum.subjects
        assertEquals(9, subjects.size)
        assertTrue(subjects.all { it.chapters.isNotEmpty() })

        val higherMath = subjects.first { it.name == "Higher Mathematics" }
        assertTrue(higherMath.matchesSubjectName("higher mathematics"))
        assertTrue(higherMath.matchesSubjectName("Higher Math"))

        val ict = subjects.first { it.name == "ICT" }
        assertTrue(ict.matchesSubjectName("ict"))
        assertTrue(ict.matchesSubjectName("Information and Communication Technology"))
    }
}
