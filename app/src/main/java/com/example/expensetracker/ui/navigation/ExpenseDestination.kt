package com.example.expensetracker.ui.navigation

sealed class ExpenseDestination(val route: String) {
    data object Dashboard : ExpenseDestination("dashboard")
    data object Transactions : ExpenseDestination("transactions")
    data object Users : ExpenseDestination("users")
    data object TransactionForm : ExpenseDestination("transactionForm?transactionId={transactionId}") {
        const val TRANSACTION_ID = "transactionId"
        fun route(transactionId: Long? = null): String {
            return if (transactionId != null) {
                "transactionForm?transactionId=$transactionId"
            } else {
                "transactionForm"
            }
        }
    }
    data object UserDetail : ExpenseDestination("userDetail/{userId}") {
        const val USER_ID = "userId"
        fun route(userId: Int): String = "userDetail/$userId"
    }
}

