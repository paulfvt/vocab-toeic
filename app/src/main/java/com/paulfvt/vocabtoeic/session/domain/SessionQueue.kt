package com.paulfvt.vocabtoeic.session.domain

import com.paulfvt.vocabtoeic.core.domain.AnswerResult
import com.paulfvt.vocabtoeic.review.domain.Rating

// Note déduite d'une réponse à un exercice autre que la flashcard.
fun ratingFor(result: AnswerResult, usedHint: Boolean = false): Rating = when {
    result == AnswerResult.WRONG -> Rating.AGAIN
    usedHint || result == AnswerResult.ALMOST -> Rating.HARD
    else -> Rating.GOOD
}

// File de la séance en cours : un mot raté revient quelques exercices plus loin, sous forme de flashcard pour le
// réapprendre (deux fois au plus, pour ne pas tourner en rond).
class SessionQueue(exercises: List<Exercise>) {
    private val pending = ArrayDeque(exercises)
    private val retries = mutableMapOf<String, Int>()

    var done: Int = 0
        private set

    val current: Exercise? get() = pending.firstOrNull()
    val remaining: Int get() = pending.size
    val isFinished: Boolean get() = pending.isEmpty()

    // failedIds : les mots (ou le piège) ratés dans l'exercice courant.
    fun next(failedIds: Set<String> = emptySet()) {
        val finished = pending.removeFirstOrNull() ?: return
        done++
        for (retry in retriesFor(finished, failedIds)) {
            pending.add(minOf(RETRY_DISTANCE, pending.size), retry)
        }
    }

    private fun retriesFor(exercise: Exercise, failedIds: Set<String>): List<Exercise> {
        val candidates: List<Pair<String, Exercise>> = when (exercise) {
            is Exercise.TrapChoice -> listOf(exercise.trap.reviewId to exercise)
            is Exercise.Grammar -> listOf(exercise.question.reviewId to exercise)
            is Exercise.Pairs -> exercise.words.map { it.id to Exercise.Flashcard(it, englishFirst = false) }
            is Exercise.Flashcard -> listOf(exercise.word.id to Exercise.Flashcard(exercise.word, englishFirst = false))
            is Exercise.Writing -> listOf(exercise.word.id to Exercise.Flashcard(exercise.word, englishFirst = false))
            is Exercise.Choice -> listOf(exercise.word.id to Exercise.Flashcard(exercise.word, englishFirst = false))
        }
        return candidates
            .filter { (id, _) -> id in failedIds && (retries[id] ?: 0) < MAX_RETRIES }
            .onEach { (id, _) -> retries[id] = (retries[id] ?: 0) + 1 }
            .map { it.second }
    }

    companion object {
        const val RETRY_DISTANCE = 3
        const val MAX_RETRIES = 2
    }
}
