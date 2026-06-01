package com.anushka.expensetracker.data

import kotlinx.datetime.LocalDate

data class ExpenseEntry(
    val id: Long,
    val amount: Double,
    val category: String,
    val date: LocalDate,
    val note: String?
)

data class ExpenseDraft(
    val amount: Double,
    val category: String,
    val date: LocalDate,
    val note: String?
)

