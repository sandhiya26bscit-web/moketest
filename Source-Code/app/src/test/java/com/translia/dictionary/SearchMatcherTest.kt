package com.translia.dictionary

import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.LanguageDirection
import com.translia.dictionary.domain.model.PartOfSpeech
import com.translia.dictionary.domain.util.SearchMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchMatcherTest {

    private val sampleEntries = listOf(
        entry(1, "Hello", "வணக்கம்", "vanakkam", PartOfSpeech.INTERJECTION, "Greetings"),
        entry(2, "Water", "தண்ணீர்", "thanneer", PartOfSpeech.NOUN, "Food"),
        entry(3, "Love", "அன்பு", "anbu", PartOfSpeech.NOUN, "Emotions"),
        entry(4, "Rain", "மழை", "mazhai", PartOfSpeech.NOUN, "Nature"),
        entry(5, "Read", "படி", "padi", PartOfSpeech.VERB, "Education")
    )

    @Test
    fun detectsTamilScriptProperly() {
        assertTrue(SearchMatcher.containsTamilScript("வணக்கம்"))
        assertTrue(SearchMatcher.containsTamilScript("hello தமிழ்"))
        assertFalse(SearchMatcher.containsTamilScript("vanakkam"))
    }

    @Test
    fun autoDetectsDirectionFromQuery() {
        assertEquals(
            LanguageDirection.TAMIL_TO_ENGLISH,
            SearchMatcher.resolveDirection("அன்பு", LanguageDirection.AUTO)
        )
        assertEquals(
            LanguageDirection.ENGLISH_TO_TAMIL,
            SearchMatcher.resolveDirection("water", LanguageDirection.AUTO)
        )
    }

    @Test
    fun findsExactTamilMatch() {
        val results = SearchMatcher.rankAndFilter(
            entries = sampleEntries,
            query = "வணக்கம்",
            direction = LanguageDirection.AUTO,
            partOfSpeech = null
        )
        assertEquals(1, results.size)
        assertEquals("Hello", results.first().englishWord)
    }

    @Test
    fun findsEntryByTransliteration() {
        val results = SearchMatcher.rankAndFilter(
            entries = sampleEntries,
            query = "mazhai",
            direction = LanguageDirection.AUTO,
            partOfSpeech = null
        )
        assertEquals("Rain", results.first().englishWord)
    }

    @Test
    fun filtersByPartOfSpeech() {
        val results = SearchMatcher.rankAndFilter(
            entries = sampleEntries,
            query = "",
            direction = LanguageDirection.AUTO,
            partOfSpeech = PartOfSpeech.VERB
        )
        assertEquals(1, results.size)
        assertEquals("Read", results.first().englishWord)
    }

    private fun entry(
        id: Int,
        en: String,
        ta: String,
        tr: String,
        pos: PartOfSpeech,
        category: String
    ) = DictionaryEntry(
        id = id,
        englishWord = en,
        tamilWord = ta,
        transliteration = tr,
        ipa = "",
        partOfSpeech = pos,
        category = category,
        englishDefinition = "$en definition",
        tamilDefinition = "$ta பொருள்",
        examples = emptyList(),
        synonyms = emptyList(),
        antonyms = emptyList()
    )
}
