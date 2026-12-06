package com.paulfvt.vocabtoeic.grammar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.core.designsystem.component.Overline
import com.paulfvt.vocabtoeic.core.designsystem.component.PrimaryButton
import com.paulfvt.vocabtoeic.core.designsystem.component.VocabCard
import com.paulfvt.vocabtoeic.core.designsystem.theme.VocabTheme
import com.paulfvt.vocabtoeic.grammar.domain.GrammarPlanner
import com.paulfvt.vocabtoeic.library.ui.BackTopBar

@Composable
fun GrammarScreen(onOpenTopic: (String) -> Unit, viewModel: GrammarViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item { Text(stringResource(R.string.grammar_title), style = MaterialTheme.typography.headlineMedium) }
        item {
            Text(
                stringResource(R.string.grammar_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(state.topics, key = { it.topic.id }) { progress ->
            VocabCard(onClick = { onOpenTopic(progress.topic.id) }) {
                Text(progress.topic.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    progress.topic.summary,
                    style = VocabTheme.exampleStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                TopicProgressBar(progress, Modifier.padding(top = 10.dp))
            }
        }
    }
}

@Composable
private fun TopicProgressBar(progress: TopicProgress, modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.grammar_progress, progress.mastered, progress.total, progress.seen),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(bottom = 8.dp)
    )
    LinearProgressIndicator(
        progress = { if (progress.total == 0) 0f else progress.mastered.toFloat() / progress.total },
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        drawStopIndicator = {},
        gapSize = 0.dp,
        modifier = Modifier.fillMaxWidth().height(4.dp)
    )
}

@Composable
fun GrammarTopicScreen(
    onBack: () -> Unit,
    onPractice: (String) -> Unit,
    viewModel: GrammarTopicViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val progress = state.progress
    Scaffold(topBar = { BackTopBar(progress?.topic?.name.orEmpty(), onBack) }) { padding ->
        if (progress == null) return@Scaffold
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            item {
                VocabCard { TopicProgressBar(progress) }
            }
            item {
                PrimaryButton(
                    stringResource(R.string.grammar_practice, GrammarPlanner.PRACTICE_SIZE),
                    onClick = { onPractice(viewModel.topicId) }
                )
            }
            item { Overline(stringResource(R.string.grammar_rules), Modifier.padding(top = 8.dp)) }
            items(progress.topic.rules, key = { it.title }) { rule ->
                VocabCard {
                    Text(rule.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        rule.text,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        "« ${rule.example} »",
                        style = VocabTheme.exampleStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}
