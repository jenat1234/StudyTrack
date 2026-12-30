package com.studytrack.app.ui.viewmodel

import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytrack.app.alarm.AlarmScheduler
import com.studytrack.app.data.backup.BackupManager
import com.studytrack.app.data.preferences.AppLanguage
import com.studytrack.app.data.preferences.ThemeMode
import com.studytrack.app.data.preferences.UserPreferences
import com.studytrack.app.data.repository.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val userPreferences: UserPreferences,
    private val backupManager: BackupManager,
    private val alarmScheduler: AlarmScheduler,
    private val repository: StudyRepository
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = userPreferences.themeMode
    val appLanguage: StateFlow<AppLanguage> = userPreferences.appLanguage
    val dailyGoalMinutes: StateFlow<Int> = userPreferences.dailyGoalMinutes
    val geminiApiKey: StateFlow<String> = userPreferences.geminiApiKey
    val routineProxyUrl: StateFlow<String> = userPreferences.routineProxyUrl

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        userPreferences.setThemeMode(mode)
    }

    fun setAppLanguage(language: AppLanguage) {
        userPreferences.setAppLanguage(language)
        val locales = if (language.tag.isEmpty()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(language.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun saveRoutineProxyUrl(url: String, savedMsg: String) {
        userPreferences.setRoutineProxyUrl(url)
        _statusMessage.value = savedMsg
    }

    fun saveGeminiApiKey(key: String, savedMsg: String) {
        userPreferences.setGeminiApiKey(key)
        _statusMessage.value = savedMsg
    }

    fun setDailyGoalMinutes(minutes: Int) {
        userPreferences.setDailyGoalMinutes(minutes)
    }

    fun canScheduleExactAlarms(): Boolean = alarmScheduler.canScheduleExactAlarms()

    fun loadHscScienceCurriculum(addedMsg: (Int, Int) -> String, upToDateMsg: String) {
        viewModelScope.launch {
            val result = repository.seedHscScienceCurriculum()
            userPreferences.setHscScienceSeededV120(true)
            _statusMessage.value = if (result.addedSubjects == 0 && result.addedChapters == 0) {
                upToDateMsg
            } else {
                addedMsg(result.addedSubjects, result.addedChapters)
            }
        }
    }

    fun exportBackup(uri: Uri, successMsg: String, errorPrefix: (String) -> String) {
        viewModelScope.launch {
            val result = backupManager.exportToUri(uri)
            _statusMessage.value = result.fold(
                onSuccess = { successMsg },
                onFailure = { errorPrefix(it.localizedMessage ?: "Unknown error") }
            )
        }
    }

    fun restoreBackup(uri: Uri, successMsg: String, errorPrefix: (String) -> String) {
        viewModelScope.launch {
            val result = backupManager.restoreFromUri(uri)
            _statusMessage.value = result.fold(
                onSuccess = { successMsg },
                onFailure = { errorPrefix(it.localizedMessage ?: "Unknown error") }
            )
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
