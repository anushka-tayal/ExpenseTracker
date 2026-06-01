package com.anushka.expensetracker

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.anushka.expensetracker.data.ExpenseRepository
import com.anushka.expensetracker.data.createExpenseRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val expenseRepository: ExpenseRepository = createExpenseRepository(applicationContext)
        setContent {
            App(
                expenseRepository = expenseRepository,
                onExpenseSaved = {
                    Toast.makeText(applicationContext, "Expense saved", Toast.LENGTH_SHORT).show()
                },
            )
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App(expenseRepository = PreviewExpenseRepository())
}
