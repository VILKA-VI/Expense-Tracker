package com.example.expensetracker.ui.people

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.usecase.ObserveRemoteUserUseCase
import com.example.expensetracker.domain.usecase.ObserveUserTodosUseCase
import com.example.expensetracker.domain.usecase.RefreshUserTodosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class UserDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeRemoteUserUseCase: ObserveRemoteUserUseCase,
    observeUserTodosUseCase: ObserveUserTodosUseCase,
    private val refreshUserTodosUseCase: RefreshUserTodosUseCase
) : ViewModel() {

    private val userId: Int = savedStateHandle["userId"] ?: 0

    private val _uiState = MutableStateFlow(UserDetailUiState(isLoading = true))
    val uiState: StateFlow<UserDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                observeRemoteUserUseCase(userId),
                observeUserTodosUseCase(userId)
            ) { user, todos ->
                user to todos
            }.collect { (user, todos) ->
                _uiState.update { current ->
                    current.copy(user = user, todos = todos, isLoading = false)
                }
            }
        }
        refreshTodos()
    }

    fun refreshTodos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = refreshUserTodosUseCase(userId)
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

