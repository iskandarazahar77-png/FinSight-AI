package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Indigo400
import com.example.ui.theme.MonoLarge
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral600
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import kotlinx.coroutines.delay

// =============================================================================
// AddTransactionSheet — Premium Add Transaction Bottom Sheet
// M4: Add Transaction Bottom Sheet
//
// Business logic contract (UNCHANGED from original implementation):
//   - Callback: onAdd(name: String, amount: Double, category: String,
//                     type: String, notes: String)
//   - Validation: name.isNotBlank() && amount > 0.0
//   - dateStr is handled by the CALLER (currently passed as "" per existing logic)
//   - categories: "Food","Transport","Shopping","Entertainment",
//                 "Education","Healthcare","Salary","Others"
//
// UI additions vs original:
//   - Dark theme (Neutral900 sheet background)
//   - Large MonoLarge amount input with bottom border accent
//   - CategoryPicker with icon tiles (replaces flat FilterChip row)
//   - Success state: checkmark + "Saved!" visible for 1200ms → auto-dismiss
//   - Error message on invalid submit (replaces silent no-op)
//   - imePadding() so keyboard never obscures the Save button
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    onDismiss: () -> Unit,
    // Signature identical to the original private AddTransactionSheet
   onAdd: (
    name: String,
    amount: Double,
    category: String,
    subCategory: String,
    type: String,
    notes: String
) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // ── Form state ─────────────────────────────────────────────────────────
    var name                by remember { mutableStateOf("") }
    var amount              by remember { mutableStateOf("") }
    var notes               by remember { mutableStateOf("") }
    var selectedType        by remember { mutableStateOf("Expense") }
    var selectedCategory    by remember { mutableStateOf("Food") }
    var selectedSubCategory by remember { mutableStateOf("Lunch") }
    var showError           by remember { mutableStateOf(false) }
    var showSuccess         by remember { mutableStateOf(false) }

    // Accent colour follows type selection (matches original selectedColor pattern)
    val accentColor = if (selectedType == "Expense") Danger else Success

    // ── Auto-dismiss after success animation ───────────────────────────────
    LaunchedEffect(showSuccess) {
        if (showSuccess) {
            delay(1200)
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest  = onDismiss,
        sheetState        = sheetState,
        containerColor    = Neutral900,
        shape             = RoundedCornerShape(
            topStart = Radius.xxl,
            topEnd   = Radius.xxl
        ),
        // Custom drag handle: 32×4dp pill, Neutral600 (per design spec)
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(32.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(Radius.full))
                    .background(Neutral600)
            )
        }
    ) {
        AnimatedContent(
            targetState   = showSuccess,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
            label         = "sheetContentState"
        ) { isSuccess ->
            if (isSuccess) {
                // ── Success state ──────────────────────────────────────────
                SuccessFlash()
            } else {
                // ── Main form ─────────────────────────────────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 22.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Title row + close button
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text(
                            text  = "Add Transaction",
                            style = Typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color      = Color.White
                            )
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector        = AppIcons.close,
                                contentDescription = "Close",
                                tint               = Neutral400
                            )
                        }
                    }

                    // ── Expense / Income toggle ────────────────────────────
                    TypeToggleRow(
                        selectedType    = selectedType,
                        onTypeSelected  = { selectedType = it; showError = false }
                    )

                    // ── Amount input (large, MonoLarge, bottom border) ─────
                    AmountInputField(
                        amount        = amount,
                        onAmountChange = { amount = it; showError = false },
                        accentColor   = accentColor
                    )

                    // ── Transaction name ───────────────────────────────────
                    OutlinedTextField(
                        value         = name,
                        onValueChange = { name = it; showError = false },
                        label         = { Text("Transaction name") },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true,
                        shape         = RoundedCornerShape(Radius.md),
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = Indigo400,
                            unfocusedBorderColor = Neutral700,
                            focusedLabelColor    = Indigo400,
                            unfocusedLabelColor  = Neutral400,
                            focusedTextColor     = Color.White,
                            unfocusedTextColor   = Color.White,
                            cursorColor          = Indigo400
                        )
                    )

                    // ── Category picker ────────────────────────────────────
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text  = "CATEGORY",
                            style = Typography.labelMedium.copy(
                                color      = Neutral400,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        CategoryPicker(
                            selectedCategory    = selectedCategory,
                            onCategorySelected  = { selectedCategory = it }
                        )
                    }
                    if (selectedCategory == "Food") {

    FoodSubCategoryPicker(

        selected = selectedSubCategory,

        onSelected = {

            selectedSubCategory = it

        }

    )

}

                    // ── Notes (optional) ───────────────────────────────────
                    OutlinedTextField(
                        value         = notes,
                        onValueChange = { notes = it },
                        label         = { Text("Notes (optional)") },
                        modifier      = Modifier.fillMaxWidth(),
                        singleLine    = true,
                        shape         = RoundedCornerShape(Radius.md),
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = Indigo400,
                            unfocusedBorderColor = Neutral700,
                            focusedLabelColor    = Indigo400,
                            unfocusedLabelColor  = Neutral400,
                            focusedTextColor     = Color.White,
                            unfocusedTextColor   = Color.White,
                            cursorColor          = Indigo400
                        )
                    )

                    // ── Validation error ───────────────────────────────────
                    if (showError) {
                        Text(
                            text  = "Please enter a name and an amount greater than 0.",
                            style = Typography.bodySmall.copy(color = Danger),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // ── Save button ────────────────────────────────────────
                    Button(
                        onClick = {
                            val parsedAmount = amount.toDoubleOrNull() ?: 0.0
                            // Validation identical to original (name + amount > 0)
                            if (name.isNotBlank() && parsedAmount > 0.0) {
                                onAdd(
                                name.trim(),
                                parsedAmount,
                                selectedCategory,
                                selectedSubCategory,
                                selectedType,
                                notes.trim()
                            )
                                showSuccess = true
                            } else {
                                showError = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape  = RoundedCornerShape(Radius.lg),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Indigo500,
                            contentColor   = Color.White
                        )
                    ) {
                        Text(
                            text  = "Save Transaction",
                            style = Typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color      = Color.White
                            )
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

// =============================================================================
// Helper Composables
// =============================================================================

@Composable
private fun TypeToggleRow(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        listOf("Expense" to Danger, "Income" to Success).forEach { (type, color) ->
            val selected = selectedType == type
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(if (selected) color.copy(alpha = 0.18f) else Neutral800)
                    .clickable { onTypeSelected(type) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text  = type,
                    style = Typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color      = if (selected) color else Neutral400
                    )
                )
            }
        }
    }
}

@Composable
private fun AmountInputField(
    amount: String,
    onAmountChange: (String) -> Unit,
    accentColor: Color
) {
    Column(
        modifier              = Modifier.fillMaxWidth(),
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.spacedBy(4.dp)
    ) {
        // "RM" prefix label
        Text(
            text  = "RM",
            style = Typography.labelMedium.copy(color = Neutral400)
        )

        // Large mono amount field — bottom border only via TextField indicator colours
        TextField(
            value         = amount.ifEmpty { "" },
            onValueChange = onAmountChange,
            modifier      = Modifier.fillMaxWidth(),
            textStyle     = MonoLarge.copy(
                color     = Color.White,
                textAlign = TextAlign.Center
            ),
            placeholder   = {
                Text(
                    text      = "0.00",
                    style     = MonoLarge.copy(
                        color     = Neutral600,
                        textAlign = TextAlign.Center
                    ),
                    modifier  = Modifier.fillMaxWidth()
                )
            },
            singleLine        = true,
            keyboardOptions   = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            // Bottom border only — transparent container + indicator colour
            colors = TextFieldDefaults.colors(
                focusedContainerColor    = Color.Transparent,
                unfocusedContainerColor  = Color.Transparent,
                disabledContainerColor   = Color.Transparent,
                focusedIndicatorColor    = accentColor,
                unfocusedIndicatorColor  = Neutral700,
                cursorColor              = accentColor,
                focusedTextColor         = Color.White,
                unfocusedTextColor       = Color.White
            )
        )
    }
}

@Composable
private fun SuccessFlash() {
    Column(
        modifier              = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment   = Alignment.CenterHorizontally,
        verticalArrangement   = Arrangement.spacedBy(16.dp)
    ) {
        // ✓ checkmark circle
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Teal400.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = AppIcons.check,
                contentDescription = "Success",
                tint               = Teal400,
                modifier           = Modifier.size(36.dp)
            )
        }

        Text(
            text  = "Transaction Saved!",
            style = Typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color      = Color.White
            )
        )

        Text(
            text  = "Your balance has been updated.",
            style = Typography.bodySmall.copy(color = Neutral400)
        )

        Spacer(Modifier.height(32.dp))
    }
}
