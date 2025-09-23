package com.example.kotlinapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.kotlinapp.screens.Page1
import com.example.kotlinapp.screens.Page2
import com.example.kotlinapp.screens.Page3

@Composable
fun NavigationGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "page1"
    ) {
        composable("page1") {
            Page1(
                onNavigateToPage2 = {
                    navController.navigate("page2")
                },
                onNavigateToPage3 = {
                    navController.navigate("page3")
                }
            )
        }
        
        composable("page2") {
            Page2(
                onNavigateToPage1 = {
                    navController.navigate("page1")
                },
                onNavigateToPage3 = {
                    navController.navigate("page3")
                }
            )
        }
        
        composable("page3") {
            Page3(
                onNavigateToPage1 = {
                    navController.navigate("page1")
                },
                onNavigateToPage2 = {
                    navController.navigate("page2")
                }
            )
        }
    }
}
