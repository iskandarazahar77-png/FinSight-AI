package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

// =============================================================================
// FinSight AI — Dark Material 3 Theme
// Based on finsight_design_system.md v1.0
// =============================================================================

private val FinSightDarkColorScheme = darkColorScheme(
    // ── Primary ──────────────────────────────────────────────
    primary                = Indigo500,
    onPrimary              = Color.White,
    primaryContainer       = Indigo800,
    onPrimaryContainer     = Indigo200,

    // ── Secondary (Teal — AI accent) ─────────────────────────
    secondary              = Teal400,
    onSecondary            = Neutral950,
    secondaryContainer     = Teal900,
    onSecondaryContainer   = Teal200,

    // ── Tertiary (Violet — premium gradient) ──────────────────
    tertiary               = Violet500,
    onTertiary             = Color.White,
    tertiaryContainer      = Violet900,
    onTertiaryContainer    = Indigo200,

    // ── Background / Surface hierarchy ───────────────────────
    background             = Neutral950,    // App background — deepest
    onBackground           = Neutral100,

    surface                = Neutral900,    // Card backgrounds (Level 1)
    onSurface              = Neutral100,

    surfaceVariant         = Neutral800,    // Elevated cards (Level 2)
    onSurfaceVariant       = Neutral400,

    surfaceTint            = Indigo500,

    // ── Outline / Dividers ────────────────────────────────────
    outline                = Neutral700,
    outlineVariant         = Neutral800,

    // ── Inverse (for snackbars) ───────────────────────────────
    inverseSurface         = Neutral100,
    inverseOnSurface       = Neutral900,
    inversePrimary         = Indigo600,

    // ── Error ─────────────────────────────────────────────────
    error                  = Danger,
    onError                = Color.White,
    errorContainer         = DangerDark,
    onErrorContainer       = Danger,

    // ── Scrim / Shadow ────────────────────────────────────────
    scrim                  = Color.Black
)

// =============================================================================
// SHAPE SYSTEM — maps to design spec corner radii
// =============================================================================

private val FinSightShapes = Shapes(
    // extraSmall → r-xs (4dp) — badges, micro chips
    extraSmall = RoundedCornerShape(4.dp),
    // small → r-sm (8dp) — input borders
    small      = RoundedCornerShape(8.dp),
    // medium → r-md/lg (12–16dp) — standard cards, buttons
    medium     = RoundedCornerShape(16.dp),
    // large → r-xl (20dp) — hero cards, bottom sheets top
    large      = RoundedCornerShape(20.dp),
    // extraLarge → r-2xl (24dp) — bottom sheets, dialogs
    extraLarge = RoundedCornerShape(24.dp)
)

// =============================================================================
// APPLICATION THEME COMPOSABLE
// =============================================================================

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val insetsController = WindowCompat.getInsetsController(window, view)

            // Status bar: transparent, white icons (dark background)
            window.statusBarColor     = Neutral950.toArgb()
            window.navigationBarColor = Neutral950.toArgb()

            // Dark content = false means white icons on dark bg
            insetsController.isAppearanceLightStatusBars     = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = FinSightDarkColorScheme,
        typography  = Typography,
        shapes      = FinSightShapes,
        content     = content
    )
}