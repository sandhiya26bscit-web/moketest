package com.translia.dictionary.domain.util

import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.QuizQuestion
import kotlin.random.Random

object QuizGenerator {

    fun generateQuestions(
        entries: List<DictionaryEntry>,
        count: Int = 8,
        random: Random = Random.Default
    ): List<QuizQuestion> {
        if (entries.size < 4) return emptyList()

        val selected = entries.shuffled(random).take(count.coerceAtMost(entries.size))
        return selected.mapIndexed { index, target ->
            val askTamilMeaning = index % 2 == 0
            val distractors = entries
                .asSequence()
                .filter { it.id != target.id }
                .map { if (askTamilMeaning) it.tamilWord else it.englishWord }
                .filter { it != (if (askTamilMeaning) target.tamilWord else target.englishWord) }
                .distinct()
                .toList()
                .shuffled(random)
                .take(3)

            val correctText = if (askTamilMeaning) target.tamilWord else target.englishWord
            val options = (distractors + correctText).shuffled(random)
            val correctIndex = options.indexOf(correctText)

            QuizQuestion(
                promptEntry = target,
                askTamilMeaning = askTamilMeaning,
                options = options,
                correctOptionIndex = correctIndex
            )
        }
    }
}
