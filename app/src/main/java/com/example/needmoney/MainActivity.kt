package com.example.needmoney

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
import com.example.needmoney.ui.accounts.AccountsScreen
import com.example.needmoney.ui.category.CategoryScreen
import com.example.needmoney.ui.components.BottomNavigationBar
import com.example.needmoney.ui.history.HistoryScreen
import com.example.needmoney.ui.home.HomeScreen
import com.example.needmoney.ui.stats.StatsScreen
import com.example.needmoney.ui.theme.NeedMoneyTheme
import com.example.needmoney.ui.transaction.AddTransactionScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NeedMoneyTheme {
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