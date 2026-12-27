package com.example.v3

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SavingsGoalEntity
import com.example.data.TransactionEntity
import com.example.report.CsvExporter
import com.example.report.PdfExporter
import com.example.report.ReportExporter
import com.example.ui.components.AppTopBar
import com.example.ui.components.ExportSection
import com.example.ui.components.FinancialSummaryCard
import com.example.ui.components.MonthReportCard
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Radius
import com.example.ui.theme.Spacing
import com.example.ui.theme.Success
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.FinSightViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// =============================================================================
// ReportsScreenV3 — M12 Dark Premium Redesign
//
// Preserves complete business logic, dynamic report generation, and exports.
// Replaces light UI with M12 Dark Neutral950 layout and components.
// =============================================================================

@Composable
fun ReportsScreenV3(
    viewModel: FinSightViewModel,
    onMenuClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val transactions by viewModel.allTransactions.collectAsState()
    val savingsGoals by viewModel.allSavingsGoals.collectAsState()
    val aiState by viewModel.aiState.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    val monthLabel = remember { currentMonthReportLabel() }
    val monthTransactions = remember(transactions) { filterThisMonth(transactions) }

    val income = remember(monthTransactions) { monthTransactions.filter { it.type == "Income" }.sumOf { it.amount } }
    val expense = remember(monthTransactions) { monthTransactions.filter { it.type == "Expense" }.sumOf { it.amount } }
    val totalSavings = remember(income, expense) { income - expense }
    
    val healthScore = aiState.healthScore.coerceIn(0, 100)
    val healthCategory = aiState.healthCategory.ifBlank { "Good" }
    val persona = aiState.persona.ifBlank { "Balanced Spender" }
    
    val recommendation = remember(aiState) {
        when {
            aiState.personaAdvice.isNotBlank() -> aiState.personaAdvice
            aiState.recommendations.isNotEmpty() -> aiState.recommendations.first()
            else -> "Keep tracking your daily expenses for smarter insights."
        }
    }

    val hasReportData = monthTransactions.isNotEmpty() || savingsGoals.isNotEmpty()
    val recentTransactions = remember(monthTransactions) {
        monthTransactions.sortedWith(compareByDescending<TransactionEntity> { it.dateStr }.thenByDescending { it.id }).take(3)
    }
    val activeGoals = remember(savingsGoals) { savingsGoals.filter { it.currentAmount < it.targetAmount } }

    val context = LocalContext.current

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(ReportExporter.PDF_MIME)) { uri: Uri? ->
        uri?.let {
            val success = PdfExporter.export(
                context = context,
                uri = it,
                transactions = transactions,
                income = income,
                expense = expense,
                savings = totalSavings,
                healthScore = healthScore,
                persona = persona
            )
            Toast.makeText(context, if (success) "PDF Report saved successfully" else "Failed to save PDF", Toast.LENGTH_LONG).show()
        }
    }

    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(ReportExporter.CSV_MIME)) { uri ->
        uri?.let {
            val success = CsvExporter.export(context, it, transactions)
            Toast.makeText(context, if (success) "CSV Report saved successfully" else "Failed to save CSV", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        containerColor = Neutral950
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
                            text = "Reports",
                            style = Typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Text(
                            text = "Your financial summary and exports",
                            style = Typography.bodyMedium.copy(color = Neutral400)
                        )
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(280)) + slideInVertically(tween(360, easing = FastOutSlowInEasing), initialOffsetY = { it / 5 })
                    ) {
                        MonthReportCard(monthLabel = monthLabel, readyToDownload = hasReportData)
                    }
                }

                if (!hasReportData) {
                    item {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(320)) + slideInVertically(tween(380, easing = FastOutSlowInEasing), initialOffsetY = { it / 5 })
                        ) {
                            ReportsEmptyState(monthLabel = monthLabel)
                        }
                    }
                } else {
                    item {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(320)) + slideInVertically(tween(380, easing = FastOutSlowInEasing), initialOffsetY = { it / 5 })
                        ) {
                            FinancialSummaryCard(
                                income = income,
                                expense = expense,
                                totalSavings = totalSavings,
                                healthScore = healthScore,
                                healthCategory = healthCategory
                            )
                        }
                    }

                    item {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(360)) + slideInVertically(tween(400, easing = FastOutSlowInEasing), initialOffsetY = { it / 5 })
                        ) {
                            AISummaryCard(
                                persona = persona,
                                healthScore = healthScore,
                                healthCategory = healthCategory,
                                recommendation = recommendation
                            )
                        }
                    }

                    if (recentTransactions.isNotEmpty()) {
                        item {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(400)) + slideInVertically(tween(420, easing = FastOutSlowInEasing), initialOffsetY = { it / 5 })
                            ) {
                                RecentTransactionsCard(transactions = recentTransactions)
                            }
                        }
                    }

                    if (activeGoals.isNotEmpty()) {
                        item {
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(440)) + slideInVertically(tween(440, easing = FastOutSlowInEasing), initialOffsetY = { it / 5 })
                            ) {
                                GoalProgressCard(goals = activeGoals.take(3))
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(460)) + slideInVertically(tween(460, easing = FastOutSlowInEasing), initialOffsetY = { it / 5 })
                    ) {
                        ExportSection(
                            enabled = hasReportData,
                            onPdfClick = { pdfLauncher.launch(ReportExporter.pdfFileName()) },
                            onCsvClick = { csvLauncher.launch(ReportExporter.csvFileName()) },
                            onShareClick = {
                                val sendIntent: Intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, "Here is my FinSight AI financial report for $monthLabel!\nHealth Score: $healthScore ($healthCategory)")
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, null)
                                context.startActivity(shareIntent)
                            }
                        )
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun ReportsEmptyState(monthLabel: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = Neutral800,
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Description, contentDescription = null, tint = Neutral400, modifier = Modifier.size(32.dp))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "No report data available",
                style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
                textAlign = TextAlign.Center
            )
            Text(
                text = "$monthLabel has no transactions yet. Add activity to generate your financial report.",
                style = Typography.bodyMedium.copy(color = Neutral400),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AISummaryCard(
    persona: String,
    healthScore: Int,
    healthCategory: String,
    recommendation: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "AI Summary",
            style = Typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = Neutral400)
        )
        Box(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.lg)).background(Neutral800).padding(20.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(Radius.md)).background(Indigo500.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.SmartToy, contentDescription = null, tint = Indigo400, modifier = Modifier.size(24.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = persona.ifBlank { "Balanced Spender" },
                            style = Typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Box(modifier = Modifier.clip(RoundedCornerShape(Radius.sm)).background(Success.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Text(
                                text = "${healthScore.coerceIn(0, 100)} · ${healthCategory.ifBlank { "Good" }}",
                                style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Success)
                            )
                        }
                    }
                    Text(
                        text = recommendation.ifBlank { "Keep tracking your expenses for smarter insights." },
                        style = Typography.bodySmall.copy(color = Neutral400)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentTransactionsCard(transactions: List<TransactionEntity>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Recent Transactions",
            style = Typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = Neutral400)
        )
        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.lg)).background(Neutral800)) {
            Column {
                transactions.forEachIndexed { index, transaction ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = transaction.name,
                                style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${transaction.category} · ${transaction.dateStr}",
                                style = Typography.labelSmall.copy(color = Neutral400)
                            )
                        }
                        Text(
                            text = "${if (transaction.type == "Income") "+" else "-"}RM${formatMoney(transaction.amount)}",
                            style = Typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = if (transaction.type == "Income") IncomeGreen else ExpenseRed
                            )
                        )
                    }
                    if (index < transactions.lastIndex) {
                        HorizontalDivider(color = Neutral700, modifier = Modifier.padding(horizontal = 18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalProgressCard(goals: List<SavingsGoalEntity>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Goal Progress",
            style = Typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = Neutral400)
        )
        Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.lg)).background(Neutral800).padding(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                goals.forEach { goal ->
                    val progress = if (goal.targetAmount > 0.0) {
                        (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
                    } else 0f
                    val animatedProgress by animateFloatAsState(
                        targetValue = progress,
                        animationSpec = tween(760, easing = FastOutSlowInEasing),
                        label = "reportsGoalProgress"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = goal.title,
                                style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${(animatedProgress * 100).toInt()}%",
                                style = Typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = Indigo400)
                            )
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Neutral700)) {
                            Box(modifier = Modifier.fillMaxWidth(animatedProgress).height(8.dp).clip(CircleShape).background(Indigo500))
                        }
                        Text(
                            text = "RM${formatMoney(goal.currentAmount)} of RM${formatMoney(goal.targetAmount)}",
                            style = Typography.labelSmall.copy(color = Neutral400)
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// Pure Logic Functions (PRESERVED EXACTLY)
// =============================================================================

private fun currentMonthReportLabel(): String {
    val formatter = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    return "${formatter.format(Calendar.getInstance().time)} Report"
}

private fun filterThisMonth(transactions: List<TransactionEntity>): List<TransactionEntity> {
    val now = Calendar.getInstance()
    return transactions.filter { transaction ->
        val date = parseDate(transaction.dateStr) ?: return@filter false
        val txCalendar = Calendar.getInstance().apply { time = date }
        txCalendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) && txCalendar.get(Calendar.MONTH) == now.get(Calendar.MONTH)
    }
}

private fun parseDate(dateStr: String): java.util.Date? {
    return try { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr) } catch (_: Exception) { null }
}

private fun formatMoney(amount: Double): String {
    return String.format(Locale.getDefault(), "%,.2f", amount)
}
