package com.translia.dictionary.domain.repository

import com.translia.dictionary.domain.model.CategoryInfo
import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.HistoryEntry
import com.translia.dictionary.domain.model.LanguageDirection
import com.translia.dictionary.domain.model.PartOfSpeech
import kotlinx.coroutines.flow.Flow

interface DictionaryRepository {
    val totalWordCount: Flow<Int>
    val bookmarkedWords: Flow<List<DictionaryEntry>>
    val recentHistory: Flow<List<HistoryEntry>>
    val categories: Flow<List<CategoryInfo>>

    suspend fun ensureSeeded()
    suspend fun getWordOfTheDay(): DictionaryEntry?
    suspend fun getEntryById(id: Int): DictionaryEntry?
    suspend fun getAdjacentIds(id: Int): Pair<Int?, Int?>
    suspend fun findEntryByWord(word: String): DictionaryEntry?
    suspend fun search(
        query: String,
        direction: LanguageDirection,
        partOfSpeech: PartOfSpeech?
    ): List<DictionaryEntry>
    suspend fun getWordsByCategory(category: String): List<DictionaryEntry>
    suspend fun getAllEntries(): List<DictionaryEntry>
    suspend fun getFeaturedEntries(limit: Int = 8): List<DictionaryEntry>
    suspend fun toggleBookmark(entryId: Int): Boolean
    suspend fun recordHistory(entryId: Int)
    suspend fun removeHistoryItem(entryId: Int)
    suspend fun clearHistory()
    suspend fun clearBookmarks()
}
