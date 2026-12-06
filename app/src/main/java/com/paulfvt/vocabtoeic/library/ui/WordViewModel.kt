package com.paulfvt.vocabtoeic.library.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.paulfvt.vocabtoeic.library.data.LibraryRepository
import com.paulfvt.vocabtoeic.navigation.WordRoute
import com.paulfvt.vocabtoeic.review.domain.ReviewState
import com.paulfvt.vocabtoeic.session.domain.VocabWord
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WordUiState(
    val loading: Boolean = true,
    val word: VocabWord? = null,
    val themeName: String = "",
    val state: ReviewState? = null
)

@HiltViewModel
class WordViewModel @Inject constructor(savedStateHandle: SavedStateHandle, private val repository: LibraryRepository) :
    ViewModel() {
    private val wordId: String = savedStateHandle.toRoute<WordRoute>().wordId

    val uiState: StateFlow<WordUiState> = repository.observeLibrary().map { library ->
        val word = library.words.firstOrNull { it.id == wordId }
        WordUiState(
            loading = false,
            word = word,
            themeName = library.themes.firstOrNull { it.id == word?.themeId }?.name.orEmpty(),
            state = library.states[wordId]
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WordUiState())

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteCustomWord(wordId)
            onDeleted()
        }
    }
}
