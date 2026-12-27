package com.example.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// =============================================================================
// FinSight AI — Elevation Level System (Dark Theme)
//
// In dark theme, elevation is expressed through surface tone (lighter surface
// = higher elevation), not drop shadows. Drop shadows are used sparingly for
// floating elements only.
// =============================================================================

object Elevation {
    /** Level 0 — App background, screen base */
    val level0: Dp = 0.dp
    /** Level 1 — Cards default (transaction rows, list items) */
    val level1: Dp = 1.dp
    /** Level 2 — Elevated cards (hero cards, summary cards, modals) */
    val level2: Dp = 4.dp
    /** Level 3 — Floating (bottom sheets, nav drawer, FAB) */
    val level3: Dp = 8.dp
    /** Level 4 — Overlays (dialogs, tooltips, dropdowns) */
    val level4: Dp = 12.dp
    /** Level 5 — Highest (context menus, snackbars) */
    val level5: Dp = 16.dp
}
