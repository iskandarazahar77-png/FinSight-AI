package com.example.v3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.AddTransactionSheet
import com.example.ui.components.AIInsightCard
import com.example.ui.components.AppTopBar
import com.example.ui.components.BalanceHeroCard
import com.example.ui.components.BudgetHealthRow
import com.example.ui.components.TransactionRow
import com.example.ui.components.formatMoney
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Radius
import com.example.ui.theme.Spacing
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.FinSightViewModel
import java.util.Calendar

// =============================================================================
// DashboardScreenV3 — Premium Home Screen (M3 Redesign)
//
// Preserved from original:
//   - All data sources: allTransactions, allSavingsGoals, aiState, apiPrediction
//   - All computed values: income, expense, balance, savings, healthScore
//   - All navigation callbacks: onAddExpense, onAddIncome, onAnalytics, onAICoach
//   - All header callbacks: onMenuClick, onNotificationsClick
//   - Budget data: allBudgets for health rows
//
// New in M3:
//   - AppTopBar (M2 component) replaces inline Header
//   - BalanceHeroCard (gradient) replaces WalletCard
//   - AIInsightCard (teal left border) replaces AIInsight + HealthCard
//   - BudgetHealthRow section (new — was absent before)
//   - TransactionRow section with "Recent" list (was absent before)
//   - ExtendedFloatingActionButton (collapses on scroll-down, expands on scroll-up)
//   - Quick action tiles redesigned for dark theme
// =============================================================================

@Composable
fun DashboardScreenV3(
    viewModel: FinSightViewModel,
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onAnalytics: () -> Unit,
    onAICoach: () -> Unit,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    // ── Observe ViewModel state (UNCHANGED from original) ──────────────────
    val transactions    by viewModel.allTransactions.collectAsState()
    val savingsGoals    by viewModel.allSavingsGoals.collectAsState()
    val budgets         by viewModel.allBudgets.collectAsState()
    val aiState         by viewModel.aiState.collectAsState()
    val apiPrediction   by viewModel.apiPrediction.collectAsState()
    val userName        by viewModel.userName.collectAsState()
    val notifications   by viewModel.notifications.collectAsState()

    // ── Computed values (UNCHANGED from original) ──────────────────────────
    val income       = transactions.filter { it.type == "Income" }.sumOf { it.amount }
    val expense      = transactions.filter { it.type == "Expense" }.sumOf { it.amount }
    val balance      = income - expense
    val healthScore  = aiState.healthScore.coerceIn(0, 100)

    // ── AI data: prefer FastAPI result, fallback to ML engine ──────────────
    val displayPersona = apiPrediction.persona.ifBlank { aiState.persona }
    val displayAdvice  = when {
        apiPrediction.advice.isNotBlank()            -> apiPrediction.advice
        apiPrediction.futureSpending > 0.0           ->
            "AI predicts RM ${formatMoney(apiPrediction.futureSpending)} future spending."
        aiState.recommendations.isNotEmpty()         -> aiState.recommendations.first()
        else                                         ->
            "Keep tracking your daily expenses for smarter insights."
    }
    val displayClass   = apiPrediction.spendingClass.ifBlank { aiState.rfClass }

    // ── Bottom sheet state for Add Transaction ─────────────────────────────
    var showAddSheet by remember { mutableStateOf(false) }

    // ── FAB collapse/expand on scroll ─────────────────────────────────────
    val listState       = rememberLazyListState()
    val isFabExpanded   by remember {
        derivedStateOf { listState.firstVisibleItemIndex == 0 }
    }

    // ── Budget map: category → (spent, limit) ─────────────────────────────
    val budgetRows = remember(budgets, transactions) {
        budgets
            .filter { it.amountLimit > 0 }
            .map { budget ->
                val spent = transactions
                    .filter { it.type == "Expense" && it.category == budget.category }
                    .sumOf { it.amount }
                Triple(budget.category, spent, budget.amountLimit)
            }
            .sortedByDescending { (_, spent, limit) ->
                if (limit > 0) spent / limit else 0.0
            }
            .take(4) // Show top 4 most-used budget categories on dashboard
    }

    // ── Recent transactions (up to 5 most recent) ─────────────────────────
    val recentTransactions = remember(transactions) {
        transactions.sortedByDescending { it.dateStr }.take(5)
    }

    Box(modifier = Modifier.fillMaxSize().background(Neutral950)) {

        LazyColumn(
            state  = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            // ── Top App Bar ──────────────────────────────────────────────
            item(key = "topbar") {
                AppTopBar(
                    userName              = userName,
                    notificationCount     = notifications.size,
                    onMenuClick           = onMenuClick,
                    onNotificationsClick  = onNotificationsClick
                )
            }

            // ── Greeting ─────────────────────────────────────────────────
            item(key = "greeting") {
                Column(
                    modifier = Modifier.padding(
                        start = Spacing.screenHorizontal,
                        end   = Spacing.screenHorizontal,
                        top   = 8.dp,
                        bottom = 4.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text  = greetingLabel(),
                        style = Typography.bodyMedium.copy(color = Neutral400)
                    )
                    Text(
                        text  = userName.ifBlank { "FinSight User" },
                        style = Typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        ),
                        maxLines = 1
                    )
                    Text(
                        text  = "Smart money. Better future.",
                        style = Typography.bodySmall.copy(color = Neutral400)
                    )
                }
            }

            // ── Balance Hero Card ─────────────────────────────────────────
            item(key = "balance") {
                BalanceHeroCard(
                    balance = balance,
                    income  = income,
                    expense = expense,
                    modifier = Modifier.padding(
                        horizontal = Spacing.screenHorizontal,
                        vertical   = 12.dp
                    )
                )
            }

            // ── Quick Action Tiles ────────────────────────────────────────
            item(key = "actions") {
                QuickActionRow(
                    onAddExpense = onAddExpense,
                    onAddIncome  = onAddIncome,
                    onAnalytics  = onAnalytics,
                    onAICoach    = onAICoach,
                    modifier     = Modifier.padding(
                        horizontal = Spacing.screenHorizontal,
                        vertical   = 4.dp
                    )
                )
            }

            // ── AI Insight Card ───────────────────────────────────────────
            item(key = "ai_insight") {
                DashboardSectionHeader(title = "AI COACH INSIGHT")
                AIInsightCard(
                    persona         = displayPersona,
                    advice          = displayAdvice,
                    spendingClass   = displayClass,
                    healthScore     = healthScore,
                    onViewFullAnalysis = onAICoach,
                    modifier        = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
            }

            // ── Budget Health Section ─────────────────────────────────────
            if (budgetRows.isNotEmpty()) {
                item(key = "budget_header") {
                    DashboardSectionHeader(title = "BUDGET HEALTH")
                }

                items(
                    count = budgetRows.size,
                    key   = { index -> "budget_${budgetRows[index].first}" }
                ) { index ->
                    val (category, spent, limit) = budgetRows[index]
                    BudgetHealthRow(
                        category = category,
                        spent    = spent,
                        limit    = limit,
                        modifier = Modifier.padding(
                            horizontal = Spacing.screenHorizontal,
                            vertical   = 6.dp
                        )
                    )
                    if (index < budgetRows.lastIndex) {
                        HorizontalDivider(
                            modifier  = Modifier.padding(
                                horizontal = Spacing.screenHorizontal + 56.dp
                            ),
                            color     = Neutral700,
                            thickness = 0.5.dp
                        )
                    }
                }
            }

            // ── Recent Transactions Section ───────────────────────────────
            item(key = "tx_header") {
                Row(
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(
                            start  = Spacing.screenHorizontal,
                            end    = Spacing.screenHorizontal,
                            top    = 20.dp,
                            bottom = 8.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        text  = "RECENT TRANSACTIONS",
                        style = Typography.labelMedium.copy(
                            color      = Neutral400,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text  = "See all →",
                        style = Typography.labelMedium.copy(
                            color      = Teal400,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.clickable { onAddExpense() }
                    )
                }
            }

            if (recentTransactions.isEmpty()) {
                item(key = "tx_empty") {
                    EmptyTransactionsState(
                        onAddFirst = onAddExpense,
                        modifier   = Modifier.padding(
                            horizontal = Spacing.screenHorizontal,
                            vertical   = 24.dp
                        )
                    )
                }
            } else {
                items(
                    count = recentTransactions.size,
                    key   = { index -> "tx_${recentTransactions[index].id}" }
                ) { index ->
                    TransactionRow(
                        transaction = recentTransactions[index],
                        onClick     = { onAddExpense() },
                        modifier    = Modifier.padding(
                            horizontal = Spacing.screenHorizontal,
                            vertical   = 3.dp
                        )
                    )
                }
            }

            // ── Bottom padding (FAB clearance) ────────────────────────────
            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(96.dp))
            }
        }

        // ── Extended FAB — collapses on scroll ────────────────────────────
        ExtendedFloatingActionButton(
            onClick          = { showAddSheet = true },
            expanded         = isFabExpanded,
            icon             = {
                Icon(
                    imageVector        = Icons.Default.Add,
                    contentDescription = "Add Transaction",
                    tint               = Color.White
                )
            },
            text             = {
                Text(
                    text  = "Add Transaction",
                    style = Typography.labelLarge.copy(
                        color      = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            },
            modifier         = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 24.dp),
            containerColor   = Indigo500,
            elevation        = FloatingActionButtonDefaults.elevation(
                defaultElevation = 6.dp
            )
        )

        // ── M4: AddTransactionSheet — shows directly on Dashboard ───────────────
        // dateStr="" preserved exactly per M4 constraint (business logic unchanged)
        if (showAddSheet) {
            AddTransactionSheet(
                onDismiss = { showAddSheet = false },
                onAdd     = { name, amount, category, subCategory, type, notes ->
                    viewModel.addTransaction(
                        name        = name,
                        amount      = amount,
                        category    = category,
                        subCategory = subCategory,
                        type        = type,
                        dateStr     = "",   // preserved: empty → ViewModel uses today's date
                        notes       = notes
                    )
                }
            )
        }
    }
}

// =============================================================================
// Section Helpers
// =============================================================================

@Composable
private fun DashboardSectionHeader(title: String) {
    Text(
        text     = title,
        style    = Typography.labelMedium.copy(
            color      = Neutral400,
            fontWeight = FontWeight.SemiBold
        ),
        modifier = Modifier.padding(
            start  = Spacing.screenHorizontal,
            end    = Spacing.screenHorizontal,
            top    = 20.dp,
            bottom = 8.dp
        )
    )
}

@Composable
private fun QuickActionRow(
    onAddExpense: () -> Unit,
    onAddIncome: () -> Unit,
    onAnalytics: () -> Unit,
    onAICoach: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier              = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        QuickActionTile(
            icon    = Icons.Default.RemoveCircleOutline,
            label   = "Expense",
            tint    = com.example.ui.theme.Danger,
            onClick = onAddExpense,
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            icon    = Icons.Default.AddCircleOutline,
            label   = "Income",
            tint    = com.example.ui.theme.Success,
            onClick = onAddIncome,
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            icon    = Icons.Default.BarChart,
            label   = "Stats",
            tint    = com.example.ui.theme.Indigo400,
            onClick = onAnalytics,
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            icon    = Icons.Default.Psychology,
            label   = "Coach",
            tint    = Teal400,
            onClick = onAICoach,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.lg))
            .background(Neutral800)
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        horizontalAlignment  = Alignment.CenterHorizontally,
        verticalArrangement  = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = icon,
                contentDescription = label,
                tint               = tint,
                modifier           = Modifier.size(20.dp)
            )
        }
        Text(
            text  = label,
            style = Typography.labelSmall.copy(
                color      = Color.White,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun EmptyTransactionsState(
    onAddFirst: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier              = modifier.fillMaxWidth(),
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Neutral800),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = AppIcons.money,
                contentDescription = null,
                tint               = Neutral400,
                modifier           = Modifier.size(32.dp)
            )
        }
        Text(
            text  = "No transactions yet",
            style = Typography.titleSmall.copy(
                color      = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        )
        Text(
            text  = "Add your first expense or income\nto start tracking your finances.",
            style = Typography.bodySmall.copy(color = Neutral400)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(Radius.full))
                .background(Indigo500)
                .clickable { onAddFirst() }
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(
                text  = "+ Add First Transaction",
                style = Typography.labelLarge.copy(
                    color      = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

private fun greetingLabel(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 5..11  -> "Good Morning,"
    in 12..16 -> "Good Afternoon,"
    in 17..20 -> "Good Evening,"
    else      -> "Good Night,"
}
