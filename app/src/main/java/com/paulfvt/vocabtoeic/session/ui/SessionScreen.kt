package com.paulfvt.vocabtoeic.session.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.core.designsystem.component.PrimaryButton
import com.paulfvt.vocabtoeic.session.domain.Exercise

@Composable
fun SessionScreen(onClose: () -> Unit, viewModel: SessionViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold { padding ->
        Box(Modifier.fillMaxSize().padding(padding).imePadding()) {
            when (val current = state) {
                SessionUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                SessionUiState.NothingToDo -> NothingToDo(onClose)
                is SessionUiState.Finished -> FinishedScreen(current, onClose)
                is SessionUiState.Running -> Column(Modifier.fillMaxSize()) {
                    SessionTopBar(current.progress, onClose)
                    Box(Modifier.weight(1f).padding(horizontal = 20.dp)) {
                        RunningExercise(current, viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun RunningExercise(state: SessionUiState.Running, viewModel: SessionViewModel) {
    // La clé « step » remet à zéro l'état local de l'écran à chaque nouvel exercice, même si c'est le même mot.
    androidx.compose.runtime.key(state.step) {
        when (val exercise = state.exercise) {
            is Exercise.Flashcard -> FlashcardExercise(exercise, viewModel::rateFlashcard)
            is Exercise.Pairs -> PairsExercise(exercise, state.step, viewModel::submitPairs)
            is Exercise.Writing -> WritingExercise(exercise, viewModel::submitWriting, viewModel::next)
            is Exercise.Choice -> ChoiceExercise(exercise, viewModel::submitChoice, viewModel::next)
            is Exercise.TrapChoice -> TrapExercise(exercise, viewModel::submitChoice, viewModel::next)
            is Exercise.Grammar -> GrammarExercise(exercise, viewModel::submitChoice, viewModel::next)
        }
    }
}

@Composable
private fun SessionTopBar(progress: Float, onClose: () -> Unit) {
    val progressLabel = stringResource(R.string.session_progress)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp, end = 20.dp)) {
        IconButton(onClick = onClose) {
            Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.session_close))
        }
        LinearProgressIndicator(
            progress = { progress },
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            drawStopIndicator = {},
            gapSize = 0.dp,
            modifier = Modifier.weight(1f).height(6.dp).semantics { contentDescription = progressLabel }
        )
    }
}

@Composable
private fun NothingToDo(onClose: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.session_nothing_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.session_nothing_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, bottom = 32.dp)
        )
        PrimaryButton(stringResource(R.string.session_back_home), onClose)
    }
}

// Zone du bas commune aux exercices : correction éventuelle puis bouton principal.
@Composable
internal fun ExerciseFooter(feedback: (@Composable () -> Unit)?, button: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        feedback?.invoke()
        button()
    }
}
