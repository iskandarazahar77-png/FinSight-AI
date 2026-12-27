package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Indigo900
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.Neutral100
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.theme.Violet900
import java.util.Locale

// =============================================================================
// BalanceHeroCard — Premium Gradient Balance Card
// M3: Dashboard Screen
//
// Shows: Total Wallet Balance (animated count-up), income pill, expense pill.
// Background: Indigo900 → Violet900 linear gradient.
// =============================================================================

@Composable
fun BalanceHeroCard(
    balance: Double,
    income: Double,
    expense: Double,
    modifier: Modifier = Modifier
) {
    // Count-up animation: 0 → balance over 900ms
    var targetBalance by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(balance) { targetBalance = balance.toFloat() }
    val animatedBalance by animateFloatAsState(
        targetValue   = targetBalance,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label         = "balanceCountUp"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.xl))
            .background(
                Brush.linearGradient(
                    colors = listOf(Indigo900, Indigo600, Violet900)
                )
            )
            .padding(horizontal = 22.dp, vertical = 24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

            // Label
            Text(
                text  = "TOTAL WALLET BALANCE",
                style = Typography.labelMedium.copy(
                    color      = Neutral400,
                    fontWeight = FontWeight.Medium
                )
            )

            // Animated balance — JetBrains Mono
            Text(
                text  = "RM ${formatMoney(animatedBalance.toDouble())}",
                style = MonoLarge.copy(
                    color      = Neutral100,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Income + Expense pills
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BalancePill(
                    label  = "Income",
                    amount = income,
                    color  = Success,
                    isIncome = true
                )
                BalancePill(
                    label  = "Spent",
                    amount = expense,
                    color  = Danger,
                    isIncome = false
                )
            }
        }
    }
}

@Composable
private fun BalancePill(
    label: String,
    amount: Double,
    color: Color,
    isIncome: Boolean
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(Radius.full))
            .background(Neutral800.copy(alpha = 0.7f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment    = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Arrow icon circle
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = if (isIncome) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = label,
                tint               = color,
                modifier           = Modifier.size(11.dp)
            )
        }

        Column {
            Text(
                text  = label,
                style = Typography.labelSmall.copy(color = Neutral400)
            )
            Text(
                text  = "RM ${formatMoneyCompact(amount)}",
                style = MonoSmall.copy(
                    color      = Neutral100,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

internal fun formatMoney(amount: Double): String =
    String.format(Locale.getDefault(), "%,.2f", amount)

internal fun formatMoneyCompact(amount: Double): String = when {
    amount >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fM", amount / 1_000_000)
    amount >= 10_000    -> String.format(Locale.getDefault(), "%.1fK", amount / 1_000)
    else                -> String.format(Locale.getDefault(), "%,.0f", amount)
}
