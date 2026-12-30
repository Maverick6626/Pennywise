package com.example.pennywise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pennywise.ui.accounts.AccountsScreen
import com.example.pennywise.ui.category.CategoryScreen
import com.example.pennywise.ui.components.BottomNavigationBar
import com.example.pennywise.ui.history.HistoryScreen
import com.example.pennywise.ui.home.HomeScreen
import com.example.pennywise.ui.stats.StatsScreen
import com.example.pennywise.ui.theme.PennywiseTheme
import com.example.pennywise.ui.transaction.AddTransactionScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PennywiseTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Only show the bottom bar on top-level destinations
                val bottomBarRoutes = setOf("home", "history", "accounts", "stats")

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentRoute in bottomBarRoutes) {
                            BottomNavigationBar(navController = navController)
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavHost(
                            navController = navController,
                            startDestination = "home"
                        ) {
                            composable("home") {
                                HomeScreen(
                                    onNavigateToAddTransaction = {
                                        navController.navigate("addTransaction") {
                                            launchSingleTop = true
                                        }
                                    },
                                    onNavigateToCategories = {
                                        navController.navigate("categories") {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                            composable("history") {
                                HistoryScreen()
                            }
                            composable("accounts") {
                                AccountsScreen()
                            }
                            composable("stats") {
                                StatsScreen(
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                            composable("categories") {
                                CategoryScreen(
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                            composable("addTransaction") {
                                AddTransactionScreen(
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}