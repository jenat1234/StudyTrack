package com.studytrack.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.studytrack.app.StudyTrackApplication

class StudyTrackViewModelFactory(
    private val app: StudyTrackApplication
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(app.repository, app.userPreferences) as T
            modelClass.isAssignableFrom(SubjectsViewModel::class.java) ->
                SubjectsViewModel(app.repository) as T
            modelClass.isAssignableFrom(RemindersViewModel::class.java) ->
                RemindersViewModel(app.repository) as T
            modelClass.isAssignableFrom(StatisticsViewModel::class.java) ->
                StatisticsViewModel(app.repository) as T
            modelClass.isAssignableFrom(ExamsViewModel::class.java) ->
                ExamsViewModel(app.repository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(app.userPreferences, app.backupManager, app.alarmScheduler, app.repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
