package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Radius
import com.example.ui.theme.Success
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.NotificationItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun NotificationCard(
    notification: NotificationItem,
    isRead: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = notificationSpec(notification.type)
    val cardBackground = if (isRead) Neutral900 else Neutral800
    val leftBorderColor = if (isRead) Neutral800 else spec.color

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(Radius.lg),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        border = BorderStroke(1.dp, if (isRead) Color.Transparent else leftBorderColor.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(Radius.md))
                    .background(if (isRead) Neutral800 else spec.color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = null,
                    tint = if (isRead) Neutral400 else spec.color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = notification.title,
                        style = Typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isRead) Neutral400 else Color.White
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!isRead) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp, start = 8.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Indigo500)
                        )
                    }
                }
                
                Text(
                    text = notification.message,
                    style = Typography.bodyMedium.copy(color = if (isRead) Neutral400 else Color.White.copy(alpha = 0.9f))
                )
                
                Text(
                    text = relativeTimestamp(notification.timestamp),
                    style = Typography.labelSmall.copy(color = Neutral400)
                )
            }
        }
    }
}

private data class NotificationSpec(
    val label: String,
    val icon: ImageVector,
    val color: Color
)

private fun notificationSpec(type: String): NotificationSpec {
    return when (type.lowercase(Locale.getDefault())) {
        "budget" -> NotificationSpec("Budget", Icons.Default.AccountBalanceWallet, Color(0xFFF59E08))
        "goal" -> NotificationSpec("Goal", Icons.Default.Flag, Success)
        "recommendation" -> NotificationSpec("AI Insights", Icons.Default.AutoAwesome, Teal400)
        "alert" -> NotificationSpec("Alert", Icons.Default.Warning, Danger)
        "mlp" -> NotificationSpec("AI Forecast", Icons.Default.Psychology, Indigo500)
        else -> NotificationSpec("System Update", Icons.Default.CheckCircle, Success)
    }
}

private fun relativeTimestamp(timestamp: Long): String {
    val diffMillis = abs(System.currentTimeMillis() - timestamp)
    val minute = 60_000L
    val hour = 60 * minute
    val day = 24 * hour

    return when {
        diffMillis < minute -> "Just now"
        diffMillis < hour -> "${diffMillis / minute} min ago"
        diffMillis < day -> "${diffMillis / hour} hours ago"
        diffMillis < 2 * day -> "Yesterday"
        diffMillis < 7 * day -> "${diffMillis / day} days ago"
        else -> SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}
