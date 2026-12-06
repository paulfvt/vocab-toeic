package com.paulfvt.vocabtoeic.library.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulfvt.vocabtoeic.core.domain.normalizeForComparison
import com.paulfvt.vocabtoeic.library.data.LibraryRepository
import com.paulfvt.vocabtoeic.library.data.ThemeInfo
import com.paulfvt.vocabtoeic.review.domain.WordStatus
import com.paulfvt.vocabtoeic.session.domain.VocabWord
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ThemeProgress(val theme: ThemeInfo, val mastered: Int, val seen: Int, val total: Int)

data class WordRow(val word: VocabWord, val status: WordStatus)

data class LibraryUiState(
    val loading: Boolean = true,
    val query: String = "",
    val themes: List<ThemeProgress> = emptyList(),
    // Résultats de la recherche, seulement quand une recherche est en cours.
    val results: List<WordRow> = emptyList()
)

@HiltViewModel
class LibraryViewModel @Inject constructor(repository: LibraryRepository) : ViewModel() {
    private val query = MutableStateFlow("")

    val uiState: StateFlow<LibraryUiState> = combine(repository.observeLibrary(), query) { library, text ->
        val byTheme = library.words.groupBy { it.themeId }
        LibraryUiState(
            loading = false,
            query = text,
            themes = library.themes.map { theme ->
                val words = byTheme[theme.id].orEmpty()
                val statuses = words.map { WordStatus.of(library.states[it.id]) }
                ThemeProgress(
                    theme = theme,
                    mastered = statuses.count { it == WordStatus.MASTERED },
                    seen = statuses.count { it != WordStatus.NEW },
                    total = words.size
                )
            },
            results = if (text.isBlank()) {
                emptyList()
            } else {
                search(library.words, text).map { WordRow(it, WordStatus.of(library.states[it.id])) }
            }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun onQueryChange(text: String) {
        query.value = text
    }
}

// Recherche en anglais et en français, sans tenir compte des accents ; les mots qui commencent par la recherche
// passent en premier.
internal fun search(words: List<VocabWord>, text: String): List<VocabWord> {
    val needle = normalizeForComparison(text)
    if (needle.isEmpty()) return emptyList()
    val matches = words.filter { word ->
        (listOf(word.english) + word.translations).any { normalizeForComparison(it).contains(needle) }
    }
    return matches.sortedBy { word ->
        if ((listOf(word.english) + word.translations).any { normalizeForComparison(it).startsWith(needle) }) 0 else 1
    }.take(MAX_RESULTS)
}

private const val MAX_RESULTS = 50
