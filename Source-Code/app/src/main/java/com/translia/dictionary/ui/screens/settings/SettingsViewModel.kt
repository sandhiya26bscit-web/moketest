package com.translia.dictionary.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.translia.dictionary.data.preferences.UserPreferencesRepository
import com.translia.dictionary.data.speech.SpeechManager
import com.translia.dictionary.domain.model.AppSettings
import com.translia.dictionary.domain.model.LanguageDirection
import com.translia.dictionary.domain.model.ThemeMode
import com.translia.dictionary.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val totalWords: Int = 0,
    val savedCount: Int = 0,
    val historyCount: Int = 0
)

class SettingsViewModel(
    private val preferences: UserPreferencesRepository,
    private val repository: DictionaryRepository,
    private val speechManager: SpeechManager
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferences.settings,
        repository.totalWordCount,
        repository.bookmarkedWords,
        repository.recentHistory
    ) { settings, total, saved, history ->
        SettingsUiState(
            settings = settings,
            totalWords = total,
            savedCount = saved.size,
            historyCount = history.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setDefaultDirection(direction: LanguageDirection) {
        viewModelScope.launch { preferences.setDefaultDirection(direction) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { preferences.setFontScale(scale) }
    }

    fun setSpeechRate(rate: Float) {
        speechManager.updateSpeechRate(rate)
        viewModelScope.launch { preferences.setSpeechRate(rate) }
    }

    fun testVoice() {
        speechManager.speakTamil("வணக்கம்", "Vanakkam")
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun clearBookmarks() {
        viewModelScope.launch { repository.clearBookmarks() }
    }

    fun resetQuizStats() {
        viewModelScope.launch { preferences.resetQuizStats() }
    }

    companion object {
        fun factory(
            preferences: UserPreferencesRepository,
            repository: DictionaryRepository,
            speechManager: SpeechManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(preferences, repository, speechManager) as T
            }
        }
    }
}
