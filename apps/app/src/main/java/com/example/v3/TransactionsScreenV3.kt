package com.example.v3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.ui.components.AddTransactionSheet
import com.example.ui.components.AppTopBar
import com.example.ui.components.FilterChipRow
import com.example.ui.components.MonthSummaryBanner
import com.example.ui.components.TransactionDetailSheet
import com.example.ui.components.TransactionRow
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral600
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Radius
import com.example.ui.theme.Spacing
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.FinSightViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// =============================================================================
// TransactionsScreenV3 — M8 Transactions Redesign
//
// Preserves filtering, sorting, and grouping business logic perfectly.
// Replaces light UI components with Dark Premium M8 components.
// Introduces MonthSummaryBanner and TransactionDetailSheet.
// =============================================================================

private val TransactionCategories = listOf(
    "All", "Expense", "Income", "Food", "Transport", "Shopping", "Entertainment", "Education", "Others"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreenV3(
    viewModel: FinSightViewModel,
    onMenuClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val transactions by viewModel.allTransactions.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showAddSheet by remember { mutableStateOf(false) }
    var selectedTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    // PRESERVED EXACTLY: Filtering & Sorting
    val filteredTransactions = remember(transactions, searchQuery, selectedCategory) {
        transactions
            .filter { transaction ->
                val isExpense = transaction.type == "Expense"
                val matchesCategory = when (selectedCategory) {
                    "All" -> true
                    "Expense" -> isExpense
                    "Income" -> !isExpense
                    "Others" -> isOtherCategory(transaction.category)
                    else -> transaction.category.equals(selectedCategory, ignoreCase = true)
                }
                val matchesSearch = searchQuery.isBlank() ||
                    transaction.name.contains(searchQuery, ignoreCase = true) ||
                    transaction.category.contains(searchQuery, ignoreCase = true) ||
                    transaction.notes.contains(searchQuery, ignoreCase = true)

                matchesCategory && matchesSearch
            }
            .sortedWith(compareByDescending<TransactionEntity> { it.dateStr }.thenByDescending { it.id })
    }

    // PRESERVED EXACTLY: Grouping
    val groupedTransactions = remember(filteredTransactions) {
        filteredTransactions.groupBy { it.dateStr }
    }

    // Totals for Banner
    val totalIncome = remember(filteredTransactions) {
        filteredTransactions.filter { it.type != "Expense" }.sumOf { it.amount }
    }
    val totalExpense = remember(filteredTransactions) {
        filteredTransactions.filter { it.type == "Expense" }.sumOf { it.amount }
    }

    Scaffold(
        containerColor = Neutral950,
        floatingActionButton = {
            FloatingAddButton(onClick = { showAddSheet = true })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = Spacing.screenHorizontal),
                contentPadding = PaddingValues(bottom = Spacing.bottomNavHeight + 110.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                item {
                    AppTopBar(
                        userName = userName,
                        notificationCount = notifications.size,
                        onMenuClick = onMenuClick,
                        onNotificationsClick = onNotificationsClick
                    )
                }

                // Search Bar
                item {
                    DarkSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it }
                    )
                }

                // Filter Chips
                item {
                    FilterChipRow(
                        categories = TransactionCategories,
                        selectedCategory = selectedCategory,
                        onCategorySelected = { selectedCategory = it }
                    )
                }

                // Summary Banner
                item {
                    MonthSummaryBanner(
                        totalIncome = totalIncome,
                        totalExpense = totalExpense
                    )
                }

                if (groupedTransactions.isEmpty()) {
                    item {
                        EmptyTransactionsState(
                            hasFilters = searchQuery.isNotBlank() || selectedCategory != "All",
                            onClearFilters = {
                                searchQuery = ""
                                selectedCategory = "All"
                            }
                        )
                    }
                } else {
                    groupedTransactions.forEach { (dateStr, dateTransactions) ->
                        item(key = "header-$dateStr") {
                            Text(
                                text = friendlyDateHeader(dateStr),
                                style = Typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Neutral400
                                ),
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }

                        items(
                            items = dateTransactions,
                            key = { transaction -> transaction.id }
                        ) { transaction ->
                            AnimatedTransactionRow(
                                transaction = transaction,
                                onClick = { selectedTransaction = transaction }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddTransactionSheet(
            onDismiss = { showAddSheet = false },
            onAdd = { name, amount, category, subCategory, type, notes ->
                viewModel.addTransaction(
                    name = name,
                    amount = amount,
                    category = category,
                    subCategory = subCategory,
                    type = type,
                    dateStr = "",
                    notes = notes
                )
                showAddSheet = false
            }
        )
    }

    selectedTransaction?.let { tx ->
        TransactionDetailSheet(
            transaction = tx,
            onDismiss = { selectedTransaction = null },
            onDelete = {
                viewModel.deleteTransaction(tx)
                selectedTransaction = null
            }
        )
    }
}

@Composable
private fun DarkSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        placeholder = {
            Text(
                text = "Search transactions...",
                color = Neutral400,
                style = Typography.bodyMedium
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = Neutral400,
                modifier = Modifier.size(20.dp)
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(Radius.lg),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Neutral800,
            unfocusedContainerColor = Neutral800,
            disabledContainerColor = Neutral800,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            cursorColor = Indigo400,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        )
    )
}

@Composable
private fun AnimatedTransactionRow(
    transaction: TransactionEntity,
    onClick: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    visible = true

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + slideInVertically(
            animationSpec = tween(360, easing = FastOutSlowInEasing),
            initialOffsetY = { it / 4 }
        ),
        exit = fadeOut(tween(150)) + slideOutVertically(targetOffsetY = { it / 4 })
    ) {
        TransactionRow(
            transaction = transaction,
            onClick = onClick
        )
    }
}

@Composable
private fun EmptyTransactionsState(hasFilters: Boolean, onClearFilters: () -> Unit) {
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
                    imageVector = Icons.Default.Receipt,
                    contentDescription = null,
                    tint = Neutral400,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (hasFilters) "No matching transactions" else "No transactions yet",
                style = Typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = if (hasFilters) {
                    "Try adjusting your search or filter."
                } else {
                    "Tap the + button to record an income or expense."
                },
                style = Typography.bodyMedium.copy(color = Neutral400),
                textAlign = TextAlign.Center
            )
        }

        if (hasFilters) {
            Surface(
                onClick = onClearFilters,
                color = Neutral800,
                shape = RoundedCornerShape(Radius.full),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = "Clear Filters",
                    style = Typography.labelMedium.copy(color = Color.White),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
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
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Add transaction",
            modifier = Modifier.size(28.dp)
        )
    }
}

private fun isOtherCategory(category: String): Boolean {
    val normalized = category.lowercase(Locale.getDefault())
    return normalized !in setOf(
        "food", "transport", "shopping", "entertainment", "education", "salary", "income", "healthcare"
    )
}

private fun friendlyDateHeader(dateStr: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = parser.parse(dateStr) ?: return dateStr
        
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val txDate = Calendar.getInstance().apply { time = date }
        
        when {
            txDate.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            txDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> "TODAY"
            
            txDate.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            txDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) - 1 -> "YESTERDAY"
            
            else -> {
                val formatter = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
                formatter.format(date).uppercase(Locale.getDefault())
            }
        }
    } catch (_: Exception) {
        dateStr.ifBlank { "TODAY" }
    }
}
