package com.translia.dictionary.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.translia.dictionary.data.speech.SpeechManager
import com.translia.dictionary.domain.model.CategoryInfo
import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.HistoryEntry
import com.translia.dictionary.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class HomeUiState(
    val isLoading: Boolean = true,
    val welcomeTamil: String = "வணக்கம்!",
    val welcomeEnglish: String = "Welcome back",
    val totalWords: Int = 0,
    val wordOfTheDay: DictionaryEntry? = null,
    val dailyWords: List<DictionaryEntry> = emptyList(),
    val categories: List<CategoryInfo> = emptyList(),
    val favourites: List<DictionaryEntry> = emptyList(),
    val recentHistory: List<HistoryEntry> = emptyList(),
    val savedCount: Int = 0
)

class HomeViewModel(
    private val repository: DictionaryRepository,
    private val speechManager: SpeechManager
) : ViewModel() {

    private val _wordOfTheDay = MutableStateFlow<DictionaryEntry?>(null)
    private val _dailyWords = MutableStateFlow<List<DictionaryEntry>>(emptyList())
    private val _isLoading = MutableStateFlow(true)

    private val welcomePair: Pair<String, String> = computeWelcomeGreeting()

    val uiState: StateFlow<HomeUiState> = combine(
        repository.totalWordCount,
        repository.categories,
        repository.recentHistory,
        repository.bookmarkedWords,
        combine(_wordOfTheDay, _dailyWords, _isLoading) { wotd, daily, loading ->
            Triple(wotd, daily, loading)
        }
    ) { total, cats, history, bookmarks, local ->
        val (wotd, daily, loading) = local
        val bookmarkedIds = bookmarks.map { it.id }.toSet()
        HomeUiState(
            isLoading = loading,
            welcomeTamil = welcomePair.first,
            welcomeEnglish = welcomePair.second,
            totalWords = total,
            wordOfTheDay = wotd?.copy(isBookmarked = bookmarkedIds.contains(wotd.id)),
            dailyWords = daily.map { it.copy(isBookmarked = bookmarkedIds.contains(it.id)) },
            categories = cats,
            favourites = bookmarks.take(8),
            recentHistory = history.take(6),
            savedCount = bookmarks.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val allEntries = repository.getAllEntries()
            val wotd = repository.getWordOfTheDay()
            val daySeed = Calendar.getInstance().let {
                it.get(Calendar.YEAR) * 366 + it.get(Calendar.DAY_OF_YEAR)
            }
            val rotatedDaily = if (allEntries.isEmpty()) {
                emptyList()
            } else {
                val start = (daySeed + 3) % allEntries.size
                (0 until minOf(6, allEntries.size))
                    .map { offset -> allEntries[(start + offset * 7) % allEntries.size] }
                    .filter { it.id != wotd?.id }
                    .distinctBy { it.id }
                    .take(5)
            }
            _wordOfTheDay.value = wotd
            _dailyWords.value = rotatedDaily
            _isLoading.value = false
        }
    }

    fun toggleBookmark(entryId: Int) {
        viewModelScope.launch {
            repository.toggleBookmark(entryId)
        }
    }

    fun speakTamil(entry: DictionaryEntry) {
        speechManager.speakTamil(entry.tamilWord, entry.transliteration)
    }

    private fun computeWelcomeGreeting(): Pair<String, String> {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "காலை வணக்கம்!" to "Good morning"
            in 12..16 -> "மதிய வணக்கம்!" to "Good afternoon"
            in 17..20 -> "மாலை வணக்கம்!" to "Good evening"
            else -> "வணக்கம்!" to "Happy learning tonight"
        }
    }

    companion object {
        fun factory(
            repository: DictionaryRepository,
            speechManager: SpeechManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(repository, speechManager) as T
            }
        }
    }
}
