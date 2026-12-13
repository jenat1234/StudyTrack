package com.studytrack.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.data.local.entity.ReminderEntity
import com.studytrack.app.data.local.model.ReminderWithDetails
import com.studytrack.app.data.local.model.RepeatInterval
import com.studytrack.app.data.local.model.SubjectWithChapters
import com.studytrack.app.data.repository.StudyRepository
import com.studytrack.app.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class ReminderFilter {
    UPCOMING, MISSED, COMPLETED, ALL
}

enum class RoutineViewMode {
    LIST, CALENDAR
}

data class RemindersUiState(
    val allReminders: List<ReminderWithDetails> = emptyList(),
    val filteredReminders: List<ReminderWithDetails> = emptyList(),
    val subjects: List<SubjectWithChapters> = emptyList(),
    val filter: ReminderFilter = ReminderFilter.UPCOMING,
    val viewMode: RoutineViewMode = RoutineViewMode.LIST,
    val selectedDate: LocalDate = DateTimeUtils.today(),
    val currentMonth: YearMonth = YearMonth.now(DateTimeUtils.localZone()),
    val datesWithReminders: Set<LocalDate> = emptySet(),
    val upcomingCount: Int = 0,
    val missedCount: Int = 0,
    val completedCount: Int = 0
)

class RemindersViewModel(
    private val repository: StudyRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(ReminderFilter.UPCOMING)
    private val _viewMode = MutableStateFlow(RoutineViewMode.LIST)
    private val _selectedDate = MutableStateFlow(DateTimeUtils.today())
    private val _currentMonth = MutableStateFlow(YearMonth.now(DateTimeUtils.localZone()))

    val uiState: StateFlow<RemindersUiState> = combine(
        repository.observeAllRemindersWithDetails(),
        repository.observeSubjectsWithChapters(),
        _filter,
        _viewMode,
        _selectedDate,
        _currentMonth
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val reminders = values[0] as List<ReminderWithDetails>
        @Suppress("UNCHECKED_CAST")
        val subjects = values[1] as List<SubjectWithChapters>
        val filter = values[2] as ReminderFilter
        val viewMode = values[3] as RoutineViewMode
        val selectedDate = values[4] as LocalDate
        val currentMonth = values[5] as YearMonth

        val now = System.currentTimeMillis()
        val upcoming = reminders.filter { !it.reminder.isCompleted && it.reminder.scheduledAtMillis >= now }
        val missed = reminders.filter { !it.reminder.isCompleted && it.reminder.scheduledAtMillis < now }
        val completed = reminders.filter { it.reminder.isCompleted }

        val filtered = if (viewMode == RoutineViewMode.CALENDAR) {
            reminders.filter {
                DateTimeUtils.epochMillisToLocalDate(it.reminder.scheduledAtMillis) == selectedDate
            }
        } else {
            when (filter) {
                ReminderFilter.UPCOMING -> upcoming
                ReminderFilter.MISSED -> missed.sortedByDescending { it.reminder.scheduledAtMillis }
                ReminderFilter.COMPLETED -> completed.sortedByDescending { it.reminder.completedAtMillis ?: it.reminder.scheduledAtMillis }
                ReminderFilter.ALL -> reminders
            }
        }

        val datesWithReminders = reminders
            .map { DateTimeUtils.epochMillisToLocalDate(it.reminder.scheduledAtMillis) }
            .toSet()

        RemindersUiState(
            allReminders = reminders,
            filteredReminders = filtered,
            subjects = subjects,
            filter = filter,
            viewMode = viewMode,
            selectedDate = selectedDate,
            currentMonth = currentMonth,
            datesWithReminders = datesWithReminders,
            upcomingCount = upcoming.size,
            missedCount = missed.size,
            completedCount = completed.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RemindersUiState()
    )

    fun setFilter(filter: ReminderFilter) {
        _filter.value = filter
    }

    fun setViewMode(mode: RoutineViewMode) {
        _viewMode.value = mode
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun changeMonth(delta: Long) {
        _currentMonth.value = _currentMonth.value.plusMonths(delta)
    }

    fun addReminder(
        subjectId: Long,
        chapterId: Long,
        scheduledAtMillis: Long,
        note: String,
        repeatInterval: RepeatInterval = RepeatInterval.ONCE
    ) {
        viewModelScope.launch {
            repository.addReminder(subjectId, chapterId, scheduledAtMillis, note, repeatInterval)
        }
    }

    fun updateReminder(
        existing: ReminderEntity,
        subjectId: Long,
        chapterId: Long,
        scheduledAtMillis: Long,
        note: String,
        repeatInterval: RepeatInterval = existing.repeatInterval
    ) {
        viewModelScope.launch {
            repository.updateReminder(
                existing.copy(
                    subjectId = subjectId,
                    chapterId = chapterId,
                    scheduledAtMillis = scheduledAtMillis,
                    note = note,
                    repeatInterval = repeatInterval
                )
            )
        }
    }

    fun toggleEnabled(reminder: ReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleReminderEnabled(reminder, enabled)
        }
    }

    fun markCompleted(reminder: ReminderEntity, completed: Boolean) {
        viewModelScope.launch {
            repository.markReminderCompleted(reminder, completed)
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.deleteReminder(reminder)
        }
    }
}
