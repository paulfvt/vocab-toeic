package com.paulfvt.vocabtoeic.settings.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paulfvt.vocabtoeic.library.data.LibraryRepository
import com.paulfvt.vocabtoeic.library.data.ThemeInfo
import com.paulfvt.vocabtoeic.reminder.ReminderScheduler
import com.paulfvt.vocabtoeic.session.domain.isCustom
import com.paulfvt.vocabtoeic.settings.backup.BackupFile
import com.paulfvt.vocabtoeic.settings.backup.BackupRepository
import com.paulfvt.vocabtoeic.settings.data.AppSettings
import com.paulfvt.vocabtoeic.settings.data.SettingsRepository
import com.paulfvt.vocabtoeic.settings.data.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val loading: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val themes: List<ThemeInfo> = emptyList(),
    val customWordCount: Int = 0
)

// Message ponctuel affiché en bas de l'écran (snackbar) ou sauvegarde à confirmer.
sealed interface BackupEvent {
    data object Exported : BackupEvent

    data object ExportFailed : BackupEvent

    data object InvalidFile : BackupEvent

    data class ConfirmRestore(val file: BackupFile) : BackupEvent

    data object Restored : BackupEvent
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val reminder: ReminderScheduler,
    private val backup: BackupRepository,
    library: LibraryRepository
) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> = combine(repository.settings, library.observeLibrary()) { settings, lib ->
        SettingsUiState(
            loading = false,
            settings = settings,
            themes = lib.themes,
            customWordCount = lib.words.count { it.isCustom }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    private val _event = MutableStateFlow<BackupEvent?>(null)
    val event: StateFlow<BackupEvent?> = _event.asStateFlow()

    private val current get() = uiState.value.settings

    fun setNewWords(value: Int) = launch { repository.setNewWordsPerDay(value) }

    fun setMaxReviews(value: Int) = launch { repository.setMaxReviews(value) }

    fun setMaxLevel(value: Int) = launch { repository.setMaxLevel(value) }

    fun setThemeMode(mode: ThemeMode) = launch { repository.setThemeMode(mode) }

    // Coche ou décoche un thème. Tout décocher revient à « tous les thèmes ».
    fun toggleTheme(id: String) = launch {
        val selected = current.themeIds
        repository.setThemes(if (id in selected) selected - id else selected + id)
    }

    fun allThemes() = launch { repository.setThemes(emptySet()) }

    fun setReminder(enabled: Boolean, minutes: Int = current.reminderMinutes) = launch {
        repository.setReminder(enabled, minutes)
        if (enabled) reminder.schedule(minutes) else reminder.cancel()
    }

    fun export(uri: Uri) = launch {
        _event.value = runCatching { backup.export(uri) }.fold({ BackupEvent.Exported }, { BackupEvent.ExportFailed })
    }

    fun readBackup(uri: Uri) = launch {
        _event.value = backup.read(uri)?.let { BackupEvent.ConfirmRestore(it) } ?: BackupEvent.InvalidFile
    }

    fun restore(file: BackupFile) = launch {
        _event.value = null
        backup.restore(file)
        _event.value = BackupEvent.Restored
    }

    fun consumeEvent() {
        _event.value = null
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}
