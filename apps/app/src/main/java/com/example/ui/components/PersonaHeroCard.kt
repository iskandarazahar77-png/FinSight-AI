package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AICardGradientEnd
import com.example.ui.theme.AICardGradientStart
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo300
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Radius
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.theme.Warning

// =============================================================================
// PersonaHeroCard — M5 AI Hub
//
// Displays the KMeans financial persona with gradient background.
// Pure display component — no ViewModel dependency.
// Defensive: all String params have safe defaults. confidence clamped 0–100f.
// =============================================================================

@Composable
fun PersonaHeroCard(
    persona: String,          // e.g. "Balanced Spender" — from aiState or apiPrediction
    personaDesc: String,      // aiState.personaDesc (may be blank)
    spendingClass: String,    // RF class: "Low" / "Moderate" / "High" spending
    risk: String,             // aiState.personaRisk / apiPrediction.risk
    confidence: Int,          // aiState.rfConfidence (0–100)
    transactionCount: Int,    // for generating fallback description
    modifier: Modifier = Modifier
) {
    // Clamp confidence safely
    val clampedConfidence = confidence.coerceIn(0, 100)

    // Animated confidence bar: 0 → actual value, 700ms ease-out
    val animatedConfidence by animateFloatAsState(
        targetValue   = clampedConfidence / 100f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label         = "personaConfidence"
    )

    // Resolve display strings defensively
    val displayPersona = persona.ifBlank { "Balanced Spender" }
    val displayDesc    = when {
        personaDesc.isNotBlank()      -> personaDesc
        transactionCount > 0          ->
            "Based on $transactionCount tracked transactions and your spending patterns."
        else                          ->
            "Add transactions to unlock your personalised financial persona."
    }
    val displayClass   = spendingClass.ifBlank { "Moderate Spending" }
    val displayRisk    = risk.ifBlank { "Low" }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.xl))
            .background(
                Brush.linearGradient(
                    colors = listOf(AICardGradientStart, AICardGradientEnd)
                )
            )
    ) {
        Column(
            modifier          = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── Top row: Persona title + "POWERED BY AI" label ────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.Top
            ) {
                Column(
                    modifier            = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text  = "YOUR FINANCIAL PERSONA",
                        style = Typography.labelSmall.copy(color = Neutral400)
                    )
                    Text(
                        text     = displayPersona,
                        style    = Typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(12.dp))

                // "POWERED BY AI" badge — top-right
                Row(
                    modifier          = Modifier
                        .clip(RoundedCornerShape(Radius.full))
                        .background(Teal400.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector        = AppIcons.aiSpark,
                        contentDescription = null,
                        tint               = Teal400,
                        modifier           = Modifier.size(11.dp)
                    )
                    Text(
                        text  = "POWERED BY AI",
                        style = Typography.labelSmall.copy(
                            color      = Teal400,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            // ── Persona description ────────────────────────────────────────────
            Text(
                text  = displayDesc,
                style = Typography.bodySmall.copy(color = Neutral400),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            // ── Spending class + Risk badges ───────────────────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PersonaBadge(
                    label = displayClass,
                    color = spendingClassColor(displayClass)
                )
                PersonaBadge(
                    label = "Risk: $displayRisk",
                    color = riskColor(displayRisk)
                )
                Text(
                    text  = personaEmoji(displayPersona),
                    style = Typography.titleLarge
                )
            }

            // ── Confidence bar ─────────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Text(
                        text  = "Model Confidence",
                        style = Typography.labelSmall.copy(color = Neutral400)
                    )
                    Text(
                        text  = "$clampedConfidence%",
                        style = Typography.labelMedium.copy(
                            color      = Teal400,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                LinearProgressIndicator(
                    progress          = { animatedConfidence },
                    modifier          = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color             = Teal400,
                    trackColor        = Neutral700,
                    strokeCap         = StrokeCap.Round
                )
            }
        }
    }
}

// ── Private helpers ────────────────────────────────────────────────────────

@Composable
private fun PersonaBadge(label: String, color: Color) {
    Row(
        modifier          = Modifier
            .clip(RoundedCornerShape(Radius.full))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text  = label,
            style = Typography.labelSmall.copy(
                color      = color,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// Returns the color representing how the spending class maps
internal fun spendingClassColor(spendingClass: String): Color = when {
    spendingClass.contains("Low", ignoreCase = true)    -> Color(0xFF4ADE80) // Success
    spendingClass.contains("High", ignoreCase = true)   -> Danger
    spendingClass.contains("Moderate", ignoreCase = true) ||
    spendingClass.contains("Medium", ignoreCase = true) -> Warning
    else                                                 -> Indigo300
}

private fun riskColor(risk: String): Color = when {
    risk.contains("Low", ignoreCase = true)    -> Color(0xFF4ADE80)
    risk.contains("High", ignoreCase = true)   -> Danger
    risk.contains("Med", ignoreCase = true)    -> Warning
    else                                        -> Indigo300
}

internal fun personaEmoji(persona: String): String = when {
    persona.contains("Saver", ignoreCase = true)     -> "🦉"
    persona.contains("Balanced", ignoreCase = true)  -> "⚖️"
    persona.contains("Lifestyle", ignoreCase = true) -> "✨"
    persona.contains("Smart", ignoreCase = true)     -> "🧠"
    persona.contains("Frugal", ignoreCase = true)    -> "💰"
    persona.contains("High", ignoreCase = true)      -> "🚀"
    else                                              -> "💡"
}
