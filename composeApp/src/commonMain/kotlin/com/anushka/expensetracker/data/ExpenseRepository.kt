package com.anushka.expensetracker.data

import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    val expenses: Flow<List<ExpenseEntry>>

    suspend fun addExpense(draft: ExpenseDraft)
}

