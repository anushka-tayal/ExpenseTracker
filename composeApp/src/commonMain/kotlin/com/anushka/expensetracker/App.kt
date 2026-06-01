package com.anushka.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.anushka.expensetracker.data.ExpenseDraft
import com.anushka.expensetracker.data.ExpenseEntry
import com.anushka.expensetracker.data.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDate

@Composable
fun App(
    expenseRepository: ExpenseRepository,
    onExpenseSaved: () -> Unit = {},
) {
    MaterialTheme {
        val expenses by expenseRepository.expenses.collectAsState(initial = emptyList())
        val dashboardState = rememberDashboardState(expenses)

        var selectedTab by rememberSaveable { mutableStateOf(AppTab.Expense) }

        Scaffold(
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    BottomBarButton(
                        label = UiStrings.homeTab,
                        selected = selectedTab == AppTab.Home,
                        onClick = { selectedTab = AppTab.Home },
                    )
                    BottomBarButton(
                        label = UiStrings.expenseTab,
                        selected = selectedTab == AppTab.Expense,
                        onClick = { selectedTab = AppTab.Expense },
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
            ) {
                when (selectedTab) {
                    AppTab.Home -> HomeTab(
                        expenses = expenses,
                        todayTotal = dashboardState.todayTotal,
                        monthTotal = dashboardState.monthTotal,
                    )

                    AppTab.Expense -> ExpenseTab(
                        expenseRepository = expenseRepository,
                        expenses = expenses,
                        today = dashboardState.today,
                        todayTotal = dashboardState.todayTotal,
                        monthTotal = dashboardState.monthTotal,
                        onExpenseSaved = onExpenseSaved,
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberDashboardState(expenses: List<ExpenseEntry>): DashboardState {
    val today = remember { LocalDate.fromEpochDays(todayUtcEpochDays()) }

    return remember(expenses, today) {
        val todayTotal = expenses
            .filter { it.date == today }
            .sumOf { it.amount }
        val monthPrefix = today.toString().take(7)
        val monthTotal = expenses
            .filter { it.date.toString().take(7) == monthPrefix }
            .sumOf { it.amount }

        DashboardState(
            today = today,
            todayTotal = todayTotal,
            monthTotal = monthTotal,
        )
    }
}

private enum class AppTab {
    Home,
    Expense,
}

private data class DashboardState(
    val today: LocalDate,
    val todayTotal: Double,
    val monthTotal: Double,
)

@Preview
@Composable
private fun AppPreview() {
    val repo = remember { PreviewExpenseRepository() }
    App(expenseRepository = repo)
}

internal class PreviewExpenseRepository : ExpenseRepository {
    private val _expenses = MutableStateFlow(
        listOf(
            ExpenseEntry(
                id = 1,
                amount = 12.5,
                category = UiStrings.previewFood,
                date = LocalDate.fromEpochDays(todayUtcEpochDays()),
                note = UiStrings.previewLunch,
            ),
            ExpenseEntry(
                id = 2,
                amount = 40.0,
                category = UiStrings.previewTransport,
                date = LocalDate.fromEpochDays(todayUtcEpochDays()),
                note = null,
            ),
        ),
    )

    override val expenses: StateFlow<List<ExpenseEntry>> = _expenses

    override suspend fun addExpense(draft: ExpenseDraft) {
        val nextId = (_expenses.value.maxOfOrNull { it.id } ?: 0L) + 1L
        _expenses.value += ExpenseEntry(
                    id = nextId,
                    amount = draft.amount,
                    category = draft.category,
                    date = draft.date,
                    note = draft.note,
                )
    }
}
