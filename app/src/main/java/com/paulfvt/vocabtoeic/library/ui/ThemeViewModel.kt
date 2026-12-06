package com.paulfvt.vocabtoeic.library.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.paulfvt.vocabtoeic.library.data.LibraryRepository
import com.paulfvt.vocabtoeic.navigation.ThemeRoute
import com.paulfvt.vocabtoeic.review.domain.WordStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ThemeUiState(val loading: Boolean = true, val name: String = "", val words: List<WordRow> = emptyList())

@HiltViewModel
class ThemeViewModel @Inject constructor(savedStateHandle: SavedStateHandle, repository: LibraryRepository) :
    ViewModel() {
    val themeId: String = savedStateHandle.toRoute<ThemeRoute>().themeId

    val uiState: StateFlow<ThemeUiState> = repository.observeLibrary().map { library ->
        ThemeUiState(
            loading = false,
            name = library.themes.firstOrNull { it.id == themeId }?.name.orEmpty(),
            words = library.words
                .filter { it.themeId == themeId }
                .map { WordRow(it, WordStatus.of(library.states[it.id])) }
                .sortedBy { it.word.english.lowercase() }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeUiState())
}
