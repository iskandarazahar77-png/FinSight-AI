package com.example.v3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.ui.components.AppTopBar
import com.example.ui.components.HealthScoreGauge
import com.example.ui.components.PersonaHeroCard
import com.example.ui.components.RecommendationCard
import com.example.ui.components.SpendingClassSlider
import com.example.ui.components.formatMoney
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Radius
import com.example.ui.theme.Spacing
import com.example.ui.theme.Success
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.FinSightViewModel
import java.util.Locale

// =============================================================================
// AIHubScreenV3 — M5 Premium Redesign
//
// SOURCE OF TRUTH: finsight_design_system.md + implementation_plan.md
//
// Data pipelines PRESERVED EXACTLY (read-only from ViewModel):
//   - aiState:        healthScore, healthCategory, persona, personaRisk,
//                     personaDesc, personaAdvice, rfClass, rfConfidence,
//                     rfExplanation, mlpFutureSpending, mlpForecastTrend,
//                     recommendations
//   - apiPrediction:  spendingClass, futureSpending, persona, risk,
//                     advice, error
//   - allTransactions: used for buildSpendingSnapshot() (pure UI helper)
//
// Fallback chain PRESERVED (FastAPI → local ML → empty state):
//   - persona:        apiPrediction.persona.ifBlank { aiState.persona }
//   - spendingClass:  apiPrediction.spendingClass.ifBlank { aiState.rfClass }
//   - futureSpending: apiPrediction.futureSpending > 0 ? apiPrediction : aiState.mlp
//   - risk:           apiPrediction.risk.ifBlank { aiState.personaRisk }
//   - advice:         combined recommendations list (identical to original)
//
// NO AI logic runs in this file. Pure display.
// =============================================================================

// Private data container for display snapshot (screen-local, unchanged)
private data class SpendingSnapshot(
    val income: Double,
    val expense: Double,
    val balance: Double,
    val topCategory: String,
    val topCategoryAmount: Double,
    val transactionCount: Int
)

@Composable
fun AIHubScreenV3(
    viewModel: FinSightViewModel,
    onChatClick: () -> Unit,
    onMenuClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    // ── Observe ViewModel state (UNCHANGED from original) ──────────────────
    val transactions  by viewModel.allTransactions.collectAsState()
    val aiState       by viewModel.aiState.collectAsState()
    val apiPrediction by viewModel.apiPrediction.collectAsState()
    val userName      by viewModel.userName.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    // ── Snapshot: pure computation from transactions list (UNCHANGED) ──────
    val snapshot = remember(transactions) { buildSpendingSnapshot(transactions) }

    // ── Fallback chain (PRESERVED EXACTLY from original) ──────────────────
    val persona = apiPrediction.persona.ifBlank {
        aiState.persona
    }.ifBlank { "Balanced Spender" }

    val spendingClass = apiPrediction.spendingClass.ifBlank {
        aiState.rfClass
    }.ifBlank { "Moderate Spending" }

    val futureSpending = when {
        apiPrediction.futureSpending > 0.0 -> apiPrediction.futureSpending
        aiState.mlpFutureSpending > 0.0    -> aiState.mlpFutureSpending
        else                               -> 0.0
    }

    val risk = apiPrediction.risk.ifBlank {
        aiState.personaRisk
    }.ifBlank { "Low" }

val healthScore =
    if (apiPrediction.healthScore > 0)
        apiPrediction.healthScore.coerceIn(0, 100)
    else
        aiState.healthScore.coerceIn(0, 100)

    // ── Combined recommendations (PRESERVED EXACTLY from original) ─────────
    val recommendations = remember(aiState.recommendations, apiPrediction.advice, aiState.personaAdvice) {
        buildList {
            addAll(aiState.recommendations.filter { it.isNotBlank() })
            if (apiPrediction.advice.isNotBlank() && !contains(apiPrediction.advice)) {
                add(apiPrediction.advice)
            }
            if (aiState.personaAdvice.isNotBlank() && !contains(aiState.personaAdvice)) {
                add(aiState.personaAdvice)
            }
        }
    }

    // ── Both AI pipelines unavailable ────────────────────────────────────
    val bothUnavailable = persona.isBlank() &&
        spendingClass.isBlank() &&
        aiState.healthScore == 80 && // default — no data has been computed
        recommendations.isEmpty() &&
        snapshot.transactionCount == 0

    // ── Screen ────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral950)
    ) {
        LazyColumn(
            modifier        = Modifier.fillMaxSize(),
            contentPadding  = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // ── Top App Bar (M2 component) ───────────────────────────────
            item(key = "topbar") {
                AppTopBar(
                    userName             = userName,
                    notificationCount    = notifications.size,
                    onMenuClick          = onMenuClick,
                    onNotificationsClick = onNotificationsClick
                )
            }

            // ── Screen title ─────────────────────────────────────────────
            item(key = "title") {
                Column(
                    modifier = Modifier.padding(
                        start  = Spacing.screenHorizontal,
                        end    = Spacing.screenHorizontal,
                        top    = 8.dp,
                        bottom = 4.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text  = "AI Coach",
                        style = Typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                    )
                    Text(
                        text  = "Personalised money guidance",
                        style = Typography.bodySmall.copy(color = Neutral400)
                    )
                }
            }

            // ── Section: Persona Hero ────────────────────────────────────
            item(key = "persona") {
                PersonaHeroCard(
                    persona          = persona,
                  personaDesc =
    apiPrediction.personaDescription.ifBlank {
        aiState.personaDesc
    },
                    spendingClass    = spendingClass,
                    risk             = risk,
                    confidence       = aiState.rfConfidence,
                    transactionCount = snapshot.transactionCount,
                    modifier         = Modifier.padding(
                        horizontal = Spacing.screenHorizontal,
                        vertical   = 12.dp
                    )
                )
            }

            // ── Section: Health Score ────────────────────────────────────
            item(key = "health_header") {
                HubSectionHeader(title = "AI HEALTH SCORE")
            }

            item(key = "health_gauge") {
                HealthScoreGauge(
                    score          = healthScore,
                    healthCategory = aiState.healthCategory,
                    futureSpending = futureSpending,
                    forecastTrend  = aiState.mlpForecastTrend,
                    modifier       = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
            }

            // ── Section: Spending Classification ─────────────────────────
            item(key = "class_header") {
                HubSectionHeader(title = "SPENDING CLASSIFICATION")
            }

            item(key = "class_slider") {
                SpendingClassSlider(
                    spendingClass = spendingClass,
                    confidence    = aiState.rfConfidence,
                    explanation   = aiState.rfExplanation.ifBlank { apiPrediction.advice },
                    error         = apiPrediction.error,
                    modifier      = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
            }

            // ── Section: Spending Snapshot ────────────────────────────────
            item(key = "snapshot_header") {
                HubSectionHeader(title = "SPENDING SNAPSHOT")
            }

            item(key = "snapshot") {
                SpendingSnapshotSection(
                    snapshot = snapshot,
                    modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                )
            }

            // ── Section: AI Recommendations ───────────────────────────────
            item(key = "rec_header") {
                HubSectionHeader(title = "AI RECOMMENDATIONS")
            }

            if (recommendations.isEmpty()) {
                // Empty state — encouraging, not alarming
                item(key = "rec_empty") {
                    EmptyRecommendationsState(
                        modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)
                    )
                }
            } else {
                items(
                    count = recommendations.size,
                    key   = { idx -> "rec_$idx" }
                ) { idx ->
                    AnimatedVisibility(
                        visible    = true,
                        enter      = fadeIn(tween(200 + idx * 100)) +
                                     slideInVertically(
                                         animationSpec = tween(300 + idx * 80),
                                         initialOffsetY = { it / 5 }
                                     )
                    ) {
                        RecommendationCard(
                            index       = idx,
                            description = recommendations[idx],
                            modifier    = Modifier.padding(
                                start  = Spacing.screenHorizontal,
                                end    = Spacing.screenHorizontal,
                                bottom = 8.dp
                            )
                        )
                    }
                }
            }

            // ── Chat with AI Coach entry card ──────────────────────────────
            item(key = "chat_card") {
                HubSectionHeader(title = "AI CHAT")
                ChatEntryCard(
                    onChatClick = onChatClick,
                    modifier    = Modifier.padding(
                        horizontal = Spacing.screenHorizontal,
                        vertical   = 4.dp
                    )
                )
            }

            // Bottom spacer
            item(key = "spacer_bottom") {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// =============================================================================
// Section helper composables
// =============================================================================

@Composable
private fun HubSectionHeader(title: String) {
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
            bottom = 10.dp
        )
    )
}

@Composable
private fun SpendingSnapshotSection(
    snapshot: SpendingSnapshot,
    modifier: Modifier = Modifier
) {
    Column(
        modifier            = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 3-column Income / Expense / Balance row
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SnapshotTile(
                modifier = Modifier.weight(1f),
                label    = "Income",
                value    = "RM ${formatMoneyCompact(snapshot.income)}",
                color    = Success
            )
            SnapshotTile(
                modifier = Modifier.weight(1f),
                label    = "Expense",
                value    = "RM ${formatMoneyCompact(snapshot.expense)}",
                color    = Danger
            )
            SnapshotTile(
                modifier = Modifier.weight(1f),
                label    = "Balance",
                value    = "RM ${formatMoneyCompact(snapshot.balance)}",
                color    = if (snapshot.balance >= 0) Teal400 else Danger
            )
        }

        // Top category insight row
        if (snapshot.topCategoryAmount > 0.0) {
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.lg))
                    .background(Neutral800)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Indigo400.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector        = AppIcons.aiSpark,
                        contentDescription = null,
                        tint               = Indigo400,
                        modifier           = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text  = "Top spending category",
                        style = Typography.labelSmall.copy(color = Neutral400)
                    )
                    Text(
                        text  = "${snapshot.topCategory} · RM ${formatMoney(snapshot.topCategoryAmount)}",
                        style = Typography.titleSmall.copy(
                            color      = Color.White,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1
                    )
                }
                Text(
                    text  = "${snapshot.transactionCount} tx",
                    style = Typography.labelMedium.copy(color = Neutral400)
                )
            }
        }

        // Empty snapshot state
        if (snapshot.transactionCount == 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.lg))
                    .background(Neutral800)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text  = "No transactions yet. Add expenses and income to see your spending snapshot.",
                    style = Typography.bodySmall.copy(color = Neutral400)
                )
            }
        }
    }
}

@Composable
private fun SnapshotTile(
    modifier: Modifier,
    label: String,
    value: String,
    color: Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.md))
            .background(color.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text  = label,
            style = Typography.labelSmall.copy(color = Neutral400)
        )
        Text(
            text     = value,
            style    = Typography.labelLarge.copy(
                color      = color,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun EmptyRecommendationsState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(Neutral800)
            .padding(20.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment     = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Teal400.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = AppIcons.aiSpark,
                    contentDescription = null,
                    tint               = Teal400,
                    modifier           = Modifier.size(20.dp)
                )
            }
            Column(
                modifier            = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text  = "Building your AI profile...",
                    style = Typography.titleSmall.copy(
                        color      = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text  = "Keep logging your daily transactions. " +
                            "The AI will generate personalised tips as it learns your spending patterns.",
                    style = Typography.bodySmall.copy(color = Neutral400)
                )
            }
        }
    }
}

@Composable
private fun ChatEntryCard(
    onChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(Neutral800)
            .clickable { onChatClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Row(
            modifier              = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(Teal400.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = AppIcons.aiSpark,
                    contentDescription = null,
                    tint               = Teal400,
                    modifier           = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text  = "Chat with your AI Coach →",
                    style = Typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color      = Color.White
                    )
                )
                Text(
                    text  = "Ask anything about your finances",
                    style = Typography.bodySmall.copy(color = Neutral400)
                )
            }
        }

        Icon(
            imageVector        = AppIcons.chevronRight,
            contentDescription = null,
            tint               = Neutral400,
            modifier           = Modifier.size(18.dp)
        )
    }
}

// =============================================================================
// Private pure helpers (UNCHANGED from original AIHubScreenV3)
// =============================================================================

private fun buildSpendingSnapshot(transactions: List<TransactionEntity>): SpendingSnapshot {
    val income      = transactions.filter { it.type == "Income" }.sumOf { it.amount }
    val expenses    = transactions.filter { it.type == "Expense" }
    val expenseTotal = expenses.sumOf { it.amount }
    val topCategoryEntry = expenses
        .groupBy { it.category.trim().ifBlank { "Others" } }
        .mapValues { (_, txs) -> txs.sumOf { it.amount } }
        .maxByOrNull { it.value }

    return SpendingSnapshot(
        income            = income,
        expense           = expenseTotal,
        balance           = income - expenseTotal,
        topCategory       = topCategoryEntry?.key ?: "—",
        topCategoryAmount = topCategoryEntry?.value ?: 0.0,
        transactionCount  = transactions.size
    )
}

private fun formatMoneyCompact(amount: Double): String = when {
    amount >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fM", amount / 1_000_000)
    amount >= 10_000    -> String.format(Locale.getDefault(), "%.1fK", amount / 1_000)
    else                -> String.format(Locale.getDefault(), "%,.0f", amount)
}
