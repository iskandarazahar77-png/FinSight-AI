package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Warning
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo900
import com.example.ui.theme.Neutral100
import com.example.ui.theme.Neutral300
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.theme.Warning
import com.example.ui.theme.Danger

// =============================================================================
// AIInsightCard — AI Coach Insight Composable
// M3: Dashboard Screen
//
// Shows: Persona/spending class badge, AI advice text, health score badge.
// Design: Indigo900 background, 4dp Teal400 left border.
// Data source: viewModel.aiState + viewModel.apiPrediction (passed as params)
// =============================================================================

@Composable
fun AIInsightCard(
    persona: String,
    advice: String,
    spendingClass: String,   // "Low", "Medium", "High" — from FastAPI
    healthScore: Int,        // 0-100 — from aiState
    onViewFullAnalysis: () -> Unit,
    modifier: Modifier = Modifier
) {
    val classColor = aiInsightSpendingClassColor(spendingClass)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(Indigo900)
            // 4dp teal left border drawn on canvas
            .drawBehind {
                drawRect(
                    color    = Teal400,
                    topLeft  = Offset.Zero,
                    size     = size.copy(width = 4.dp.toPx())
                )
            }
            .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

            // Header row: ◈ AI Coach Insight label + health score chip
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment      = Alignment.CenterVertically,
                    horizontalArrangement  = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector        = AppIcons.aiSpark,
                        contentDescription = null,
                        tint               = Teal400,
                        modifier           = Modifier.size(16.dp)
                    )
                    Text(
                        text  = "AI Coach Insight",
                        style = Typography.labelLarge.copy(
                            color      = Teal400,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                // Health score badge (right side)
                if (healthScore > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.full))
                            .background(Neutral700)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text  = "Score $healthScore",
                            style = Typography.labelSmall.copy(color = Neutral300)
                        )
                    }
                }
            }

            // Persona chip + spending class chip on same row
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Persona badge
                if (persona.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.full))
                            .background(Neutral800)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text  = persona,
                            style = Typography.labelSmall.copy(color = Neutral400)
                        )
                    }
                }

                // Spending class badge
                if (spendingClass.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radius.full))
                            .background(classColor.copy(alpha = 0.18f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text  = spendingClass,
                            style = Typography.labelSmall.copy(
                                color      = classColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // Advice body text
            Text(
                text  = advice.ifBlank { "Keep tracking your expenses for personalised insights." },
                style = Typography.bodySmall.copy(color = Neutral300),
                maxLines = 3
            )

            // "View Full Analysis →" action
            Text(
                text  = "View Full Analysis →",
                style = Typography.labelMedium.copy(
                    color      = Teal400,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.clickable { onViewFullAnalysis() }
            )
        }
    }
}

// Maps spending class string → badge color
private fun aiInsightSpendingClassColor(cls: String): Color = when (cls.lowercase()) {
    "moderate" -> Teal400
    "conservative" -> Indigo400
    "aggressive" -> Warning
    else -> Neutral400
}
