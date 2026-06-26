package com.example.project.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.project.ui.home.*
import com.example.project.viewmodel.AuthViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginPage(navController = navController, authViewModel = authViewModel)
        }
        composable("home") {
            HomeScreen(navController = navController, authViewModel = authViewModel)
        }
        composable("forgotPassword") {
            ForgotPassword(navController)
        }
        composable("createAccount") {
            CreateAccount(navController = navController, authViewModel = authViewModel)
        }
        composable("lostPage") {
            LostPage(navController = navController, authViewModel = authViewModel)
        }
        composable("foundPage") {
            FoundPage(navController = navController, authViewModel = authViewModel)
        }
        composable("lostItemsPage") {
            LostItemsPage(navController = navController)
        }
        composable("foundItemsPage") {
            FoundItemsPage(navController = navController)
        }
    }
}
