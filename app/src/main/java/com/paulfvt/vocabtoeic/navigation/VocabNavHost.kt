package com.paulfvt.vocabtoeic.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.paulfvt.vocabtoeic.home.HomeScreen
import kotlinx.serialization.Serializable

// Routes typées : chaque écran est une classe sérialisable, ses arguments sont vérifiés à la compilation.
@Serializable
data object HomeRoute

@Composable
fun VocabNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = HomeRoute) {
        composable<HomeRoute> { HomeScreen() }
    }
}
