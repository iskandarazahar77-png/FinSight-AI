package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Typography

@Composable
fun FinancialSummaryCard(
    income: Double,
    expense: Double,
    totalSavings: Double,
    healthScore: Int,
    healthCategory: String,
    modifier: Modifier = Modifier
) {
    val animatedScore by animateFloatAsState(
        targetValue = healthScore.toFloat(),
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "reportsHealthScore"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Financial Summary",
            style = Typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = Neutral400)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(Neutral800)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SummaryRow(label = "Total Income", value = "RM${formatMoney(income)}", valueColor = IncomeGreen)
                SummaryRow(label = "Total Expense", value = "RM${formatMoney(expense)}", valueColor = ExpenseRed)
                SummaryRow(label = "Total Savings", value = "RM${formatMoney(totalSavings)}", valueColor = Success)

                HorizontalDivider(color = Neutral700)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Financial Health Score",
                        style = Typography.bodyMedium.copy(color = Neutral400)
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${animatedScore.toInt()} / 100",
                            style = Typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Text(
                            text = healthCategory,
                            style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Success)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = Typography.bodyMedium.copy(color = Neutral400)
        )
        Text(
            text = value,
            style = Typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        )
    }
}
