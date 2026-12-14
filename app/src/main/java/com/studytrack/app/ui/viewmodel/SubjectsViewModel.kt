package com.studytrack.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.data.local.entity.ChapterEntity
import com.studytrack.app.data.local.entity.SubjectEntity
import com.studytrack.app.data.local.model.ChapterStatus
import com.studytrack.app.data.local.model.SubjectWithChapters
import com.studytrack.app.data.repository.SeedResult
import com.studytrack.app.data.repository.StudyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SubjectsViewModel(
    private val repository: StudyRepository
) : ViewModel() {

    val subjects: StateFlow<List<SubjectWithChapters>> = repository.observeSubjectsWithChapters()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _seedResult = MutableStateFlow<SeedResult?>(null)
    val seedResult: StateFlow<SeedResult?> = _seedResult.asStateFlow()

    fun observeSubject(subjectId: Long): Flow<SubjectWithChapters?> =
        repository.observeSubjectWithChapters(subjectId)

    fun addSubject(name: String, colorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addSubject(name, colorHex)
        }
    }

    fun updateSubject(subject: SubjectEntity, newName: String, newColorHex: Long) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.updateSubject(subject.copy(name = newName, colorHex = newColorHex))
        }
    }

    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }

    fun addStarterSubjects() {
        loadHscScienceCurriculum()
    }

    fun loadHscScienceCurriculum() {
        viewModelScope.launch {
            _seedResult.value = repository.seedHscScienceCurriculum()
        }
    }

    fun clearSeedResult() {
        _seedResult.value = null
    }

    fun addChapter(subjectId: Long, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addChapter(subjectId, name)
        }
    }

    fun updateChapter(chapter: ChapterEntity, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.updateChapter(chapter.copy(name = newName))
        }
    }

    fun updateChapterStatus(chapterId: Long, status: ChapterStatus) {
        viewModelScope.launch {
            repository.updateChapterStatus(chapterId, status)
        }
    }

    fun deleteChapter(chapter: ChapterEntity) {
        viewModelScope.launch {
            repository.deleteChapter(chapter)
        }
    }

    fun moveChapterUp(chapters: List<ChapterEntity>, index: Int) {
        if (index <= 0) return
        viewModelScope.launch {
            repository.moveChapter(chapters, index, index - 1)
        }
    }

    fun moveChapterDown(chapters: List<ChapterEntity>, index: Int) {
        if (index >= chapters.lastIndex) return
        viewModelScope.launch {
            repository.moveChapter(chapters, index, index + 1)
        }
    }
}
