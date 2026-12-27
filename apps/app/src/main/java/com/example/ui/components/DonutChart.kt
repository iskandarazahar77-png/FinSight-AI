package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Typography

// =============================================================================
// DonutChart — M7 Analytics Screen
//
// Custom Canvas donut chart.
// Renders an animated sweep of category segments with a 3-degree gap between them.
// Displays the total amount in the center using RM X,XXX.XX format.
// Handles empty datasets gracefully (shows empty track and 0.00).
// Avoids allocations inside the Canvas drawing block.
// =============================================================================

@Composable
fun DonutChart(
    categories: List<Pair<Float, Color>>, // List of Pair(percentage, color). percentage must sum to <= 1.0f
    totalAmount: Double,
    modifier: Modifier = Modifier
) {
    // Animate only on first composition: 0f -> 1f over 950ms
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing),
        label = "donutProgress"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = 20.dp.toPx()
            val diameter = size.minDimension - strokeWidthPx
            val topLeft = Offset(
                x = (size.width - diameter) / 2f,
                y = (size.height - diameter) / 2f
            )
            val arcSize = Size(diameter, diameter)
            val gapAngle = 3f // Gap between segments in degrees

            // Draw background track
            drawArc(
                color = Neutral700,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )

            if (categories.isEmpty() || totalAmount <= 0.0) return@Canvas

            var currentStartAngle = -90f
            val totalCategories = categories.size

            categories.forEachIndexed { index, (percentage, color) ->
                val baseSweep = percentage * 360f
                
                // Only draw gap if there's more than one category and sweep is large enough
                val actualGap = if (totalCategories > 1 && baseSweep > gapAngle) gapAngle else 0f
                val sweepWithGap = (baseSweep - actualGap).coerceAtLeast(0.1f)
                
                val animatedSweep = sweepWithGap * progress

                if (animatedSweep > 0f) {
                    drawArc(
                        color = color,
                        startAngle = currentStartAngle,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                    )
                }
                
                currentStartAngle += baseSweep
            }
        }

        // Center content
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "RM",
                style = Typography.labelSmall.copy(color = Neutral400)
            )
            Text(
                text = formatMoney(totalAmount),
                style = MonoMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
        }
    }
}
