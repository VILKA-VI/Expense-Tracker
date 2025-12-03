package com.example.expensetracker.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.expensetracker.ui.navigation.ExpenseDestination
import com.example.expensetracker.ui.navigation.ExpenseNavHost

@Composable
fun ExpenseTrackerApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val topLevelRoutes = listOf(
        ExpenseDestination.Dashboard.route,
        ExpenseDestination.Transactions.route,
        ExpenseDestination.Users.route
    )
    val showChrome = currentRoute in topLevelRoutes || currentRoute == null

    Scaffold(
        floatingActionButton = {
            if (showChrome) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate(ExpenseDestination.TransactionForm.route())
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить")
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        bottomBar = {
            if (showChrome) {
                ExpenseBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo(ExpenseDestination.Dashboard.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        ExpenseNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun ExpenseBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == ExpenseDestination.Dashboard.route,
            onClick = { onNavigate(ExpenseDestination.Dashboard.route) },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Главная") }
        )
        NavigationBarItem(
            selected = currentRoute == ExpenseDestination.Transactions.route,
            onClick = { onNavigate(ExpenseDestination.Transactions.route) },
            icon = { Icon(Icons.Default.List, contentDescription = null) },
            label = { Text("История") }
        )
        NavigationBarItem(
            selected = currentRoute == ExpenseDestination.Users.route,
            onClick = { onNavigate(ExpenseDestination.Users.route) },
            icon = { Icon(Icons.Default.People, contentDescription = null) },
            label = { Text("Пользователи") }
        )
    }
}

