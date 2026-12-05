package com.paulfvt.vocabtoeic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.paulfvt.vocabtoeic.core.designsystem.theme.VocabTheme
import com.paulfvt.vocabtoeic.navigation.VocabNavHost
import dagger.hilt.android.AndroidEntryPoint

// Activité unique : tous les écrans sont des destinations Compose gérées par la navigation.
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dessine sous les barres système ; chaque écran gère ses marges avec son Scaffold.
        enableEdgeToEdge()
        setContent {
            VocabTheme {
                VocabNavHost()
            }
        }
    }
}
