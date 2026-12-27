package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HelpCenter
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Neutral100
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral500
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.Screen

// =============================================================================
// AppDrawer — Premium Modal Navigation Drawer
// M2: Navigation Shell Redesign
// =============================================================================

private data class DrawerMenuItem(
    val title: String,
    val screen: Screen,
    val icon: ImageVector
)

private val DrawerMenuItems = listOf(
    DrawerMenuItem("Budget Planner",    Screen.BudgetPlanner, Icons.Default.AccountBalance),
    DrawerMenuItem("Savings Goals",     Screen.Goals,         Icons.Default.Flag),
    DrawerMenuItem("Financial Reports", Screen.Reports,       Icons.Default.Description),
    DrawerMenuItem("Notifications",     Screen.Notifications, Icons.Default.Notifications),
    DrawerMenuItem("Settings",          Screen.Settings,      Icons.Default.Settings),
    DrawerMenuItem("Help & Support",    Screen.Help,          Icons.Default.HelpCenter)
)

@Composable
fun AppDrawer(
    userName: String,
    userEmail: String,
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    ModalDrawerSheet(
        modifier              = Modifier
            .width(320.dp)
            .fillMaxHeight(),
        drawerContainerColor  = Neutral900
    ) {
        // ── Header: Avatar + Name + Email ─────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Neutral900)
                .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar circle with first letter
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Indigo600),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text  = userName.take(1).uppercase().ifEmpty { "U" },
                    style = Typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Neutral100
                    )
                )
            }

            // Name + email
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text  = userName.ifBlank { "FinSight User" },
                    style = Typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Neutral100
                    ),
                    maxLines = 1
                )
                Text(
                    text  = userEmail.ifBlank { "" },
                    style = Typography.bodySmall.copy(color = Neutral400),
                    maxLines = 1
                )
            }

            // AI persona badge (shows current persona from drawer context)
            Row(
                verticalAlignment    = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Indigo500.copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text  = "◈ AI Finance Coach",
                        style = Typography.labelSmall.copy(color = Indigo400),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        HorizontalDivider(color = Neutral700, thickness = 1.dp)

        Spacer(modifier = Modifier.height(8.dp))

        // ── Menu items ────────────────────────────────────────────────────
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(DrawerMenuItems) { item ->
                val selected = currentScreen == item.screen
                NavigationDrawerItem(
                    label     = {
                        Text(
                            text  = item.title,
                            style = Typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = if (selected) Indigo400 else Neutral400
                        )
                    },
                    selected  = selected,
                    onClick   = { onNavigate(item.screen) },
                    icon      = {
                        Icon(
                            imageVector        = item.icon,
                            contentDescription = item.title,
                            modifier           = Modifier.size(20.dp),
                            tint               = if (selected) Indigo400 else Neutral500
                        )
                    },
                    shape     = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors    = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor   = Indigo500.copy(alpha = 0.12f),
                        unselectedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                        selectedIconColor        = Indigo400,
                        selectedTextColor        = Indigo400,
                        unselectedIconColor      = Neutral500,
                        unselectedTextColor      = Neutral400
                    )
                )
            }
        }

        // ── Divider + Logout ──────────────────────────────────────────────
        HorizontalDivider(
            modifier  = Modifier.padding(horizontal = 12.dp),
            color     = Neutral700,
            thickness = 1.dp
        )

        Spacer(modifier = Modifier.height(4.dp))

        NavigationDrawerItem(
            modifier  = Modifier.padding(horizontal = 12.dp),
            label     = {
                Text(
                    text  = "Sign Out",
                    style = Typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Danger
                )
            },
            selected  = false,
            onClick   = onLogout,
            icon      = {
                Icon(
                    imageVector        = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Sign Out",
                    modifier           = Modifier.size(20.dp),
                    tint               = Danger
                )
            },
            shape     = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
            colors    = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = Danger.copy(alpha = 0.08f)
            )
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
