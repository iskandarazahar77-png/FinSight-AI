package com.example.v3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.ThumbUpOffAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppTopBar
import com.example.ui.components.SettingsRow
import com.example.ui.components.SettingsSection
import com.example.ui.theme.Danger
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Indigo900
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Radius
import com.example.ui.theme.Spacing
import com.example.ui.theme.Success
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.FinSightViewModel
import com.example.ui.viewmodel.Screen

@Composable
fun ProfileScreenV3(
    viewModel: FinSightViewModel,
    onLogout: () -> Unit,
    onMenuClick: () -> Unit = {}
) {
    val userName by viewModel.userName.collectAsState()
    val userEmail by viewModel.userEmail.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    val savingsGoals by viewModel.allSavingsGoals.collectAsState()
    val budgets by viewModel.allBudgets.collectAsState()
    val aiState by viewModel.aiState.collectAsState()
    val apiPrediction by viewModel.apiPrediction.collectAsState()
    val unreadCount by remember(viewModel.notifications) { mutableStateOf(viewModel.notifications.value.size) }

    val totalTransactions = transactions.size
    val totalSavingsGoals = savingsGoals.size
    val totalBudgets = budgets.size
    val healthScore = aiState.healthScore.coerceIn(0, 100)
    val persona = apiPrediction.persona.ifBlank { aiState.persona }.ifBlank { "Balanced Spender" }

    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Neutral950)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Spacing.screenHorizontal,
                end = Spacing.screenHorizontal,
                bottom = Spacing.bottomNavHeight + 40.dp
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                AppTopBar(
                    userName = userName,
                    notificationCount = unreadCount,
                    onMenuClick = onMenuClick,
                    onNotificationsClick = { viewModel.currentScreen.value = Screen.Notifications }
                )
            }

            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(360, easing = FastOutSlowInEasing), initialOffsetY = { it / 6 })
                ) {
                    PremiumProfileHeader(
                        userName = userName,
                        userEmail = userEmail,
                        healthScore = healthScore,
                        persona = persona
                    )
                }
            }

            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(400)) + slideInVertically(tween(360, easing = FastOutSlowInEasing), initialOffsetY = { it / 6 })
                ) {
                    StatisticsRow(
                        transactions = totalTransactions,
                        budgets = totalBudgets,
                        goals = totalSavingsGoals,
                        healthScore = healthScore
                    )
                }
            }

            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(360, easing = FastOutSlowInEasing), initialOffsetY = { it / 6 })
                ) {
                    SettingsSection(title = "FINANCE TOOLS") {
                        SettingsRow(
                            icon = Icons.Default.AccountBalanceWallet,
                            label = "Budget Planner",
                            onClick = { viewModel.currentScreen.value = Screen.BudgetPlanner }
                        )
                        SettingsRow(
                            icon = Icons.Default.Flag,
                            label = "Savings Goals",
                            onClick = { viewModel.currentScreen.value = Screen.Goals }
                        )
                        SettingsRow(
                            icon = Icons.Default.ReceiptLong,
                            label = "Financial Reports",
                            onClick = { viewModel.currentScreen.value = Screen.Reports }
                        )
                        SettingsRow(
                            icon = Icons.Default.HelpOutline,
                            label = "Help Center",
                            onClick = { viewModel.currentScreen.value = Screen.Help },
                            showDivider = false
                        )
                    }
                }
            }

            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(300)) + slideInVertically(tween(360, easing = FastOutSlowInEasing), initialOffsetY = { it / 6 })
                ) {
                    SettingsSection(title = "DANGER ZONE") {
                        SettingsRow(
                            icon = Icons.Default.Logout,
                            label = "Log Out",
                            isDestructive = true,
                            onClick = { showLogoutDialog = true },
                            showDivider = false,
                            showChevron = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumProfileHeader(
    userName: String,
    userEmail: String,
    healthScore: Int,
    persona: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radius.xl),
        colors = CardDefaults.cardColors(containerColor = Indigo900.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Neutral900,
                modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "👤", fontSize = 40.sp)
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = userName.ifBlank { "FinSight User" },
                    style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = userEmail.ifBlank { "user@email.com" },
                    style = Typography.bodyMedium.copy(color = Neutral400),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileBadge(icon = Icons.Default.Stars, label = "$healthScore Health", color = Success)
                ProfileBadge(icon = Icons.Default.Psychology, label = persona, color = Indigo500)
            }
        }
    }
}

@Composable
private fun ProfileBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(Radius.sm),
        color = color.copy(alpha = 0.15f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Text(
                text = label,
                style = Typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = color),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatisticsRow(
    transactions: Int,
    budgets: Int,
    goals: Int,
    healthScore: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatBox(modifier = Modifier.weight(1f), icon = Icons.Default.ReceiptLong, value = transactions.toString(), label = "Transactions")
        StatBox(modifier = Modifier.weight(1f), icon = Icons.Default.AccountBalanceWallet, value = budgets.toString(), label = "Budgets")
        StatBox(modifier = Modifier.weight(1f), icon = Icons.Default.Flag, value = goals.toString(), label = "Goals")
        StatBox(modifier = Modifier.weight(1f), icon = Icons.Default.Stars, value = healthScore.toString(), label = "Health")
    }
}

@Composable
private fun StatBox(modifier: Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.lg))
            .background(Neutral900)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Indigo500, modifier = Modifier.size(20.dp))
            Text(text = value, style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White))
            Text(text = label, style = Typography.labelSmall.copy(color = Neutral400))
        }
    }
}

@Composable
private fun LogoutConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(Radius.xl),
        containerColor = Neutral800,
        title = {
            Text(
                text = "Log Out",
                style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
            )
        },
        text = {
            Text(
                text = "Are you sure you want to securely log out of your FinSight AI account?",
                style = Typography.bodyMedium.copy(color = Neutral400)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Neutral400)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(Radius.md),
                colors = ButtonDefaults.buttonColors(containerColor = Danger)
            ) {
                Text(text = "Log Out", style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
        }
    )
}
