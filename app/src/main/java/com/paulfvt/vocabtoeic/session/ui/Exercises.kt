package com.paulfvt.vocabtoeic.session.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.core.designsystem.component.ChoiceTile
import com.paulfvt.vocabtoeic.core.designsystem.component.Overline
import com.paulfvt.vocabtoeic.core.designsystem.component.PrimaryButton
import com.paulfvt.vocabtoeic.core.designsystem.component.TileState
import com.paulfvt.vocabtoeic.core.designsystem.theme.VocabTheme
import com.paulfvt.vocabtoeic.core.domain.AnswerChecker
import com.paulfvt.vocabtoeic.core.domain.AnswerResult
import com.paulfvt.vocabtoeic.review.domain.Rating
import com.paulfvt.vocabtoeic.session.domain.ChoiceKind
import com.paulfvt.vocabtoeic.session.domain.Exercise
import com.paulfvt.vocabtoeic.session.domain.GapSentence
import com.paulfvt.vocabtoeic.session.domain.TrapKind
import com.paulfvt.vocabtoeic.session.domain.VocabWord
import kotlin.random.Random
import kotlinx.coroutines.delay

// ---------- Flashcard ----------

@Composable
fun FlashcardExercise(exercise: Exercise.Flashcard, onRate: (Rating) -> Unit) {
    var flipped by rememberSaveable { mutableStateOf(false) }
    val word = exercise.word
    Column(Modifier.fillMaxSize()) {
        Overline(
            stringResource(if (exercise.englishFirst) R.string.flashcard_new_word else R.string.flashcard_review),
            Modifier.padding(top = 12.dp, bottom = 12.dp)
        )
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            Column(
                Modifier.padding(24.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.padding(top = 48.dp))
                if (exercise.englishFirst) EnglishSide(word) else FrenchSide(word)
                if (flipped) {
                    HorizontalDivider(Modifier.padding(vertical = 24.dp), color = MaterialTheme.colorScheme.outline)
                    if (exercise.englishFirst) FrenchSide(word) else EnglishSide(word)
                    word.exampleEnglish?.let(GapSentence::parse)?.let { sentence ->
                        Text(
                            "« ${sentence.full} »",
                            style = VocabTheme.exampleStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 20.dp)
                        )
                        word.exampleFrench?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
        }
        ExerciseFooter(feedback = null) {
            if (!flipped) {
                PrimaryButton(stringResource(R.string.flashcard_flip), onClick = { flipped = true })
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RATINGS.forEach { (rating, label) ->
                        ChoiceTile(
                            text = stringResource(label),
                            state = TileState.IDLE,
                            onClick = { onRate(rating) },
                            stateLabel = null,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private val RATINGS = listOf(
    Rating.AGAIN to R.string.flashcard_again,
    Rating.HARD to R.string.flashcard_hard,
    Rating.GOOD to R.string.flashcard_good,
    Rating.EASY to R.string.flashcard_easy
)

@Composable
private fun EnglishSide(word: VocabWord) {
    Text(word.english, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
    Text(
        partOfSpeechLabel(word.partOfSpeech),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun FrenchSide(word: VocabWord) {
    Text(
        word.translations.joinToString(", "),
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center
    )
}

@Composable
fun partOfSpeechLabel(pos: String): String = stringResource(
    when (pos) {
        "verb" -> R.string.pos_verb
        "adjective" -> R.string.pos_adjective
        "adverb" -> R.string.pos_adverb
        "phrase" -> R.string.pos_phrase
        "preposition" -> R.string.pos_preposition
        "conjunction" -> R.string.pos_conjunction
        else -> R.string.pos_noun
    }
)

// ---------- Paires à relier ----------

@Composable
fun PairsExercise(exercise: Exercise.Pairs, seed: Int, onDone: (failedIds: Set<String>) -> Unit) {
    // Les deux colonnes sont mélangées indépendamment, toujours de la même façon pour un même exercice.
    val left = remember(exercise) { exercise.words.shuffled(Random(seed)) }
    val right = remember(exercise) { exercise.words.shuffled(Random(seed + 1)) }
    var selectedLeft by remember { mutableStateOf<String?>(null) }
    var selectedRight by remember { mutableStateOf<String?>(null) }
    var wrongPair by remember { mutableStateOf<Pair<String, String>?>(null) }
    val matched = remember { mutableStateListOf<String>() }
    val failed = remember { mutableStateListOf<String>() }

    // Deux tuiles choisies : juste, elles s'éteignent ; fausses, elles tremblent en rouge puis se libèrent.
    LaunchedEffect(selectedLeft, selectedRight) {
        val l = selectedLeft ?: return@LaunchedEffect
        val r = selectedRight ?: return@LaunchedEffect
        if (l == r) {
            matched += l
        } else {
            wrongPair = l to r
            failed += listOf(l, r).filterNot { it in failed }
            delay(600)
            wrongPair = null
        }
        selectedLeft = null
        selectedRight = null
    }
    LaunchedEffect(matched.size) {
        if (matched.size == exercise.words.size) {
            delay(400)
            onDone(failed.toSet())
        }
    }

    val labels = TileLabels.current()
    Column(Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.pairs_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            left.indices.forEach { index ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val l = left[index]
                    val r = right[index]
                    val leftState = pairTileState(l.id, selectedLeft, matched, wrongPair?.first)
                    val rightState = pairTileState(r.id, selectedRight, matched, wrongPair?.second)
                    ChoiceTile(
                        text = l.english,
                        state = leftState,
                        onClick = { if (wrongPair == null) selectedLeft = l.id },
                        stateLabel = labels.of(leftState),
                        modifier = Modifier.weight(1f)
                    )
                    ChoiceTile(
                        text = r.translations.first(),
                        state = rightState,
                        onClick = { if (wrongPair == null) selectedRight = r.id },
                        stateLabel = labels.of(rightState),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

private fun pairTileState(id: String, selected: String?, matched: List<String>, wrong: String?): TileState = when {
    id in matched -> TileState.DONE
    id == wrong -> TileState.WRONG
    id == selected -> TileState.SELECTED
    else -> TileState.IDLE
}

// Textes lus par les lecteurs d'écran pour l'état d'une tuile.
private class TileLabels(val selected: String, val correct: String, val wrong: String, val done: String) {
    fun of(state: TileState): String? = when (state) {
        TileState.SELECTED -> selected
        TileState.CORRECT -> correct
        TileState.WRONG -> wrong
        TileState.DONE -> done
        TileState.IDLE -> null
    }

    companion object {
        @Composable
        fun current() = TileLabels(
            stringResource(R.string.tile_selected),
            stringResource(R.string.tile_correct),
            stringResource(R.string.tile_wrong),
            stringResource(R.string.tile_done)
        )
    }
}

// ---------- Écriture ----------

@Composable
fun WritingExercise(
    exercise: Exercise.Writing,
    onSubmit: (AnswerResult, usedHint: Boolean) -> Unit,
    onContinue: () -> Unit
) {
    val word = exercise.word
    var answer by rememberSaveable { mutableStateOf("") }
    var hintLevel by rememberSaveable { mutableIntStateOf(0) }
    var result by rememberSaveable { mutableStateOf<AnswerResult?>(null) }
    val check = {
        if (result == null && answer.isNotBlank()) {
            val checked = AnswerChecker.check(answer, word.english)
            result = checked
            onSubmit(checked, hintLevel > 0)
        }
    }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Overline(stringResource(R.string.writing_overline), Modifier.padding(top = 12.dp, bottom = 8.dp))
            Text(word.translations.joinToString(", "), style = MaterialTheme.typography.headlineMedium)
            Text(
                partOfSpeechLabel(word.partOfSpeech),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
            )
            OutlinedTextField(
                value = answer,
                onValueChange = { if (result == null) answer = it },
                label = { Text(stringResource(R.string.writing_field)) },
                singleLine = true,
                readOnly = result != null,
                textStyle = MaterialTheme.typography.titleLarge,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { check() }),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            )
            if (hintLevel > 0) {
                Text(
                    stringResource(R.string.writing_hint_label, hint(word.english, hintLevel)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            if (result == null && hintLevel < 2) {
                TextButton(onClick = { hintLevel++ }, modifier = Modifier.padding(top = 4.dp)) {
                    Text(stringResource(if (hintLevel == 0) R.string.writing_hint else R.string.writing_more_hint))
                }
            }
        }
        val feedback: (@Composable () -> Unit)? = result?.let { checked ->
            {
                when (checked) {
                    AnswerResult.CORRECT -> Feedback(true, stringResource(R.string.feedback_correct), word)
                    AnswerResult.ALMOST -> Feedback(true, stringResource(R.string.writing_almost, word.english), word)
                    AnswerResult.WRONG -> Feedback(false, stringResource(R.string.feedback_wrong, word.english), word)
                }
            }
        }
        ExerciseFooter(feedback) {
            if (result == null) {
                PrimaryButton(stringResource(R.string.session_check), onClick = check, enabled = answer.isNotBlank())
            } else {
                PrimaryButton(stringResource(R.string.session_continue), onClick = onContinue)
            }
        }
    }
}

// Indice 1 : la première lettre et la longueur (« d _ _ _ _ _ _ _ ») ; indice 2 : toutes les lettres mélangées.
internal fun hint(english: String, level: Int): String = if (level <= 1) {
    english.mapIndexed { index, c -> if (index == 0 || !c.isLetter()) c else '_' }.joinToString(" ")
} else {
    english.filter { it.isLetter() }.toList().shuffled(Random(english.hashCode())).joinToString(" ")
}

// ---------- Exercices à choix ----------

@Composable
fun ChoiceExercise(exercise: Exercise.Choice, onAnswer: (Boolean) -> Unit, onContinue: () -> Unit) {
    val overline = stringResource(
        when (exercise.kind) {
            ChoiceKind.GAP_FILL -> R.string.choice_gap_fill
            ChoiceKind.WORD_FORM -> R.string.choice_word_form
            ChoiceKind.PREPOSITION -> R.string.choice_preposition
        }
    )
    // Traduction de la phrase : seulement pour la phrase d'exemple (la phrase de préposition n'en a pas).
    val translation = if (exercise.kind == ChoiceKind.PREPOSITION) null else exercise.word.exampleFrench
    ChoiceLayout(overline, exercise.sentence, exercise.choices, explanation = translation, onAnswer, onContinue)
}

@Composable
fun TrapExercise(exercise: Exercise.TrapChoice, onAnswer: (Boolean) -> Unit, onContinue: () -> Unit) {
    val overline = stringResource(
        if (exercise.trap.kind == TrapKind.FALSE_FRIEND) R.string.choice_false_friend else R.string.choice_confusable
    )
    ChoiceLayout(overline, exercise.sentence, exercise.choices, exercise.trap.explanation, onAnswer, onContinue)
}

@Composable
fun GrammarExercise(exercise: Exercise.Grammar, onAnswer: (Boolean) -> Unit, onContinue: () -> Unit) {
    val overline = stringResource(R.string.choice_grammar, exercise.topicName)
    // Correction : la règle, puis la phrase traduite.
    val explanation = "${exercise.question.rule}\n\n« ${exercise.question.french} »"
    ChoiceLayout(overline, exercise.sentence, exercise.choices, explanation, onAnswer, onContinue)
}

@Composable
private fun ChoiceLayout(
    overline: String,
    sentence: GapSentence,
    choices: List<String>,
    explanation: String?,
    onAnswer: (Boolean) -> Unit,
    onContinue: () -> Unit
) {
    var picked by rememberSaveable { mutableStateOf<String?>(null) }
    val labels = TileLabels.current()
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Overline(overline, Modifier.padding(top = 12.dp, bottom = 12.dp))
            GapText(sentence, revealed = picked != null)
            Column(Modifier.padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                choices.forEach { choice ->
                    val state = when {
                        picked == null -> TileState.IDLE
                        choice == sentence.answer -> TileState.CORRECT
                        choice == picked -> TileState.WRONG
                        else -> TileState.IDLE
                    }
                    ChoiceTile(
                        text = choice,
                        state = state,
                        onClick = {
                            if (picked == null) {
                                picked = choice
                                onAnswer(choice == sentence.answer)
                            }
                        },
                        stateLabel = labels.of(state),
                        enabled = picked == null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        val feedback: (@Composable () -> Unit)? = picked?.let { choice ->
            {
                val correct = choice == sentence.answer
                FeedbackPanel(
                    correct = correct,
                    title = if (correct) {
                        stringResource(R.string.feedback_correct)
                    } else {
                        stringResource(R.string.feedback_wrong, sentence.answer)
                    },
                    body = explanation
                )
            }
        }
        ExerciseFooter(feedback) {
            if (picked != null) PrimaryButton(stringResource(R.string.session_continue), onClick = onContinue)
        }
    }
}

// Phrase avec son trou : souligné vide avant la réponse, mot souligné ensuite.
@Composable
private fun GapText(sentence: GapSentence, revealed: Boolean) {
    val blank = stringResource(R.string.choice_blank)
    val text = buildAnnotatedString {
        append(sentence.before)
        withStyle(SpanStyle(textDecoration = TextDecoration.Underline, color = MaterialTheme.colorScheme.primary)) {
            append(if (revealed) sentence.answer else "    ")
        }
        append(sentence.after)
    }
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.semantics {
            contentDescription = sentence.before + (if (revealed) sentence.answer else blank) + sentence.after
        }
    )
}

// ---------- Correction ----------

@Composable
private fun Feedback(correct: Boolean, title: String, word: VocabWord) {
    val example = word.exampleEnglish?.let(GapSentence::parse)?.full
    FeedbackPanel(correct, title, example?.let { "« $it »" })
}

@Composable
internal fun FeedbackPanel(correct: Boolean, title: String, body: String?) {
    val extra = VocabTheme.extraColors
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (correct) extra.successContainer else colors.errorContainer,
        contentColor = if (correct) extra.success else colors.onErrorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            body?.let { Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp)) }
        }
    }
}
