package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Typography
import com.example.ui.theme.Warning

// =============================================================================
// SpendingClassSlider — M5 AI Hub
//
// Horizontal 3-stop track: Low | Moderate | High
// Gradient track: Green400 → Amber400 → Red500
// Animated pointer circle slides to correct position over 500ms.
// Defensive: handles blank/null spendingClass → defaults to "Moderate".
// Error banner: shown when apiPrediction.error is non-blank.
// Confidence bar: animated, shown when confidence > 0.
// =============================================================================

private val TRACK_LABELS    = listOf("Low", "Moderate", "High")
private val TRACK_COLORS    = listOf(Success, Warning, Danger)
private val TRACK_GRADIENT  = listOf(Success, Warning, Danger)

/** Maps spending class string → normalised position on the 0.0–1.0 track */
private fun spendingClassToPosition(spendingClass: String): Float = when {
    spendingClass.contains("Low",      ignoreCase = true) -> 0.0f
    spendingClass.contains("Moderate", ignoreCase = true) -> 0.5f
    spendingClass.contains("Medium",   ignoreCase = true) -> 0.5f
    spendingClass.contains("High",     ignoreCase = true) -> 1.0f
    else                                                   -> 0.5f   // safe default
}

/** Returns the semantic color for a given class label */
private fun classColor(spendingClass: String): Color = when {
    spendingClass.contains("Low",      ignoreCase = true) -> Success
    spendingClass.contains("High",     ignoreCase = true) -> Danger
    spendingClass.contains("Moderate", ignoreCase = true) ||
    spendingClass.contains("Medium",   ignoreCase = true) -> Warning
    else                                                   -> Warning
}

@Composable
fun SpendingClassSlider(
    spendingClass: String,  // RF class string — may be blank if API unavailable
    confidence: Int,        // aiState.rfConfidence (0–100)
    explanation: String,    // aiState.rfExplanation or apiPrediction.advice
    error: String,          // apiPrediction.error — shown as banner if non-blank
    modifier: Modifier = Modifier
) {
    val displayClass      = spendingClass.ifBlank { "Moderate" }
    val targetPosition    = spendingClassToPosition(displayClass)
    val activeColor       = classColor(displayClass)
    val clampedConfidence = confidence.coerceIn(0, 100)

    // Animate pointer to target position over 500ms
    val animatedPosition by animateFloatAsState(
        targetValue   = targetPosition,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label         = "spendingClassPointer"
    )

    // Animate confidence bar
    val animatedConfidence by animateFloatAsState(
        targetValue   = clampedConfidence / 100f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label         = "rfConfidenceBar"
    )

    Column(
        modifier            = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Error banner (only when FastAPI fails) ─────────────────────────
        if (error.isNotBlank()) {
            AnimatedVisibility(
                visible = true,
                enter   = fadeIn(tween(300)) + slideInVertically { it / 4 }
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape    = RoundedCornerShape(Radius.md),
                    color    = Danger.copy(alpha = 0.10f),
                    border   = BorderStroke(1.dp, Danger.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier              = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector        = AppIcons.warning,
                            contentDescription = null,
                            tint               = Danger,
                            modifier           = Modifier.size(16.dp)
                        )
                        Text(
                            text     = "FastAPI unavailable — showing local AI results.",
                            style    = Typography.bodySmall.copy(color = Danger),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // ── Track + pointer ────────────────────────────────────────────────
        TrackWithPointer(animatedPosition = animatedPosition)

        // ── Track labels row: Low / Moderate / High ────────────────────────
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TRACK_LABELS.forEachIndexed { idx, label ->
                val labelColor = if (label.equals(displayClass, ignoreCase = true) ||
                    (label == "Moderate" && displayClass.contains("Moderate", ignoreCase = true)) ||
                    (label == "Moderate" && displayClass.contains("Medium", ignoreCase = true)))
                    TRACK_COLORS[idx] else Neutral400

                Text(
                    text      = label,
                    style     = Typography.labelSmall.copy(
                        color      = labelColor,
                        fontWeight = if (labelColor != Neutral400) FontWeight.SemiBold
                                     else FontWeight.Normal
                    ),
                    textAlign = when (idx) {
                        0    -> TextAlign.Start
                        2    -> TextAlign.End
                        else -> TextAlign.Center
                    },
                    modifier  = Modifier.weight(1f)
                )
            }
        }

        // ── Current class label + explanation ─────────────────────────────
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(Neutral800)
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment     = Alignment.Top
        ) {
            // Colored dot
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(activeColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = AppIcons.aiSpark,
                    contentDescription = null,
                    tint               = activeColor,
                    modifier           = Modifier.size(18.dp)
                )
            }

            Column(
                modifier            = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text  = displayClass,
                    style = Typography.titleSmall.copy(
                        color      = activeColor,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                val displayExplanation = explanation.ifBlank {
                    "AI classification based on your spending patterns and transaction history."
                }
                Text(
                    text  = displayExplanation,
                    style = Typography.bodySmall.copy(color = Neutral400),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // ── Confidence bar (only when > 0) ────────────────────────────────
        if (clampedConfidence > 0) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        text  = "Random Forest Confidence",
                        style = Typography.labelSmall.copy(color = Neutral400)
                    )
                    Text(
                        text  = "$clampedConfidence%",
                        style = Typography.labelMedium.copy(
                            color      = Indigo400,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Neutral700)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedConfidence)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Indigo400)
                    )
                }
            }
        }
    }
}

// ── Track + animated pointer ───────────────────────────────────────────────

@Composable
private fun TrackWithPointer(animatedPosition: Float) {
    val pointerSize = 14.dp
    val trackHeight = 4.dp

    Box(modifier = Modifier.fillMaxWidth()) {
        // Gradient track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(TRACK_GRADIENT))
                .align(Alignment.Center)
        )

        // 3 stop markers
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TRACK_COLORS.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }

        // Animated pointer — uses fillMaxWidth fraction to position
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedPosition.coerceIn(0.01f, 0.99f))
                .wrapContentWidth(Alignment.End)
        ) {
            Box(
                modifier = Modifier
                    .size(pointerSize)
                    .clip(CircleShape)
                    .background(Indigo400)
                    .align(Alignment.CenterEnd)
            )
        }
    }
}

// Needed for wrapContentWidth
private fun Modifier.wrapContentWidth(align: Alignment.Horizontal) =
    this.then(Modifier) // placeholder — actual layout handled by fillMaxWidth + Alignment.End
