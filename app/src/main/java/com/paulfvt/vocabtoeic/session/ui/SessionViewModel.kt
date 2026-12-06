package com.paulfvt.vocabtoeic.session.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.paulfvt.vocabtoeic.core.domain.AnswerResult
import com.paulfvt.vocabtoeic.core.domain.Streak
import com.paulfvt.vocabtoeic.grammar.data.GrammarRepository
import com.paulfvt.vocabtoeic.grammar.domain.GrammarPlanner
import com.paulfvt.vocabtoeic.navigation.SessionRoute
import com.paulfvt.vocabtoeic.review.domain.Rating
import com.paulfvt.vocabtoeic.review.domain.ReviewState
import com.paulfvt.vocabtoeic.review.domain.WordStatus
import com.paulfvt.vocabtoeic.session.data.SessionRepository
import com.paulfvt.vocabtoeic.session.domain.Exercise
import com.paulfvt.vocabtoeic.session.domain.PlanSettings
import com.paulfvt.vocabtoeic.session.domain.SessionPlanner
import com.paulfvt.vocabtoeic.session.domain.SessionQueue
import com.paulfvt.vocabtoeic.session.domain.VocabWord
import com.paulfvt.vocabtoeic.session.domain.logName
import com.paulfvt.vocabtoeic.session.domain.ratingFor
import com.paulfvt.vocabtoeic.settings.data.AppSettings
import com.paulfvt.vocabtoeic.settings.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface SessionUiState {
    data object Loading : SessionUiState

    // Séance du jour déjà faite (ou rien à réviser ni à apprendre).
    data object NothingToDo : SessionUiState

    // step augmente à chaque exercice : il sert de clé à l'état local de l'écran d'exercice.
    data class Running(val step: Int, val progress: Float, val exercise: Exercise) : SessionUiState

    data class Finished(
        val correct: Int,
        val answered: Int,
        val newlyMastered: List<String>,
        // null en entraînement libre : la streak ne concerne que la séance du jour.
        val streak: Int?
    ) : SessionUiState
}

@HiltViewModel
class SessionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: SessionRepository,
    private val grammar: GrammarRepository,
    private val settings: SettingsRepository
) : ViewModel() {
    private val route = savedStateHandle.toRoute<SessionRoute>()
    private val themeId: String? = route.themeId
    private val grammarTopicId: String? = route.grammarTopicId

    // Séance du jour (et non entraînement libre sur un thème de mots ou de grammaire) : elle seule compte pour la streak.
    private val isDaily = themeId == null && grammarTopicId == null

    private val _uiState = MutableStateFlow<SessionUiState>(SessionUiState.Loading)
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private lateinit var queue: SessionQueue
    private var statesBefore: Map<String, ReviewState> = emptyMap()
    private var wordsById: Map<String, VocabWord> = emptyMap()

    // Mots ratés dans l'exercice affiché, connus dès la réponse et appliqués au passage à l'exercice suivant.
    private var pendingFailed: Set<String> = emptySet()
    private var answered = 0
    private var correct = 0

    init {
        viewModelScope.launch {
            val vocabulary = repository.loadVocabulary()
            wordsById = vocabulary.words.associateBy { it.id }
            statesBefore = repository.states()
            val topics = grammar.topics()
            val planner = SessionPlanner(vocabulary.words, vocabulary.traps, topics)
            val random = Random(System.nanoTime())
            val exercises = when {
                themeId != null -> planner.practice(themeId, statesBefore, PRACTICE_SIZE, random)
                grammarTopicId != null -> GrammarPlanner(topics)
                    .practice(grammarTopicId, statesBefore, GrammarPlanner.PRACTICE_SIZE, random)
                else -> planner.dailySession(
                    statesBefore,
                    repository.firstSeenToday(),
                    repository.today(),
                    settings.settings.first().toPlanSettings(),
                    random
                )
            }
            if (exercises.isEmpty()) {
                _uiState.value = SessionUiState.NothingToDo
            } else {
                queue = SessionQueue(exercises)
                publish()
            }
        }
    }

    fun rateFlashcard(rating: Rating) {
        val exercise = current() as? Exercise.Flashcard ?: return
        record(exercise, mapOf(exercise.word.id to rating))
        next()
    }

    fun submitPairs(failedIds: Set<String>) {
        val exercise = current() as? Exercise.Pairs ?: return
        record(exercise, exercise.words.associate { it.id to if (it.id in failedIds) Rating.AGAIN else Rating.GOOD })
        next()
    }

    fun submitWriting(result: AnswerResult, usedHint: Boolean) {
        val exercise = current() as? Exercise.Writing ?: return
        record(exercise, mapOf(exercise.word.id to ratingFor(result, usedHint)))
    }

    // Exercices à choix (phrase à trou, bonne forme, préposition, piège, grammaire).
    fun submitChoice(isCorrect: Boolean) {
        val exercise = current() ?: return
        val rating = if (isCorrect) Rating.GOOD else Rating.AGAIN
        record(exercise, exercise.reviewIds.associateWith { rating })
    }

    // « Continuer » après la correction affichée.
    fun next() {
        queue.next(pendingFailed)
        pendingFailed = emptySet()
        if (queue.isFinished) finish() else publish()
    }

    private fun current(): Exercise? = (uiState.value as? SessionUiState.Running)?.exercise

    private fun record(exercise: Exercise, ratings: Map<String, Rating>) {
        pendingFailed = ratings.filterValues { it == Rating.AGAIN }.keys
        // La flashcard est une auto-évaluation : elle ne compte pas dans le score.
        if (exercise !is Exercise.Flashcard) {
            answered += ratings.size
            correct += ratings.count { it.value != Rating.AGAIN }
        }
        viewModelScope.launch {
            ratings.forEach { (id, rating) -> repository.recordAnswer(id, exercise.logName, rating) }
        }
    }

    private fun publish() {
        val total = queue.done + queue.remaining
        _uiState.value = SessionUiState.Running(
            step = queue.done,
            progress = queue.done.toFloat() / total,
            exercise = queue.current!!
        )
    }

    private fun finish() {
        viewModelScope.launch {
            val statesAfter = repository.states()
            val mastered = statesAfter
                .filter { (id, state) ->
                    WordStatus.of(state) == WordStatus.MASTERED &&
                        WordStatus.of(statesBefore[id]) != WordStatus.MASTERED
                }
                .keys
                .mapNotNull { wordsById[it]?.english }
            val streak = if (isDaily) {
                repository.markTodayCompleted()
                Streak.current(repository.completedDays.first(), repository.today())
            } else {
                null
            }
            _uiState.value = SessionUiState.Finished(correct, answered, mastered, streak)
        }
    }

    private companion object {
        const val PRACTICE_SIZE = 20
    }
}

private fun AppSettings.toPlanSettings() = PlanSettings(
    newWordsPerDay = newWordsPerDay,
    maxReviews = maxReviews,
    themeIds = themeIds,
    maxLevel = maxLevel
)
