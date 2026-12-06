package com.paulfvt.vocabtoeic.settings.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulfvt.vocabtoeic.BuildConfig
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.core.designsystem.component.Overline
import com.paulfvt.vocabtoeic.core.designsystem.component.PrimaryButton
import com.paulfvt.vocabtoeic.core.designsystem.component.SecondaryButton
import com.paulfvt.vocabtoeic.core.designsystem.component.VocabCard
import com.paulfvt.vocabtoeic.settings.data.AppSettings
import com.paulfvt.vocabtoeic.settings.data.ThemeMode
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(onOpenMyWords: () -> Unit, onAddWord: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsStateWithLifecycle()
    val settings = state.settings
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var pickingTime by rememberSaveable { mutableStateOf(false) }
    var notificationsDenied by rememberSaveable { mutableStateOf(false) }

    // Permission de notification demandée au moment d'activer le rappel (Android 13 et plus).
    val notificationPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            notificationsDenied = !granted
            if (granted) viewModel.setReminder(true)
        }
    val exportLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            uri?.let(viewModel::export)
        }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(viewModel::readBackup)
    }

    val exported = stringResource(R.string.settings_export_done)
    val exportFailed = stringResource(R.string.settings_export_failed)
    val invalid = stringResource(R.string.settings_import_invalid)
    val restored = stringResource(R.string.settings_import_done)
    LaunchedEffect(event) {
        val message = when (event) {
            BackupEvent.Exported -> exported
            BackupEvent.ExportFailed -> exportFailed
            BackupEvent.InvalidFile -> invalid
            BackupEvent.Restored -> restored
            else -> null
        }
        if (message != null) {
            viewModel.consumeEvent()
            snackbar.showSnackbar(message)
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)
            if (state.loading) return@Column

            // ---------- Mes mots ----------
            VocabCard {
                Overline(stringResource(R.string.settings_my_words))
                Text(
                    pluralStringResource(
                        R.plurals.settings_my_words_count,
                        state.customWordCount,
                        state.customWordCount
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                )
                PrimaryButton(stringResource(R.string.library_add), onAddWord)
                SecondaryButton(
                    stringResource(R.string.settings_my_words_open),
                    onOpenMyWords,
                    Modifier.padding(top = 8.dp)
                )
            }

            // ---------- Séance ----------
            VocabCard {
                Overline(stringResource(R.string.settings_session))
                Stepper(
                    label = stringResource(R.string.settings_new_words),
                    value = settings.newWordsPerDay,
                    onChange = viewModel::setNewWords,
                    range = AppSettings.NEW_WORDS_RANGE,
                    step = 1
                )
                Stepper(
                    label = stringResource(R.string.settings_max_reviews),
                    value = settings.maxReviews,
                    onChange = viewModel::setMaxReviews,
                    range = AppSettings.MAX_REVIEWS_RANGE,
                    step = 10
                )
                Text(
                    stringResource(R.string.settings_level),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(R.string.settings_level_1, R.string.settings_level_2, R.string.settings_level_3)
                        .forEachIndexed { index, label ->
                            FilterChip(
                                selected = settings.maxLevel == index + 1,
                                onClick = { viewModel.setMaxLevel(index + 1) },
                                label = { Text(stringResource(label)) }
                            )
                        }
                }
                Text(
                    stringResource(R.string.settings_themes),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.themeIds.isEmpty(),
                        onClick = viewModel::allThemes,
                        label = { Text(stringResource(R.string.settings_themes_all)) }
                    )
                    state.themes.forEach { theme ->
                        FilterChip(
                            selected = theme.id in settings.themeIds,
                            onClick = { viewModel.toggleTheme(theme.id) },
                            label = { Text(theme.name) }
                        )
                    }
                }
                Text(
                    stringResource(R.string.settings_themes_help),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // ---------- Rappel ----------
            VocabCard {
                Overline(stringResource(R.string.settings_reminder))
                val onReminderChange: (Boolean) -> Unit = { enabled ->
                    val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    if (enabled && needsPermission) {
                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.setReminder(enabled)
                    }
                }
                // Toute la ligne est l'interrupteur : plus facile à toucher, lue comme un seul élément.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .toggleable(settings.reminderEnabled, role = Role.Switch, onValueChange = onReminderChange)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.settings_reminder_switch),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            stringResource(R.string.settings_reminder_help),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = settings.reminderEnabled, onCheckedChange = null)
                }
                if (notificationsDenied) {
                    Text(
                        stringResource(R.string.settings_reminder_denied),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                if (settings.reminderEnabled) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            stringResource(R.string.settings_reminder_time, formatTime(settings.reminderMinutes)),
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { pickingTime = true }) {
                            Text(stringResource(R.string.settings_reminder_change))
                        }
                    }
                }
            }

            // ---------- Apparence ----------
            VocabCard {
                Overline(stringResource(R.string.settings_appearance))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                    listOf(
                        ThemeMode.SYSTEM to R.string.settings_theme_system,
                        ThemeMode.LIGHT to R.string.settings_theme_light,
                        ThemeMode.DARK to R.string.settings_theme_dark
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(stringResource(label)) }
                        )
                    }
                }
            }

            // ---------- Sauvegarde ----------
            VocabCard {
                Overline(stringResource(R.string.settings_backup))
                Text(
                    stringResource(R.string.settings_backup_help),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                )
                val fileName = stringResource(R.string.settings_backup_file_name, LocalDate.now().toString())
                SecondaryButton(stringResource(R.string.settings_export), { exportLauncher.launch(fileName) })
                SecondaryButton(
                    stringResource(R.string.settings_import),
                    { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) },
                    Modifier.padding(top = 8.dp)
                )
            }

            // ---------- À propos ----------
            VocabCard {
                Overline(stringResource(R.string.settings_about))
                Text(
                    stringResource(R.string.settings_about_body, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }

    if (pickingTime) {
        ReminderTimeDialog(
            minutes = settings.reminderMinutes,
            onDismiss = { pickingTime = false },
            onConfirm = { minutes ->
                pickingTime = false
                viewModel.setReminder(true, minutes)
            }
        )
    }
    (event as? BackupEvent.ConfirmRestore)?.let { confirm ->
        AlertDialog(
            onDismissRequest = viewModel::consumeEvent,
            title = { Text(stringResource(R.string.settings_import_title)) },
            text = {
                Text(
                    pluralStringResource(
                        R.plurals.settings_import_body,
                        confirm.file.answers.size,
                        confirm.file.answers.size,
                        confirm.file.customWords.size
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.restore(confirm.file) }) {
                    Text(stringResource(R.string.settings_import_confirm))
                }
            },
            dismissButton = { TextButton(onClick = viewModel::consumeEvent) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

// Réglage numérique avec boutons − et + (zones tactiles de 48 dp).
@Composable
private fun Stepper(label: String, value: Int, onChange: (Int) -> Unit, range: IntRange, step: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        val decrease = stringResource(R.string.settings_decrease)
        val increase = stringResource(R.string.settings_increase)
        OutlinedIconButton(
            onClick = { onChange((value - step).coerceIn(range)) },
            enabled = value > range.first,
            modifier = Modifier.semantics { contentDescription = "$decrease : $label" }
        ) { Text("−", style = MaterialTheme.typography.titleLarge) }
        Text(
            value.toString(),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 56.dp)
        )
        OutlinedIconButton(
            onClick = { onChange((value + step).coerceIn(range)) },
            enabled = value < range.last,
            modifier = Modifier.semantics { contentDescription = "$increase : $label" }
        ) { Icon(painterResource(R.drawable.ic_add), contentDescription = null) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimeDialog(minutes: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val time = rememberTimePickerState(initialHour = minutes / 60, initialMinute = minutes % 60, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { TimePicker(time) },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(time.hour * 60 + time.minute)
            }) { Text(stringResource(R.string.settings_ok)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

private fun formatTime(minutes: Int): String = "%02d h %02d".format(minutes / 60, minutes % 60)
