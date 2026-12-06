package com.paulfvt.vocabtoeic.library.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.core.designsystem.component.Overline
import com.paulfvt.vocabtoeic.core.designsystem.component.PrimaryButton
import com.paulfvt.vocabtoeic.core.designsystem.component.SecondaryButton
import com.paulfvt.vocabtoeic.core.designsystem.component.VocabCard
import com.paulfvt.vocabtoeic.core.designsystem.theme.VocabTheme
import com.paulfvt.vocabtoeic.library.domain.DraftCheck
import com.paulfvt.vocabtoeic.review.domain.WordStatus
import com.paulfvt.vocabtoeic.session.domain.GapSentence
import com.paulfvt.vocabtoeic.session.domain.isCustom
import com.paulfvt.vocabtoeic.session.ui.partOfSpeechLabel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordScreen(onBack: () -> Unit, onEdit: (String) -> Unit, viewModel: WordViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val word = state.word
    Scaffold(
        topBar = {
            BackTopBar(state.themeName, onBack) {
                if (word?.isCustom == true) {
                    IconButton(onClick = { onEdit(word.id) }) {
                        Icon(
                            painterResource(R.drawable.ic_edit),
                            contentDescription = stringResource(R.string.word_edit)
                        )
                    }
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(
                            painterResource(R.drawable.ic_delete),
                            contentDescription = stringResource(R.string.word_delete)
                        )
                    }
                }
            }
        }
    ) { padding ->
        if (state.loading) return@Scaffold
        if (word == null) {
            Text(stringResource(R.string.word_not_found), modifier = Modifier.padding(padding).padding(20.dp))
            return@Scaffold
        }
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(word.english, style = MaterialTheme.typography.displaySmall)
            Text(
                partOfSpeechLabel(word.partOfSpeech) +
                    if (word.isCustom) " · " + stringResource(R.string.word_custom) else "",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(word.translations.joinToString(", "), style = MaterialTheme.typography.headlineSmall)

            word.exampleEnglish?.let(GapSentence::parse)?.let { sentence ->
                VocabCard {
                    Overline(stringResource(R.string.word_example))
                    Text(
                        "« ${sentence.full} »",
                        style = VocabTheme.exampleStyle,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    word.exampleFrench?.let {
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            if (word.family.isNotEmpty()) {
                VocabCard {
                    Overline(stringResource(R.string.word_family))
                    word.family.forEach { member ->
                        Text(
                            "${member.english} (${partOfSpeechLabel(member.partOfSpeech)})",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            word.preposition?.let(
                Preposition@{ preposition ->
                    val sentence = GapSentence.parse(preposition.sentence) ?: return@Preposition
                    VocabCard {
                        Overline(stringResource(R.string.word_preposition) + " : " + preposition.answer)
                        Text(
                            "« ${sentence.full} »",
                            style = VocabTheme.exampleStyle,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            )
            VocabCard {
                Overline(stringResource(R.string.word_progress))
                val reviewState = state.state
                StatusLabel(WordStatus.of(reviewState), Modifier.padding(top = 6.dp))
                if (reviewState == null) {
                    Text(stringResource(R.string.word_not_seen), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val due = LocalDate.ofEpochDay(reviewState.dueEpochDay)
                        .format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH))
                    Text(stringResource(R.string.word_next_review, due), modifier = Modifier.padding(top = 4.dp))
                    if (reviewState.lapses > 0) {
                        Text(
                            stringResource(R.string.word_lapses, reviewState.lapses),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.word_delete_title)) },
            text = { Text(stringResource(R.string.word_delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete(onBack)
                }) { Text(stringResource(R.string.word_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}

private val PARTS_OF_SPEECH = listOf("noun", "verb", "adjective", "adverb", "phrase")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditWordScreen(
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
    onOpenWord: (String) -> Unit,
    viewModel: EditWordViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val draft = state.draft
    Scaffold(
        topBar = {
            BackTopBar(
                stringResource(if (state.editing) R.string.edit_title_edit else R.string.edit_title_new),
                onBack
            ) {
                // Toujours visible, même quand le formulaire dépasse de l'écran.
                TextButton(onClick = { viewModel.save(onSaved) }, enabled = state.duplicate == null) {
                    Text(stringResource(R.string.edit_save))
                }
            }
        }
    ) { padding ->
        if (state.loading) return@Scaffold
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val error = state.error
            OutlinedTextField(
                value = draft.english,
                onValueChange = { viewModel.onDraftChange(draft.copy(english = it)) },
                label = { Text(stringResource(R.string.edit_english)) },
                singleLine = true,
                isError = error == DraftCheck.MissingEnglish || state.duplicate != null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false
                ),
                modifier = Modifier.fillMaxWidth()
            )
            val duplicate = state.duplicate ?: (error as? DraftCheck.Duplicate)?.existing
            if (duplicate != null) {
                VocabCard {
                    Text(
                        stringResource(R.string.edit_error_duplicate, duplicate.english),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        duplicate.translations.joinToString(", "),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )
                    SecondaryButton(stringResource(R.string.edit_open_existing), { onOpenWord(duplicate.id) })
                }
            }
            OutlinedTextField(
                value = draft.translations,
                onValueChange = { viewModel.onDraftChange(draft.copy(translations = it)) },
                label = { Text(stringResource(R.string.edit_translations)) },
                isError = error == DraftCheck.MissingTranslation,
                modifier = Modifier.fillMaxWidth()
            )
            Overline(stringResource(R.string.edit_pos))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PARTS_OF_SPEECH.forEach { pos ->
                    FilterChip(
                        selected = draft.partOfSpeech == pos,
                        onClick = { viewModel.onDraftChange(draft.copy(partOfSpeech = pos)) },
                        label = { Text(partOfSpeechLabel(pos)) }
                    )
                }
            }
            Overline(stringResource(R.string.edit_theme))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.themes.forEach { theme ->
                    FilterChip(
                        selected = draft.themeId == theme.id,
                        onClick = { viewModel.onDraftChange(draft.copy(themeId = theme.id)) },
                        label = { Text(theme.name) }
                    )
                }
            }
            OutlinedTextField(
                value = draft.example,
                onValueChange = { viewModel.onDraftChange(draft.copy(example = it)) },
                label = { Text(stringResource(R.string.edit_example)) },
                supportingText = { Text(stringResource(R.string.edit_example_help)) },
                isError = error == DraftCheck.ExampleWithoutWord,
                modifier = Modifier.fillMaxWidth()
            )
            if (draft.example.isNotBlank()) {
                OutlinedTextField(
                    value = draft.exampleFrench,
                    onValueChange = { viewModel.onDraftChange(draft.copy(exampleFrench = it)) },
                    label = { Text(stringResource(R.string.edit_example_french)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            errorMessage(error)?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            PrimaryButton(stringResource(R.string.edit_save), {
                viewModel.save(onSaved)
            }, Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
private fun errorMessage(error: DraftCheck?): String? = when (error) {
    DraftCheck.MissingEnglish -> stringResource(R.string.edit_error_english)
    DraftCheck.MissingTranslation -> stringResource(R.string.edit_error_translation)
    DraftCheck.MissingTheme -> stringResource(R.string.edit_error_theme)
    DraftCheck.ExampleWithoutWord -> stringResource(R.string.edit_error_example)
    else -> null
}
