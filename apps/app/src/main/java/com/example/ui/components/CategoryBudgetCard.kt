package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo500
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Typography
import com.example.ui.theme.Warning

// =============================================================================
// CategoryBudgetCard — M9 Budget Planner Screen
//
// Shows budget limit, spent, and remaining for a specific category.
// Includes a traffic-light linear progress bar.
// =============================================================================

@Composable
fun CategoryBudgetCard(
    category: String,
    limit: Double,
    spent: Double,
    remaining: Double,
    usagePercent: Float,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconSpec = AppIcons.forCategory(category)
    val usageColor = when {
        usagePercent > 1f -> Danger
        usagePercent >= 0.8f -> Warning
        else -> Success
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(Neutral800)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(Radius.md))
                            .background(iconSpec.color.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = iconSpec.icon,
                            contentDescription = null,
                            tint = iconSpec.color,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = category,
                            style = Typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Limit RM${formatMoney(limit)}",
                            style = Typography.labelSmall.copy(color = Neutral400)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Indigo500.copy(alpha = 0.15f))
                        .clickable(onClick = onEditClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit budget",
                        tint = Indigo500,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Amounts Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BudgetStatChip(label = "Spent", value = "RM${formatMoney(spent)}", color = usageColor)
                BudgetStatChip(
                    label = "Remaining",
                    value = "RM${formatMoney(remaining.coerceAtLeast(0.0))}",
                    color = Success,
                    alignment = Alignment.End
                )
            }

            // Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val animatedProgress by animateFloatAsState(
                    targetValue = usagePercent.coerceIn(0f, 1f),
                    animationSpec = tween(800, easing = FastOutSlowInEasing),
                    label = "budgetCategoryProgress"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Neutral700)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(usageColor)
                    )
                }

                Text(
                    text = "${(usagePercent * 100).toInt()}% of budget used",
                    style = Typography.labelSmall.copy(color = Neutral400)
                )
            }
        }
    }
}

@Composable
private fun BudgetStatChip(
    label: String,
    value: String,
    color: Color,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = alignment
    ) {
        Text(text = label, style = Typography.labelSmall.copy(color = Neutral400))
        Text(
            text = value,
            style = MonoSmall.copy(
                fontWeight = FontWeight.Bold,
                color = color
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
