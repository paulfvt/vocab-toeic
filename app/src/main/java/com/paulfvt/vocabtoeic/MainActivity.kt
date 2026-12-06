package com.paulfvt.vocabtoeic

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulfvt.vocabtoeic.core.designsystem.theme.VocabTheme
import com.paulfvt.vocabtoeic.navigation.VocabNavHost
import com.paulfvt.vocabtoeic.settings.data.SettingsRepository
import com.paulfvt.vocabtoeic.settings.data.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// Activité unique : tous les écrans sont des destinations Compose gérées par la navigation.
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dessine sous les barres système ; chaque écran gère ses marges avec son Scaffold.
        enableEdgeToEdge()
        setContent {
            // null tant que les réglages ne sont pas lus (quelques millisecondes) : le fond de la fenêtre reste affiché.
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
            val mode = settings?.themeMode ?: return@setContent
            val dark = when (mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // Icônes des barres système lisibles selon le thème de l'app, pas seulement celui du téléphone.
            DisposableEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            VocabTheme(darkTheme = dark) {
                VocabNavHost()
            }
        }
    }
}
