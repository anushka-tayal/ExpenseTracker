package com.anushka.expensetracker.data

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.anushka.expensetracker.db.ExpenseDatabase

fun createExpenseRepository(context: Context): ExpenseRepository {
    val driver = AndroidSqliteDriver(
        schema = ExpenseDatabase.Schema,
        context = context,
        name = "expense.db",
    )
    val database = ExpenseDatabase(driver)
    return SqlDelightExpenseRepository(database)
}

