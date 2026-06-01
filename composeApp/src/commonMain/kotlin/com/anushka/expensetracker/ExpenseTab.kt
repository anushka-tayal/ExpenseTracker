package com.anushka.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.anushka.expensetracker.data.ExpenseDraft
import com.anushka.expensetracker.data.ExpenseEntry
import com.anushka.expensetracker.data.ExpenseRepository
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import androidx.compose.runtime.rememberCoroutineScope

@Composable
internal fun ExpenseTab(
    expenseRepository: ExpenseRepository,
    expenses: List<ExpenseEntry>,
    today: LocalDate,
    todayTotal: Double,
    monthTotal: Double,
    onExpenseSaved: () -> Unit,
) {
    var formState by remember(today) { mutableStateOf(ExpenseFormState.initial(today)) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }

    val savedCategories = remember(expenses) { expenses.extractCategories() }
    val quickCategories = remember(savedCategories) { savedCategories.take(4) }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .safeContentPadding()
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            DashboardHeaderCard(
                title = UiStrings.expenseTitle,
                subtitle = UiStrings.expenseSubtitle,
                todayTotal = todayTotal,
                monthTotal = monthTotal,
            )
        }

        item {
            SectionCard(title = UiStrings.addExpenseTitle, subtitle = UiStrings.addExpenseSubtitle) {
                OutlinedTextField(
                    value = formState.amountText,
                    onValueChange = { formState = formState.copy(amountText = it) },
                    label = { Text(UiStrings.amountLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                PickerTextField(
                    value = formState.categoryText,
                    label = UiStrings.categoryLabel,
                    helperText = if (formState.categoryText.isBlank()) {
                        UiStrings.chooseOrAddCategoryHint
                    } else {
                        UiStrings.changeCategoryHint
                    },
                    onClick = { showCategoryPicker = true },
                )
                if (quickCategories.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        quickCategories.forEach { category ->
                            QuickSelectChip(
                                label = category,
                                selected = formState.categoryText == category,
                                onClick = { formState = formState.copy(categoryText = category) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                PickerTextField(
                    value = formState.dateText,
                    label = UiStrings.dateLabel,
                    helperText = UiStrings.openCalendarHint,
                    onClick = { showDatePicker = true },
                )
                OutlinedTextField(
                    value = formState.noteText,
                    onValueChange = { formState = formState.copy(noteText = it) },
                    label = { Text(UiStrings.noteOptionalLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                formState.errorText?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BottomBarButton(
                        label = UiStrings.today,
                        selected = formState.dateText == today.toString(),
                        onClick = { formState = formState.copy(dateText = today.toString()) },
                    )
                    BottomBarButton(
                        label = UiStrings.clear,
                        selected = false,
                        onClick = { formState = ExpenseFormState.initial(today) },
                    )
                }

                Button(
                    onClick = {
                        formState = formState.copy(errorText = null)
                        scope.launch {
                            val submission = formState.toSubmission()
                            if (submission == null) {
                                formState = formState.copy(errorText = formState.validationError())
                                return@launch
                            }

                            expenseRepository.addExpense(submission)
                            formState = ExpenseFormState.initial(today)
                            onExpenseSaved()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(UiStrings.saveExpense)
                }
            }
        }
    }

    if (showDatePicker) {
        ExpenseDatePickerDialog(
            selectedDate = runCatching { LocalDate.parse(formState.dateText) }.getOrElse { today },
            onDismiss = { showDatePicker = false },
            onDateSelected = { selectedDate ->
                formState = formState.copy(dateText = selectedDate.toString())
                showDatePicker = false
            },
        )
    }

    if (showCategoryPicker) {
        CategoryPickerDialog(
            categories = savedCategories,
            selectedCategory = formState.categoryText,
            onDismiss = { showCategoryPicker = false },
            onCategorySelected = { selectedCategory ->
                formState = formState.copy(categoryText = selectedCategory)
                showCategoryPicker = false
            },
        )
    }
}

private data class ExpenseFormState(
    val amountText: String,
    val categoryText: String,
    val dateText: String,
    val noteText: String,
    val errorText: String? = null,
) {
    fun validationError(): String = when {
        amountText.trim().toDoubleOrNull()?.let { it > 0.0 } != true -> UiStrings.invalidAmountError
        categoryText.trim().isBlank() -> UiStrings.categoryRequiredError
        runCatching { LocalDate.parse(dateText.trim()) }.getOrNull() == null -> UiStrings.invalidDateError
        else -> UiStrings.genericSaveExpenseError
    }

    fun toSubmission(): ExpenseDraft? {
        val amount = amountText.trim().toDoubleOrNull()
        val date = runCatching { LocalDate.parse(dateText.trim()) }.getOrNull()
        val category = categoryText.trim()
        if (amount == null || amount <= 0.0 || date == null || category.isBlank()) return null

        return ExpenseDraft(
            amount = amount,
            category = category,
            date = date,
            note = noteText.trim().ifBlank { null },
        )
    }

    companion object {
        fun initial(today: LocalDate) = ExpenseFormState(
            amountText = "",
            categoryText = "",
            dateText = today.toString(),
            noteText = "",
        )
    }
}

private fun List<ExpenseEntry>.extractCategories(): List<String> =
    map { it.category.trim() }
        .filter { it.isNotBlank() }
        .distinctBy { it.lowercase() }
        .sortedBy { it.lowercase() }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
private fun ExpenseDatePickerDialog(
    selectedDate: LocalDate,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds(),
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val pickedDate = datePickerState.selectedDateMillis
                        ?.let { millis -> Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date }
                        ?: selectedDate
                    onDateSelected(pickedDate)
                },
            ) {
                Text(UiStrings.ok)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(UiStrings.cancel)
            }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
private fun CategoryPickerDialog(
    categories: List<String>,
    selectedCategory: String,
    onDismiss: () -> Unit,
    onCategorySelected: (String) -> Unit,
) {
    var newCategoryText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(UiStrings.selectCategory) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (categories.isEmpty()) {
                    Text(UiStrings.noSavedCategoriesYet)
                } else {
                    categories.forEach { category ->
                        Button(
                            onClick = { onCategorySelected(category) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (category == selectedCategory) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                contentColor = if (category == selectedCategory) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            ),
                        ) {
                            Text(category)
                        }
                    }
                }

                OutlinedTextField(
                    value = newCategoryText,
                    onValueChange = { newCategoryText = it },
                    label = { Text(UiStrings.newCategoryLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val newCategory = newCategoryText.trim()
                    if (newCategory.isNotBlank()) {
                        onCategorySelected(newCategory)
                    }
                },
            ) {
                Text(UiStrings.addNew)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(UiStrings.cancel)
            }
        },
    )
}
