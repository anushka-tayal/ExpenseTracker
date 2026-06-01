package com.anushka.expensetracker.data

import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.anushka.expensetracker.db.ExpenseDatabase

fun createExpenseRepository(): ExpenseRepository {
    val driver = NativeSqliteDriver(
        schema = ExpenseDatabase.Schema,
        name = "expense.db",
    )
    val database = ExpenseDatabase(driver)
    return SqlDelightExpenseRepository(database)
}

