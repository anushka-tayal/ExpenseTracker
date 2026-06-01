package com.anushka.expensetracker

import androidx.compose.ui.window.ComposeUIViewController
import com.anushka.expensetracker.data.createExpenseRepository

fun MainViewController() = ComposeUIViewController { App(expenseRepository = createExpenseRepository()) }