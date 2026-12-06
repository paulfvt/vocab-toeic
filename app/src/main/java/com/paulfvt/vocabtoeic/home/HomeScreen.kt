package com.paulfvt.vocabtoeic.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.core.designsystem.component.Overline
import com.paulfvt.vocabtoeic.core.designsystem.component.PrimaryButton
import com.paulfvt.vocabtoeic.core.designsystem.component.SecondaryButton
import com.paulfvt.vocabtoeic.core.designsystem.component.VocabCard
import com.paulfvt.vocabtoeic.core.designsystem.theme.VocabTheme
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    onStartSession: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenStats: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Overline(state.today.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH)))
            Text(stringResource(R.string.home_greeting), style = MaterialTheme.typography.headlineMedium)
        }
        if (state.loading) return@Column

        StreakCard(state)

        VocabCard {
            Overline(stringResource(R.string.home_today_session))
            when {
                state.doneToday && state.reviewCount + state.newCount == 0 -> {
                    Text(
                        stringResource(R.string.home_done_title),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Text(
                        stringResource(R.string.home_done_body),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                    )
                    SecondaryButton(stringResource(R.string.home_practice), onOpenLibrary)
                }
                state.reviewCount + state.newCount == 0 -> {
                    Text(
                        stringResource(R.string.home_nothing),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
                    )
                    SecondaryButton(stringResource(R.string.home_practice), onOpenLibrary)
                }
                else -> {
                    Text(
                        stringResource(
                            R.string.home_session_summary,
                            pluralStringResource(R.plurals.home_reviews, state.reviewCount, state.reviewCount),
                            pluralStringResource(R.plurals.home_new_words, state.newCount, state.newCount)
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Text(
                        pluralStringResource(R.plurals.home_minutes, state.minutes, state.minutes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
                    )
                    PrimaryButton(stringResource(R.string.home_start), onStartSession)
                }
            }
        }

        VocabCard(onClick = onOpenStats) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Overline(stringResource(R.string.home_mastered))
                    Text(
                        stringResource(R.string.home_mastered_value, state.masteredCount, state.wordCount),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                Icon(
                    painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StreakCard(state: HomeUiState) {
    val streakColor = VocabTheme.extraColors.streak
    val letters = stringResource(R.string.home_week_letters)
    val weekDescription = stringResource(
        R.string.home_week_description,
        state.week.count { it == true },
        state.week.count { it != null }
    )
    VocabCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(state.streak.toString(), style = MaterialTheme.typography.displaySmall, color = streakColor)
                Overline(pluralStringResource(R.plurals.streak_days, state.streak))
            }
            // Initiales de la semaine : en laiton et en gras les jours où la séance a été faite.
            Text(
                buildAnnotatedString {
                    letters.forEachIndexed { index, letter ->
                        if (index > 0) append("  ")
                        if (state.week.getOrNull(index) == true) {
                            withStyle(
                                SpanStyle(color = streakColor, fontWeight = FontWeight.Bold)
                            ) { append(letter) }
                        } else {
                            append(letter)
                        }
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clearAndSetSemantics { contentDescription = weekDescription }
            )
        }
    }
}
