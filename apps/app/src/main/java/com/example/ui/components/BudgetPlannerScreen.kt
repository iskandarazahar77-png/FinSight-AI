package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinSightViewModel
import java.util.Locale

@Composable
fun BudgetPlannerScreen(viewModel: FinSightViewModel) {
    val txs by viewModel.allTransactions.collectAsState()
    val budgets by viewModel.allBudgets.collectAsState()
    
    val totalLimit = budgets.sumOf { it.amountLimit }
    val totalSpent = txs.filter { it.type == "Expense" }.sumOf { it.amount }
    val overallProgress = if (totalLimit > 0) (totalSpent / totalLimit).coerceIn(0.0, 1.0) else 0.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Budget Planner",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                TextButton(onClick = { }) {
                    Text("Edit", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Primary))
                }
            }
        }

        // Overall Budget Card
        item {
            PremiumCard {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text("Overall Budget", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RM ${String.format(Locale.getDefault(), "%,.2f", totalLimit - totalSpent)}",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                            Text(
                                text = "Left of RM ${String.format(Locale.getDefault(), "%,.0f", totalLimit)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                            CircularProgressIndicator(
                                progress = (1 - overallProgress).toFloat(),
                                strokeWidth = 8.dp,
                                modifier = Modifier.fillMaxSize(),
                                color = Success,
                                trackColor = Neutral,
                                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                            Text("${((1 - overallProgress) * 100).toInt()}%", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        // Category Budgets
        item {
            Text(
                text = "Category Budgets",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }

        items(BudgetCategories) { cat ->
            val setBudget = budgets.find { it.category == cat }?.amountLimit ?: 500.0 // Mocked limit if not set
            val spentAmount = txs.filter { it.category == cat && it.type == "Expense" }.sumOf { it.amount }
            val progress = if (setBudget > 0.0) (spentAmount / setBudget).coerceIn(0.0, 1.0) else 0.0

            PremiumCard(elevation = 1.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(shape = CircleShape, color = Neutral, modifier = Modifier.size(40.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(getBudgetIcon(cat), contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                                }
                            }
                            Column {
                                Text(cat, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                                Text("RM ${spentAmount.toInt()} / RM ${setBudget.toInt()}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                        Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    }

                    FinancialProgressBar(
                        progress = progress.toFloat(),
                        color = if (progress > 0.9) Danger else Primary,
                        trackColor = Neutral
                    )
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

private val BudgetCategories = listOf("Food", "Transport", "Entertainment", "Shopping", "Education", "Bills")

private fun getBudgetIcon(cat: String): ImageVector {
    return when(cat) {
        "Food" -> Icons.Default.Restaurant
        "Transport" -> Icons.Default.DirectionsCar
        "Entertainment" -> Icons.Default.LocalPlay
        "Education" -> Icons.Default.School
        "Shopping" -> Icons.Default.ShoppingBag
        "Bills" -> Icons.Default.Receipt
        else -> Icons.Default.Category
    }
}
