package com.anushka.expensetracker.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.anushka.expensetracker.db.ExpenseDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.map

class SqlDelightExpenseRepository(
    private val database: ExpenseDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ExpenseRepository {
    private val queries = database.expenseQueries

    override val expenses = queries
        .selectAll()
        .asFlow()
        .mapToList(ioDispatcher)
        .map { rows -> rows.map { it.toEntry() } }

    override suspend fun addExpense(draft: ExpenseDraft) {
        withContext(ioDispatcher) {
            database.transaction {
                queries.insertExpense(
                    amount = draft.amount,
                    category = draft.category,
                    dateEpochDays = draft.date.toEpochDays(),
                    note = draft.note,
                )
            }
        }
    }
}

private fun com.anushka.expensetracker.db.Expense.toEntry(): ExpenseEntry =
    ExpenseEntry(
        id = id,
        amount = amount,
        category = category,
        date = kotlinx.datetime.LocalDate.fromEpochDays(dateEpochDays),
        note = note,
    )

