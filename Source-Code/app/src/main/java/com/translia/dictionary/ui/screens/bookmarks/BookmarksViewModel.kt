package com.translia.dictionary.ui.screens.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.translia.dictionary.data.speech.SpeechManager
import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.HistoryEntry
import com.translia.dictionary.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BookmarksUiState(
    val selectedTab: Int = 0,
    val filterQuery: String = "",
    val bookmarks: List<DictionaryEntry> = emptyList(),
    val history: List<HistoryEntry> = emptyList()
)

class BookmarksViewModel(
    private val repository: DictionaryRepository,
    private val speechManager: SpeechManager
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(0)
    private val _filterQuery = MutableStateFlow("")

    val uiState: StateFlow<BookmarksUiState> = combine(
        _selectedTab,
        _filterQuery,
        repository.bookmarkedWords,
        repository.recentHistory
    ) { tab, query, bookmarks, history ->
        val trimmed = query.trim().lowercase()
        val filteredBookmarks = if (trimmed.isEmpty()) bookmarks else {
            bookmarks.filter {
                it.englishWord.lowercase().contains(trimmed) ||
                    it.tamilWord.contains(trimmed) ||
                    it.transliteration.lowercase().contains(trimmed)
            }
        }
        val filteredHistory = if (trimmed.isEmpty()) history else {
            history.filter {
                it.entry.englishWord.lowercase().contains(trimmed) ||
                    it.entry.tamilWord.contains(trimmed) ||
                    it.entry.transliteration.lowercase().contains(trimmed)
            }
        }
        BookmarksUiState(
            selectedTab = tab,
            filterQuery = query,
            bookmarks = filteredBookmarks,
            history = filteredHistory
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookmarksUiState())

    fun selectTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun onFilterChange(query: String) {
        _filterQuery.value = query
    }

    fun toggleBookmark(entryId: Int) {
        viewModelScope.launch { repository.toggleBookmark(entryId) }
    }

    fun removeHistoryItem(entryId: Int) {
        viewModelScope.launch { repository.removeHistoryItem(entryId) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun clearBookmarks() {
        viewModelScope.launch { repository.clearBookmarks() }
    }

    fun speakTamil(entry: DictionaryEntry) {
        speechManager.speakTamil(entry.tamilWord, entry.transliteration)
    }

    companion object {
        fun factory(
            repository: DictionaryRepository,
            speechManager: SpeechManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BookmarksViewModel(repository, speechManager) as T
            }
        }
    }
}
