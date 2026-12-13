package com.studytrack.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.data.local.entity.ExamEntity
import com.studytrack.app.data.repository.StudyRepository
import com.studytrack.app.util.DateTimeUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExamItemUi(
    val exam: ExamEntity,
    val daysRemaining: Long
)

data class ExamsUiState(
    val nearestExam: ExamItemUi? = null,
    val upcomingExams: List<ExamItemUi> = emptyList(),
    val pastExams: List<ExamItemUi> = emptyList()
)

class ExamsViewModel(
    private val repository: StudyRepository
) : ViewModel() {

    val uiState: StateFlow<ExamsUiState> = repository.observeAllExams()
        .map { exams ->
            val today = DateTimeUtils.today()
            val mapped = exams.map { exam ->
                ExamItemUi(
                    exam = exam,
                    daysRemaining = DateTimeUtils.daysUntilExam(exam.examDateEpochDay, today)
                )
            }
            val upcoming = mapped.filter { it.daysRemaining >= 0 }.sortedBy { it.daysRemaining }
            val past = mapped.filter { it.daysRemaining < 0 }.sortedByDescending { it.daysRemaining }

            ExamsUiState(
                nearestExam = upcoming.firstOrNull(),
                upcomingExams = upcoming,
                pastExams = past
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ExamsUiState()
        )

    fun addExam(name: String, examDateEpochDay: Long, notes: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addExam(name, examDateEpochDay, notes)
        }
    }

    fun updateExam(exam: ExamEntity, newName: String, newDateEpochDay: Long, newNotes: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.updateExam(
                exam.copy(
                    name = newName,
                    examDateEpochDay = newDateEpochDay,
                    notes = newNotes
                )
            )
        }
    }

    fun deleteExam(exam: ExamEntity) {
        viewModelScope.launch {
            repository.deleteExam(exam)
        }
    }
}
