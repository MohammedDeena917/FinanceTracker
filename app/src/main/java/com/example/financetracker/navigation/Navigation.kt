package com.example.financetracker.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.financetracker.screens.AddEditTransactionScreen
import com.example.financetracker.screens.CategoryManagementScreen
import com.example.financetracker.screens.HomeScreen
import com.example.financetracker.screens.TransactionListScreen
import com.example.financetracker.viewmodel.FinanceViewModel

@Composable
fun AppNavigation(financeViewModel: FinanceViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(navController, financeViewModel)
        }
        composable("transactions") {
            TransactionListScreen(navController, financeViewModel)
        }
        composable(
            route = "add_edit_transaction?transactionId={transactionId}",
            arguments = listOf(navArgument("transactionId") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) {
            AddEditTransactionScreen(navController, financeViewModel)
        }
        composable("categories") {
            CategoryManagementScreen(navController, financeViewModel)
        }
    }
}
