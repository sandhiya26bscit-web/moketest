package com.translia.dictionary.domain.util

import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.LanguageDirection
import com.translia.dictionary.domain.model.PartOfSpeech

object SearchMatcher {

    private val tamilUnicodeRegex = Regex("[\\u0B80-\\u0BFF]")

    fun containsTamilScript(text: String): Boolean = tamilUnicodeRegex.containsMatchIn(text)

    fun resolveDirection(query: String, selected: LanguageDirection): LanguageDirection {
        if (selected != LanguageDirection.AUTO) return selected
        return if (containsTamilScript(query)) {
            LanguageDirection.TAMIL_TO_ENGLISH
        } else {
            LanguageDirection.ENGLISH_TO_TAMIL
        }
    }

    fun normalizeLatin(text: String): String {
        return text
            .lowercase()
            .trim()
            .replace("ā", "a")
            .replace("ī", "i")
            .replace("ū", "u")
            .replace("ē", "e")
            .replace("ō", "o")
            .replace("ṇ", "n")
            .replace("ṅ", "n")
            .replace("ñ", "n")
            .replace("ṉ", "n")
            .replace("ṭ", "t")
            .replace("ḷ", "l")
            .replace("ḻ", "zh")
            .replace("ṟ", "r")
            .replace("ṣ", "s")
            .replace(Regex("[^a-z0-9\\s]"), "")
            .replace(Regex("\\s+"), " ")
    }

    fun normalizeTamil(text: String): String {
        return text.trim().replace(Regex("\\s+"), " ")
    }

    fun rankAndFilter(
        entries: List<DictionaryEntry>,
        query: String,
        direction: LanguageDirection,
        partOfSpeech: PartOfSpeech?
    ): List<DictionaryEntry> {
        val posFiltered = if (partOfSpeech == null) {
            entries
        } else {
            entries.filter { it.partOfSpeech == partOfSpeech }
        }

        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return posFiltered.sortedBy { it.englishWord.lowercase() }
        }

        val effectiveDirection = resolveDirection(trimmed, direction)
        val normLatin = normalizeLatin(trimmed)
        val normTamil = normalizeTamil(trimmed)

        return posFiltered
            .mapNotNull { entry ->
                val score = computeScore(entry, normLatin, normTamil, effectiveDirection)
                if (score > 0) entry to score else null
            }
            .sortedWith(
                compareByDescending<Pair<DictionaryEntry, Int>> { it.second }
                    .thenBy { it.first.englishWord.length }
                    .thenBy { it.first.englishWord.lowercase() }
            )
            .map { it.first }
    }

    private fun computeScore(
        entry: DictionaryEntry,
        normLatin: String,
        normTamil: String,
        direction: LanguageDirection
    ): Int {
        var score = 0
        val english = normalizeLatin(entry.englishWord)
        val translit = normalizeLatin(entry.transliteration)
        val engDef = normalizeLatin(entry.englishDefinition)
        val tamil = normalizeTamil(entry.tamilWord)
        val tamDef = normalizeTamil(entry.tamilDefinition)
        val category = normalizeLatin(entry.category)

        val checkTamilFirst = direction == LanguageDirection.TAMIL_TO_ENGLISH

        if (normTamil.isNotEmpty() && containsTamilScript(normTamil)) {
            if (tamil == normTamil) score = maxOf(score, 120)
            else if (tamil.startsWith(normTamil)) score = maxOf(score, 95)
            else if (tamil.contains(normTamil)) score = maxOf(score, 75)
            else if (tamDef.contains(normTamil)) score = maxOf(score, 50)
            else if (entry.examples.any { it.tamil.contains(normTamil) }) score = maxOf(score, 30)
            return score
        }

        if (normLatin.isEmpty()) return 0

        val primaryMatch = if (checkTamilFirst) translit else english
        val secondaryMatch = if (checkTamilFirst) english else translit

        if (primaryMatch == normLatin) score = maxOf(score, 120)
        else if (secondaryMatch == normLatin) score = maxOf(score, 110)
        else if (primaryMatch.startsWith(normLatin)) score = maxOf(score, 95)
        else if (secondaryMatch.startsWith(normLatin)) score = maxOf(score, 85)
        else if (entry.synonyms.any { normalizeLatin(it) == normLatin }) score = maxOf(score, 80)
        else if (primaryMatch.contains(normLatin)) score = maxOf(score, 70)
        else if (secondaryMatch.contains(normLatin)) score = maxOf(score, 62)
        else if (entry.synonyms.any { normalizeLatin(it).contains(normLatin) }) score = maxOf(score, 55)
        else if (engDef.contains(normLatin)) score = maxOf(score, 40)
        else if (category.contains(normLatin)) score = maxOf(score, 32)
        else if (entry.examples.any {
                normalizeLatin(it.english).contains(normLatin) ||
                    normalizeLatin(it.transliteration).contains(normLatin)
            }
        ) score = maxOf(score, 25)

        return score
    }
}
