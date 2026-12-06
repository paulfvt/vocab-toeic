package com.paulfvt.vocabtoeic.session.domain

import com.paulfvt.vocabtoeic.core.domain.normalizeForComparison
import com.paulfvt.vocabtoeic.grammar.domain.GrammarPlanner
import com.paulfvt.vocabtoeic.grammar.domain.GrammarTopic
import com.paulfvt.vocabtoeic.review.domain.ReviewState
import kotlin.random.Random

data class PlanSettings(
    val newWordsPerDay: Int = 10,
    val maxReviews: Int = 100,
    // Thèmes d'où viennent les nouveaux mots ; vide = tous. Les mots déjà vus sont toujours révisés, quel que soit
    // leur thème, pour ne pas les oublier.
    val themeIds: Set<String> = emptySet(),
    val maxLevel: Int = 3
)

// Compose la séance du jour : les révisions dues, puis les nouveaux mots présentés par groupes de 5 (flashcards)
// et aussitôt revus en paires à relier.
class SessionPlanner(
    private val words: List<VocabWord>,
    private val traps: List<Trap>,
    grammar: List<GrammarTopic> = emptyList(),
    private val factory: ExerciseFactory = ExerciseFactory(words, traps)
) {
    private val grammarPlanner = GrammarPlanner(grammar)

    fun dailySession(
        states: Map<String, ReviewState>,
        // Mots et pièges vus pour la première fois aujourd'hui : rouvrir l'app ne redonne pas 10 nouveaux mots.
        firstSeenToday: Set<String>,
        today: Long,
        settings: PlanSettings,
        random: Random
    ): List<Exercise> {
        val due = words
            .filter { word -> states[word.id]?.let { it.dueEpochDay <= today } == true }
            .sortedWith(compareBy({ states.getValue(it.id).dueEpochDay }, { -states.getValue(it.id).lapses }))
            .take(settings.maxReviews)

        val newToday = firstSeenToday.count { isWordId(it) }
        val newWords = words
            .filter { it.id !in states }
            .filter { settings.themeIds.isEmpty() || it.themeId in settings.themeIds }
            .filter { it.level <= settings.maxLevel }
            // Tri stable : à niveau égal, l'ordre du vocabulaire (thème par thème) est gardé.
            .sortedBy { it.level }
            .take((settings.newWordsPerDay - newToday).coerceAtLeast(0))

        // Pièges puis grammaire en fin de séance : le premier jour, on commence par les nouveaux mots.
        return reviewExercises(due, states, random) +
            newWordExercises(newWords, random) +
            trapExercises(states, firstSeenToday, today, settings, random) +
            grammarPlanner.daily(
                states,
                firstSeenToday,
                today,
                allowNew = settings.newWordsPerDay > 0,
                maxLevel = settings.maxLevel,
                random = random
            )
    }

    // Entraînement libre sur un thème : les mots les plus fragiles d'abord, plus quelques nouveaux.
    fun practice(themeId: String, states: Map<String, ReviewState>, size: Int, random: Random): List<Exercise> {
        val themeWords = words.filter { it.themeId == themeId }
        val seen = themeWords.filter { it.id in states }
            .sortedWith(compareBy({ states.getValue(it.id).intervalDays }, { -states.getValue(it.id).lapses }))
            .take(size)
        val fresh = themeWords.filter { it.id !in states }.take((size - seen.size).coerceAtMost(MAX_NEW_IN_PRACTICE))
        return reviewExercises(seen, states, random) + newWordExercises(fresh, random)
    }

    private fun reviewExercises(
        due: List<VocabWord>,
        states: Map<String, ReviewState>,
        random: Random
    ): List<Exercise> {
        val forPairs = mutableListOf<VocabWord>()
        val single = mutableListOf<Exercise>()
        for (word in due) {
            val repetitions = states[word.id]?.repetitions ?: 0
            when (val kind = chooseKind(word, repetitions, random)) {
                Kind.PAIRS -> forPairs += word
                else -> single += build(word, kind, random)
            }
        }
        val (pairs, leftovers) = groupPairs(forPairs)
        return (single + pairs + leftovers.map { Exercise.Flashcard(it, random.nextBoolean()) }).shuffled(random)
    }

    private fun newWordExercises(newWords: List<VocabWord>, random: Random): List<Exercise> =
        newWords.chunked(PAIRS_SIZE).flatMap { chunk ->
            val intro = chunk.map { Exercise.Flashcard(it, englishFirst = true) }
            val (pairs, leftovers) = groupPairs(chunk)
            // Groupe trop petit pour des paires : chaque mot est revu en phrase à trou, sinon en flashcard inversée.
            val followUp = pairs + leftovers.map { factory.gapFill(it, random) ?: Exercise.Flashcard(it, false) }
            intro + followUp
        }

    private fun trapExercises(
        states: Map<String, ReviewState>,
        firstSeenToday: Set<String>,
        today: Long,
        settings: PlanSettings,
        random: Random
    ): List<Exercise> {
        val due = traps
            .filter { trap -> states[trap.reviewId]?.let { it.dueEpochDay <= today } == true }
            .sortedBy { states.getValue(it.reviewId).dueEpochDay }
            .take(MAX_DUE_TRAPS)
        val newAlreadyToday = firstSeenToday.any { it.startsWith(Trap.TRAP_PREFIX) }
        val fresh = if (newAlreadyToday || settings.newWordsPerDay == 0) {
            emptyList()
        } else {
            traps.filter { it.reviewId !in states }.take(1)
        }
        return (due + fresh).mapNotNull { factory.trap(it, random) }
    }

    private fun chooseKind(word: VocabWord, repetitions: Int, random: Random): Kind {
        val choices = when {
            // Mot tout juste appris ou raté : on le reconnaît d'abord.
            repetitions <= 1 -> listOf(Kind.PAIRS, Kind.FLASHCARD)
            // Puis on le comprend en contexte.
            repetitions == 2 -> contextKinds(word).ifEmpty { listOf(Kind.FLASHCARD) }
            // Enfin on sait l'écrire, ou on le revoit en contexte.
            else -> listOf(Kind.WRITING, Kind.WRITING, Kind.FLASHCARD) + contextKinds(word)
        }
        return choices.random(random)
    }

    private fun contextKinds(word: VocabWord): List<Kind> = buildList {
        if (factory.canGapFill(word)) add(Kind.GAP_FILL)
        if (factory.canWordForm(word)) add(Kind.WORD_FORM)
        if (factory.canPreposition(word)) add(Kind.PREPOSITION)
    }

    private fun build(word: VocabWord, kind: Kind, random: Random): Exercise = when (kind) {
        Kind.WRITING -> Exercise.Writing(word)
        Kind.GAP_FILL -> factory.gapFill(word, random)
        Kind.WORD_FORM -> factory.wordForm(word, random)
        Kind.PREPOSITION -> factory.preposition(word, random)
        Kind.FLASHCARD, Kind.PAIRS -> null
    } ?: Exercise.Flashcard(word, random.nextBoolean())

    // Groupes de paires à relier sans ambiguïté : pas deux fois le même mot anglais ni deux mots qui partagent une
    // traduction dans un groupe (« applicant » et « candidate » se traduisent tous deux par « candidat »). Les mots qui restent
    // (groupe de moins de 3) sont renvoyés à part.
    internal fun groupPairs(candidates: List<VocabWord>): Pair<List<Exercise.Pairs>, List<VocabWord>> {
        val groups = mutableListOf<MutableList<VocabWord>>()
        for (word in candidates) {
            val group = groups.firstOrNull { group ->
                group.size < PAIRS_SIZE && group.none { conflicts(it, word) }
            }
            if (group != null) group += word else groups += mutableListOf(word)
        }
        val (complete, tooSmall) = groups.partition { it.size >= MIN_PAIRS }
        return complete.map { Exercise.Pairs(it) } to tooSmall.flatten()
    }

    // Deux mots en conflit : même mot anglais, ou une traduction en commun (« agreement » : accord, contrat ;
    // « contract » : contrat) qui rendrait l'association ambiguë.
    private fun conflicts(a: VocabWord, b: VocabWord): Boolean =
        normalizeForComparison(a.english) == normalizeForComparison(b.english) ||
            a.translations.map(::normalizeForComparison).intersect(b.translations.map(::normalizeForComparison).toSet())
                .isNotEmpty()

    private enum class Kind { FLASHCARD, PAIRS, WRITING, GAP_FILL, WORD_FORM, PREPOSITION }

    companion object {
        const val PAIRS_SIZE = 5
        const val MIN_PAIRS = 3
        const val MAX_DUE_TRAPS = 3
        const val MAX_NEW_IN_PRACTICE = 5

        // Durée moyenne d'un exercice, pour annoncer la durée de la séance sur l'accueil.
        const val SECONDS_PER_EXERCISE = 15

        fun estimatedMinutes(exercises: List<Exercise>): Int {
            val seconds = exercises.sumOf { if (it is Exercise.Pairs) it.words.size * 6 else SECONDS_PER_EXERCISE }
            return ((seconds + 59) / 60).coerceAtLeast(if (exercises.isEmpty()) 0 else 1)
        }
    }
}
