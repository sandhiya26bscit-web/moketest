package com.translia.dictionary.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.translia.dictionary.domain.model.AppSettings
import com.translia.dictionary.domain.model.LanguageDirection
import com.translia.dictionary.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.transliaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "translia_settings"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_DIRECTION = stringPreferencesKey("default_direction")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val QUIZ_BEST_STREAK = intPreferencesKey("quiz_best_streak")
        val QUIZ_TOTAL_ANSWERED = intPreferencesKey("quiz_total_answered")
        val QUIZ_TOTAL_CORRECT = intPreferencesKey("quiz_total_correct")
    }

    val settings: Flow<AppSettings> = context.transliaDataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { raw ->
            ThemeMode.entries.firstOrNull { it.name == raw }
        } ?: ThemeMode.SYSTEM

        val direction = prefs[Keys.DEFAULT_DIRECTION]?.let { raw ->
            LanguageDirection.entries.firstOrNull { it.name == raw }
        } ?: LanguageDirection.AUTO

        AppSettings(
            themeMode = theme,
            defaultDirection = direction,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.3f),
            speechRate = (prefs[Keys.SPEECH_RATE] ?: 0.9f).coerceIn(0.6f, 1.3f),
            quizBestStreak = prefs[Keys.QUIZ_BEST_STREAK] ?: 0,
            totalQuizAnswered = prefs[Keys.QUIZ_TOTAL_ANSWERED] ?: 0,
            totalQuizCorrect = prefs[Keys.QUIZ_TOTAL_CORRECT] ?: 0
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.transliaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDefaultDirection(direction: LanguageDirection) {
        context.transliaDataStore.edit { it[Keys.DEFAULT_DIRECTION] = direction.name }
    }

    suspend fun setFontScale(scale: Float) {
        context.transliaDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.3f) }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.transliaDataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.6f, 1.3f) }
    }

    suspend fun recordQuizResult(isCorrect: Boolean, currentStreak: Int) {
        context.transliaDataStore.edit { prefs ->
            val answered = (prefs[Keys.QUIZ_TOTAL_ANSWERED] ?: 0) + 1
            val correct = (prefs[Keys.QUIZ_TOTAL_CORRECT] ?: 0) + if (isCorrect) 1 else 0
            val bestStreak = maxOf(prefs[Keys.QUIZ_BEST_STREAK] ?: 0, currentStreak)
            prefs[Keys.QUIZ_TOTAL_ANSWERED] = answered
            prefs[Keys.QUIZ_TOTAL_CORRECT] = correct
            prefs[Keys.QUIZ_BEST_STREAK] = bestStreak
        }
    }

    suspend fun resetQuizStats() {
        context.transliaDataStore.edit { prefs ->
            prefs[Keys.QUIZ_BEST_STREAK] = 0
            prefs[Keys.QUIZ_TOTAL_ANSWERED] = 0
            prefs[Keys.QUIZ_TOTAL_CORRECT] = 0
        }
    }
}
