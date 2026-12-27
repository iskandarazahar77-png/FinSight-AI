package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Neutral500
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.Screen

// =============================================================================
// AppBottomNav — Premium M3 Bottom Navigation Bar
// M2: Navigation Shell Redesign
// =============================================================================

data class BottomNavItem(
    val label: String,
    val screen: Screen,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

private val BottomNavItems = listOf(
    BottomNavItem("Home",   Screen.Dashboard,     AppIcons.navHomeActive,    AppIcons.navHomeInactive),
    BottomNavItem("Wallet", Screen.Transactions,  AppIcons.navWalletActive,  AppIcons.navWalletInactive),
    BottomNavItem("Stats",  Screen.Analytics,     AppIcons.navStatsActive,   AppIcons.navStatsInactive),
    BottomNavItem("Coach",  Screen.AIHub,         AppIcons.navCoachActive,   AppIcons.navCoachInactive),
    BottomNavItem("Profile",Screen.Profile,       AppIcons.navProfileActive, AppIcons.navProfileInactive)
)

@Composable
fun AppBottomNav(
    currentScreen: Screen,
    onTabSelected: (Screen) -> Unit
) {
    NavigationBar(
        modifier        = Modifier.height(72.dp),
        containerColor  = Neutral900,
        tonalElevation  = 0.dp
    ) {
        BottomNavItems.forEach { item ->
            val selected = currentScreen == item.screen

            // Animate icon colour between selected/unselected
            val iconColor by animateColorAsState(
                targetValue    = if (selected) Indigo400 else Neutral500,
                animationSpec  = tween(durationMillis = 250),
                label          = "navIconColor_${item.label}"
            )
            val labelColor by animateColorAsState(
                targetValue    = if (selected) Indigo400 else Neutral500,
                animationSpec  = tween(durationMillis = 250),
                label          = "navLabelColor_${item.label}"
            )

            NavigationBarItem(
                selected  = selected,
                onClick   = { onTabSelected(item.screen) },
                icon      = {
                    Icon(
                        imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp),
                        tint = iconColor
                    )
                },
                label     = {
                    Text(
                        text  = item.label,
                        style = Typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = labelColor
                        ),
                        maxLines = 1
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = Indigo400,
                    unselectedIconColor = Neutral500,
                    selectedTextColor   = Indigo400,
                    unselectedTextColor = Neutral500,
                    // Indicator pill behind active icon
                    indicatorColor      = Indigo500.copy(alpha = 0.12f)
                )
            )
        }
    }
}
