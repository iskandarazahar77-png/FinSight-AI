package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo900
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Radius
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography

// =============================================================================
// ForecastCard — M7 Analytics Screen
//
// AI Forecast component combining FastAPI predictions and local MLP fallbacks.
// Teal400 4dp left border drawn via drawBehind for efficiency.
// If both apiFutureSpend and mlpFutureSpend are 0, displays a friendly empty state.
// =============================================================================

private const val BORDER_WIDTH_DP = 4f

@Composable
fun ForecastCard(
    apiFutureSpend: Double,
    mlpFutureSpend: Double,
    forecastTrend: String, // from aiState.mlpForecastTrend
    modifier: Modifier = Modifier
) {
    val displayAmount = when {
        apiFutureSpend > 0.0 -> apiFutureSpend
        mlpFutureSpend > 0.0 -> mlpFutureSpend
        else -> 0.0
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .drawBehind {
                drawRect(
                    color = Teal400,
                    topLeft = Offset.Zero,
                    size = size.copy(width = BORDER_WIDTH_DP.dp.toPx())
                )
            }
            .background(Indigo900)
            .padding(start = (BORDER_WIDTH_DP + 16).dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
    ) {
        if (displayAmount > 0.0) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Header row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Teal400.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.aiSpark,
                            contentDescription = null,
                            tint = Teal400,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "AI Spending Forecast",
                        style = Typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Teal400
                        )
                    )
                }

                // Amount
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "RM",
                        style = Typography.labelMedium.copy(color = Neutral400),
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                    Text(
                        text = formatMoney(displayAmount),
                        style = MonoLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Trend indicator
                if (forecastTrend.isNotBlank()) {
                    val isRising = forecastTrend.contains("Rising", ignoreCase = true)
                    val isDeclining = forecastTrend.contains("Declin", ignoreCase = true)
                    
                    val trendIcon = when {
                        isRising -> AppIcons.trending
                        isDeclining -> AppIcons.trendingDown
                        else -> AppIcons.aiSpark
                    }
                    val trendColor = if (isRising) Danger else Teal400

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = trendIcon,
                            contentDescription = null,
                            tint = trendColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Predicted to be $forecastTrend",
                            style = Typography.bodySmall.copy(color = Neutral400)
                        )
                    }
                }
            }
        } else {
            // Empty State
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Teal400.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.aiSpark,
                        contentDescription = null,
                        tint = Teal400,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Forecast unavailable",
                        style = Typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Add more transactions to enable AI forecasting.",
                        style = Typography.bodySmall.copy(color = Neutral400)
                    )
                }
            }
        }
    }
}
