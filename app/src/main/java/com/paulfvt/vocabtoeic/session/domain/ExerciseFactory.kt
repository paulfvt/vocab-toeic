package com.paulfvt.vocabtoeic.session.domain

import com.paulfvt.vocabtoeic.core.domain.normalizeForComparison
import kotlin.random.Random

// Construit les exercices à choix et leurs mauvais choix à partir de tout le vocabulaire.
class ExerciseFactory(private val allWords: List<VocabWord>, traps: List<Trap>) {
    // Pour chaque mot (forme normalisée), les mots qu'on confond avec lui, tirés des pièges.
    private val confusables: Map<String, List<String>> = traps
        .flatMap { trap -> trap.items.map { item -> item.english to trap.items.map { it.english } - item.english } }
        .groupBy({ normalizeForComparison(it.first) }, { it.second })
        .mapValues { (_, lists) -> lists.flatten() }

    fun canGapFill(word: VocabWord): Boolean = word.exampleEnglish?.let(GapSentence::parse) != null

    fun canWordForm(word: VocabWord): Boolean = canGapFill(word) && word.family.size >= 2

    fun canPreposition(word: VocabWord): Boolean = word.preposition?.let { GapSentence.parse(it.sentence) } != null

    // Phrase à trou : les mauvais choix viennent d'abord de la famille du mot (le piège de forme de la Part 5), puis
    // des mots qu'on confond avec lui, puis des mots du même thème et de même nature, puis du reste.
    fun gapFill(word: VocabWord, random: Random): Exercise.Choice? {
        val sentence = word.exampleEnglish?.let(GapSentence::parse) ?: return null
        val sameTheme = allWords.filter { it.themeId == word.themeId && it.partOfSpeech == word.partOfSpeech }
        val samePos = allWords.filter { it.partOfSpeech == word.partOfSpeech }
        val candidates = word.family.map { it.english }.shuffled(random) +
            confusables[normalizeForComparison(word.english)].orEmpty().shuffled(random) +
            sameTheme.map { it.english }.shuffled(random) +
            samePos.map { it.english }.shuffled(random) +
            // Dernier recours (mot personnel d'une nature rare) : n'importe quel autre mot.
            allWords.map { it.english }.shuffled(random)
        val wrong = pickDistinct(candidates, exclude = listOf(sentence.answer, word.english), count = WRONG_CHOICES)
        if (wrong.size < WRONG_CHOICES) return null
        return Exercise.Choice(ChoiceKind.GAP_FILL, word, sentence, (wrong + sentence.answer).shuffled(random))
    }

    // Bonne forme : tous les choix sont de la même famille (employ, employee, employment, employable).
    fun wordForm(word: VocabWord, random: Random): Exercise.Choice? {
        if (!canWordForm(word)) return null
        val sentence = GapSentence.parse(word.exampleEnglish!!)!!
        val wrong = pickDistinct(
            word.family.map { it.english }.shuffled(random),
            exclude = listOf(sentence.answer),
            count = WRONG_CHOICES
        )
        if (wrong.size < 2) return null
        return Exercise.Choice(ChoiceKind.WORD_FORM, word, sentence, (wrong + sentence.answer).shuffled(random))
    }

    fun preposition(word: VocabWord, random: Random): Exercise.Choice? {
        val sentence = word.preposition?.let { GapSentence.parse(it.sentence) } ?: return null
        val wrong = pickDistinct(PREPOSITIONS.shuffled(random), exclude = listOf(sentence.answer), WRONG_CHOICES)
        return Exercise.Choice(ChoiceKind.PREPOSITION, word, sentence, (wrong + sentence.answer).shuffled(random))
    }

    // Piège : une phrase d'un des mots du groupe, à compléter parmi les mots du groupe.
    fun trap(trap: Trap, random: Random): Exercise.TrapChoice? {
        val item = trap.items.random(random)
        val sentence = GapSentence.parse(item.sentence) ?: return null
        return Exercise.TrapChoice(trap, item, sentence, trap.items.map { it.english }.shuffled(random))
    }

    private fun pickDistinct(candidates: List<String>, exclude: List<String>, count: Int): List<String> {
        val seen = exclude.map(::normalizeForComparison).toMutableSet()
        val picked = mutableListOf<String>()
        for (candidate in candidates) {
            if (picked.size == count) break
            if (seen.add(normalizeForComparison(candidate))) picked += candidate
        }
        return picked
    }

    companion object {
        const val WRONG_CHOICES = 3
        val PREPOSITIONS = listOf("to", "for", "with", "of", "on", "in", "at", "from", "by", "about", "into", "against")
    }
}
