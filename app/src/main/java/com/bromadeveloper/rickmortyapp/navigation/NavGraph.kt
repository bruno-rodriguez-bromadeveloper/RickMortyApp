package com.bromadeveloper.rickmortyapp.navigation

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bromadeveloper.presentation.detail.DetailScreen
import com.bromadeveloper.presentation.detail.DetailViewModel
import com.bromadeveloper.presentation.search.SearchScreen
import com.bromadeveloper.presentation.search.SearchViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Main navigation graph for the application.
 */
@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = "search"
    ) {
        composable("search") {
            val viewModel: SearchViewModel = koinViewModel()
            SearchScreen(
                viewModel = viewModel,
                onNavigateToDetail = { characterId ->
                    navController.navigate("detail/$characterId")
                },
                onExit = {
                    (context as? Activity)?.finish()
                }
            )
        }
        composable(
            route = "detail/{characterId}",
            arguments = listOf(navArgument("characterId") { type = NavType.IntType })
        ) { backStackEntry ->
            val characterId = backStackEntry.arguments?.getInt("characterId") ?: 0
            val viewModel: DetailViewModel = koinViewModel()
            DetailScreen(
                characterId = characterId,
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
