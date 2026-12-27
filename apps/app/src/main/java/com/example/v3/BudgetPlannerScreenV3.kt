package com.example.v3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BudgetEntity
import com.example.data.TransactionEntity
import com.example.ui.components.AppTopBar
import com.example.ui.components.BudgetAlertCard
import com.example.ui.components.CategoryBudgetCard
import com.example.ui.components.OverallBudgetCard
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral600
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Radius
import com.example.ui.theme.Spacing
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.FinSightViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// =============================================================================
// BudgetPlannerScreenV3 — M9 Dark Premium Redesign
//
// Perfectly preserves all budget calculations and pure functions.
// Uses new M9 components: OverallBudgetCard, CategoryBudgetCard, BudgetAlertCard.
// Redesigned dark-theme bottom sheets for add/edit.
// =============================================================================

private val DefaultBudgetCategories = listOf(
    "Food", "Transport", "Shopping", "Entertainment", "Education", "Healthcare", "Bills", "Others"
)

private data class CategoryBudgetUi(
    val category: String,
    val limit: Double,
    val spent: Double,
    val remaining: Double,
    val usagePercent: Float
)

private data class BudgetOverview(
    val monthlyBudget: Double,
    val totalExpenses: Double,
    val remainingBudget: Double,
    val savings: Double,
    val usagePercent: Float
)

private enum class BudgetAlertLevel { Warning, Exceeded }

private data class BudgetAlert(
    val category: String,
    val message: String,
    val level: BudgetAlertLevel,
    val usagePercent: Float
)

@Composable
fun BudgetPlannerScreenV3(
    viewModel: FinSightViewModel,
    onMenuClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val transactions by viewModel.allTransactions.collectAsState()
    val budgets by viewModel.allBudgets.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var showAddSheet by remember { mutableStateOf(false) }
    var showEditSheet by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<String?>(null) }

    // PRESERVED EXACTLY: Math logic
    val monthTransactions = remember(transactions) { filterThisMonth(transactions) }
    val overview = remember(budgets, monthTransactions) { buildBudgetOverview(budgets, monthTransactions) }
    val categoryBudgets = remember(budgets, monthTransactions) { buildCategoryBudgets(budgets, monthTransactions) }
    val alerts = remember(categoryBudgets) { buildBudgetAlerts(categoryBudgets) }

    Scaffold(
        containerColor = Neutral950,
        floatingActionButton = {
            FloatingAddButton(onClick = { showAddSheet = true })
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.screenHorizontal),
                contentPadding = PaddingValues(bottom = Spacing.bottomNavHeight + 110.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Bar
                item {
                    AppTopBar(
                        userName = userName,
                        notificationCount = notifications.size,
                        onMenuClick = onMenuClick,
                        onNotificationsClick = onNotificationsClick
                    )
                }

                // Header Titles
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Budget Planner",
                            style = Typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Text(
                            text = "Track your monthly spending limits",
                            style = Typography.bodyMedium.copy(color = Neutral400)
                        )
                    }
                }

                // Empty State or Content
                if (budgets.isEmpty()) {
                    item {
                        EmptyBudgetState(onAddClick = { showAddSheet = true })
                    }
                } else {
                    item {
                        OverallBudgetCard(
                            monthlyBudget = overview.monthlyBudget,
                            totalExpenses = overview.totalExpenses,
                            remainingBudget = overview.remainingBudget,
                            savings = overview.savings,
                            usagePercent = overview.usagePercent
                        )
                    }

                    if (alerts.isNotEmpty()) {
                        item {
                            Text(
                                text = "ALERTS",
                                style = Typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = Neutral400),
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }
                        itemsIndexed(alerts, key = { _, a -> a.category }) { _, alert ->
                            BudgetAlertCard(
                                category = alert.category,
                                message = alert.message,
                                isExceeded = alert.level == BudgetAlertLevel.Exceeded,
                                usagePercent = alert.usagePercent
                            )
                        }
                    }

                    item {
                        Text(
                            text = "CATEGORIES",
                            style = Typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = Neutral400),
                            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                        )
                    }

                    itemsIndexed(categoryBudgets, key = { _, c -> c.category }) { index, cat ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(250 + index * 50)) + slideInVertically(
                                animationSpec = tween(360, easing = FastOutSlowInEasing),
                                initialOffsetY = { it / 4 }
                            )
                        ) {
                            CategoryBudgetCard(
                                category = cat.category,
                                limit = cat.limit,
                                spent = cat.spent,
                                remaining = cat.remaining,
                                usagePercent = cat.usagePercent,
                                onEditClick = {
                                    editingCategory = cat.category
                                    showEditSheet = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        BudgetFormSheet(
            title = "Add Budget",
            initialCategory = DefaultBudgetCategories.firstOrNull { cat ->
                budgets.none { it.category.equals(cat, ignoreCase = true) }
            }.orEmpty(),
            existingCategories = budgets.map { it.category },
            onDismiss = { showAddSheet = false },
            onSave = { category, amount ->
                viewModel.updateBudget(category, amount)
                showAddSheet = false
            }
        )
    }

    if (showEditSheet) {
        EditBudgetSheet(
            budgets = budgets,
            preselectedCategory = editingCategory,
            onDismiss = {
                showEditSheet = false
                editingCategory = null
            },
            onSave = { category, amount ->
                viewModel.updateBudget(category, amount)
                showEditSheet = false
                editingCategory = null
            }
        )
    }
}

@Composable
private fun EmptyBudgetState(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = Neutral800,
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Savings,
                    contentDescription = null,
                    tint = Neutral400,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "No budgets yet",
                style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Create category budgets to track spending.",
                style = Typography.bodyMedium.copy(color = Neutral400),
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = onAddClick,
            modifier = Modifier.padding(top = 16.dp).height(52.dp),
            shape = RoundedCornerShape(Radius.lg),
            colors = ButtonDefaults.buttonColors(containerColor = Indigo500)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("Add Your First Budget", style = Typography.labelLarge.copy(color = Color.White))
        }
    }
}

@Composable
private fun FloatingAddButton(onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "fabScale"
    )

    FloatingActionButton(
        onClick = onClick,
        modifier = Modifier.scale(scale),
        shape = RoundedCornerShape(20.dp),
        containerColor = Indigo500,
        contentColor = Color.White
    ) {
        Icon(Icons.Default.Add, contentDescription = "Add budget", modifier = Modifier.size(28.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BudgetFormSheet(
    title: String,
    initialCategory: String,
    existingCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf(initialCategory.ifBlank { "Food" }) }
    var amount by remember { mutableStateOf("") }

    val availableCategories = remember(existingCategories) {
        DefaultBudgetCategories.filter { cat ->
            existingCategories.none { it.equals(cat, ignoreCase = true) }
        }.ifEmpty { DefaultBudgetCategories }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Neutral900,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 16.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(RoundedCornerShape(Radius.full))
                    .background(Neutral600)
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SheetHeader(title = title, onDismiss = onDismiss)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Category",
                    style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableCategories.forEach { category ->
                        val selected = selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = category,
                                    style = Typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) Color.White else Neutral400
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Neutral800,
                                selectedContainerColor = Indigo600,
                                labelColor = Neutral400,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = selected,
                                borderColor = Color.Transparent, selectedBorderColor = Color.Transparent
                            )
                        )
                    }
                }
            }

            PremiumOutlinedField(
                value = amount,
                onValueChange = { amount = it },
                label = "Budget limit (RM)",
                keyboardType = KeyboardType.Decimal
            )

            SaveBudgetButton(
                enabled = amount.toDoubleOrNull()?.let { it > 0.0 } == true,
                onClick = {
                    val parsed = amount.toDoubleOrNull() ?: return@SaveBudgetButton
                    onSave(selectedCategory, parsed)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditBudgetSheet(
    budgets: List<BudgetEntity>,
    preselectedCategory: String?,
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember(budgets, preselectedCategory) {
        mutableStateOf(
            preselectedCategory?.takeIf { cat -> budgets.any { it.category == cat } }
                ?: budgets.firstOrNull()?.category.orEmpty()
        )
    }
    var amount by remember(selectedCategory, budgets) {
        mutableStateOf(
            budgets.find { it.category == selectedCategory }?.amountLimit
                ?.let { String.format(Locale.US, "%.2f", it).replace(".00", "") }
                .orEmpty()
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Neutral900,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 16.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(RoundedCornerShape(Radius.full))
                    .background(Neutral600)
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SheetHeader(title = "Edit Budget", onDismiss = onDismiss)

            if (budgets.isEmpty()) {
                Text(
                    text = "No budgets available to edit.",
                    style = Typography.bodySmall.copy(color = Neutral400)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Category",
                        style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        budgets.forEach { budget ->
                            val selected = selectedCategory == budget.category
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedCategory = budget.category
                                    amount = String.format(Locale.US, "%.2f", budget.amountLimit).replace(".00", "")
                                },
                                label = {
                                    Text(
                                        text = budget.category,
                                        style = Typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selected) Color.White else Neutral400
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = Neutral800,
                                    selectedContainerColor = Indigo600,
                                    labelColor = Neutral400,
                                    selectedLabelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true, selected = selected,
                                    borderColor = Color.Transparent, selectedBorderColor = Color.Transparent
                                )
                            )
                        }
                    }
                }

                PremiumOutlinedField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = "Budget limit (RM)",
                    keyboardType = KeyboardType.Decimal
                )

                SaveBudgetButton(
                    enabled = amount.toDoubleOrNull()?.let { it > 0.0 } == true,
                    onClick = {
                        val parsed = amount.toDoubleOrNull() ?: return@SaveBudgetButton
                        onSave(selectedCategory, parsed)
                    }
                )
            }
        }
    }
}

@Composable
private fun SheetHeader(title: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
        )
        IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = null, tint = Neutral400)
        }
    }
}

@Composable
private fun PremiumOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label, style = Typography.bodyMedium.copy(color = Neutral400)) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Indigo400,
            unfocusedBorderColor = Neutral800,
            focusedLabelColor = Indigo400,
            unfocusedLabelColor = Neutral400,
            cursorColor = Indigo400,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Neutral800,
            unfocusedContainerColor = Neutral800
        )
    )
}

@Composable
private fun SaveBudgetButton(enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(Radius.lg),
        colors = ButtonDefaults.buttonColors(
            containerColor = Indigo500,
            disabledContainerColor = Neutral800,
            disabledContentColor = Neutral600
        )
    ) {
        Text(
            text = "Save Budget",
            style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
        )
    }
}

// =============================================================================
// Pure Logic Functions (PRESERVED EXACTLY)
// =============================================================================

private fun buildBudgetOverview(budgets: List<BudgetEntity>, transactions: List<TransactionEntity>): BudgetOverview {
    val monthlyBudget = budgets.sumOf { it.amountLimit }
    val totalExpenses = transactions.filter { it.type == "Expense" }.sumOf { it.amount }
    val income = transactions.filter { it.type == "Income" }.sumOf { it.amount }
    val remainingBudget = monthlyBudget - totalExpenses
    val savings = income - totalExpenses
    val usagePercent = if (monthlyBudget > 0.0) (totalExpenses / monthlyBudget).toFloat() else 0f
    return BudgetOverview(monthlyBudget, totalExpenses, remainingBudget, savings, usagePercent)
}

private fun buildCategoryBudgets(budgets: List<BudgetEntity>, transactions: List<TransactionEntity>): List<CategoryBudgetUi> {
    return budgets.map { budget ->
        val spent = transactions
            .filter { it.type == "Expense" && it.category.equals(budget.category, ignoreCase = true) }
            .sumOf { it.amount }
        val remaining = budget.amountLimit - spent
        val usagePercent = if (budget.amountLimit > 0.0) (spent / budget.amountLimit).toFloat() else 0f
        CategoryBudgetUi(budget.category, budget.amountLimit, spent, remaining, usagePercent)
    }.sortedByDescending { it.usagePercent }
}

private fun buildBudgetAlerts(categoryBudgets: List<CategoryBudgetUi>): List<BudgetAlert> {
    return categoryBudgets.mapNotNull { budget ->
        when {
            budget.usagePercent > 1f -> BudgetAlert(
                budget.category, "Budget exceeded by RM ${formatMoney(budget.spent - budget.limit)}.",
                BudgetAlertLevel.Exceeded, budget.usagePercent
            )
            budget.usagePercent >= 0.8f -> BudgetAlert(
                budget.category, "You've used ${(budget.usagePercent * 100).toInt()}% of your ${budget.category} budget.",
                BudgetAlertLevel.Warning, budget.usagePercent
            )
            else -> null
        }
    }
}

private fun filterThisMonth(transactions: List<TransactionEntity>): List<TransactionEntity> {
    val now = Calendar.getInstance()
    return transactions.filter { transaction ->
        val date = parseDate(transaction.dateStr) ?: return@filter false
        val txCalendar = Calendar.getInstance().apply { time = date }
        txCalendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
            txCalendar.get(Calendar.MONTH) == now.get(Calendar.MONTH)
    }
}

private fun parseDate(dateStr: String): java.util.Date? {
    return try { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr) } catch (_: Exception) { null }
}

private fun formatMoney(amount: Double): String {
    return String.format(Locale.getDefault(), "%,.2f", amount)
}
