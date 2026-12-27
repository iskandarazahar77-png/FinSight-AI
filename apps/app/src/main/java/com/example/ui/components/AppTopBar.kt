package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppIcons
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Neutral100
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography

// =============================================================================
// AppTopBar — Premium Top Application Bar
// M2: Navigation Shell Redesign
//
// Used by: Dashboard (M3 will embed this composable directly in DashboardScreenV3)
// Design: containerColor = Neutral950 (transparent against background)
//         Left:  ◈ brand glyph + "FinSight AI" wordmark
//         Right: notification bell (with badge) + avatar circle
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    userName: String,
    notificationCount: Int,
    onMenuClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // ◈ AI brand mark
                Text(
                    text  = "◈",
                    fontSize  = 20.sp,
                    color     = Teal400,
                    fontWeight = FontWeight.Bold
                )
                // App wordmark
                Text(
                    text  = "FinSight AI",
                    style = Typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color      = Neutral100
                    )
                )
            }
        },
        navigationIcon = {
            // Hamburger — opens drawer
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector        = AppIcons.menu,
                    contentDescription = "Open menu",
                    tint               = Neutral400,
                    modifier           = Modifier.size(24.dp)
                )
            }
        },
        actions = {
            // Notification bell with badge
            BadgedBox(
                badge = {
                    if (notificationCount > 0) {
                        Badge(
                            containerColor = Danger,
                            contentColor   = Neutral100
                        ) {
                            Text(
                                text  = if (notificationCount > 9) "9+" else notificationCount.toString(),
                                style = Typography.labelSmall
                            )
                        }
                    }
                }
            ) {
                IconButton(onClick = onNotificationsClick) {
                    Icon(
                        imageVector        = AppIcons.notifications,
                        contentDescription = "Notifications",
                        tint               = Neutral400,
                        modifier           = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Avatar circle with first letter of name
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Indigo600)
                    .clickable(onClick = onMenuClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text  = userName.take(1).uppercase().ifEmpty { "U" },
                    style = Typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color      = Neutral100
                    )
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor       = Neutral950, // blends with background
            scrolledContainerColor = Neutral950
        )
    )
}
