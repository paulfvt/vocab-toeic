package com.paulfvt.vocabtoeic.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.paulfvt.vocabtoeic.home.HomeScreen
import com.paulfvt.vocabtoeic.session.ui.SessionScreen
import kotlinx.serialization.Serializable

// Routes typées : chaque écran est une classe sérialisable, ses arguments sont vérifiés à la compilation.
@Serializable
data object HomeRoute

// Séance du jour (themeId = null) ou entraînement libre sur un thème.
@Serializable
data class SessionRoute(val themeId: String? = null)

@Composable
fun VocabNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(onStartSession = { navController.navigate(SessionRoute()) })
        }
        composable<SessionRoute> {
            SessionScreen(onClose = { navController.popBackStack() })
        }
    }
}
