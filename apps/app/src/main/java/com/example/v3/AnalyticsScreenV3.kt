package com.example.v3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.ui.components.AppTopBar
import com.example.ui.components.ChartPoint
import com.example.ui.components.DonutChart
import com.example.ui.components.ForecastCard
import com.example.ui.components.LineChart
import com.example.ui.components.PeriodSelector
import com.example.ui.components.formatMoney
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.Indigo400
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Primary
import com.example.ui.theme.Radius
import com.example.ui.theme.Secondary
import com.example.ui.theme.Spacing
import com.example.ui.theme.Success
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.theme.Warning
import com.example.ui.viewmodel.FinSightViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

// =============================================================================
// AnalyticsScreenV3 — M7 Dark Premium Redesign
//
// SOURCE OF TRUTH: finsight_design_system.md + implementation_plan.md
//
// - Uses exact same calculation logic and pure functions as original.
// - Replaces white cards and custom canvases with new dark M7 components.
// - Handles empty state, single point datasets safely.
// - Uses formatting utility for money values consistently.
// =============================================================================

private val AnalyticsFilters = listOf("This Month", "Last Month", "This Year")

private data class CategorySpend(
    val category: String,
    val amount: Double,
    val percentage: Float,
    val color: Color
)

private data class TrendPoint(
    val label: String,
    val amount: Double
)

@Composable
fun AnalyticsScreenV3(
    viewModel: FinSightViewModel,
    onMenuClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    // ── Observe ViewModel state ──────────────────────────────────────────────
    val transactions  by viewModel.allTransactions.collectAsState()
    val aiState       by viewModel.aiState.collectAsState()
    val apiPrediction by viewModel.apiPrediction.collectAsState()
    val userName      by viewModel.userName.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var selectedFilter by remember { mutableStateOf("This Month") }

    // ── Data computations (PRESERVED EXACTLY) ────────────────────────────────
    val periodTransactions = remember(transactions, selectedFilter) {
        filterTransactions(transactions, selectedFilter)
    }
    val previousTransactions = remember(transactions, selectedFilter) {
        filterPreviousTransactions(transactions, selectedFilter)
    }
    val expenses = remember(periodTransactions) {
        periodTransactions.filter { it.type == "Expense" }
    }
    val totalExpenses = remember(expenses) { expenses.sumOf { it.amount } }
    val previousExpenses = remember(previousTransactions) {
        previousTransactions.filter { it.type == "Expense" }.sumOf { it.amount }
    }
    val percentageChange = remember(totalExpenses, previousExpenses) {
        calculatePercentageChange(current = totalExpenses, previous = previousExpenses)
    }
    val categorySpending = remember(expenses) {
        buildCategorySpending(expenses)
    }
    val trendPoints = remember(transactions, selectedFilter) {
        buildTrendPoints(transactions, selectedFilter)
    }

    // ── Screen Layout ────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral950)
    ) {
        LazyColumn(
            modifier        = Modifier.fillMaxSize(),
            contentPadding  = PaddingValues(bottom = Spacing.bottomNavHeight + 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Top App Bar
            item {
                AppTopBar(
                    userName             = userName,
                    notificationCount    = notifications.size,
                    onMenuClick          = onMenuClick,
                    onNotificationsClick = onNotificationsClick
                )
            }

            // Screen title
            item {
                Column(
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text  = "Analytics",
                        style = Typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                    )
                    Text(
                        text  = "Track and analyze your spending",
                        style = Typography.bodyMedium.copy(color = Neutral400)
                    )
                }
            }

            // Period Selector
            item {
                PeriodSelector(
                    periods    = AnalyticsFilters,
                    selected   = selectedFilter,
                    onSelected = { selectedFilter = it },
                    modifier   = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
            }

            // Spending Overview (Donut Chart)
            item {
                SpendingOverviewSection(
                    totalExpenses    = totalExpenses,
                    percentageChange = percentageChange,
                    categorySpending = categorySpending
                )
            }

            // Spending Trend (Line Chart)
            item {
                SpendingTrendSection(trendPoints = trendPoints)
            }

            // Top Categories
            item {
                TopCategoriesSection(categories = categorySpending)
            }

            // AI Forecast Card
            item {
                Column(
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text  = "AI FORECAST",
                        style = Typography.labelMedium.copy(
                            color      = Neutral400,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    ForecastCard(
                        apiFutureSpend = apiPrediction.futureSpending,
                        mlpFutureSpend = aiState.mlpFutureSpending,
                        forecastTrend  = aiState.mlpForecastTrend
                    )
                }
            }
        }
    }
}

@Composable
private fun SpendingOverviewSection(
    totalExpenses: Double,
    percentageChange: Float,
    categorySpending: List<CategorySpend>
) {
    Column(
        modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text  = "SPENDING OVERVIEW",
                style = Typography.labelMedium.copy(
                    color      = Neutral400,
                    fontWeight = FontWeight.SemiBold
                )
            )
            ChangeBadge(percentageChange = percentageChange)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(Neutral800)
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Donut Chart maps CategorySpend to Pair<Float, Color>
                val mappedCategories = categorySpending.map { Pair(it.percentage, it.color) }
                DonutChart(
                    categories  = mappedCategories,
                    totalAmount = totalExpenses,
                    modifier    = Modifier.size(200.dp)
                )

                // Legend
                if (categorySpending.isEmpty()) {
                    Text(
                        text  = "No spending data for this period.",
                        style = Typography.bodySmall.copy(color = Neutral400)
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        categorySpending.take(4).forEach { category ->
                            CategoryLegendRow(category = category)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryLegendRow(category: CategorySpend) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(category.color)
            )
            Text(
                text = category.category,
                style = Typography.bodyMedium.copy(color = Color.White),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "${(category.percentage * 100).toInt()}%",
            style = Typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
    }
}

@Composable
private fun ChangeBadge(percentageChange: Float) {
    val isIncrease = percentageChange >= 0f
    val color = if (isIncrease) Danger else Success
    val icon = if (isIncrease) AppIcons.trending else AppIcons.trendingDown
    val label = if (percentageChange == 0f) "0%" else "${if (isIncrease) "+" else "-"}${abs(percentageChange).toInt()}%"

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.full))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text(
            text = label,
            style = Typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
    }
}

@Composable
private fun SpendingTrendSection(trendPoints: List<TrendPoint>) {
    Column(
        modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text  = "SPENDING TREND",
            style = Typography.labelMedium.copy(
                color      = Neutral400,
                fontWeight = FontWeight.SemiBold
            )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(Neutral800)
                .padding(vertical = 20.dp, horizontal = 12.dp)
        ) {
            val chartPoints = trendPoints.map { ChartPoint(it.label, it.amount) }
            LineChart(
                points = chartPoints,
                modifier = Modifier.fillMaxWidth().height(220.dp)
            )
        }
    }
}

@Composable
private fun TopCategoriesSection(categories: List<CategorySpend>) {
    Column(
        modifier = Modifier.padding(horizontal = Spacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text  = "TOP CATEGORIES",
            style = Typography.labelMedium.copy(
                color      = Neutral400,
                fontWeight = FontWeight.SemiBold
            )
        )

        if (categories.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.lg))
                    .background(Neutral800)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No category spending yet for this period.",
                    style = Typography.bodySmall.copy(color = Neutral400),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                categories.take(5).forEachIndexed { index, category ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(250 + index * 60)) + slideInVertically(
                            animationSpec = tween(360, easing = FastOutSlowInEasing),
                            initialOffsetY = { it / 4 }
                        ),
                        exit = fadeOut()
                    ) {
                        TopCategoryCard(category = category)
                    }
                }
            }
        }
    }
}

@Composable
private fun TopCategoryCard(category: CategorySpend) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(Neutral800)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(category.color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.forCategory(category.category).icon,
                    contentDescription = null,
                    tint = category.color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = category.category,
                    style = Typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${(category.percentage * 100).toInt()}% of total spending",
                    style = Typography.labelSmall.copy(color = Neutral400)
                )
            }
        }

        Text(
            text = "RM ${formatMoney(category.amount)}",
            style = MonoLarge.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
    }
}


// =============================================================================
// Private Helper Functions (PRESERVED EXACTLY from original)
// =============================================================================

private fun filterTransactions(
    transactions: List<TransactionEntity>,
    filter: String
): List<TransactionEntity> {
    val now = Calendar.getInstance()
    return transactions.filter { transaction ->
        val date = parseDate(transaction.dateStr) ?: return@filter false
        val txCalendar = Calendar.getInstance().apply { time = date }
        when (filter) {
            "This Month" ->
                txCalendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                    txCalendar.get(Calendar.MONTH) == now.get(Calendar.MONTH)
            "Last Month" -> {
                val lastMonth = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
                txCalendar.get(Calendar.YEAR) == lastMonth.get(Calendar.YEAR) &&
                    txCalendar.get(Calendar.MONTH) == lastMonth.get(Calendar.MONTH)
            }
            "This Year" ->
                txCalendar.get(Calendar.YEAR) == now.get(Calendar.YEAR)
            else -> true
        }
    }
}

private fun filterPreviousTransactions(
    transactions: List<TransactionEntity>,
    filter: String
): List<TransactionEntity> {
    val now = Calendar.getInstance()
    return transactions.filter { transaction ->
        val date = parseDate(transaction.dateStr) ?: return@filter false
        val txCalendar = Calendar.getInstance().apply { time = date }
        when (filter) {
            "This Month" -> {
                val previous = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
                txCalendar.get(Calendar.YEAR) == previous.get(Calendar.YEAR) &&
                    txCalendar.get(Calendar.MONTH) == previous.get(Calendar.MONTH)
            }
            "Last Month" -> {
                val previous = Calendar.getInstance().apply { add(Calendar.MONTH, -2) }
                txCalendar.get(Calendar.YEAR) == previous.get(Calendar.YEAR) &&
                    txCalendar.get(Calendar.MONTH) == previous.get(Calendar.MONTH)
            }
            "This Year" ->
                txCalendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) - 1
            else -> false
        }
    }
}

private fun buildCategorySpending(expenses: List<TransactionEntity>): List<CategorySpend> {
    val total = expenses.sumOf { it.amount }
    if (total <= 0.0) return emptyList()

    return expenses
        .groupBy { normalizeCategory(it.category) }
        .map { (category, categoryTransactions) ->
            val amount = categoryTransactions.sumOf { it.amount }
            CategorySpend(
                category = category,
                amount = amount,
                percentage = (amount / total).toFloat(),
                color = categoryColor(category)
            )
        }
        .sortedByDescending { it.amount }
}

private fun buildTrendPoints(
    transactions: List<TransactionEntity>,
    filter: String
): List<TrendPoint> {
    val expenses = transactions.filter { it.type == "Expense" }
    if (expenses.isEmpty()) return emptyList()

    return when (filter) {
        "This Year" -> buildMonthlyTrend(expenses)
        else -> buildDailyTrend(expenses, filter)
    }
}

private fun buildMonthlyTrend(expenses: List<TransactionEntity>): List<TrendPoint> {
    val now = Calendar.getInstance()
    val yearExpenses = expenses.filter { transaction ->
        val date = parseDate(transaction.dateStr) ?: return@filter false
        Calendar.getInstance().apply { time = date }.get(Calendar.YEAR) == now.get(Calendar.YEAR)
    }
    val monthFormatter = SimpleDateFormat("MMM", Locale.getDefault())

    return (0..11).map { month ->
        val calendar = Calendar.getInstance().apply {
            set(Calendar.YEAR, now.get(Calendar.YEAR))
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val amount = yearExpenses.filter { transaction ->
            val date = parseDate(transaction.dateStr) ?: return@filter false
            val txCalendar = Calendar.getInstance().apply { time = date }
            txCalendar.get(Calendar.MONTH) == month
        }.sumOf { it.amount }

        TrendPoint(label = monthFormatter.format(calendar.time), amount = amount)
    }
}

private fun buildDailyTrend(
    expenses: List<TransactionEntity>,
    filter: String
): List<TrendPoint> {
    val periodExpenses = filterTransactions(expenses, filter)
    if (periodExpenses.isEmpty()) return emptyList()

    return periodExpenses
        .groupBy { it.dateStr }
        .toSortedMap()
        .map { (dateStr, txs) ->
            TrendPoint(
                label = dayLabel(dateStr),
                amount = txs.sumOf { it.amount }
            )
        }
        .takeLast(7)
}

private fun calculatePercentageChange(current: Double, previous: Double): Float {
    return when {
        current == 0.0 && previous == 0.0 -> 0f
        previous == 0.0 -> 100f
        else -> (((current - previous) / previous) * 100.0).toFloat()
    }
}

private fun parseDate(dateStr: String): java.util.Date? {
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr)
    } catch (_: Exception) {
        null
    }
}

private fun dayLabel(dateStr: String): String {
    return try {
        val date = parseDate(dateStr) ?: return dateStr
        SimpleDateFormat("dd MMM", Locale.getDefault()).format(date)
    } catch (_: Exception) {
        dateStr
    }
}

private fun normalizeCategory(category: String): String {
    val clean = category.trim()
    return clean.ifBlank { "Others" }
}

private fun categoryColor(category: String): Color {
    // M1 / M7 dark mode semantic colours instead of duplicated literals
    return when (category.lowercase(Locale.getDefault())) {
        "food" -> Danger
        "transport" -> Success
        "shopping" -> Secondary
        "entertainment" -> Warning
        "education" -> Color(0xFF3B82F6) // Blue
        "healthcare" -> Color(0xFFEC4899) // Pink
        "salary", "income" -> IncomeGreen
        else -> Primary
    }
}
