package com.example.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// =============================================================================
// FinSight AI — Spacing System
// Base unit: 4dp (Material Design foundation)
// =============================================================================

object Spacing {
    /** 0dp — None */
    val none: Dp = 0.dp
    /** 4dp — Micro gaps (icon-to-label, inline) */
    val xs: Dp = 4.dp
    /** 8dp — Small gaps (chip padding, row padding) */
    val sm: Dp = 8.dp
    /** 12dp — List item inner padding */
    val md: Dp = 12.dp
    /** 16dp — Standard component padding */
    val lg: Dp = 16.dp
    /** 20dp — Card padding (standard) */
    val xl: Dp = 20.dp
    /** 24dp — Section spacing, hero card padding */
    val xxl: Dp = 24.dp
    /** 32dp — Screen section gaps */
    val xxxl: Dp = 32.dp
    /** 40dp — Large section breaks */
    val huge: Dp = 40.dp
    /** 48dp — Between major sections */
    val massive: Dp = 48.dp
    /** 64dp — Screen-level padding (top/bottom) */
    val giant: Dp = 64.dp

    // ── Screen-level constants ──────────────────────────────
    /** Horizontal screen margin — 16dp */
    val screenHorizontal: Dp = 16.dp
    /** Gap between stacked cards — 12dp */
    val cardGap: Dp = 12.dp
    /** Gap between screen sections — 24dp */
    val sectionGap: Dp = 24.dp
    /** Bottom navigation bar height — 80dp */
    val bottomNavHeight: Dp = 80.dp
    /** Top app bar height — 56dp */
    val topBarHeight: Dp = 56.dp
}
