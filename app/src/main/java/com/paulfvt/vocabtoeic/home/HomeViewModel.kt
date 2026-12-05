package com.paulfvt.vocabtoeic.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulfvt.vocabtoeic.core.database.VocabDao
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(val themeCount: Int = 0, val wordCount: Int = 0)

@HiltViewModel
class HomeViewModel @Inject constructor(vocabDao: VocabDao) : ViewModel() {
    val uiState: StateFlow<HomeUiState> =
        combine(vocabDao.observeThemeCount(), vocabDao.observeWordCount(), ::HomeUiState)
            // Arrête d'observer la base 5 s après que l'écran n'est plus visible (le temps d'une rotation).
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
