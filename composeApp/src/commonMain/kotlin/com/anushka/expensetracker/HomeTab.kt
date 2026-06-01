package com.anushka.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.anushka.expensetracker.data.ExpenseEntry

@Composable
internal fun HomeTab(
    expenses: List<ExpenseEntry>,
    todayTotal: Double,
    monthTotal: Double,
) {
    var categorySortMode by rememberSaveable { mutableStateOf(CategorySortMode.ByTotalDesc) }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var showCategoryPicker by remember { mutableStateOf(false) }

    val categoryTotals = remember(expenses) { expenses.toCategoryTotals() }
    val sortedCategoryTotals = remember(categoryTotals, categorySortMode) {
        when (categorySortMode) {
            CategorySortMode.ByTotalDesc -> categoryTotals.sortedByDescending { it.total }
            CategorySortMode.ByNameAsc -> categoryTotals.sortedBy { it.category.lowercase() }
        }
    }
    val filteredRecent = remember(expenses, selectedCategory) {
        val base =
            if (selectedCategory == null) expenses else expenses.filter { it.category == selectedCategory }
        base.take(5)
    }

    LazyColumn(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .safeContentPadding()
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            top = 16.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            DashboardHeaderCard(
                title = UiStrings.homeTitle,
                subtitle = UiStrings.homeSubtitle,
                todayTotal = todayTotal,
                monthTotal = monthTotal,
                footer = expenses.takeIf { it.isNotEmpty() }?.size?.let(UiStrings::expensesSaved),
            )
        }

        item {
            HomeCategoryToolbar(
                categorySortMode = categorySortMode,
                selectedCategory = selectedCategory,
                onOpenPicker = { showCategoryPicker = true },
                onToggleSort = {
                    categorySortMode = when (categorySortMode) {
                        CategorySortMode.ByTotalDesc -> CategorySortMode.ByNameAsc
                        CategorySortMode.ByNameAsc -> CategorySortMode.ByTotalDesc
                    }
                },
                onClearFilter = { selectedCategory = null },
            )
        }

        item {
            SectionHeader(
                title = if (selectedCategory == null) UiStrings.recentExpenses else UiStrings.recentExpensesInCategory(
                    selectedCategory!!
                ),
                subtitle = if (filteredRecent.isEmpty()) {
                    UiStrings.noRecentExpensesForView
                } else {
                    UiStrings.showingRecentExpenses(filteredRecent.size)
                },
            )
        }

        if (filteredRecent.isEmpty()) {
            item {
                EmptyStateCard(UiStrings.noExpensesYet)
            }
        } else {
            items(filteredRecent, key = { it.id }) { entry ->
                ExpenseHistoryCard(entry = entry)
            }
        }
    }

    if (showCategoryPicker) {
        HomeCategoryPickerDialog(
            categories = sortedCategoryTotals,
            selectedCategory = selectedCategory,
            onDismiss = { showCategoryPicker = false },
            onCategorySelected = { category ->
                selectedCategory = category
                showCategoryPicker = false
            },
            onClearSelection = {
                selectedCategory = null
                showCategoryPicker = false
            },
        )
    }
}

private enum class CategorySortMode {
    ByTotalDesc,
    ByNameAsc,
}

internal data class CategoryTotal(
    val category: String,
    val total: Double,
    val count: Int,
)

private fun List<ExpenseEntry>.toCategoryTotals(): List<CategoryTotal> =
    groupBy { it.category.trim() }
        .map { (category, items) ->
            CategoryTotal(
                category = category.ifBlank { UiStrings.uncategorized },
                total = items.sumOf { it.amount },
                count = items.size,
            )
        }

@Composable
private fun HomeCategoryToolbar(
    categorySortMode: CategorySortMode,
    selectedCategory: String?,
    onOpenPicker: () -> Unit,
    onToggleSort: () -> Unit,
    onClearFilter: () -> Unit,
) {
    SectionCard(title = UiStrings.categoriesTitle) {
        PickerTextField(
            value = selectedCategory ?: UiStrings.allCategories,
            label = UiStrings.categoryFilterLabel,
            helperText = UiStrings.browseAllCategoriesHint,
            onClick = onOpenPicker,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedCategory?.let(UiStrings::filteredBy) ?: UiStrings.browseAllCategories,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (selectedCategory != null) {
            BottomBarButton(
                label = UiStrings.clearFilter,
                selected = false,
                onClick = onClearFilter,
            )
        }
    }
}

@Composable
private fun HomeCategoryPickerDialog(
    categories: List<CategoryTotal>,
    selectedCategory: String?,
    onDismiss: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onClearSelection: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(UiStrings.allCategoriesDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (categories.isEmpty()) {
                    Text(UiStrings.noCategoriesYet)
                } else {
                    categories.forEach { category ->
                        Button(
                            onClick = { onCategorySelected(category.category) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (category.category == selectedCategory) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                contentColor = if (category.category == selectedCategory) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            ),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(category.category)
                                Text(format2dp(category.total))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedCategory != null) {
                TextButton(onClick = onClearSelection) {
                    Text(UiStrings.clearSelection)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(UiStrings.close)
            }
        },
    )
}

@Composable
internal fun CategorySummaryRow(
    category: CategoryTotal,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainer,
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f, fill = true)) {
            Text(
                text = category.category,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = UiStrings.itemCount(category.count),
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = format2dp(category.total),
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (selected) UiStrings.tapToClear else UiStrings.tapToFilter,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
