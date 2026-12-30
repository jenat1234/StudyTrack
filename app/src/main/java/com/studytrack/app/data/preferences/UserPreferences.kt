package com.studytrack.app.data.preferences

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    ENGLISH("en"),
    BANGLA("bn")
}

class UserPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("studytrack_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(loadThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _appLanguage = MutableStateFlow(loadAppLanguage())
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    private val _dailyGoalMinutes = MutableStateFlow(prefs.getInt(KEY_DAILY_GOAL_MINUTES, 120))
    val dailyGoalMinutes: StateFlow<Int> = _dailyGoalMinutes.asStateFlow()

    private val _geminiApiKey = MutableStateFlow(prefs.getString(KEY_GEMINI_API_KEY, "") ?: "")
    val geminiApiKey: StateFlow<String> = _geminiApiKey.asStateFlow()

    private val _routineProxyUrl = MutableStateFlow(
        prefs.getString(KEY_ROUTINE_PROXY_URL, DEFAULT_ROUTINE_PROXY_URL) ?: DEFAULT_ROUTINE_PROXY_URL
    )
    val routineProxyUrl: StateFlow<String> = _routineProxyUrl.asStateFlow()

    private fun loadThemeMode(): ThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        return runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    private fun loadAppLanguage(): AppLanguage {
        val raw = prefs.getString(KEY_APP_LANGUAGE, AppLanguage.SYSTEM.name) ?: AppLanguage.SYSTEM.name
        return runCatching { AppLanguage.valueOf(raw) }.getOrDefault(AppLanguage.SYSTEM)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _themeMode.value = mode
    }

    fun setAppLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_APP_LANGUAGE, language.name).apply()
        _appLanguage.value = language
    }

    fun setDailyGoalMinutes(minutes: Int) {
        val safe = minutes.coerceIn(15, 720)
        prefs.edit().putInt(KEY_DAILY_GOAL_MINUTES, safe).apply()
        _dailyGoalMinutes.value = safe
    }

    fun getGeminiApiKey(): String = prefs.getString(KEY_GEMINI_API_KEY, "") ?: ""

    fun getRoutineProxyUrl(): String =
        (prefs.getString(KEY_ROUTINE_PROXY_URL, DEFAULT_ROUTINE_PROXY_URL) ?: DEFAULT_ROUTINE_PROXY_URL).trim()

    fun setRoutineProxyUrl(url: String) {
        val clean = url.trim()
        prefs.edit().putString(KEY_ROUTINE_PROXY_URL, clean).apply()
        _routineProxyUrl.value = clean
    }

    fun setGeminiApiKey(key: String) {
        val clean = key.trim()
        prefs.edit().putString(KEY_GEMINI_API_KEY, clean).apply()
        _geminiApiKey.value = clean
    }

    fun isHscScienceSeededV120(): Boolean =
        prefs.getBoolean(KEY_HSC_SCIENCE_SEEDED_V120, false)

    fun setHscScienceSeededV120(seeded: Boolean) {
        prefs.edit().putBoolean(KEY_HSC_SCIENCE_SEEDED_V120, seeded).apply()
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_APP_LANGUAGE = "app_language"
        private const val KEY_DAILY_GOAL_MINUTES = "daily_goal_minutes"
        private const val KEY_HSC_SCIENCE_SEEDED_V120 = "hsc_science_seeded_v120"
        private const val KEY_GEMINI_API_KEY = "gemini_api_key"
        private const val KEY_ROUTINE_PROXY_URL = "routine_proxy_url"
        // Paste your deployed Cloudflare Worker URL here so users never need to enter any key:
        const val DEFAULT_ROUTINE_PROXY_URL = "https://studytrack-routine-ai.mdalifislam169.workers.dev"  
    }
}
