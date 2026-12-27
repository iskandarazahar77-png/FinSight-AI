package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// FinSight AI — Premium Dark Design System Color Palette
// Based on finsight_design_system.md v1.0
// =============================================================================

// PRIMARY — INDIGO (Trust, Intelligence, Finance)
val Indigo950 = Color(0xFF0D0F1F)
val Indigo900 = Color(0xFF111630)
val Indigo800 = Color(0xFF1A2050)
val Indigo700 = Color(0xFF2230A0)
val Indigo600 = Color(0xFF3B47C0)
val Indigo500 = Color(0xFF4F5FD8)
val Indigo400 = Color(0xFF717EE8)
val Indigo300 = Color(0xFF9BA6F2)
val Indigo200 = Color(0xFFC5CBF8)
val Indigo100 = Color(0xFFE8EBFD)

// SECONDARY — TEAL (AI, Positive, Success)
val Teal900 = Color(0xFF062B2D)
val Teal700 = Color(0xFF0D6B71)
val Teal500 = Color(0xFF14B8C0)
val Teal400 = Color(0xFF2DD4DB)
val Teal300 = Color(0xFF6DE8EC)
val Teal200 = Color(0xFFA8F4F7)

// ACCENT — VIOLET (Premium, Gradient partner)
val Violet900 = Color(0xFF1A0D35)
val Violet700 = Color(0xFF4A1FA8)
val Violet500 = Color(0xFF7C3AED)

// NEUTRAL SCALE (UI chrome, backgrounds, borders)
val Neutral950 = Color(0xFF070810)
val Neutral900 = Color(0xFF0F1117)
val Neutral850 = Color(0xFF141720)
val Neutral800 = Color(0xFF1C2030)
val Neutral700 = Color(0xFF252A3C)
val Neutral600 = Color(0xFF343A52)
val Neutral500 = Color(0xFF5A6280)
val Neutral400 = Color(0xFF8890A8)
val Neutral300 = Color(0xFFB8BDD0)
val Neutral200 = Color(0xFFDDE0EC)
val Neutral100 = Color(0xFFF4F5FA)

// SEMANTIC COLORS
val Success = Color(0xFF4ADE80)       // Green/400 — under budget, income
val Warning = Color(0xFFFBBF24)       // Amber/400 — approaching limit
val Danger  = Color(0xFFF87171)       // Red/400   — over budget, errors, expenses
val Info    = Color(0xFF60A5FA)       // Blue/400  — informational

// EXTENDED SEMANTIC SHADES
val DangerDark    = Color(0xFF7F1D1D) // Red/900 bg for destructive actions
val SuccessDark   = Color(0xFF14532D) // Green/900 bg
val WarningDark   = Color(0xFF78350F) // Amber/900 bg

// GRADIENT DEFINITIONS (use with Brush.linearGradient)
val BrandGradientStart = Indigo600
val BrandGradientEnd   = Violet500
val AICardGradientStart = Indigo900
val AICardGradientEnd   = Violet900

// CATEGORY COLORS (for transaction icons, donut chart segments)
val FoodColor          = Color(0xFFFB923C) // Orange/400
val TransportColor     = Color(0xFF60A5FA) // Blue/400
val EducationColor     = Color(0xFFA78BFA) // Violet/400
val EntertainmentColor = Teal400
val ShoppingColor      = Color(0xFFF472B6) // Pink/400
val BillsColor         = Color(0xFFFBBF24) // Amber/400 = Warning
val HealthcareColor    = Success
val IncomeColor        = Teal400
val SavingsColor       = Indigo400
val OthersColor        = Neutral400

// BACKWARDS COMPATIBILITY ALIASES
// These allow existing screens (not yet redesigned) to compile unchanged.
// They will be removed milestone by milestone as each screen is redesigned.
val Primary         = Indigo500
val Secondary       = Violet500
val Surface         = Neutral900
val Background      = Neutral950
val TextPrimary     = Neutral100
val TextSecondary   = Neutral400
val TextTertiary    = Neutral500
val Neutral         = Neutral700    // used as divider / border in old screens
val GradientStart   = Indigo600
val GradientEnd     = Violet500
val IncomeGreen     = Success
val ExpenseRed      = Danger
val ChartBlue       = TransportColor
val ChartPurple     = EducationColor
val ChartPink       = ShoppingColor
val ChartOrange     = FoodColor
val ChartGreen      = Success
