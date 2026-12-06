package com.paulfvt.vocabtoeic.grammar.domain

import com.paulfvt.vocabtoeic.review.domain.ReviewState
import com.paulfvt.vocabtoeic.session.domain.Exercise
import kotlin.random.Random

// Choisit les questions de grammaire : quelques-unes en fin de séance du jour, ou une série sur un seul thème.
class GrammarPlanner(private val topics: List<GrammarTopic>) {
    private val topicNames = topics.associate { it.id to it.name }

    // Séance du jour : les questions à revoir, puis quelques nouvelles prises à tour de rôle dans chaque thème.
    fun daily(
        states: Map<String, ReviewState>,
        // Questions vues pour la première fois aujourd'hui : rouvrir l'app ne redonne pas de nouvelles questions.
        firstSeenToday: Set<String>,
        today: Long,
        // Les mêmes réglages que pour les mots : 0 nouveau mot par jour = pas de nouvelle question non plus.
        allowNew: Boolean,
        maxLevel: Int,
        random: Random
    ): List<Exercise.Grammar> {
        val questions = topics.flatMap { it.questions }
        val due = questions
            .filter { question -> states[question.reviewId]?.let { it.dueEpochDay <= today } == true }
            .sortedBy { states.getValue(it.reviewId).dueEpochDay }
            .take(MAX_DUE_PER_DAY)
        val newToday = firstSeenToday.count { it.startsWith(GrammarQuestion.GRAMMAR_PREFIX) }
        val fresh = if (allowNew) {
            roundRobin(
                topics.map { topic ->
                    topic.questions.filter { it.reviewId !in states && it.level <= maxLevel }
                }
            )
                .take((NEW_PER_DAY - newToday).coerceAtLeast(0))
        } else {
            emptyList()
        }
        return (due + fresh).map { exercise(it, random) }
    }

    // Entraînement sur un thème : les questions à revoir ou les plus fragiles d'abord, puis des nouvelles.
    fun practice(topicId: String, states: Map<String, ReviewState>, size: Int, random: Random): List<Exercise.Grammar> {
        val questions = topics.firstOrNull { it.id == topicId }?.questions.orEmpty()
        val (seen, fresh) = questions.partition { it.reviewId in states }
        val weakest = seen.sortedWith(
            compareBy<GrammarQuestion>({ states.getValue(it.reviewId).intervalDays })
                .thenByDescending { states.getValue(it.reviewId).lapses }
        )
        // Moitié de questions déjà vues au plus, pour que l'entraînement fasse aussi découvrir.
        val fromSeen = weakest.take(if (fresh.isEmpty()) size else size / 2)
        val fromFresh = fresh.sortedBy { it.level }.take(size - fromSeen.size)
        val selection = fromSeen + fromFresh
        // S'il n'y a pas assez de nouvelles questions, on complète avec les autres questions déjà vues.
        val filler = weakest.drop(fromSeen.size).take(size - selection.size)
        return (selection + filler).shuffled(random).map { exercise(it, random) }
    }

    fun exercise(question: GrammarQuestion, random: Random) = Exercise.Grammar(
        question = question,
        topicName = topicNames[question.topicId].orEmpty(),
        sentence = question.gap,
        choices = question.choices.shuffled(random)
    )

    // Une question de chaque thème à tour de rôle, dans l'ordre du fichier : variété dès le premier jour.
    private fun roundRobin(lists: List<List<GrammarQuestion>>): List<GrammarQuestion> {
        val longest = lists.maxOfOrNull { it.size } ?: 0
        return (0 until longest).flatMap { index -> lists.mapNotNull { it.getOrNull(index) } }
    }

    companion object {
        const val NEW_PER_DAY = 3
        const val MAX_DUE_PER_DAY = 5
        const val PRACTICE_SIZE = 10
    }
}
