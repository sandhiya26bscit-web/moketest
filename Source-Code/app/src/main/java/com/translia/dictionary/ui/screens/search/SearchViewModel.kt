package com.translia.dictionary.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.translia.dictionary.data.speech.SpeechManager
import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.LanguageDirection
import com.translia.dictionary.domain.model.PartOfSpeech
import com.translia.dictionary.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val direction: LanguageDirection = LanguageDirection.AUTO,
    val selectedPos: PartOfSpeech? = null,
    val results: List<DictionaryEntry> = emptyList(),
    val isLoading: Boolean = true
)

class SearchViewModel(
    private val repository: DictionaryRepository,
    private val speechManager: SpeechManager,
    initialDirection: LanguageDirection,
    initialQuery: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SearchUiState(
            query = initialQuery,
            direction = initialDirection
        )
    )
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        executeSearch()
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        executeSearch()
    }

    fun onDirectionChange(direction: LanguageDirection) {
        _uiState.update { it.copy(direction = direction) }
        executeSearch()
    }

    fun onPosSelected(pos: PartOfSpeech?) {
        _uiState.update { current ->
            current.copy(selectedPos = if (current.selectedPos == pos) null else pos)
        }
        executeSearch()
    }

    fun toggleBookmark(entryId: Int) {
        viewModelScope.launch {
            val isNowBookmarked = repository.toggleBookmark(entryId)
            _uiState.update { state ->
                state.copy(
                    results = state.results.map { entry ->
                        if (entry.id == entryId) entry.copy(isBookmarked = isNowBookmarked) else entry
                    }
                )
            }
        }
    }

    fun speakTamil(entry: DictionaryEntry) {
        speechManager.speakTamil(entry.tamilWord, entry.transliteration)
    }

    private fun executeSearch() {
        val current = _uiState.value
        viewModelScope.launch {
            val matches = repository.search(
                query = current.query,
                direction = current.direction,
                partOfSpeech = current.selectedPos
            )
            _uiState.update { it.copy(results = matches, isLoading = false) }
        }
    }

    companion object {
        fun factory(
            repository: DictionaryRepository,
            speechManager: SpeechManager,
            initialDirection: LanguageDirection,
            initialQuery: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SearchViewModel(repository, speechManager, initialDirection, initialQuery) as T
            }
        }
    }
}
