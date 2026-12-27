package com.example.v3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppTopBar
import com.example.ui.components.NotificationCard
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Radius
import com.example.ui.theme.Spacing
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.FinSightViewModel
import java.util.Locale

@Composable
fun NotificationsScreenV3(
    viewModel: FinSightViewModel,
    onMenuClick: () -> Unit = {}
) {
    val notifications by viewModel.notifications.collectAsState()
    val userName by viewModel.userName.collectAsState()

    var visible by remember { mutableStateOf(false) }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }
    
    // Track read state locally (using timestamp as unique ID since it's an in-memory ViewModel object)
    val readNotificationIds = remember { mutableStateListOf<Long>() }

    LaunchedEffect(Unit) {
        visible = true
    }

    val filters = listOf("All", "Alerts", "Goals", "AI Insights")
    
    val filteredNotifications = remember(notifications, selectedFilter) {
        when (selectedFilter) {
            "Alerts" -> notifications.filter { it.type.lowercase(Locale.getDefault()) in listOf("alert", "budget") }
            "Goals" -> notifications.filter { it.type.lowercase(Locale.getDefault()) == "goal" }
            "AI Insights" -> notifications.filter { it.type.lowercase(Locale.getDefault()) in listOf("recommendation", "mlp") }
            else -> notifications
        }
    }

    val unreadCount = notifications.count { !readNotificationIds.contains(it.timestamp) }

    Scaffold(
        containerColor = Neutral950
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = Spacing.screenHorizontal)
                .animateContentSize(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)),
            contentPadding = PaddingValues(bottom = Spacing.bottomNavHeight + 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                AppTopBar(
                    userName = userName,
                    notificationCount = unreadCount,
                    onMenuClick = onMenuClick,
                    onNotificationsClick = { }
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Notifications",
                        style = Typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                    )
                    Text(
                        text = "You have $unreadCount unread messages",
                        style = Typography.bodyMedium.copy(color = Neutral400)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    filters.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter, style = Typography.labelMedium.copy(fontWeight = FontWeight.Bold)) },
                            shape = RoundedCornerShape(Radius.lg),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilter == filter,
                                borderColor = Indigo500.copy(alpha = 0.3f),
                                selectedBorderColor = Indigo500
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Neutral900,
                                labelColor = Neutral400,
                                selectedContainerColor = Indigo500.copy(alpha = 0.15f),
                                selectedLabelColor = Indigo400
                            )
                        )
                    }
                }
            }

            if (filteredNotifications.isEmpty()) {
                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(320)) + slideInVertically(tween(380, easing = FastOutSlowInEasing), initialOffsetY = { it / 5 })
                    ) {
                        EmptyNotificationsState()
                    }
                }
            } else {
                itemsIndexed(
                    items = filteredNotifications,
                    key = { index, notification -> "${notification.timestamp}-${notification.type}-$index" }
                ) { index, notification ->
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(300 + index.coerceAtMost(4) * 40)) + slideInVertically(tween(360, easing = FastOutSlowInEasing), initialOffsetY = { it / 5 })
                    ) {
                        NotificationCard(
                            notification = notification,
                            isRead = readNotificationIds.contains(notification.timestamp),
                            onClick = {
                                if (!readNotificationIds.contains(notification.timestamp)) {
                                    readNotificationIds.add(notification.timestamp)
                                }
                            }
                        )
                    }
                }
            }

            if (notifications.isNotEmpty()) {
                item {
                    AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn(tween(460)) + slideInVertically(tween(460, easing = FastOutSlowInEasing), initialOffsetY = { it / 5 })
                    ) {
                        Button(
                            onClick = {
                                viewModel.clearNotifications()
                                readNotificationIds.clear()
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(Radius.lg),
                            colors = ButtonDefaults.buttonColors(containerColor = Danger.copy(alpha = 0.15f))
                        ) {
                            Text(
                                text = "Clear All Notifications",
                                style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Danger)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyNotificationsState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = Neutral800,
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.NotificationsNone, contentDescription = null, tint = Neutral400, modifier = Modifier.size(32.dp))
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "All caught up",
                style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
                textAlign = TextAlign.Center
            )
            Text(
                text = "When you get budget alerts, goal updates, or AI insights, they'll appear here.",
                style = Typography.bodyMedium.copy(color = Neutral400),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}
