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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SavingsGoalEntity
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Typography
import com.example.ui.theme.Warning
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

// =============================================================================
// GoalCard — M10 Savings Goals Screen
//
// Shows individual savings goal limits, progress, deposit/delete actions.
// =============================================================================

@Composable
fun GoalCard(
    goal: SavingsGoalEntity,
    onDepositClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (goal.targetAmount > 0.0) {
        (goal.currentAmount / goal.targetAmount).toFloat()
    } else 0f
    
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "goalProgress-${goal.id}"
    )

    val completed = goal.currentAmount >= goal.targetAmount
    val remaining = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0)
    
    val icon = goalCategoryIcon(goal.category)
    val color = goalCategoryColor(goal.category)
    val activeColor = if (completed) Success else color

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
                            .background(activeColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = activeColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = goal.title,
                            style = Typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = goal.category,
                            style = Typography.labelSmall.copy(color = Neutral400)
                        )
                    }
                }

                Text(
                    text = "${(animatedProgress * 100).toInt()}%",
                    style = Typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = activeColor
                    )
                )
            }

            // Progress Bar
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
                        .background(activeColor)
                )
            }

            // Amounts Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GoalStatChip(label = "Saved", value = "RM${formatMoney(goal.currentAmount)}", color = Success)
                GoalStatChip(
                    label = if (completed) "Completed" else "Remaining",
                    value = if (completed) "Done" else "RM${formatMoney(remaining)}",
                    color = if (completed) Indigo400 else Color.White,
                    alignment = Alignment.End
                )
            }

            // Footer (Date & Actions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Target RM${formatMoney(goal.targetAmount)}",
                        style = Typography.labelSmall.copy(color = Neutral400)
                    )
                    Text(
                        text = formatTargetDate(goal.targetDateStr),
                        style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!completed) {
                        Surface(
                            onClick = onDepositClick,
                            shape = RoundedCornerShape(Radius.sm),
                            color = Indigo500.copy(alpha = 0.15f),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Indigo400, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Deposit",
                                    style = Typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Indigo400
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Danger.copy(alpha = 0.15f))
                            .clickable(onClick = onDeleteClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete goal",
                            tint = Danger,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalStatChip(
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

private fun goalCategoryIcon(category: String): ImageVector {
    return when (category.lowercase(Locale.getDefault())) {
        "emergency fund" -> Icons.Default.LocalHospital
        "vacation" -> Icons.Default.BeachAccess
        "laptop" -> Icons.Default.Computer
        "car" -> Icons.Default.DirectionsCar
        "education" -> Icons.Default.School
        else -> Icons.Default.Savings
    }
}

private fun goalCategoryColor(category: String): Color {
    return when (category.lowercase(Locale.getDefault())) {
        "emergency fund" -> Danger
        "vacation" -> Color(0xFF10B981)
        "laptop" -> Color(0xFF3B82F6)
        "car" -> Success
        "education" -> Warning
        else -> Indigo500
    }
}

private fun formatTargetDate(dateStr: String): String {
    val parsed = parseDate(dateStr) ?: return "Target: $dateStr"
    val output = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    val daysLeft = daysUntil(parsed)
    val formatted = output.format(parsed)
    return when {
        daysLeft < 0 -> "Target: $formatted · overdue"
        daysLeft == 0 -> "Target: $formatted · due today"
        daysLeft <= 30 -> "Target: $formatted · $daysLeft days left"
        else -> "Target: $formatted"
    }
}

private fun daysUntil(date: java.util.Date): Int {
    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val target = Calendar.getInstance().apply {
        time = date
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val diff = target.timeInMillis - today.timeInMillis
    return TimeUnit.MILLISECONDS.toDays(diff).toInt()
}

private fun parseDate(dateStr: String): java.util.Date? {
    return try { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr) } catch (_: Exception) { null }
}
