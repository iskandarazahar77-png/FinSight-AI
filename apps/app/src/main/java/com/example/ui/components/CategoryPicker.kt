package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.CategoryIconSpec
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Neutral100
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Radius
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography

// =============================================================================
// CategoryPicker — Horizontal scrollable category tile row
// M4: Add Transaction Bottom Sheet
//
// Categories match exactly what the existing AddTransactionSheet used.
// "Salary" is preserved (maps to Payments icon + Teal color).
// Selected tile: Indigo600 background + spring scale 1.05x animation.
// =============================================================================

// Matches the original inline sheet's category list exactly (line 604 of TransactionsScreenV3)
internal val AddTransactionCategories = listOf(
    "Food", "Transport", "Shopping", "Entertainment",
    "Education", "Healthcare", "Salary", "Others"
)

@Composable
fun CategoryPicker(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier              = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding        = PaddingValues(horizontal = 4.dp)
    ) {
        itemsIndexed(AddTransactionCategories) { _, category ->
            CategoryTile(
                category = category,
                selected  = selectedCategory == category,
                onClick   = { onCategorySelected(category) }
            )
        }
    }
}

@Composable
private fun CategoryTile(
    category: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    // Spring scale: 1.0f → 1.05f when selected
    val scale by animateFloatAsState(
        targetValue   = if (selected) 1.05f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness    = Spring.StiffnessMedium
        ),
        label = "categoryScale_$category"
    )

    // "Salary" is not in AppIcons.categoryMap — provide direct mapping
    val iconSpec: CategoryIconSpec = when (category) {
        "Salary" -> CategoryIconSpec(Icons.Filled.Payments, Teal400, "Salary")
        else     -> AppIcons.forCategory(category)
    }

    Column(
        modifier = Modifier
            .scale(scale)
            .width(72.dp)
            .clip(RoundedCornerShape(Radius.md))
            .clickable { onClick() }
            .then(
                if (selected)
                    Modifier.background(Indigo600.copy(alpha = 0.12f))
                else
                    Modifier
            ),
        horizontalAlignment  = Alignment.CenterHorizontally,
        verticalArrangement  = Arrangement.spacedBy(6.dp)
    ) {
        // Icon circle — 48dp (per spec)
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (selected) Indigo600
                    else iconSpec.color.copy(alpha = 0.14f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector        = iconSpec.icon,
                contentDescription = category,
                tint               = if (selected) Color.White else iconSpec.color,
                modifier           = Modifier.size(22.dp)
            )
        }

        // Label
        Text(
            text      = category,
            style     = Typography.labelSmall.copy(
                color      = if (selected) Neutral100 else Neutral400,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            maxLines  = 1,
            overflow  = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier  = Modifier
                .width(64.dp)
        )
    }
}
