package com.paulfvt.vocabtoeic.library.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.core.designsystem.component.PrimaryButton
import com.paulfvt.vocabtoeic.core.designsystem.component.VocabCard
import com.paulfvt.vocabtoeic.core.designsystem.theme.VocabTheme
import com.paulfvt.vocabtoeic.review.domain.WordStatus

@Composable
fun LibraryScreen(
    onOpenTheme: (String) -> Unit,
    onOpenWord: (String) -> Unit,
    onAddWord: () -> Unit,
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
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
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            item { Text(stringResource(R.string.library_title), style = MaterialTheme.typography.headlineMedium) }
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = { Text(stringResource(R.string.library_search)) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (state.query.isNotBlank()) {
                if (state.results.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.library_no_result),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(state.results, key = { it.word.id }) { row -> WordListItem(row) { onOpenWord(row.word.id) } }
            } else {
                items(state.themes, key = { it.theme.id }) { progress ->
                    VocabCard(onClick = { onOpenTheme(progress.theme.id) }) {
                        Text(progress.theme.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            stringResource(
                                R.string.library_theme_progress,
                                progress.mastered,
                                progress.seen,
                                progress.total
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                        )
                        LinearProgressIndicator(
                            progress = {
                                if (progress.total ==
                                    0
                                ) {
                                    0f
                                } else {
                                    progress.mastered.toFloat() / progress.total
                                }
                            },
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            drawStopIndicator = {},
                            gapSize = 0.dp,
                            modifier = Modifier.fillMaxWidth().height(4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WordListItem(row: WordRow, onClick: () -> Unit) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(row.word.english, style = MaterialTheme.typography.titleLarge)
                    Text(
                        row.word.translations.joinToString(", "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusLabel(row.status)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
fun StatusLabel(status: WordStatus, modifier: Modifier = Modifier) {
    val color = when (status) {
        WordStatus.MASTERED -> VocabTheme.extraColors.success
        WordStatus.NEW -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.primary
    }
    Text(statusText(status), style = MaterialTheme.typography.labelSmall, color = color, modifier = modifier)
}

@Composable
fun statusText(status: WordStatus): String = stringResource(
    when (status) {
        WordStatus.NEW -> R.string.status_new
        WordStatus.LEARNING -> R.string.status_learning
        WordStatus.REVIEWING -> R.string.status_reviewing
        WordStatus.MASTERED -> R.string.status_mastered
    }
).uppercase()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackTopBar(title: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

@Composable
fun ThemeScreen(
    onBack: () -> Unit,
    onPractice: (String) -> Unit,
    onOpenWord: (String) -> Unit,
    onAddWord: (String) -> Unit,
    viewModel: ThemeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            BackTopBar(state.name, onBack) {
                IconButton(onClick = { onAddWord(viewModel.themeId) }) {
                    Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.library_add))
                }
            }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            item {
                PrimaryButton(
                    stringResource(R.string.theme_practice),
                    onClick = { onPractice(viewModel.themeId) },
                    enabled = state.words.isNotEmpty(),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(state.words, key = { it.word.id }) { row -> WordListItem(row) { onOpenWord(row.word.id) } }
        }
    }
}
