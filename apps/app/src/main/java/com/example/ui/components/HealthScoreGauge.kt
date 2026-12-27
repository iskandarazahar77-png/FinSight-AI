package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.MonoMedium
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.theme.Warning
import java.util.Locale

// =============================================================================
// HealthScoreGauge — M5 AI Hub
//
// Custom Canvas-based arc gauge (240° sweep, starts at 150°).
// Background arc: Neutral700 stroke.
// Foreground arc: colour interpolated through Danger → Warning → Success
//   based on the animated score fraction.
// Score animates from 0 → target over 1000ms ease-out on first composition.
// Defensive: score is clamped 0–100. Missing strings show safe defaults.
//
// Also renders the "Future Spend" metric below the gauge.
// =============================================================================

private const val GAUGE_START_ANGLE  = 150f   // start of 240° arc (degrees)
private const val GAUGE_SWEEP_DEGREES = 240f   // full arc extent
private const val STROKE_WIDTH_DP    = 12f

@Composable
fun HealthScoreGauge(
    score: Int,               // 0–100 from aiState.healthScore
    healthCategory: String,   // "Good" / "Fair" / "Poor" from aiState.healthCategory
    futureSpending: Double,   // aiState.mlpFutureSpending or apiPrediction.futureSpending
    forecastTrend: String,    // aiState.mlpForecastTrend — "Stable" / "Rising" / "Declining"
    gaugeSize: Dp = 160.dp,
    modifier: Modifier = Modifier
) {
    val clampedScore = score.coerceIn(0, 100)
    val fraction     = clampedScore / 100f

    // Animate arc fill from 0 to target — 1000ms ease-out
    val animatedFraction by animateFloatAsState(
        targetValue   = fraction,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label         = "healthScoreArc"
    )

    // Interpolate arc color through Danger → Warning → Success based on score
    val arcColor = interpolateScoreColor(animatedFraction)

    val displayCategory = healthCategory.ifBlank {
        when {
            clampedScore >= 70 -> "Good"
            clampedScore >= 40 -> "Fair"
            else               -> "Poor"
        }
    }

    Column(
        modifier            = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // ── Arc gauge ─────────────────────────────────────────────────────────
        Box(
            modifier         = Modifier.size(gaugeSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(gaugeSize)) {
                val strokePx    = STROKE_WIDTH_DP.dp.toPx()
                val inset       = strokePx / 2f
                val arcRect     = Size(size.width - strokePx, size.height - strokePx)
                val topLeft     = Offset(inset, inset)

                // Background track arc
                drawArc(
                    color     = Neutral700,
                    startAngle = GAUGE_START_ANGLE,
                    sweepAngle = GAUGE_SWEEP_DEGREES,
                    useCenter  = false,
                    topLeft    = topLeft,
                    size       = arcRect,
                    style      = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Foreground score arc
                if (animatedFraction > 0f) {
                    drawArc(
                        color     = arcColor,
                        startAngle = GAUGE_START_ANGLE,
                        sweepAngle = GAUGE_SWEEP_DEGREES * animatedFraction,
                        useCenter  = false,
                        topLeft    = topLeft,
                        size       = arcRect,
                        style      = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }

            // Center content: score + category label
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text  = "${(animatedFraction * 100).toInt()}",
                    style = MonoLarge.copy(color = Color.White)
                )
                Text(
                    text  = "/ 100",
                    style = Typography.labelSmall.copy(color = Neutral400)
                )
                Text(
                    text  = displayCategory,
                    style = Typography.labelMedium.copy(
                        color      = arcColor,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Future Spend metric row ────────────────────────────────────────────
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(Neutral800)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector        = if (forecastTrend.contains("Rising", ignoreCase = true))
                        AppIcons.trending
                    else if (forecastTrend.contains("Declin", ignoreCase = true))
                        AppIcons.trendingDown
                    else
                        AppIcons.aiSpark,
                    contentDescription = null,
                    tint               = Teal400,
                    modifier           = Modifier.size(18.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text  = "AI Forecast",
                        style = Typography.labelSmall.copy(color = Neutral400)
                    )
                    Text(
                        text  = forecastTrend.ifBlank { "Stable" },
                        style = Typography.labelMedium.copy(
                            color      = Teal400,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            // Future spend amount
            if (futureSpending > 0.0) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text  = "Future Spend",
                        style = Typography.labelSmall.copy(color = Neutral400)
                    )
                    Text(
                        text  = "RM ${formatMoneyGauge(futureSpending)}",
                        style = MonoSmall.copy(color = Color.White)
                    )
                }
            } else {
                Text(
                    text  = "Add transactions for forecast",
                    style = Typography.labelSmall.copy(color = Neutral400)
                )
            }
        }
    }
}

// ── Private helpers ────────────────────────────────────────────────────────

/**
 * Interpolates between Danger → Warning → Success based on [fraction] 0.0–1.0.
 * Uses simple linear interpolation between the three colour stops.
 * No recomposition unless fraction changes.
 */
private fun interpolateScoreColor(fraction: Float): Color {
    return when {
        fraction <= 0.5f -> {
            val t = fraction / 0.5f
            lerp(Danger, Warning, t)
        }
        else -> {
            val t = (fraction - 0.5f) / 0.5f
            lerp(Warning, Success, t)
        }
    }
}

private fun lerp(from: Color, to: Color, t: Float): Color = Color(
    red   = (from.red   + (to.red   - from.red)   * t).coerceIn(0f, 1f),
    green = (from.green + (to.green - from.green) * t).coerceIn(0f, 1f),
    blue  = (from.blue  + (to.blue  - from.blue)  * t).coerceIn(0f, 1f),
    alpha = 1f
)

private fun formatMoneyGauge(amount: Double): String =
    String.format(Locale.getDefault(), "%,.0f", amount)
