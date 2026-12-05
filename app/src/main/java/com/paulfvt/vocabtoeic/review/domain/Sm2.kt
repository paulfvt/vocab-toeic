package com.paulfvt.vocabtoeic.review.domain

import kotlin.math.max
import kotlin.math.roundToInt

// Note donnée à une réponse. Les flashcards la demandent ; les autres exercices la déduisent de la réponse.
enum class Rating(val value: Int) {
    AGAIN(0),
    HARD(1),
    GOOD(2),
    EASY(3);

    companion object {
        fun fromValue(value: Int): Rating = entries.first { it.value == value }
    }
}

// État de répétition espacée d'un mot (ou d'un piège) déjà vu.
data class ReviewState(
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Double,
    // Jour de la prochaine révision, en jours depuis le 1er janvier 1970 (fuseau du téléphone).
    val dueEpochDay: Long,
    val lapses: Int
)

// Algorithme SM-2, dans la variante d'Anki : chaque bonne réponse multiplie l'intervalle par la « facilité » du mot,
// qui baisse quand le mot est difficile et monte quand il est facile.
object Sm2 {
    const val INITIAL_EASE = 2.5
    const val MIN_EASE = 1.3
    private const val HARD_FACTOR = 1.2
    private const val EASY_BONUS = 1.3

    fun schedule(previous: ReviewState?, rating: Rating, today: Long): ReviewState {
        val repetitions = previous?.repetitions ?: 0
        val interval = previous?.intervalDays ?: 0
        val ease = previous?.easeFactor ?: INITIAL_EASE
        val lapses = previous?.lapses ?: 0

        val next = when (rating) {
            // Raté : le mot repart de zéro et revient demain.
            Rating.AGAIN -> ReviewState(0, 1, max(MIN_EASE, ease - 0.2), 0, lapses + 1)
            Rating.HARD -> ReviewState(
                repetitions = repetitions + 1,
                intervalDays = if (repetitions == 0) 1 else max(interval + 1, (interval * HARD_FACTOR).roundToInt()),
                easeFactor = max(MIN_EASE, ease - 0.15),
                dueEpochDay = 0,
                lapses = lapses
            )
            Rating.GOOD -> ReviewState(
                repetitions = repetitions + 1,
                intervalDays = when (repetitions) {
                    0 -> 1
                    1 -> 3
                    else -> max(interval + 1, (interval * ease).roundToInt())
                },
                easeFactor = ease,
                dueEpochDay = 0,
                lapses = lapses
            )
            Rating.EASY -> ReviewState(
                repetitions = repetitions + 1,
                intervalDays = when (repetitions) {
                    0 -> 4
                    else -> max(interval + 2, (interval * ease * EASY_BONUS).roundToInt())
                },
                easeFactor = ease + 0.15,
                dueEpochDay = 0,
                lapses = lapses
            )
        }
        return next.copy(dueEpochDay = today + next.intervalDays)
    }
}

// Où en est un mot, pour l'affichage et les statistiques.
enum class WordStatus {
    NEW,
    LEARNING,
    REVIEWING,
    MASTERED;

    companion object {
        // Maîtrisé à partir de 21 jours d'intervalle (cahier des charges, § 4.2).
        const val MASTERED_INTERVAL = 21
        private const val REVIEWING_INTERVAL = 7

        fun of(state: ReviewState?): WordStatus = when {
            state == null -> NEW
            state.intervalDays >= MASTERED_INTERVAL -> MASTERED
            state.intervalDays >= REVIEWING_INTERVAL -> REVIEWING
            else -> LEARNING
        }
    }
}
