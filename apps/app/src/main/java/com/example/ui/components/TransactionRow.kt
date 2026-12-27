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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.MonoSmall
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography

// =============================================================================
// TransactionRow — Single Transaction List Row
// M3: Dashboard (recent transactions), also reused in Transactions Screen (M8)
//
// Layout: 72dp height card
//   Left:   40dp category icon circle (category color)
//   Center: Transaction name (titleSmall) + category · date (labelSmall, Neutral400)
//   Right:  Amount (MonoSmall) — Red400 for Expense, Teal400 for Income
// =============================================================================

@Composable
fun TransactionRow(
    transaction: TransactionEntity,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val iconSpec   = AppIcons.forCategory(transaction.category)
    val isExpense  = transaction.type == "Expense"
    val amountColor = if (isExpense) Danger else Teal400
    val amountPrefix = if (isExpense) "- RM" else "+ RM"
    val dateLabel  = formatDateLabel(transaction.dateStr)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(Neutral900)
            .then(
                if (onClick != null)
                    Modifier.clickable { onClick() }
                else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Category icon circle
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(iconSpec.color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = iconSpec.icon,
                contentDescription = transaction.category,
                tint               = iconSpec.color,
                modifier           = Modifier.size(22.dp)
            )
        }

        // Name + category · date
        Column(
            modifier             = Modifier.weight(1f),
            verticalArrangement  = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text     = transaction.name.ifBlank { transaction.category },
                style    = Typography.titleSmall.copy(
                    fontWeight = FontWeight.Medium,
                    color      = androidx.compose.ui.graphics.Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text  = "${transaction.category}  ·  $dateLabel",
                style = Typography.labelSmall.copy(color = Neutral400),
                maxLines = 1
            )
        }

        // Amount
        Text(
            text  = "$amountPrefix ${formatMoneyCompact(transaction.amount)}",
            style = MonoSmall.copy(
                color      = amountColor,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

// Converts "2025-06-15" → "Jun 15", "2025-06-15" relative labels
private fun formatDateLabel(dateStr: String): String {
    return try {
        val parts = dateStr.split("-")
        if (parts.size == 3) {
            val monthNames = listOf("", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            val month = parts[1].toIntOrNull() ?: return dateStr
            "${monthNames.getOrElse(month) { dateStr }} ${parts[2]}"
        } else dateStr
    } catch (e: Exception) {
        dateStr
    }
}
