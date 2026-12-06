package com.paulfvt.vocabtoeic.session.domain

import com.paulfvt.vocabtoeic.grammar.domain.GrammarQuestion

// Un écran de la séance. reviewIds : les mots (ou le piège) dont la répétition espacée dépend de la réponse.
sealed interface Exercise {
    val reviewIds: List<String>

    data class Flashcard(val word: VocabWord, val englishFirst: Boolean) : Exercise {
        override val reviewIds get() = listOf(word.id)
    }

    data class Pairs(val words: List<VocabWord>) : Exercise {
        override val reviewIds get() = words.map { it.id }
    }

    data class Writing(val word: VocabWord) : Exercise {
        override val reviewIds get() = listOf(word.id)
    }

    // Phrase à trou façon Part 5 (GAP_FILL), bonne forme du mot (WORD_FORM) ou préposition (PREPOSITION).
    data class Choice(val kind: ChoiceKind, val word: VocabWord, val sentence: GapSentence, val choices: List<String>) :
        Exercise {
        override val reviewIds get() = listOf(word.id)
    }

    data class TrapChoice(val trap: Trap, val item: TrapItem, val sentence: GapSentence, val choices: List<String>) :
        Exercise {
        override val reviewIds get() = listOf(trap.reviewId)
    }

    data class Grammar(
        val question: GrammarQuestion,
        val topicName: String,
        val sentence: GapSentence,
        val choices: List<String>
    ) : Exercise {
        override val reviewIds get() = listOf(question.reviewId)
    }
}

enum class ChoiceKind { GAP_FILL, WORD_FORM, PREPOSITION }

// Nom enregistré dans review_log pour chaque type d'exercice.
val Exercise.logName: String
    get() = when (this) {
        is Exercise.Flashcard -> "flashcard"
        is Exercise.Pairs -> "pairs"
        is Exercise.Writing -> "writing"
        is Exercise.Choice -> when (kind) {
            ChoiceKind.GAP_FILL -> "gap_fill"
            ChoiceKind.WORD_FORM -> "word_form"
            ChoiceKind.PREPOSITION -> "preposition"
        }
        is Exercise.TrapChoice -> "trap"
        is Exercise.Grammar -> "grammar"
    }
