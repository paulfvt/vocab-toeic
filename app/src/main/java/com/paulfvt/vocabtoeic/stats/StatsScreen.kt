package com.paulfvt.vocabtoeic.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.core.designsystem.component.Overline
import com.paulfvt.vocabtoeic.core.designsystem.component.VocabCard
import com.paulfvt.vocabtoeic.library.ui.StatusLabel
import com.paulfvt.vocabtoeic.library.ui.statusText
import com.paulfvt.vocabtoeic.review.domain.WordStatus

@Composable
fun StatsScreen(onOpenWord: (String) -> Unit, viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.stats_title), style = MaterialTheme.typography.headlineMedium)
        if (state.loading) return@Column

        VocabCard {
            Overline(stringResource(R.string.stats_words))
            WordStatus.entries.reversed().forEach { status ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        statusText(status),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Text(state.byStatus[status]?.toString() ?: "0", style = MaterialTheme.typography.headlineSmall)
                }
            }
        }
        VocabCard {
            Overline(stringResource(R.string.stats_accuracy))
            val accuracy = state.accuracy30Days
            if (accuracy == null) {
                Text(
                    stringResource(R.string.stats_no_answer),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            } else {
                Text(
                    stringResource(R.string.stats_accuracy_value, accuracy),
                    style = MaterialTheme.typography.displaySmall
                )
                Text(
                    pluralStringResource(R.plurals.stats_answers, state.answers30Days, state.answers30Days),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (state.mostMissed.isNotEmpty()) {
            VocabCard {
                Overline(stringResource(R.string.stats_most_missed))
                state.mostMissed.forEach { (row, lapses) ->
                    Surface(
                        onClick = { onOpenWord(row.word.id) },
                        color = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(row.word.english, style = MaterialTheme.typography.titleLarge)
                                StatusLabel(row.status)
                            }
                            Text(
                                pluralStringResource(R.plurals.stats_lapses, lapses, lapses),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
