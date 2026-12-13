package com.studytrack.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.data.local.entity.ExamEntity
import com.studytrack.app.data.local.entity.ReminderEntity
import com.studytrack.app.data.local.model.ReminderWithDetails
import com.studytrack.app.data.local.model.SubjectWithChapters
import com.studytrack.app.data.repository.StudyRepository
import com.studytrack.app.util.DateTimeUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val subjects: List<SubjectWithChapters> = emptyList(),
    val totalChapters: Int = 0,
    val completedChapters: Int = 0,
    val overallProgress: Float = 0f,
    val todaysReminders: List<ReminderWithDetails> = emptyList(),
    val upcomingReminders: List<ReminderWithDetails> = emptyList(),
    val nearestExam: ExamEntity? = null,
    val nearestExamDaysLeft: Long? = null
)

class HomeViewModel(
    private val repository: StudyRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeSubjectsWithChapters(),
        repository.observeAllRemindersWithDetails(),
        repository.observeAllExams()
    ) { subjects, reminders, exams ->
        val totalChapters = subjects.sumOf { it.totalCount }
        val completedChapters = subjects.sumOf { it.completedCount }
        val overallProgress = if (totalChapters == 0) 0f else completedChapters.toFloat() / totalChapters

        val today = DateTimeUtils.today()
        val nowMillis = System.currentTimeMillis()

        val todaysReminders = reminders.filter { item ->
            !item.reminder.isCompleted &&
                DateTimeUtils.epochMillisToLocalDate(item.reminder.scheduledAtMillis) == today
        }

        val upcomingReminders = reminders.filter { item ->
            !item.reminder.isCompleted &&
                item.reminder.isEnabled &&
                item.reminder.scheduledAtMillis >= nowMillis &&
                DateTimeUtils.epochMillisToLocalDate(item.reminder.scheduledAtMillis) > today
        }.take(5)

        val todayEpochDay = today.toEpochDay()
        val nearestExam = exams
            .filter { it.examDateEpochDay >= todayEpochDay }
            .minByOrNull { it.examDateEpochDay }
        val daysLeft = nearestExam?.let { DateTimeUtils.daysUntilExam(it.examDateEpochDay, today) }

        HomeUiState(
            subjects = subjects,
            totalChapters = totalChapters,
            completedChapters = completedChapters,
            overallProgress = overallProgress,
            todaysReminders = todaysReminders,
            upcomingReminders = upcomingReminders,
            nearestExam = nearestExam,
            nearestExamDaysLeft = daysLeft
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun markReminderCompleted(reminder: ReminderEntity, completed: Boolean) {
        viewModelScope.launch {
            repository.markReminderCompleted(reminder, completed)
        }
    }
}
