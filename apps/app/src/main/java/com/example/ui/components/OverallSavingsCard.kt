package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo900
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.theme.Violet900
import com.example.ui.theme.Warning

// =============================================================================
// OverallSavingsCard — M10 Savings Goals Screen
//
// Premium gradient card showing total savings progress, active/completed stats,
// and a prominent circular progress indicator.
// =============================================================================

@Composable
fun OverallSavingsCard(
    totalSaved: Double,
    totalTarget: Double,
    activeCount: Int,
    completedCount: Int,
    overallProgress: Float,
    modifier: Modifier = Modifier
) {
    val animatedUsage by animateFloatAsState(
        targetValue = overallProgress.coerceIn(0f, 1f),
        animationSpec = tween(950, easing = FastOutSlowInEasing),
        label = "overallSavingsProgress"
    )
    val progressColor = when {
        overallProgress >= 1f -> Success
        overallProgress >= 0.75f -> Teal400
        else -> Warning
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.xl))
            .background(Brush.linearGradient(listOf(Indigo900, Violet900)))
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            // Header & Gauge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TOTAL SAVED",
                        style = Typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Teal400
                        )
                    )
                    Text(
                        text = "RM${formatMoney(totalSaved)}",
                        style = Typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "of RM${formatMoney(totalTarget)}",
                        style = Typography.bodyMedium.copy(color = Neutral400),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                    CircularProgressIndicator(
                        progress = { 1f },
                        modifier = Modifier.fillMaxSize(),
                        color = Neutral700.copy(alpha = 0.5f),
                        strokeWidth = 6.dp,
                        strokeCap = StrokeCap.Round
                    )
                    CircularProgressIndicator(
                        progress = { animatedUsage },
                        modifier = Modifier.fillMaxSize(),
                        color = progressColor,
                        strokeWidth = 6.dp,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = "${(animatedUsage * 100).toInt()}%",
                        style = Typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
            }

            // Metrics Grid
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricBox(
                    label = "Active Goals",
                    amountStr = activeCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Completed",
                    amountStr = completedCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    amountStr: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.lg))
            .background(Color.Black.copy(alpha = 0.2f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = Typography.labelSmall.copy(color = Neutral400)
        )
        Text(
            text = amountStr,
            style = MonoMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
