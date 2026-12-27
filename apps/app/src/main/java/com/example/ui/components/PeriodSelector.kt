package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Radius
import com.example.ui.theme.Typography

// =============================================================================
// PeriodSelector — M7 Analytics Screen
//
// Dark segmented-tab row for period selection.
// Active tab: Indigo600 background, White text — 200ms animated transition.
// Inactive tab: transparent, Neutral400 text.
// Pure UI — receives selected state and callback, no ViewModel dependency.
// =============================================================================

@Composable
fun PeriodSelector(
    periods: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier              = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(Neutral800)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        periods.forEach { period ->
            PeriodTab(
                label      = period,
                selected   = selected == period,
                onClick    = { onSelected(period) },
                modifier   = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PeriodTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue   = if (selected) Indigo600 else Color.Transparent,
        animationSpec = tween(200),
        label         = "periodTabBg"
    )
    val textColor by animateColorAsState(
        targetValue   = if (selected) Color.White else Neutral400,
        animationSpec = tween(200),
        label         = "periodTabText"
    )

    Row(
        modifier              = modifier
            .clip(RoundedCornerShape(Radius.md))
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(
            text  = label,
            style = Typography.labelMedium.copy(
                color      = textColor,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        )
    }
}
