package com.translia.dictionary.ui.screens.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.translia.dictionary.data.speech.SpeechManager
import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryWordsUiState(
    val isLoading: Boolean = true,
    val words: List<DictionaryEntry> = emptyList(),
    val filter: String = ""
)

class CategoryWordsViewModel(
    private val categoryName: String,
    private val repository: DictionaryRepository,
    private val speechManager: SpeechManager
) : ViewModel() {

    private var allCategoryWords: List<DictionaryEntry> = emptyList()
    private val _uiState = MutableStateFlow(CategoryWordsUiState())
    val uiState: StateFlow<CategoryWordsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            allCategoryWords = repository.getWordsByCategory(categoryName)
            _uiState.value = CategoryWordsUiState(isLoading = false, words = allCategoryWords)
        }
    }

    fun onFilterChange(query: String) {
        val trimmed = query.trim().lowercase()
        val filtered = if (trimmed.isEmpty()) allCategoryWords else {
            allCategoryWords.filter {
                it.englishWord.lowercase().contains(trimmed) ||
                    it.tamilWord.contains(trimmed) ||
                    it.transliteration.lowercase().contains(trimmed)
            }
        }
        _uiState.update { it.copy(filter = query, words = filtered) }
    }

    fun toggleBookmark(entryId: Int) {
        viewModelScope.launch {
            val isNowBookmarked = repository.toggleBookmark(entryId)
            allCategoryWords = allCategoryWords.map {
                if (it.id == entryId) it.copy(isBookmarked = isNowBookmarked) else it
            }
            _uiState.update { state ->
                state.copy(
                    words = state.words.map {
                        if (it.id == entryId) it.copy(isBookmarked = isNowBookmarked) else it
                    }
                )
            }
        }
    }

    fun speakTamil(entry: DictionaryEntry) {
        speechManager.speakTamil(entry.tamilWord, entry.transliteration)
    }

    companion object {
        fun factory(
            categoryName: String,
            repository: DictionaryRepository,
            speechManager: SpeechManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CategoryWordsViewModel(categoryName, repository, speechManager) as T
            }
        }
    }
}
