package com.paulfvt.vocabtoeic.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.paulfvt.vocabtoeic.R
import com.paulfvt.vocabtoeic.grammar.ui.GrammarScreen
import com.paulfvt.vocabtoeic.grammar.ui.GrammarTopicScreen
import com.paulfvt.vocabtoeic.home.HomeScreen
import com.paulfvt.vocabtoeic.library.ui.EditWordScreen
import com.paulfvt.vocabtoeic.library.ui.LibraryScreen
import com.paulfvt.vocabtoeic.library.ui.MyWordsScreen
import com.paulfvt.vocabtoeic.library.ui.ThemeScreen
import com.paulfvt.vocabtoeic.library.ui.WordScreen
import com.paulfvt.vocabtoeic.session.ui.SessionScreen
import com.paulfvt.vocabtoeic.settings.ui.SettingsScreen
import com.paulfvt.vocabtoeic.stats.StatsScreen
import kotlin.reflect.KClass
import kotlinx.serialization.Serializable

// Routes typées : chaque écran est une classe sérialisable, ses arguments sont vérifiés à la compilation.
@Serializable
data object HomeRoute

@Serializable
data object LibraryRoute

@Serializable
data object StatsRoute

@Serializable
data object SettingsRoute

@Serializable
data object MyWordsRoute

// Séance du jour (les deux à null), entraînement libre sur un thème de mots ou sur un thème de grammaire.
@Serializable
data class SessionRoute(val themeId: String? = null, val grammarTopicId: String? = null)

@Serializable
data object GrammarRoute

@Serializable
data class GrammarTopicRoute(val topicId: String)

@Serializable
data class ThemeRoute(val themeId: String)

@Serializable
data class WordRoute(val wordId: String)

// wordId = null : nouveau mot, dans le thème themeId s'il est donné.
@Serializable
data class EditWordRoute(val wordId: String? = null, val themeId: String? = null)

private enum class TopLevel(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int,
    @DrawableRes val icon: Int
) {
    HOME(HomeRoute, HomeRoute::class, R.string.nav_home, R.drawable.ic_home),
    LIBRARY(LibraryRoute, LibraryRoute::class, R.string.nav_library, R.drawable.ic_layers),
    GRAMMAR(GrammarRoute, GrammarRoute::class, R.string.nav_grammar, R.drawable.ic_text_fields),
    STATS(StatsRoute, StatsRoute::class, R.string.nav_stats, R.drawable.ic_trending_up),
    SETTINGS(SettingsRoute, SettingsRoute::class, R.string.nav_settings, R.drawable.ic_settings)
}

@Composable
fun VocabNavHost() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val destination = backStack?.destination
    // La barre du bas n'apparaît que sur les cinq écrans principaux, pas en séance ni dans les fiches.
    val current = TopLevel.entries.firstOrNull { tab -> destination?.hasRoute(tab.routeClass) == true }
    Scaffold(
        bottomBar = {
            if (current != null) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.background) {
                    TopLevel.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = tab == current,
                            onClick = { navController.navigateToTab(tab.route) },
                            icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                            label = { Text(stringResource(tab.label)) },
                            // Bleu nuit pour l'onglet actif : le laiton est réservé à la streak.
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        // consumeWindowInsets : les marges des barres système sont déjà appliquées ici, les écrans ne les rajoutent pas.
        NavHost(
            navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding)
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    onStartSession = { navController.navigate(SessionRoute()) },
                    onOpenLibrary = { navController.navigateToTab(LibraryRoute) },
                    onOpenStats = { navController.navigateToTab(StatsRoute) }
                )
            }
            composable<LibraryRoute> {
                LibraryScreen(
                    onOpenTheme = { navController.navigate(ThemeRoute(it)) },
                    onOpenWord = { navController.navigate(WordRoute(it)) },
                    onAddWord = { navController.navigate(EditWordRoute()) }
                )
            }
            composable<GrammarRoute> {
                GrammarScreen(onOpenTopic = { navController.navigate(GrammarTopicRoute(it)) })
            }
            composable<GrammarTopicRoute> {
                GrammarTopicScreen(
                    onBack = { navController.popBackStack() },
                    onPractice = { navController.navigate(SessionRoute(grammarTopicId = it)) }
                )
            }
            composable<StatsRoute> { StatsScreen(onOpenWord = { navController.navigate(WordRoute(it)) }) }
            composable<SettingsRoute> {
                SettingsScreen(
                    onOpenMyWords = { navController.navigate(MyWordsRoute) },
                    onAddWord = { navController.navigate(EditWordRoute()) }
                )
            }
            composable<MyWordsRoute> {
                MyWordsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenWord = { navController.navigate(WordRoute(it)) },
                    onAddWord = { navController.navigate(EditWordRoute()) }
                )
            }
            composable<SessionRoute> { SessionScreen(onClose = { navController.popBackStack() }) }
            composable<ThemeRoute> {
                ThemeScreen(
                    onBack = { navController.popBackStack() },
                    onPractice = { navController.navigate(SessionRoute(it)) },
                    onOpenWord = { navController.navigate(WordRoute(it)) },
                    onAddWord = { navController.navigate(EditWordRoute(themeId = it)) }
                )
            }
            composable<WordRoute> {
                WordScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(EditWordRoute(wordId = it)) }
                )
            }
            composable<EditWordRoute> {
                EditWordScreen(
                    onBack = { navController.popBackStack() },
                    // Après l'enregistrement : la fiche du mot remplace le formulaire.
                    onSaved = { id ->
                        navController.popBackStack()
                        navController.navigate(WordRoute(id)) { launchSingleTop = true }
                    },
                    onOpenWord = { navController.navigate(WordRoute(it)) }
                )
            }
        }
    }
}

// Changer d'onglet sans empiler les écrans : on revient à l'accueil puis on ouvre l'onglet, en gardant son état.
private fun NavHostController.navigateToTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
