package com.example.expensetracker.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.model.Category
import com.example.expensetracker.domain.model.Transaction
import com.example.expensetracker.domain.model.TransactionType
import com.example.expensetracker.domain.usecase.DeleteTransactionUseCase
import com.example.expensetracker.domain.usecase.GetTransactionUseCase
import com.example.expensetracker.domain.usecase.ObserveCategoriesUseCase
import com.example.expensetracker.domain.usecase.ObserveTransactionsUseCase
import com.example.expensetracker.domain.usecase.UpsertCategoryUseCase
import com.example.expensetracker.domain.usecase.UpsertTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    observeTransactionsUseCase: ObserveTransactionsUseCase,
    observeCategoriesUseCase: ObserveCategoriesUseCase,
    private val upsertTransactionUseCase: UpsertTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val getTransactionUseCase: GetTransactionUseCase,
    private val upsertCategoryUseCase: UpsertCategoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState: StateFlow<TransactionsUiState> = _uiState

    init {
        viewModelScope.launch {
            combine(
                observeTransactionsUseCase(),
                observeCategoriesUseCase()
            ) { transactions, categories ->
                transactions to categories
            }.collect { (transactions, categories) ->
                _uiState.update { current ->
                    val selectedCategoryId = current.formState.selectedCategoryId
                        ?: categories.firstOrNull()?.id
                    current.copy(
                        transactions = transactions,
                        categories = categories,
                        isLoading = false,
                        formState = current.formState.copy(
                            selectedCategoryId = selectedCategoryId
                        )
                    )
                }
            }
        }
    }

    fun onAmountChange(value: String) = _uiState.update {
        it.copy(formState = it.formState.copy(amountInput = value, errorMessage = null))
    }

    fun onCategorySelected(categoryId: Long) = _uiState.update {
        it.copy(formState = it.formState.copy(selectedCategoryId = categoryId))
    }

    fun onTypeChange(type: TransactionType) = _uiState.update {
        it.copy(formState = it.formState.copy(type = type))
    }

    fun onDateChange(millis: Long) = _uiState.update {
        it.copy(formState = it.formState.copy(dateMillis = millis))
    }

    fun openCategoryDialog(isOpen: Boolean) = _uiState.update {
        val form = if (isOpen) {
            it.formState.copy(isCategoryDialogOpen = true)
        } else {
            it.formState.copy(isCategoryDialogOpen = false, newCategoryName = "")
        }
        it.copy(formState = form)
    }

    fun onNewCategoryNameChange(value: String) = _uiState.update {
        it.copy(formState = it.formState.copy(newCategoryName = value))
    }

    fun loadTransaction(id: Long?) {
        if (id == null) {
            resetForm()
            return
        }
        viewModelScope.launch {
            val transaction = getTransactionUseCase(id) ?: return@launch
            _uiState.update {
                it.copy(
                    formState = it.formState.copy(
                        id = transaction.id,
                        amountInput = transaction.amount.toString(),
                        selectedCategoryId = transaction.category.id,
                        type = transaction.type,
                        dateMillis = transaction.date
                    )
                )
            }
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            deleteTransactionUseCase(id)
        }
    }

    fun saveTransaction(onSaved: () -> Unit) {
        val form = _uiState.value.formState
        val amount = form.amountInput.toDoubleOrNull()
        val categoryId = form.selectedCategoryId
        if (amount == null || amount <= 0 || categoryId == null) {
            _uiState.update {
                it.copy(
                    formState = form.copy(
                        errorMessage = "Введите корректную сумму и выберите категорию"
                    )
                )
            }
            return
        }

        val category = _uiState.value.categories.firstOrNull { it.id == categoryId }
            ?: run {
                _uiState.update {
                    it.copy(
                        formState = form.copy(
                            errorMessage = "Создайте категорию, чтобы продолжить"
                        )
                    )
                }
                return
            }

        viewModelScope.launch {
            _uiState.update {
                it.copy(formState = it.formState.copy(isSaving = true))
            }
            val transaction = Transaction(
                id = form.id ?: 0,
                amount = amount,
                category = category,
                date = form.dateMillis,
                type = form.type
            )
            upsertTransactionUseCase(transaction)
            resetForm()
            onSaved()
        }
    }

    fun saveCategory() {
        val name = _uiState.value.formState.newCategoryName.trim()
        if (name.isEmpty()) return

        viewModelScope.launch {
            val color = generateColor(name)
            val category = Category(name = name, colorHex = color)
            val newId = upsertCategoryUseCase(category)
            _uiState.update {
                it.copy(
                    formState = it.formState.copy(
                        newCategoryName = "",
                        isCategoryDialogOpen = false,
                        selectedCategoryId = newId
                    )
                )
            }
        }
    }

    private fun resetForm() {
        _uiState.update { state ->
            state.copy(
                formState = TransactionFormState(
                    selectedCategoryId = state.categories.firstOrNull()?.id
                )
            )
        }
    }

    private fun generateColor(input: String): Long {
        val hash = input.hashCode()
        val r = hash shr 16 and 0xFF
        val g = hash shr 8 and 0xFF
        val b = hash and 0xFF
        val argb = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
        return argb.toLong()
    }
}

