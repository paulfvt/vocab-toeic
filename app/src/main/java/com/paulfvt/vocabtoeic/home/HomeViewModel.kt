package com.paulfvt.vocabtoeic.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulfvt.vocabtoeic.core.domain.Streak
import com.paulfvt.vocabtoeic.grammar.data.GrammarRepository
import com.paulfvt.vocabtoeic.review.domain.ReviewState
import com.paulfvt.vocabtoeic.review.domain.WordStatus
import com.paulfvt.vocabtoeic.session.data.SessionRepository
import com.paulfvt.vocabtoeic.session.data.Vocabulary
import com.paulfvt.vocabtoeic.session.domain.PlanSettings
import com.paulfvt.vocabtoeic.session.domain.SessionPlanner
import com.paulfvt.vocabtoeic.session.domain.isWordId
import com.paulfvt.vocabtoeic.settings.data.AppSettings
import com.paulfvt.vocabtoeic.settings.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val loading: Boolean = true,
    val today: LocalDate = LocalDate.now(),
    val streak: Int = 0,
    // Lundi → dimanche de la semaine en cours : séance faite ou non (null = jour à venir).
    val week: List<Boolean?> = emptyList(),
    val doneToday: Boolean = false,
    val reviewCount: Int = 0,
    val newCount: Int = 0,
    val minutes: Int = 0,
    val masteredCount: Int = 0,
    val wordCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: SessionRepository,
    private val grammar: GrammarRepository,
    settings: SettingsRepository
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeVocabulary(),
        repository.observeStates(),
        repository.completedDays,
        settings.settings
    ) { vocabulary, states, completedDays, appSettings ->
        Inputs(vocabulary, states, completedDays, appSettings)
    }.mapLatest { (vocabulary, states, completedDays, appSettings) ->
        val today = repository.today()
        // Même calcul que la séance, pour annoncer ce qui attend l'utilisateur (le tirage au sort ne change pas
        // le nombre de mots).
        val plan = SessionPlanner(vocabulary.words, vocabulary.traps, grammar.topics()).dailySession(
            states,
            repository.firstSeenToday(),
            today,
            PlanSettings(
                appSettings.newWordsPerDay,
                appSettings.maxReviews,
                appSettings.themeIds,
                appSettings.maxLevel
            ),
            Random(0)
        )
        // Seuls les mots sont comptés, pas les pièges ni la grammaire.
        val planned = plan.flatMap { it.reviewIds }.filter(::isWordId).toSet()
        val date = LocalDate.ofEpochDay(today)
        val monday = date.with(DayOfWeek.MONDAY)
        val wordIds = vocabulary.words.map { it.id }.toSet()
        HomeUiState(
            loading = false,
            today = date,
            streak = Streak.current(completedDays, today),
            week = (0L..6L).map { offset ->
                val day = monday.plusDays(offset).toEpochDay()
                if (day > today) null else day in completedDays
            },
            doneToday = today in completedDays,
            reviewCount = planned.count { it in states },
            newCount = planned.count { it !in states },
            minutes = SessionPlanner.estimatedMinutes(plan),
            masteredCount = states.count { (id, state) ->
                id in wordIds && WordStatus.of(state) == WordStatus.MASTERED
            },
            wordCount = vocabulary.words.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private data class Inputs(
        val vocabulary: Vocabulary,
        val states: Map<String, ReviewState>,
        val completedDays: Set<Long>,
        val settings: AppSettings
    )
}
