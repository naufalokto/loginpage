package com.example.kotlinapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.kotlinapp.screens.SimpleTaskScreen

@Composable
fun NavigationGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "tasks"
    ) {
        composable("tasks") {
            SimpleTaskScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}