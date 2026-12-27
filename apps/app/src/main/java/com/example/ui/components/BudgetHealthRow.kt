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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Success
import com.example.ui.theme.Typography
import com.example.ui.theme.Warning

// =============================================================================
// BudgetHealthRow — Single Budget Category Progress Row
// M3: Dashboard Screen (also reused in BudgetPlannerScreen M9)
//
// Shows: Category icon circle, name, RM spent / RM limit, animated progress bar.
// Bar colour: Green <60%, Amber 60-85%, Red >85%
// Over-budget: shows ⚠ icon + red overage text
// =============================================================================

@Composable
fun BudgetHealthRow(
    category: String,
    spent: Double,
    limit: Double,
    modifier: Modifier = Modifier
) {
    val progress     = if (limit > 0) (spent / limit).coerceIn(0.0, 1.0).toFloat() else 0f
    val isOverBudget = spent > limit && limit > 0
    val progressPct  = if (limit > 0) (spent / limit * 100).toInt() else 0

    val barColor: Color = when {
        isOverBudget     -> Danger
        progressPct >= 85 -> Warning
        else              -> Success
    }

    // Animate bar fill from 0 on first composition
    var targetProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(progress) { targetProgress = progress }
    val animatedProgress by animateFloatAsState(
        targetValue   = targetProgress,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label         = "budgetProgress_$category"
    )

    val iconSpec = AppIcons.forCategory(category)

    Row(
        modifier  = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Category icon circle (40dp)
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconSpec.color.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = iconSpec.icon,
                contentDescription = category,
                tint               = iconSpec.color,
                modifier           = Modifier.size(20.dp)
            )
        }

        // Progress info (takes remaining width)
        Column(
            modifier  = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Name row + overage warning
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text  = category,
                    style = Typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color      = androidx.compose.ui.graphics.Color.White
                    )
                )

                Row(
                    verticalAlignment      = Alignment.CenterVertically,
                    horizontalArrangement  = Arrangement.spacedBy(4.dp)
                ) {
                    if (isOverBudget) {
                        Icon(
                            imageVector        = Icons.Default.Warning,
                            contentDescription = "Over budget",
                            tint               = Danger,
                            modifier           = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text  = "RM ${formatMoneyCompact(spent)} / ${formatMoneyCompact(limit)}",
                        style = MonoSmall.copy(
                            color = if (isOverBudget) Danger else Neutral400
                        )
                    )
                }
            }

            // Animated progress bar
            LinearProgressIndicator(
                progress          = { animatedProgress },
                modifier          = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color             = barColor,
                trackColor        = Neutral700,
                strokeCap         = StrokeCap.Round
            )

            // Over-budget overage text
            if (isOverBudget) {
                Text(
                    text  = "RM ${formatMoneyCompact(spent - limit)} over limit",
                    style = Typography.labelSmall.copy(color = Danger)
                )
            }
        }
    }
}
