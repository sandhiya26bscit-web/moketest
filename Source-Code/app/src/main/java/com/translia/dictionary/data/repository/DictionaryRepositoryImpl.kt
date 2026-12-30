package com.translia.dictionary.data.repository

import android.content.Context
import com.translia.dictionary.data.local.DictionaryDatabaseHelper
import com.translia.dictionary.data.local.DictionarySeedLoader
import com.translia.dictionary.domain.model.CategoryInfo
import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.HistoryEntry
import com.translia.dictionary.domain.model.LanguageDirection
import com.translia.dictionary.domain.model.PartOfSpeech
import com.translia.dictionary.domain.repository.DictionaryRepository
import com.translia.dictionary.domain.util.SearchMatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Calendar

class DictionaryRepositoryImpl(
    private val context: Context,
    private val dbHelper: DictionaryDatabaseHelper
) : DictionaryRepository {

    private val seedMutex = Mutex()
    private var seeded = false

    private val _totalWordCount = MutableStateFlow(0)
    override val totalWordCount: Flow<Int> = _totalWordCount.asStateFlow()

    private val _bookmarkedWords = MutableStateFlow<List<DictionaryEntry>>(emptyList())
    override val bookmarkedWords: Flow<List<DictionaryEntry>> = _bookmarkedWords.asStateFlow()

    private val _recentHistory = MutableStateFlow<List<HistoryEntry>>(emptyList())
    override val recentHistory: Flow<List<HistoryEntry>> = _recentHistory.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryInfo>>(emptyList())
    override val categories: Flow<List<CategoryInfo>> = _categories.asStateFlow()

    override suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            withContext(Dispatchers.IO) {
                if (dbHelper.getWordCount() == 0) {
                    val entries = DictionarySeedLoader.load(context)
                    dbHelper.seedEntries(entries)
                }
                refreshReactiveState()
                seeded = true
            }
        }
    }

    override suspend fun getWordOfTheDay(): DictionaryEntry? {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val all = dbHelper.getAllEntries()
            if (all.isEmpty()) return@withContext null
            val calendar = Calendar.getInstance()
            val daySeed = calendar.get(Calendar.YEAR) * 366 + calendar.get(Calendar.DAY_OF_YEAR)
            all[daySeed % all.size]
        }
    }

    override suspend fun getEntryById(id: Int): DictionaryEntry? {
        ensureSeeded()
        return withContext(Dispatchers.IO) { dbHelper.getEntryById(id) }
    }

    override suspend fun getAdjacentIds(id: Int): Pair<Int?, Int?> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val ids = dbHelper.getAllEntries().map { it.id }
            val index = ids.indexOf(id)
            if (index == -1) return@withContext null to null
            val prev = ids.getOrNull(index - 1)
            val next = ids.getOrNull(index + 1)
            prev to next
        }
    }

    override suspend fun findEntryByWord(word: String): DictionaryEntry? {
        ensureSeeded()
        val norm = SearchMatcher.normalizeLatin(word)
        if (norm.isEmpty()) return null
        return withContext(Dispatchers.IO) {
            dbHelper.getAllEntries().firstOrNull {
                SearchMatcher.normalizeLatin(it.englishWord) == norm ||
                    SearchMatcher.normalizeLatin(it.transliteration) == norm ||
                    SearchMatcher.normalizeTamil(it.tamilWord) == SearchMatcher.normalizeTamil(word)
            }
        }
    }

    override suspend fun search(
        query: String,
        direction: LanguageDirection,
        partOfSpeech: PartOfSpeech?
    ): List<DictionaryEntry> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val all = dbHelper.getAllEntries()
            SearchMatcher.rankAndFilter(all, query, direction, partOfSpeech)
        }
    }

    override suspend fun getWordsByCategory(category: String): List<DictionaryEntry> {
        ensureSeeded()
        return withContext(Dispatchers.IO) { dbHelper.getWordsByCategory(category) }
    }

    override suspend fun getAllEntries(): List<DictionaryEntry> {
        ensureSeeded()
        return withContext(Dispatchers.IO) { dbHelper.getAllEntries() }
    }

    override suspend fun getFeaturedEntries(limit: Int): List<DictionaryEntry> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val all = dbHelper.getAllEntries()
            val preferred = listOf("Hello", "Love", "Wisdom", "Happiness", "Peace", "Gratitude", "Bridge", "Music")
            val picked = preferred.mapNotNull { word ->
                all.firstOrNull { it.englishWord.equals(word, ignoreCase = true) }
            }
            (picked + all).distinctBy { it.id }.take(limit)
        }
    }

    override suspend fun toggleBookmark(entryId: Int): Boolean {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val nowBookmarked = dbHelper.toggleBookmark(entryId)
            refreshReactiveState()
            nowBookmarked
        }
    }

    override suspend fun recordHistory(entryId: Int) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dbHelper.recordHistory(entryId)
            _recentHistory.value = dbHelper.getHistoryEntries()
        }
    }

    override suspend fun removeHistoryItem(entryId: Int) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dbHelper.removeHistoryItem(entryId)
            _recentHistory.value = dbHelper.getHistoryEntries()
        }
    }

    override suspend fun clearHistory() {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dbHelper.clearHistory()
            _recentHistory.value = emptyList()
        }
    }

    override suspend fun clearBookmarks() {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dbHelper.clearBookmarks()
            _bookmarkedWords.value = emptyList()
        }
    }

    private fun refreshReactiveState() {
        _totalWordCount.value = dbHelper.getWordCount()
        _bookmarkedWords.value = dbHelper.getBookmarkedEntries()
        _recentHistory.value = dbHelper.getHistoryEntries()
        _categories.value = dbHelper.getCategoryCounts().map { (name, count) ->
            val meta = categoryMetadata[name]
            CategoryInfo(
                name = name,
                tamilName = meta?.first ?: name,
                description = meta?.second ?: "Curated bilingual vocabulary",
                count = count
            )
        }.sortedByDescending { it.count }
    }

    companion object {
        private val categoryMetadata = mapOf(
            "Greetings" to ("வணக்கம்" to "Everyday politeness & welcomes"),
            "Family" to ("குடும்பம்" to "Relationships & loved ones"),
            "Food" to ("உணவு" to "Meals, flavors & drinks"),
            "Nature" to ("இயற்கை" to "Earth, sky, weather & flora"),
            "Travel" to ("பயணம்" to "Places, directions & movement"),
            "Time" to ("நேரம்" to "Days, seasons & moments"),
            "Emotions" to ("உணர்வுகள்" to "Feelings, calm & resilience"),
            "Education" to ("கல்வி" to "Learning, books & language"),
            "Work" to ("பணி" to "Goals, effort & daily tasks"),
            "Health" to ("நலம்" to "Body, wellness & vitality"),
            "Numbers" to ("எண்கள்" to "Counting & quantities"),
            "Culture" to ("பண்பாடு" to "Arts, heritage & virtues")
        )
    }
}
