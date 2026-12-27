package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import kotlin.math.max

// =============================================================================
// LineChart — M7 Analytics Screen
//
// Custom Canvas line chart with Bezier curve smoothing and gradient fill.
// Gracefully handles empty dataset and single data point.
// Grid lines are drawn in Neutral700. Latest point is highlighted in Teal400.
// =============================================================================

data class ChartPoint(val label: String, val value: Double)

@Composable
fun LineChart(
    points: List<ChartPoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        EmptyLineChartState(modifier = modifier)
        return
    }

    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "lineChartProgress"
    )

    val maxAmount = remember(points) { max(points.maxOfOrNull { it.value } ?: 0.0, 1.0) }
    val gradientColors = remember { listOf(Indigo400.copy(alpha = 0.35f), Color.Transparent) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxWidth().weight(1f)) {
            val leftPadding = 12.dp.toPx()
            val rightPadding = 12.dp.toPx()
            val topPadding = 14.dp.toPx()
            val bottomPadding = 4.dp.toPx()
            val chartWidth = size.width - leftPadding - rightPadding
            val chartHeight = size.height - topPadding - bottomPadding

            // 1. Draw horizontal grid lines (Neutral700)
            val gridLineCount = 4
            for (i in 0 until gridLineCount) {
                val y = topPadding + chartHeight * (i / (gridLineCount - 1).toFloat())
                drawLine(
                    color = Neutral700,
                    start = Offset(leftPadding, y),
                    end = Offset(size.width - rightPadding, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }

            // Map points to canvas coordinates
            val step = if (points.size > 1) chartWidth / (points.size - 1) else chartWidth / 2
            val mappedPoints = points.mapIndexed { index, point ->
                val x = if (points.size == 1) leftPadding + step else leftPadding + (step * index)
                val normalizedValue = (point.value / maxAmount).toFloat()
                val y = topPadding + chartHeight - (normalizedValue * chartHeight)
                Offset(x, y)
            }

            // Render chart based on number of points
            if (mappedPoints.size == 1) {
                // Single point chart
                val p = mappedPoints.first()
                if (progress > 0.5f) {
                    drawCircle(color = Indigo400, radius = 6.dp.toPx(), center = p)
                }
            } else {
                // Multiple points chart: construct path
                val visibleCount = (mappedPoints.size * progress).toInt().coerceAtLeast(1)
                val activePoints = mappedPoints.take(visibleCount)
                
                if (activePoints.size > 1) {
                    val linePath = Path()
                    val fillPath = Path()

                    linePath.moveTo(activePoints.first().x, activePoints.first().y)
                    fillPath.moveTo(activePoints.first().x, activePoints.first().y)

                    for (i in 0 until activePoints.size - 1) {
                        val p1 = activePoints[i]
                        val p2 = activePoints[i + 1]
                        val controlPoint1 = Offset((p1.x + p2.x) / 2, p1.y)
                        val controlPoint2 = Offset((p1.x + p2.x) / 2, p2.y)
                        linePath.cubicTo(
                            controlPoint1.x, controlPoint1.y,
                            controlPoint2.x, controlPoint2.y,
                            p2.x, p2.y
                        )
                        fillPath.cubicTo(
                            controlPoint1.x, controlPoint1.y,
                            controlPoint2.x, controlPoint2.y,
                            p2.x, p2.y
                        )
                    }

                    // Complete fill path
                    fillPath.lineTo(activePoints.last().x, size.height - bottomPadding)
                    fillPath.lineTo(activePoints.first().x, size.height - bottomPadding)
                    fillPath.close()

                    // Draw gradient fill
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = gradientColors,
                            startY = topPadding,
                            endY = size.height - bottomPadding
                        )
                    )

                    // Draw line
                    drawPath(
                        path = linePath,
                        color = Indigo400,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Draw dots (only last point is highlighted in Teal)
                activePoints.forEachIndexed { index, point ->
                    val isLast = index == mappedPoints.lastIndex
                    val radius = if (isLast) 5.dp.toPx() else 3.dp.toPx()
                    val color = if (isLast) Teal400 else Indigo400

                    drawCircle(color = color, radius = radius, center = point)
                }
            }
        }

        // X-axis labels
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = if (points.size == 1) Arrangement.Center else Arrangement.SpaceBetween
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    style = Typography.labelSmall.copy(color = Neutral400),
                    textAlign = TextAlign.Center,
                    modifier = if (points.size > 1) Modifier.weight(1f) else Modifier
                )
            }
        }
    }
}

@Composable
private fun EmptyLineChartState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = AppIcons.navStatsActive,
                contentDescription = null,
                tint = Neutral700,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = "No trend data yet",
                style = Typography.bodySmall.copy(color = Neutral400)
            )
        }
    }
}
