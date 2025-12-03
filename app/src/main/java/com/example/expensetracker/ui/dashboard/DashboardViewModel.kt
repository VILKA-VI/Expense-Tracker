package com.example.expensetracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.usecase.ObserveBalanceUseCase
import com.example.expensetracker.domain.usecase.ObserveExpenseCategoryBreakdownUseCase
import com.example.expensetracker.domain.usecase.ObserveIncomeCategoryBreakdownUseCase
import com.example.expensetracker.domain.usecase.ObserveTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeBalanceUseCase: ObserveBalanceUseCase,
    observeExpenseCategoryBreakdownUseCase: ObserveExpenseCategoryBreakdownUseCase,
    observeIncomeCategoryBreakdownUseCase: ObserveIncomeCategoryBreakdownUseCase,
    observeTransactionsUseCase: ObserveTransactionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                observeBalanceUseCase(),
                observeExpenseCategoryBreakdownUseCase(),
                observeIncomeCategoryBreakdownUseCase(),
                observeTransactionsUseCase()
            ) { balance, expenseBreakdown, incomeBreakdown, transactions ->
                DashboardUiState(
                    balance = balance,
                    expenseBreakdown = expenseBreakdown,
                    incomeBreakdown = incomeBreakdown,
                    recentTransactions = transactions.take(5),
                    isLoading = false
                )
            }.collect { state ->
                _uiState.update { state }
            }
        }
    }

    fun onBreakdownTypeSelected(type: BreakdownType) {
        _uiState.update { it.copy(selectedBreakdown = type) }
    }
}

