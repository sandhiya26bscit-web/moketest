package com.translia.dictionary.ui.screens.detail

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

data class WordDetailUiState(
    val isLoading: Boolean = true,
    val entry: DictionaryEntry? = null,
    val previousId: Int? = null,
    val nextId: Int? = null
)

class WordDetailViewModel(
    private val wordId: Int,
    private val repository: DictionaryRepository,
    private val speechManager: SpeechManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(WordDetailUiState())
    val uiState: StateFlow<WordDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val entry = repository.getEntryById(wordId)
            val (prevId, nextId) = repository.getAdjacentIds(wordId)
            if (entry != null) {
                repository.recordHistory(entry.id)
            }
            _uiState.value = WordDetailUiState(
                isLoading = false,
                entry = entry,
                previousId = prevId,
                nextId = nextId
            )
        }
    }

    fun toggleBookmark() {
        val current = _uiState.value.entry ?: return
        viewModelScope.launch {
            val isNowBookmarked = repository.toggleBookmark(current.id)
            _uiState.update { it.copy(entry = current.copy(isBookmarked = isNowBookmarked)) }
        }
    }

    fun speakTamil() {
        val current = _uiState.value.entry ?: return
        speechManager.speakTamil(current.tamilWord, current.transliteration)
    }

    fun speakEnglish() {
        val current = _uiState.value.entry ?: return
        speechManager.speakEnglish(current.englishWord)
    }

    fun speakSentence(tamil: String, transliteration: String) {
        speechManager.speakTamil(tamil, transliteration)
    }

    fun openRelatedWord(word: String, onFound: (Int) -> Unit, onFallbackSearch: (String) -> Unit) {
        viewModelScope.launch {
            val match = repository.findEntryByWord(word)
            if (match != null) {
                onFound(match.id)
            } else {
                onFallbackSearch(word)
            }
        }
    }

    companion object {
        fun factory(
            wordId: Int,
            repository: DictionaryRepository,
            speechManager: SpeechManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WordDetailViewModel(wordId, repository, speechManager) as T
            }
        }
    }
}
