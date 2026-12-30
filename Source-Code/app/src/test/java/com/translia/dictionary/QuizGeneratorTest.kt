package com.translia.dictionary

import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.PartOfSpeech
import com.translia.dictionary.domain.util.QuizGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizGeneratorTest {

    private val entries = listOf(
        makeEntry(1, "Hello", "வணக்கம்"),
        makeEntry(2, "Water", "தண்ணீர்"),
        makeEntry(3, "Love", "அன்பு"),
        makeEntry(4, "Moon", "நிலா"),
        makeEntry(5, "Sun", "சூரியன்"),
        makeEntry(6, "Book", "புத்தகம்")
    )

    @Test
    fun returnsEmptyWhenTooFewEntries() {
        val questions = QuizGenerator.generateQuestions(entries.take(3))
        assertTrue(questions.isEmpty())
    }

    @Test
    fun generatesValidMultipleChoiceQuestions() {
        val questions = QuizGenerator.generateQuestions(entries, count = 4, random = Random(42))
        assertEquals(4, questions.size)
        questions.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
            val expected = if (q.askTamilMeaning) q.promptEntry.tamilWord else q.promptEntry.englishWord
            assertEquals(expected, q.options[q.correctOptionIndex])
        }
    }

    private fun makeEntry(id: Int, en: String, ta: String) = DictionaryEntry(
        id = id,
        englishWord = en,
        tamilWord = ta,
        transliteration = en.lowercase(),
        ipa = "",
        partOfSpeech = PartOfSpeech.NOUN,
        category = "General",
        englishDefinition = en,
        tamilDefinition = ta,
        examples = emptyList(),
        synonyms = emptyList(),
        antonyms = emptyList()
    )
}
