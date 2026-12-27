package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.theme.Warning

// =============================================================================
// RecommendationCard — M5 AI Hub
//
// Single AI recommendation card with 4dp Teal400 left border.
// Pure display — receives all data as params. No ViewModel dependency.
// Defensive: handles blank title/description gracefully.
//
// Left border drawn via Modifier.drawBehind — no nested Box overhead.
// Icon cycles through 4 variants based on index (matches original logic).
// =============================================================================

private const val BORDER_WIDTH_DP = 4f

/**
 * Returns the icon for a recommendation card at [index].
 * Cycles through 4 variants — identical to original AIHubScreenV3 logic.
 */
internal fun recommendationCardIcon(index: Int): ImageVector = when (index % 4) {
    0    -> Icons.Filled.Warning
    1    -> Icons.Filled.Savings
    2    -> Icons.Filled.Flag
    else -> Icons.Filled.AutoAwesome
}

/** Returns the icon tint color for [index]. */
internal fun recommendationCardColor(index: Int): Color = when (index % 4) {
    0    -> Warning
    1    -> Success
    2    -> Teal400
    else -> Color(0xFF7C3AED) // Violet500
}

/**
 * Derives a short card title from [index] and [text].
 * If text is short enough to be a title itself, returns it directly.
 * Identical to the original recommendationTitle() logic.
 */
internal fun recommendationCardTitle(index: Int, text: String): String {
    if (text.length <= 42) return text
    return when (index % 3) {
        0    -> "Budget Tip"
        1    -> "Saving Insight"
        else -> "Goal Progress"
    }
}

@Composable
fun RecommendationCard(
    index: Int,           // Card index — used for icon/color cycling and title derivation
    description: String,  // Full recommendation text
    modifier: Modifier = Modifier
) {
    if (description.isBlank()) return  // Defensive: skip blank entries silently

    val icon        = recommendationCardIcon(index)
    val iconColor   = recommendationCardColor(index)
    val title       = recommendationCardTitle(index, description)
    val bodyVisible = title != description  // Only show body if title was abbreviated

    // Teal4dp left border via drawBehind (efficient — single draw call, no Box overhead)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .drawBehind {
                drawRect(
                    color     = Teal400,
                    topLeft   = Offset.Zero,
                    size      = size.copy(width = BORDER_WIDTH_DP.dp.toPx())
                )
            }
            .background(Neutral800)
            .padding(start = (BORDER_WIDTH_DP + 12).dp, end = 14.dp, top = 14.dp, bottom = 14.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment     = Alignment.Top
        ) {
            // Icon circle
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = icon,
                    contentDescription = null,
                    tint               = iconColor,
                    modifier           = Modifier.size(20.dp)
                )
            }

            // Text content
            Column(
                modifier            = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text     = title,
                    style    = Typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color      = Color.White
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Body — only rendered when title was abbreviated
                if (bodyVisible) {
                    Text(
                        text     = description,
                        style    = Typography.bodySmall.copy(color = Neutral400),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
