package com.translia.dictionary.domain.model

enum class LanguageDirection(val label: String, val shortLabel: String) {
    AUTO("Auto Detect", "AUTO"),
    ENGLISH_TO_TAMIL("English → தமிழ்", "EN → TA"),
    TAMIL_TO_ENGLISH("தமிழ் → English", "TA → EN")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System default"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class PartOfSpeech(val displayName: String, val shortTag: String) {
    NOUN("Noun", "n."),
    VERB("Verb", "v."),
    ADJECTIVE("Adjective", "adj."),
    ADVERB("Adverb", "adv."),
    PRONOUN("Pronoun", "pron."),
    PHRASE("Phrase", "phr."),
    NUMBER("Number", "num."),
    INTERJECTION("Interjection", "interj."),
    PREPOSITION("Preposition", "prep."),
    CONJUNCTION("Conjunction", "conj.");

    companion object {
        fun fromRaw(value: String): PartOfSpeech {
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayName.equals(value, ignoreCase = true) ||
                    it.shortTag.equals(value, ignoreCase = true)
            } ?: NOUN
        }
    }
}

data class ExampleSentence(
    val tamil: String,
    val transliteration: String,
    val english: String
)

data class DictionaryEntry(
    val id: Int,
    val englishWord: String,
    val tamilWord: String,
    val transliteration: String,
    val ipa: String,
    val partOfSpeech: PartOfSpeech,
    val category: String,
    val englishDefinition: String,
    val tamilDefinition: String,
    val examples: List<ExampleSentence>,
    val synonyms: List<String>,
    val antonyms: List<String>,
    val note: String = "",
    val isBookmarked: Boolean = false
)

data class CategoryInfo(
    val name: String,
    val tamilName: String,
    val description: String,
    val count: Int
)

data class HistoryEntry(
    val entry: DictionaryEntry,
    val viewedAtMillis: Long
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultDirection: LanguageDirection = LanguageDirection.AUTO,
    val fontScale: Float = 1.0f,
    val speechRate: Float = 0.9f,
    val quizBestStreak: Int = 0,
    val totalQuizAnswered: Int = 0,
    val totalQuizCorrect: Int = 0
)

data class QuizQuestion(
    val promptEntry: DictionaryEntry,
    val askTamilMeaning: Boolean,
    val options: List<String>,
    val correctOptionIndex: Int
)
