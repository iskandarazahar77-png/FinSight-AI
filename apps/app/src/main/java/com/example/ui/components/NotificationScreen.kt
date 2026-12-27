package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import com.example.ui.theme.*
import com.example.ui.viewmodel.FinSightViewModel
import java.util.Locale

@Composable
fun NotificationScreen(viewModel: FinSightViewModel) {
    val notifications by viewModel.notifications.collectAsState()
    var selectedTab by remember { mutableStateOf("All") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                TextButton(onClick = { }) {
                    Text("Mark all as read", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = Primary))
                }
            }
        }

        // Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NotificationTabs.forEach { tab ->
                    val isSelected = selectedTab == tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = tab },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Primary else Neutral
                    ) {
                        Text(
                            text = tab,
                            modifier = Modifier.padding(vertical = 8.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected) Color.White else TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        items(notifications) { notification ->
            NotificationCard(
                title = notification.title,
                message = notification.message,
                type = notification.type,
                time = "2 hours ago"
            )
        }

        if (notifications.isEmpty()) {
            item {
                NotificationCard(
                    title = "Budget Alert",
                    message = "You have used 80% of your entertainment budget.",
                    type = "budget",
                    time = "2 hours ago"
                )
            }
            item {
                NotificationCard(
                    title = "Savings Achievement",
                    message = "You saved RM500 this month. Great job!",
                    type = "goal",
                    time = "Yesterday"
                )
            }
        }
        
        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

private val NotificationTabs = listOf("All", "Alerts", "Achievements", "AI")

@Composable
private fun NotificationCard(title: String, message: String, type: String, time: String) {
    val color = when(type) {
        "budget" -> Danger
        "goal" -> Success
        "ai" -> Secondary
        else -> Primary
    }
    
    val icon = when(type) {
        "budget" -> Icons.Default.Warning
        "goal" -> Icons.Default.CheckCircle
        "ai" -> Icons.Default.AutoAwesome
        else -> Icons.Default.Notifications
    }

    PremiumCard(elevation = 1.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(shape = CircleShape, color = color.copy(alpha = 0.1f), modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                    Text(time, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                }
                Text(message, style = MaterialTheme.typography.bodySmall, color = TextSecondary, lineHeight = 18.sp)
            }
        }
    }
}
