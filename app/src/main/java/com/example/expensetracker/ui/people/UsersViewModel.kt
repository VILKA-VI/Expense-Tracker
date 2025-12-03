package com.example.expensetracker.ui.people

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.usecase.ObserveRemoteUsersUseCase
import com.example.expensetracker.domain.usecase.RefreshRemoteUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class UsersViewModel @Inject constructor(
    observeRemoteUsersUseCase: ObserveRemoteUsersUseCase,
    private val refreshRemoteUsersUseCase: RefreshRemoteUsersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsersUiState(isLoading = true))
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeRemoteUsersUseCase().collect { users ->
                _uiState.update { it.copy(users = users, isLoading = false) }
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = refreshRemoteUsersUseCase()
            _uiState.update { current ->
                val error = result.exceptionOrNull()
                current.copy(
                    isLoading = false,
                    errorMessage = error?.localizedMessage ?: error?.message?.ifEmpty { null }
                )
            }
        }
    }
}

