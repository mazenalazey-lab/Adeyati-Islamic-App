package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

@Composable
fun AppNavHost(viewModel: MainViewModel = viewModel()) {
    val navController = rememberNavController()
    val isLoaded by viewModel.isDataLoaded.collectAsState()

    if (!isLoaded) {
        SplashScreen()
        return
    }

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(navController, viewModel)
        }
        composable("quranic_duas") {
            DuaListScreen("أدعية القرآن", viewModel.getUiDuas("quranic"), navController, viewModel)
        }
        composable("prophet_duas") {
            DuaListScreen("أدعية الأنبياء", viewModel.getUiDuas("prophets"), navController, viewModel)
        }
        composable("categories") {
            CategoriesScreen(navController, viewModel)
        }
        composable(
            route = "category_duas/{catId}",
            arguments = listOf(navArgument("catId") { type = NavType.StringType })
        ) { backStackEntry ->
            val catId = backStackEntry.arguments?.getString("catId") ?: ""
            val cat = viewModel.categories.find { it.id == catId }
            DuaListScreen(cat?.nameArabic ?: "", viewModel.getCategoryDuas(catId), navController, viewModel)
        }
        composable("quran_index") {
            QuranIndexScreen(navController, viewModel)
        }
        composable(
            route = "quran_reader/{suraId}/{ayahId}",
            arguments = listOf(
                navArgument("suraId") { type = NavType.IntType },
                navArgument("ayahId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val suraId = backStackEntry.arguments?.getInt("suraId") ?: 1
            val ayahId = backStackEntry.arguments?.getInt("ayahId") ?: 1
            QuranReaderScreen(suraId, ayahId, navController, viewModel)
        }
        composable(
            route = "ayah_focus/{suraId}/{ayahId}",
            arguments = listOf(
                navArgument("suraId") { type = NavType.IntType },
                navArgument("ayahId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val suraId = backStackEntry.arguments?.getInt("suraId") ?: 1
            val ayahId = backStackEntry.arguments?.getInt("ayahId") ?: 1
            AyahFocusScreen(suraId, ayahId, navController, viewModel)
        }
        composable("search") {
            SearchScreen(navController, viewModel)
        }
        composable(
            route = "search_surah/{suraId}",
            arguments = listOf(navArgument("suraId") { type = NavType.IntType })
        ) { backStackEntry ->
            val suraId = backStackEntry.arguments?.getInt("suraId")
            SearchScreen(navController, viewModel, suraId)
        }
        composable("favorites") {
            FavoritesScreen(navController, viewModel)
        }
        composable("bookmarks") {
            BookmarksScreen(navController, viewModel)
        }
        composable("tajweed") {
            TajweedGuideScreen(navController)
        }
        composable("settings") {
            SettingsScreen(navController, viewModel)
        }
    }
}
