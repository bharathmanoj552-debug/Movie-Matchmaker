// In app/src/main/java/com/example/moviematchmaker/navigation/AppNavigation.kt

package com.example.moviematchmaker.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moviematchmaker.ui.screens.AboutScreen
import com.example.moviematchmaker.ui.screens.MainScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "main_screen") {
        composable("main_screen") {
            MainScreen(navController = navController)
        }
        composable("about_screen") {
            AboutScreen(navController = navController)
        }
    }
}