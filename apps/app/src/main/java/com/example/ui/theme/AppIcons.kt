package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

// =============================================================================
// FinSight AI — Icon Mapping
// Category → Material Icon + Category Color
// Based on finsight_design_system.md v1.0
// =============================================================================

data class CategoryIconSpec(
    val icon: ImageVector,
    val color: Color,
    val label: String
)

object AppIcons {

    // ── Category icon + color map ─────────────────────────────────────────
    val categoryMap: Map<String, CategoryIconSpec> = mapOf(
        "Food"          to CategoryIconSpec(Icons.Filled.Restaurant,         FoodColor,          "Food"),
        "Transport"     to CategoryIconSpec(Icons.Filled.DirectionsBus,      TransportColor,     "Transport"),
        "Education"     to CategoryIconSpec(Icons.Filled.School,             EducationColor,     "Education"),
        "Entertainment" to CategoryIconSpec(Icons.Filled.SportsEsports,      EntertainmentColor, "Entertainment"),
        "Shopping"      to CategoryIconSpec(Icons.Filled.ShoppingCart,       ShoppingColor,      "Shopping"),
        "Bills"         to CategoryIconSpec(Icons.Filled.Receipt,            BillsColor,         "Bills"),
        "Healthcare"    to CategoryIconSpec(Icons.Filled.HealthAndSafety,    HealthcareColor,    "Healthcare"),
        "Income"        to CategoryIconSpec(Icons.Filled.Payments,           IncomeColor,        "Income"),
        "Savings"       to CategoryIconSpec(Icons.Filled.Savings,            SavingsColor,       "Savings"),
        "Others"        to CategoryIconSpec(Icons.Filled.Category,           OthersColor,        "Others")
    )

    /** Returns icon spec for a category, falling back to Others if not found */
    fun forCategory(category: String): CategoryIconSpec =
        categoryMap[category] ?: categoryMap["Others"]!!

    /** Returns category color only */
    fun colorFor(category: String): Color = forCategory(category).color

    // ── Navigation icons ──────────────────────────────────────────────────
    val navHomeActive     = Icons.Filled.Home
    val navHomeInactive   = Icons.Outlined.Home
    val navWalletActive   = Icons.Filled.AccountBalanceWallet
    val navWalletInactive = Icons.Outlined.AccountBalanceWallet
    val navStatsActive    = Icons.Filled.BarChart
    val navStatsInactive  = Icons.Outlined.BarChart
    val navCoachActive    = Icons.Filled.Psychology
    val navCoachInactive  = Icons.Outlined.Psychology
    val navProfileActive  = Icons.Filled.Person
    val navProfileInactive= Icons.Outlined.Person

    // ── Common UI icons ───────────────────────────────────────────────────
    val add              = Icons.Filled.Add
    val back             = Icons.Filled.ArrowBack
    val close            = Icons.Filled.Close
    val edit             = Icons.Filled.Edit
    val delete           = Icons.Filled.Delete
    val notifications    = Icons.Filled.Notifications
    val settings         = Icons.Filled.Settings
    val logout           = Icons.Filled.Logout
    val check            = Icons.Filled.Check
    val warning          = Icons.Filled.Warning
    val info             = Icons.Filled.Info
    val chevronRight     = Icons.Filled.ChevronRight
    val menu             = Icons.Filled.Menu
    val share            = Icons.Filled.Share
    val download         = Icons.Filled.Download
    val search           = Icons.Filled.Search
    val calendar         = Icons.Filled.CalendarToday
    val visibility       = Icons.Filled.Visibility
    val visibilityOff    = Icons.Filled.VisibilityOff
    val aiSpark          = Icons.Filled.AutoAwesome   // ◈ AI brand icon
    val flag             = Icons.Filled.Flag
    val accountBalance   = Icons.Filled.AccountBalance
    val description      = Icons.Filled.Description
    val help             = Icons.Filled.HelpCenter
    val person           = Icons.Filled.Person
    val lock             = Icons.Filled.Lock
    val money            = Icons.Filled.MonetizationOn
    val trending         = Icons.Filled.TrendingUp
    val trendingDown     = Icons.Filled.TrendingDown
    val laptop           = Icons.Filled.Laptop
    val home             = Icons.Filled.Home
    val flight           = Icons.Filled.Flight
    val savings          = Icons.Filled.Savings
    val emergencyFund    = Icons.Filled.AccountBalance
}
