package com.example.hannahone.ui.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage {
    ENGLISH,
    THAI
}

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

class SettingsViewModel : ViewModel() {

    companion object {
        private val _language = MutableStateFlow(AppLanguage.ENGLISH)
        val language: StateFlow<AppLanguage> = _language.asStateFlow()

        private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
        val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

        fun setLanguage(lang: AppLanguage) {
            _language.value = lang
        }

        fun setThemeMode(mode: ThemeMode) {
            _themeMode.value = mode
        }
    }

    val currentLanguage: StateFlow<AppLanguage> = language
    val currentThemeMode: StateFlow<ThemeMode> = themeMode

    fun changeLanguage(lang: AppLanguage) {
        setLanguage(lang)
    }

    fun changeThemeMode(mode: ThemeMode) {
        setThemeMode(mode)
    }
}
