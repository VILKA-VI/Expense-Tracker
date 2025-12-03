package com.example.expensetracker.ui.transactions

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.expensetracker.domain.model.TransactionType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TransactionFormRoute(
    transactionId: Long?,
    onClose: () -> Unit,
    viewModel: TransactionsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(transactionId) {
        viewModel.loadTransaction(transactionId)
    }
    TransactionFormScreen(
        state = state,
        onAmountChange = viewModel::onAmountChange,
        onTypeChange = viewModel::onTypeChange,
        onCategorySelected = viewModel::onCategorySelected,
        onDateChange = viewModel::onDateChange,
        onSave = { viewModel.saveTransaction(onClose) },
        onCancel = onClose,
        onOpenCategoryDialog = viewModel::openCategoryDialog,
        onNewCategoryNameChange = viewModel::onNewCategoryNameChange,
        onSaveCategory = viewModel::saveCategory
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormScreen(
    state: TransactionsUiState,
    onAmountChange: (String) -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onCategorySelected: (Long) -> Unit,
    onDateChange: (Long) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onOpenCategoryDialog: (Boolean) -> Unit,
    onNewCategoryNameChange: (String) -> Unit,
    onSaveCategory: () -> Unit
) {
    val form = state.formState
    val dateFormatter = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (form.id == null) "Новая операция" else "Редактирование операции",
            style = MaterialTheme.typography.headlineSmall
        )
        OutlinedTextField(
            value = form.amountInput,
            onValueChange = onAmountChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Сумма") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            supportingText = {
                Text("Введите сумму в формате 1234.56 (точка для копеек)")
            }
        )
        TransactionTypeSelector(
            selectedType = form.type,
            onTypeChange = onTypeChange
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Категории", style = MaterialTheme.typography.titleMedium)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(state.categories) { category ->
                    FilterChip(
                        selected = category.id == form.selectedCategoryId,
                        onClick = { onCategorySelected(category.id) },
                        label = { Text(category.name) }
                    )
                }
            }
            if (state.categories.isEmpty()) {
                Text(
                    text = "Категорий пока нет. Добавьте новую.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = { onOpenCategoryDialog(true) }) {
                Text("Добавить категорию")
            }
        }
        TextButton(onClick = {
            val calendar = Calendar.getInstance().apply { timeInMillis = form.dateMillis }
            DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    val pickedCalendar = Calendar.getInstance().apply {
                        set(year, month, dayOfMonth, 0, 0, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    onDateChange(pickedCalendar.timeInMillis)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }) {
            Text("Дата: ${dateFormatter.format(Date(form.dateMillis))}")
        }
        form.errorMessage?.let { error ->
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onSave,
                enabled = !form.isSaving
            ) {
                Text("Сохранить")
            }
            OutlinedButton(onClick = onCancel) {
                Text("Отмена")
            }
        }
    }

    if (form.isCategoryDialogOpen) {
        AlertDialog(
            onDismissRequest = { onOpenCategoryDialog(false) },
            confirmButton = {
                TextButton(onClick = onSaveCategory) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { onOpenCategoryDialog(false) }) {
                    Text("Отмена")
                }
            },
            title = { Text("Новая категория") },
            text = {
                OutlinedTextField(
                    value = form.newCategoryName,
                    onValueChange = onNewCategoryNameChange,
                    label = { Text("Название категории") }
                )
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionTypeSelector(
    selectedType: TransactionType,
    onTypeChange: (TransactionType) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TransactionType.values().forEach { type ->
            FilterChip(
                selected = selectedType == type,
                onClick = { onTypeChange(type) },
                label = { Text(if (type == TransactionType.INCOME) "Доход" else "Расход") }
            )
        }
    }
}

