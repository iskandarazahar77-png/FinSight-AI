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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.TransactionEntity
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral600
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Radius
import com.example.ui.theme.Typography
import java.text.SimpleDateFormat
import java.util.Locale

// =============================================================================
// TransactionDetailSheet — M8 Transactions Screen
//
// Shows full transaction details inside a modal sheet.
// Includes a secure delete button that triggers an AlertDialog confirmation.
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailSheet(
    transaction: TransactionEntity,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val isExpense = transaction.type == "Expense"
    val amountColor = if (isExpense) Danger else IncomeGreen
    val sign = if (isExpense) "-" else "+"
    val categoryColor = AppIcons.colorFor(transaction.category)
    val categoryIcon = AppIcons.forCategory(transaction.category).icon

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Neutral900,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 16.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(RoundedCornerShape(Radius.full))
                    .background(Neutral600)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Hero Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(categoryColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(40.dp)
                )
            }

            // Titles
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = transaction.name,
                    style = Typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${transaction.category} • ${transaction.type}",
                    style = Typography.bodyMedium.copy(color = Neutral400)
                )
            }

            // Amount
            Text(
                text = "$sign RM${formatMoney(transaction.amount)}",
                style = MonoLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = amountColor
                )
            )

            // Date
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radius.md))
                    .background(Neutral800)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Date", style = Typography.bodyMedium.copy(color = Neutral400))
                Text(
                    text = friendlyDetailDate(transaction.dateStr),
                    style = Typography.bodyMedium.copy(color = Color.White, fontWeight = FontWeight.SemiBold)
                )
            }

            // Notes
            if (transaction.notes.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radius.md))
                        .background(Neutral800)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Notes", style = Typography.labelSmall.copy(color = Neutral400))
                    Text(
                        text = transaction.notes,
                        style = Typography.bodyMedium.copy(color = Color.White)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Delete Action
            OutlinedButton(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(Radius.lg),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Danger,
                    containerColor = Color.Transparent
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, Danger.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = AppIcons.delete,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp).padding(end = 8.dp)
                )
                Text("Delete Transaction", style = Typography.labelLarge)
            }
        }
    }

    // Confirmation Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Neutral800,
            title = {
                Text(
                    text = "Delete Transaction?",
                    style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete '${transaction.name}'? This cannot be undone.",
                    style = Typography.bodyMedium.copy(color = Neutral400)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Danger)
                ) {
                    Text("Delete", style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun friendlyDetailDate(dateStr: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formatter = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
        formatter.format(parser.parse(dateStr)!!)
    } catch (_: Exception) {
        dateStr.ifBlank { "Unknown Date" }
    }
}
