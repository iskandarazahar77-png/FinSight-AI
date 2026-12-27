package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Danger
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Radius
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography

// =============================================================================
// MonthSummaryBanner — M8 Transactions Screen
//
// Sticky banner displaying aggregated totals for the current filtered view.
// =============================================================================

@Composable
fun MonthSummaryBanner(
    totalIncome: Double,
    totalExpense: Double,
    modifier: Modifier = Modifier
) {
    val net = totalIncome - totalExpense
    val netColor = when {
        net > 0 -> Teal400
        net < 0 -> Danger
        else -> Color.White
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(Neutral800)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SummaryColumn(label = "Income", amount = totalIncome, color = Teal400, modifier = Modifier.weight(1f))
        SummaryColumn(label = "Expense", amount = totalExpense, color = Danger, modifier = Modifier.weight(1f))
        SummaryColumn(label = "Net", amount = net, color = netColor, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun SummaryColumn(
    label: String,
    amount: Double,
    color: Color,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = Typography.labelSmall.copy(color = Neutral400)
        )
        Text(
            text = "RM${formatMoney(amount)}",
            style = MonoMedium.copy(
                fontWeight = FontWeight.Bold,
                color = color
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
