package com.paulfvt.vocabtoeic.library.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.paulfvt.vocabtoeic.core.domain.findDuplicate
import com.paulfvt.vocabtoeic.library.data.Library
import com.paulfvt.vocabtoeic.library.data.LibraryRepository
import com.paulfvt.vocabtoeic.library.data.ThemeInfo
import com.paulfvt.vocabtoeic.library.domain.CustomWordDraft
import com.paulfvt.vocabtoeic.library.domain.DraftCheck
import com.paulfvt.vocabtoeic.library.domain.checkDraft
import com.paulfvt.vocabtoeic.navigation.EditWordRoute
import com.paulfvt.vocabtoeic.session.domain.GapSentence
import com.paulfvt.vocabtoeic.session.domain.VocabWord
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditWordUiState(
    val loading: Boolean = true,
    val editing: Boolean = false,
    val draft: CustomWordDraft = CustomWordDraft(),
    val themes: List<ThemeInfo> = emptyList(),
    // Dernière erreur de validation, effacée dès que l'utilisateur modifie un champ.
    val error: DraftCheck? = null,
    // Mot déjà présent avec le même anglais, signalé dès la saisie, sans attendre « Enregistrer ».
    val duplicate: VocabWord? = null
)

@HiltViewModel
class EditWordViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LibraryRepository
) : ViewModel() {
    private val route = savedStateHandle.toRoute<EditWordRoute>()
    private val _uiState = MutableStateFlow(EditWordUiState())
    val uiState: StateFlow<EditWordUiState> = _uiState.asStateFlow()
    private var library: Library? = null

    init {
        viewModelScope.launch {
            val loaded = repository.observeLibrary().first()
            library = loaded
            val word = route.wordId?.let { id -> loaded.words.firstOrNull { it.id == id } }
            val draft = if (word == null) {
                CustomWordDraft(themeId = route.themeId ?: loaded.themes.firstOrNull()?.id.orEmpty())
            } else {
                CustomWordDraft(
                    english = word.english,
                    partOfSpeech = word.partOfSpeech,
                    translations = word.translations.joinToString(", "),
                    themeId = word.themeId,
                    example = word.exampleEnglish?.let(GapSentence::parse)?.full.orEmpty(),
                    exampleFrench = word.exampleFrench.orEmpty()
                )
            }
            _uiState.value =
                EditWordUiState(loading = false, editing = word != null, draft = draft, themes = loaded.themes)
        }
    }

    fun onDraftChange(draft: CustomWordDraft) {
        val words = library?.words.orEmpty().filter { it.id != route.wordId }
        val duplicate = if (draft.english.isBlank()) null else findDuplicate(draft.english.trim(), words) { it.english }
        _uiState.update { it.copy(draft = draft, error = null, duplicate = duplicate) }
    }

    fun save(onSaved: (String) -> Unit) {
        val words = library?.words ?: return
        val draft = uiState.value.draft
        when (val check = checkDraft(draft, words, editingId = route.wordId)) {
            is DraftCheck.Valid -> viewModelScope.launch {
                onSaved(repository.saveCustomWord(route.wordId, draft.partOfSpeech, draft.themeId, check))
            }
            else -> _uiState.update { it.copy(error = check) }
        }
    }
}
