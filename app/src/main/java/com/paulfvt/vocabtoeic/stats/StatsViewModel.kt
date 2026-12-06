package com.paulfvt.vocabtoeic.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulfvt.vocabtoeic.core.database.ReviewDao
import com.paulfvt.vocabtoeic.library.data.LibraryRepository
import com.paulfvt.vocabtoeic.library.ui.WordRow
import com.paulfvt.vocabtoeic.review.domain.WordStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.Duration
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val loading: Boolean = true,
    val byStatus: Map<WordStatus, Int> = emptyMap(),
    val answers30Days: Int = 0,
    // Part des réponses justes sur 30 jours, de 0 à 100 ; null sans réponse.
    val accuracy30Days: Int? = null,
    val mostMissed: List<Pair<WordRow, Int>> = emptyList()
)

@HiltViewModel
class StatsViewModel @Inject constructor(library: LibraryRepository, reviewDao: ReviewDao, clock: Clock) : ViewModel() {
    private val since = clock.millis() - Duration.ofDays(30).toMillis()

    val uiState: StateFlow<StatsUiState> = combine(
        library.observeLibrary(),
        reviewDao.observeRatingsSince(since)
    ) { lib, ratings ->
        val statuses = lib.words.associate { it.id to WordStatus.of(lib.states[it.id]) }
        StatsUiState(
            loading = false,
            byStatus = WordStatus.entries.associateWith { status -> statuses.values.count { it == status } },
            answers30Days = ratings.size,
            accuracy30Days = if (ratings.isEmpty()) null else ratings.count { it > 0 } * 100 / ratings.size,
            mostMissed = lib.words
                .mapNotNull { word -> lib.states[word.id]?.lapses?.takeIf { it > 0 }?.let { word to it } }
                .sortedByDescending { it.second }
                .take(MOST_MISSED)
                .map { (word, lapses) -> WordRow(word, statuses.getValue(word.id)) to lapses }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())

    private companion object {
        const val MOST_MISSED = 10
    }
}
