package com.translia.dictionary.ui.screens.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.translia.dictionary.data.preferences.UserPreferencesRepository
import com.translia.dictionary.data.speech.SpeechManager
import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.QuizQuestion
import com.translia.dictionary.domain.repository.DictionaryRepository
import com.translia.dictionary.domain.util.QuizGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PracticeMode { FLASHCARDS, QUIZ }

data class PracticeUiState(
    val isLoading: Boolean = true,
    val mode: PracticeMode = PracticeMode.FLASHCARDS,
    val deck: List<DictionaryEntry> = emptyList(),
    val cardIndex: Int = 0,
    val isCardFlipped: Boolean = false,
    val tamilOnFront: Boolean = true,
    val questions: List<QuizQuestion> = emptyList(),
    val questionIndex: Int = 0,
    val selectedOption: Int? = null,
    val sessionScore: Int = 0,
    val currentStreak: Int = 0,
    val quizCompleted: Boolean = false,
    val bestStreak: Int = 0,
    val totalAnswered: Int = 0,
    val totalCorrect: Int = 0
)

class PracticeViewModel(
    private val repository: DictionaryRepository,
    private val preferences: UserPreferencesRepository,
    private val speechManager: SpeechManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeUiState())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    private var cachedEntries: List<DictionaryEntry> = emptyList()

    init {
        viewModelScope.launch {
            cachedEntries = repository.getAllEntries()
            val settings = preferences.settings.first()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    deck = cachedEntries.shuffled().take(15),
                    questions = QuizGenerator.generateQuestions(cachedEntries, count = 8),
                    bestStreak = settings.quizBestStreak,
                    totalAnswered = settings.totalQuizAnswered,
                    totalCorrect = settings.totalQuizCorrect
                )
            }
        }
    }

    fun selectMode(mode: PracticeMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun flipCard() {
        _uiState.update { it.copy(isCardFlipped = !it.isCardFlipped) }
    }

    fun toggleCardFrontLanguage() {
        _uiState.update { it.copy(tamilOnFront = !it.tamilOnFront, isCardFlipped = false) }
    }

    fun nextCard() {
        _uiState.update { state ->
            if (state.deck.isEmpty()) state
            else state.copy(cardIndex = (state.cardIndex + 1) % state.deck.size, isCardFlipped = false)
        }
    }

    fun previousCard() {
        _uiState.update { state ->
            if (state.deck.isEmpty()) state
            else {
                val prev = if (state.cardIndex - 1 < 0) state.deck.lastIndex else state.cardIndex - 1
                state.copy(cardIndex = prev, isCardFlipped = false)
            }
        }
    }

    fun shuffleDeck() {
        _uiState.update { state ->
            state.copy(
                deck = cachedEntries.shuffled().take(15),
                cardIndex = 0,
                isCardFlipped = false
            )
        }
    }

    fun speakEntry(entry: DictionaryEntry) {
        speechManager.speakTamil(entry.tamilWord, entry.transliteration)
    }

    fun answerQuestion(optionIndex: Int) {
        val state = _uiState.value
        if (state.selectedOption != null || state.quizCompleted) return
        val question = state.questions.getOrNull(state.questionIndex) ?: return

        val isCorrect = optionIndex == question.correctOptionIndex
        val newStreak = if (isCorrect) state.currentStreak + 1 else 0
        val newBest = maxOf(state.bestStreak, newStreak)

        _uiState.update {
            it.copy(
                selectedOption = optionIndex,
                sessionScore = it.sessionScore + if (isCorrect) 1 else 0,
                currentStreak = newStreak,
                bestStreak = newBest,
                totalAnswered = it.totalAnswered + 1,
                totalCorrect = it.totalCorrect + if (isCorrect) 1 else 0
            )
        }

        viewModelScope.launch {
            preferences.recordQuizResult(isCorrect = isCorrect, currentStreak = newStreak)
        }
    }

    fun nextQuestion() {
        _uiState.update { state ->
            if (state.questionIndex + 1 >= state.questions.size) {
                state.copy(quizCompleted = true, selectedOption = null)
            } else {
                state.copy(questionIndex = state.questionIndex + 1, selectedOption = null)
            }
        }
    }

    fun restartQuiz() {
        _uiState.update {
            it.copy(
                questions = QuizGenerator.generateQuestions(cachedEntries, count = 8),
                questionIndex = 0,
                selectedOption = null,
                sessionScore = 0,
                currentStreak = 0,
                quizCompleted = false
            )
        }
    }

    companion object {
        fun factory(
            repository: DictionaryRepository,
            preferences: UserPreferencesRepository,
            speechManager: SpeechManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PracticeViewModel(repository, preferences, speechManager) as T
            }
        }
    }
}
