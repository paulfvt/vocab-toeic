package com.paulfvt.vocabtoeic.library.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.library.data.LibraryRepository
import com.paulfvt.vocabtoeic.review.domain.WordStatus
import com.paulfvt.vocabtoeic.session.domain.isCustom
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class MyWordsViewModel @Inject constructor(repository: LibraryRepository) : ViewModel() {
    // null pendant le chargement.
    val words: StateFlow<List<WordRow>?> = repository.observeLibrary().map { library ->
        // Les plus récents en premier.
        library.words.filter { it.isCustom }.reversed().map { WordRow(it, WordStatus.of(library.states[it.id])) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

// Liste des mots ajoutés par l'utilisateur, ouverte depuis les Réglages.
@Composable
fun MyWordsScreen(
    onBack: () -> Unit,
    onOpenWord: (String) -> Unit,
    onAddWord: () -> Unit,
    viewModel: MyWordsViewModel = hiltViewModel()
) {
    val words by viewModel.words.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { BackTopBar(stringResource(R.string.settings_my_words), onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddWord,
                icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
                text = { Text(stringResource(R.string.library_add)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { padding ->
        val list = words ?: return@Scaffold
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 96.dp),
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            if (list.isEmpty()) {
                item {
                    Text(stringResource(R.string.my_words_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(list, key = { it.word.id }) { row -> WordListItem(row) { onOpenWord(row.word.id) } }
        }
    }
}
