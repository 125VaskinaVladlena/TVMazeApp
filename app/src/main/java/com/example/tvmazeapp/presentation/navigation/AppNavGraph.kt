package com.example.tvmazeapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.tvmazeapp.presentation.ui.screen.detail.DetailScreen
import com.example.tvmazeapp.presentation.ui.screen.history.HistoryScreen
import com.example.tvmazeapp.presentation.ui.screen.search.SearchScreen

/**
 * Single source of truth for navigation.
 *
 * Deep links wired here:
 *  - myapp://search?q={initialQuery}
 *  - myapp://show/{showId}
 *  - https://tvmazeapp.example.com/show/{showId}
 *  - https://tvmazeapp.example.com/search?q={initialQuery}
 *
 * Initial parameters from cold-start intents (deep link / share target) are
 * applied via a LaunchedEffect that runs once at composition time.
 */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    startInitialQuery: String? = null,
    startShowId: Int? = null
) {
    val baseSearchRoute = "${Routes.SEARCH}?${Routes.ARG_INITIAL_QUERY}={${Routes.ARG_INITIAL_QUERY}}"

    NavHost(
        navController = navController,
        startDestination = baseSearchRoute
    ) {
        // -------- Search --------
        composable(
            route = baseSearchRoute,
            arguments = listOf(navArgument(Routes.ARG_INITIAL_QUERY) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }),
            deepLinks = listOf(
                navDeepLink { uriPattern = "myapp://search?q={${Routes.ARG_INITIAL_QUERY}}" },
                navDeepLink { uriPattern = "https://tvmazeapp.example.com/search?q={${Routes.ARG_INITIAL_QUERY}}" }
            )
        ) { backStack ->
            val query = backStack.arguments?.getString(Routes.ARG_INITIAL_QUERY)
            SearchScreen(
                initialQuery = query,
                onShowClick = { id -> navController.navigate(Routes.detail(id)) },
                onHistoryClick = { navController.navigate(Routes.HISTORY) }
            )
        }

        // -------- Detail --------
        composable(
            route = "${Routes.DETAIL}/{${Routes.ARG_SHOW_ID}}",
            arguments = listOf(navArgument(Routes.ARG_SHOW_ID) { type = NavType.IntType }),
            deepLinks = listOf(
                navDeepLink { uriPattern = "myapp://show/{${Routes.ARG_SHOW_ID}}" },
                navDeepLink { uriPattern = "https://tvmazeapp.example.com/show/{${Routes.ARG_SHOW_ID}}" }
            )
        ) {
            DetailScreen(onBack = { navController.popBackStack() })
        }

        // -------- History --------
        composable(Routes.HISTORY) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onOpenShow = { id -> navController.navigate(Routes.detail(id)) }
            )
        }
    }

    // Apply intent-driven start arguments after the graph is built.
    LaunchedEffect(startShowId, startInitialQuery) {
        when {
            startShowId != null -> navController.navigate(Routes.detail(startShowId))
            !startInitialQuery.isNullOrBlank() -> navController.navigate(
                Routes.searchWithQuery(startInitialQuery)
            ) {
                launchSingleTop = true
            }
        }
    }
}
