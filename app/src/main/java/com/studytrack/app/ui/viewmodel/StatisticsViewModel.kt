package com.studytrack.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.data.local.entity.StudySessionEntity
import com.studytrack.app.data.local.model.SubjectWithChapters
import com.studytrack.app.data.repository.StudyRepository
import com.studytrack.app.util.DateTimeUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class StatsPeriod {
    DAILY, WEEKLY, MONTHLY
}

data class DailyStudyBar(
    val date: LocalDate,
    val minutes: Int,
    val completedTasks: Int
)

data class TimerState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isPomodoroMode: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val pomodoroTargetSeconds: Long = 25 * 60L,
    val startedAtMillis: Long? = null,
    val selectedSubjectId: Long? = null,
    val selectedChapterId: Long? = null
) {
    val displaySeconds: Long
        get() = if (isPomodoroMode) {
            (pomodoroTargetSeconds - elapsedSeconds).coerceAtLeast(0L)
        } else {
            elapsedSeconds
        }
}

data class StatisticsUiState(
    val period: StatsPeriod = StatsPeriod.DAILY,
    val actualStudyMinutes: Int = 0,
    val completedTasksCount: Int = 0,
    val sessionsCount: Int = 0,
    val last7DaysBars: List<DailyStudyBar> = emptyList(),
    val subjects: List<SubjectWithChapters> = emptyList(),
    val recentSessions: List<StudySessionEntity> = emptyList(),
    val timer: TimerState = TimerState()
)

class StatisticsViewModel(
    private val repository: StudyRepository
) : ViewModel() {

    private val _period = MutableStateFlow(StatsPeriod.DAILY)
    private val _timer = MutableStateFlow(TimerState())
    private var timerJob: Job? = null

    val uiState: StateFlow<StatisticsUiState> = combine(
        repository.observeAllSessions(),
        repository.observeAllRemindersWithDetails(),
        repository.observeSubjectsWithChapters(),
        _period,
        _timer
    ) { sessions, reminders, subjects, period, timer ->
        val today = DateTimeUtils.today()
        val startDate = when (period) {
            StatsPeriod.DAILY -> today
            StatsPeriod.WEEKLY -> today.minusDays(6)
            StatsPeriod.MONTHLY -> today.minusDays(29)
        }

        val filteredSessions = sessions.filter { s ->
            val date = DateTimeUtils.epochMillisToLocalDate(s.startedAtMillis)
            !date.isBefore(startDate) && !date.isAfter(today)
        }

        val filteredCompletedTasks = reminders.count { r ->
            if (!r.reminder.isCompleted) return@count false
            val completedMillis = r.reminder.completedAtMillis ?: r.reminder.scheduledAtMillis
            val date = DateTimeUtils.epochMillisToLocalDate(completedMillis)
            !date.isBefore(startDate) && !date.isAfter(today)
        }

        val bars = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val dayMinutes = sessions
                .filter { DateTimeUtils.epochMillisToLocalDate(it.startedAtMillis) == date }
                .sumOf { it.durationMinutes }
            val dayTasks = reminders.count { r ->
                r.reminder.isCompleted &&
                    DateTimeUtils.epochMillisToLocalDate(
                        r.reminder.completedAtMillis ?: r.reminder.scheduledAtMillis
                    ) == date
            }
            DailyStudyBar(date = date, minutes = dayMinutes, completedTasks = dayTasks)
        }

        val resolvedTimer = if (timer.selectedSubjectId == null && subjects.isNotEmpty()) {
            timer.copy(selectedSubjectId = subjects.first().subject.id)
        } else {
            timer
        }

        StatisticsUiState(
            period = period,
            actualStudyMinutes = filteredSessions.sumOf { it.durationMinutes },
            completedTasksCount = filteredCompletedTasks,
            sessionsCount = filteredSessions.size,
            last7DaysBars = bars,
            subjects = subjects,
            recentSessions = sessions.take(15),
            timer = resolvedTimer
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState()
    )

    fun setPeriod(period: StatsPeriod) {
        _period.value = period
    }

    fun setPomodoroMode(enabled: Boolean) {
        if (_timer.value.isRunning || _timer.value.isPaused) return
        _timer.value = _timer.value.copy(isPomodoroMode = enabled, elapsedSeconds = 0L)
    }

    fun selectTimerSubject(subjectId: Long?) {
        _timer.value = _timer.value.copy(selectedSubjectId = subjectId, selectedChapterId = null)
    }

    fun selectTimerChapter(chapterId: Long?) {
        _timer.value = _timer.value.copy(selectedChapterId = chapterId)
    }

    fun startTimer() {
        if (_timer.value.isRunning) return
        val now = System.currentTimeMillis()
        _timer.value = _timer.value.copy(
            isRunning = true,
            isPaused = false,
            startedAtMillis = _timer.value.startedAtMillis ?: now
        )
        startTicker()
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _timer.value = _timer.value.copy(isRunning = false, isPaused = true)
    }

    fun resumeTimer() {
        if (_timer.value.isRunning) return
        _timer.value = _timer.value.copy(isRunning = true, isPaused = false)
        startTicker()
    }

    fun resetTimer() {
        timerJob?.cancel()
        _timer.value = _timer.value.copy(
            isRunning = false,
            isPaused = false,
            elapsedSeconds = 0L,
            startedAtMillis = null
        )
    }

    fun stopAndSaveSession(subjects: List<SubjectWithChapters>): Int {
        timerJob?.cancel()
        val current = _timer.value
        val minutes = (current.elapsedSeconds / 60L).toInt()
        if (minutes < 1) {
            resetTimer()
            return 0
        }

        val subject = subjects.find { it.subject.id == current.selectedSubjectId }?.subject
        val chapter = subjects
            .flatMap { it.chapters }
            .find { it.id == current.selectedChapterId }

        val endMillis = System.currentTimeMillis()
        val startMillis = current.startedAtMillis ?: (endMillis - current.elapsedSeconds * 1000L)

        viewModelScope.launch {
            repository.recordStudySession(
                subjectId = subject?.id,
                chapterId = chapter?.id,
                subjectNameSnapshot = subject?.name ?: "General Study",
                chapterNameSnapshot = chapter?.name,
                startedAtMillis = startMillis,
                endedAtMillis = endMillis,
                durationMinutes = minutes
            )
        }
        resetTimer()
        return minutes
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timer.value.isRunning) {
                delay(1000L)
                val nextElapsed = _timer.value.elapsedSeconds + 1L
                _timer.value = _timer.value.copy(elapsedSeconds = nextElapsed)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
