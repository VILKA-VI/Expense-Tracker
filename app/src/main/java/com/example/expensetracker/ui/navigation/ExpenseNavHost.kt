package com.example.expensetracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.expensetracker.ui.dashboard.DashboardRoute
import com.example.expensetracker.ui.people.UserDetailRoute
import com.example.expensetracker.ui.people.UsersRoute
import com.example.expensetracker.ui.transactions.TransactionFormRoute
import com.example.expensetracker.ui.transactions.TransactionsRoute

@Composable
fun ExpenseNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = ExpenseDestination.Dashboard.route,
        modifier = modifier
    ) {
        composable(ExpenseDestination.Dashboard.route) {
            DashboardRoute(
                onAddTransaction = {
                    navController.navigate(ExpenseDestination.TransactionForm.route())
                }
            )
        }
        composable(ExpenseDestination.Transactions.route) {
            TransactionsRoute(
                onEditTransaction = { transactionId ->
                    navController.navigate(ExpenseDestination.TransactionForm.route(transactionId))
                }
            )
        }
        composable(ExpenseDestination.Users.route) {
            UsersRoute(
                onUserClick = { userId ->
                    navController.navigate(ExpenseDestination.UserDetail.route(userId))
                }
            )
        }
        composable(
            route = ExpenseDestination.TransactionForm.route,
            arguments = listOf(
                navArgument(ExpenseDestination.TransactionForm.TRANSACTION_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val transactionIdArg =
                backStackEntry.arguments?.getLong(ExpenseDestination.TransactionForm.TRANSACTION_ID)
            val transactionId = transactionIdArg.takeIf { it != null && it >= 0 }
            TransactionFormRoute(
                transactionId = transactionId,
                onClose = { navController.popBackStack() }
            )
        }
        composable(
            route = ExpenseDestination.UserDetail.route,
            arguments = listOf(
                navArgument(ExpenseDestination.UserDetail.USER_ID) {
                    type = NavType.IntType
                }
            )
        ) {
            UserDetailRoute(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

