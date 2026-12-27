package com.example.v3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SavingsGoalEntity
import com.example.ui.components.AppTopBar
import com.example.ui.components.GoalCard
import com.example.ui.components.OverallSavingsCard
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral600
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Radius
import com.example.ui.theme.Spacing
import com.example.ui.theme.Success
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.FinSightViewModel
import java.util.Locale

// =============================================================================
// GoalsScreenV3 — M10 Dark Premium Redesign
//
// Preserves complete business logic, progress mapping, and filtering.
// Replaces light UI with M10 Dark Neutral950 layout and components.
// =============================================================================

private val GoalCategories = listOf(
    "Emergency Fund", "Vacation", "Laptop", "Car", "Education", "Custom Goal"
)

private enum class GoalFilter { Active, Completed }

private data class GoalsOverview(
    val totalSaved: Double,
    val totalTarget: Double,
    val activeCount: Int,
    val completedCount: Int,
    val overallProgress: Float
)

@Composable
fun GoalsScreenV3(
    viewModel: FinSightViewModel,
    onMenuClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    val goals by viewModel.allSavingsGoals.collectAsState()
    val aiState by viewModel.aiState.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var selectedFilter by remember { mutableStateOf(GoalFilter.Active) }
    var showAddSheet by remember { mutableStateOf(false) }
    var depositGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    // PRESERVED EXACTLY: Math logic
    val overview = remember(goals) { buildGoalsOverview(goals) }
    val filteredGoals = remember(goals, selectedFilter) {
        goals.filter { goal ->
            val completed = goal.currentAmount >= goal.targetAmount
            when (selectedFilter) {
                GoalFilter.Active -> !completed
                GoalFilter.Completed -> completed
            }
        }.sortedByDescending { goalProgress(it) }
    }

    val recommendation = remember(aiState) {
        aiState.personaAdvice.ifBlank { aiState.recommendations.firstOrNull().orEmpty() }
    }

    Scaffold(
        containerColor = Neutral950,
        floatingActionButton = {
            FloatingAddButton(onClick = { showAddSheet = true })
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.screenHorizontal),
                contentPadding = PaddingValues(bottom = Spacing.bottomNavHeight + 110.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Bar
                item {
                    AppTopBar(
                        userName = userName,
                        notificationCount = notifications.size,
                        onMenuClick = onMenuClick,
                        onNotificationsClick = onNotificationsClick
                    )
                }

                // Header Titles
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Savings Goals",
                            style = Typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Text(
                            text = "${overview.activeCount} active goal${if (overview.activeCount == 1) "" else "s"} in progress",
                            style = Typography.bodyMedium.copy(color = Neutral400)
                        )
                    }
                }

                // Empty State or Content
                if (goals.isEmpty()) {
                    item {
                        EmptyGoalsState(onAddClick = { showAddSheet = true })
                    }
                } else {
                    item {
                        OverallSavingsCard(
                            totalSaved = overview.totalSaved,
                            totalTarget = overview.totalTarget,
                            activeCount = overview.activeCount,
                            completedCount = overview.completedCount,
                            overallProgress = overview.overallProgress
                        )
                    }

                    item {
                        GoalFilterRow(
                            selectedFilter = selectedFilter,
                            onFilterSelected = { selectedFilter = it }
                        )
                    }

                    if (filteredGoals.isEmpty()) {
                        item {
                            EmptyFilterState(filter = selectedFilter)
                        }
                    } else {
                        itemsIndexed(filteredGoals, key = { _, g -> g.id }) { index, goal ->
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(250 + index * 50)) + slideInVertically(
                                    animationSpec = tween(360, easing = FastOutSlowInEasing),
                                    initialOffsetY = { it / 4 }
                                )
                            ) {
                                GoalCard(
                                    goal = goal,
                                    onDepositClick = { depositGoal = goal },
                                    onDeleteClick = { viewModel.deleteSavingsGoal(goal) }
                                )
                            }
                        }
                    }

                    item {
                        AIGoalRecommendation(
                            recommendation = recommendation,
                            healthScore = aiState.healthScore,
                            healthCategory = aiState.healthCategory,
                            persona = aiState.persona
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddGoalSheet(
            onDismiss = { showAddSheet = false },
            onSave = { title, category, target, current, date ->
                viewModel.addSavingsGoal(title, category, target, current, date)
                showAddSheet = false
            }
        )
    }

    depositGoal?.let { goal ->
        DepositGoalSheet(
            goal = goal,
            onDismiss = { depositGoal = null },
            onDeposit = { amount ->
                viewModel.depositToSavingsGoal(goal, amount)
                depositGoal = null
            }
        )
    }
}

@Composable
private fun EmptyGoalsState(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 40.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = Neutral800,
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = Neutral400,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "No savings goals yet",
                style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Set targets for emergencies or travel to stay motivated.",
                style = Typography.bodyMedium.copy(color = Neutral400),
                textAlign = TextAlign.Center
            )
        }
        Button(
            onClick = onAddClick,
            modifier = Modifier.padding(top = 16.dp).height(52.dp),
            shape = RoundedCornerShape(Radius.lg),
            colors = ButtonDefaults.buttonColors(containerColor = Indigo500)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("Create Your First Goal", style = Typography.labelLarge.copy(color = Color.White))
        }
    }
}

@Composable
private fun EmptyFilterState(filter: GoalFilter) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (filter == GoalFilter.Completed) Icons.Default.Savings else Icons.Default.Flag,
            contentDescription = null,
            tint = Neutral400,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = if (filter == GoalFilter.Completed) "No completed goals yet" else "No active goals",
            style = Typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White),
            textAlign = TextAlign.Center
        )
        Text(
            text = if (filter == GoalFilter.Completed) "Complete a goal to see it here." else "All your goals are completed!",
            style = Typography.bodyMedium.copy(color = Neutral400),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FloatingAddButton(onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "fabScale"
    )

    FloatingActionButton(
        onClick = onClick,
        modifier = Modifier.scale(scale),
        shape = RoundedCornerShape(20.dp),
        containerColor = Indigo500,
        contentColor = Color.White
    ) {
        Icon(Icons.Default.Add, contentDescription = "Add goal", modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun GoalFilterRow(
    selectedFilter: GoalFilter,
    onFilterSelected: (GoalFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GoalFilter.values().forEach { filter ->
            val selected = filter == selectedFilter
            FilterChip(
                selected = selected,
                onClick = { onFilterSelected(filter) },
                label = {
                    Text(
                        text = filter.name,
                        style = Typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) Color.White else Neutral400
                        )
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Neutral800,
                    selectedContainerColor = Indigo600,
                    labelColor = Neutral400,
                    selectedLabelColor = Color.White
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true, selected = selected,
                    borderColor = Color.Transparent, selectedBorderColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
private fun AIGoalRecommendation(recommendation: String, healthScore: Int, healthCategory: String, persona: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "AI Savings Coach",
            style = Typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = Neutral400),
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(Neutral800)
                .padding(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(Radius.md)).background(Indigo500.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.SmartToy, contentDescription = null, tint = Indigo400, modifier = Modifier.size(24.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = persona.ifBlank { "FinSight AI" },
                            style = Typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(Radius.sm)).background(Success.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${healthScore.coerceIn(0, 100)} · ${healthCategory.ifBlank { "Good" }}",
                                style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Success)
                            )
                        }
                    }
                    Text(
                        text = recommendation.ifBlank { "Keep contributing to your goals regularly." },
                        style = Typography.bodySmall.copy(color = Neutral400)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddGoalSheet(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Double, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(GoalCategories.first()) }
    var targetAmount by remember { mutableStateOf("") }
    var currentAmount by remember { mutableStateOf("") }
    var targetDate by remember { mutableStateOf("2026-12-31") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Neutral900,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 16.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(RoundedCornerShape(Radius.full))
                    .background(Neutral600)
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SheetHeader(title = "Add Savings Goal", onDismiss = onDismiss)

            PremiumOutlinedField(value = title, onValueChange = { title = it }, label = "Goal title")

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Category",
                    style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoalCategories.forEach { category ->
                        val selected = selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = category,
                                    style = Typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) Color.White else Neutral400
                                    )
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Neutral800,
                                selectedContainerColor = Indigo600,
                                labelColor = Neutral400,
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = selected,
                                borderColor = Color.Transparent, selectedBorderColor = Color.Transparent
                            )
                        )
                    }
                }
            }

            PremiumOutlinedField(value = targetAmount, onValueChange = { targetAmount = it }, label = "Target amount (RM)", keyboardType = KeyboardType.Decimal)
            PremiumOutlinedField(value = currentAmount, onValueChange = { currentAmount = it }, label = "Current saved (RM)", keyboardType = KeyboardType.Decimal)
            PremiumOutlinedField(value = targetDate, onValueChange = { targetDate = it }, label = "Target date (YYYY-MM-DD)")

            SaveGoalButton(
                enabled = title.isNotBlank() && targetAmount.toDoubleOrNull()?.let { it > 0.0 } == true,
                label = "Save Goal",
                onClick = {
                    val target = targetAmount.toDoubleOrNull() ?: return@SaveGoalButton
                    val current = currentAmount.toDoubleOrNull() ?: 0.0
                    onSave(title.trim(), selectedCategory, target, current, targetDate.trim())
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DepositGoalSheet(
    goal: SavingsGoalEntity,
    onDismiss: () -> Unit,
    onDeposit: (Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amount by remember { mutableStateOf("") }
    val remaining = (goal.targetAmount - goal.currentAmount).coerceAtLeast(0.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Neutral900,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 16.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(RoundedCornerShape(Radius.full))
                    .background(Neutral600)
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SheetHeader(title = "Deposit to Goal", onDismiss = onDismiss)

            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.lg)).background(Neutral800).padding(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = goal.title,
                        style = Typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                    )
                    Text(
                        text = "RM${formatMoney(goal.currentAmount)} saved · RM${formatMoney(remaining)} remaining",
                        style = Typography.labelSmall.copy(color = Neutral400)
                    )
                }
            }

            PremiumOutlinedField(
                value = amount,
                onValueChange = { amount = it },
                label = "Deposit amount (RM)",
                keyboardType = KeyboardType.Decimal
            )

            SaveGoalButton(
                enabled = amount.toDoubleOrNull()?.let { it > 0.0 } == true,
                label = "Add Deposit",
                onClick = {
                    val parsed = amount.toDoubleOrNull() ?: return@SaveGoalButton
                    onDeposit(parsed)
                }
            )
        }
    }
}

@Composable
private fun SheetHeader(title: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
        )
        IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = null, tint = Neutral400)
        }
    }
}

@Composable
private fun PremiumOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label, style = Typography.bodyMedium.copy(color = Neutral400)) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Indigo400,
            unfocusedBorderColor = Neutral800,
            focusedLabelColor = Indigo400,
            unfocusedLabelColor = Neutral400,
            cursorColor = Indigo400,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Neutral800,
            unfocusedContainerColor = Neutral800
        )
    )
}

@Composable
private fun SaveGoalButton(enabled: Boolean, label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(Radius.lg),
        colors = ButtonDefaults.buttonColors(
            containerColor = Indigo500,
            disabledContainerColor = Neutral800,
            disabledContentColor = Neutral600
        )
    ) {
        Text(
            text = label,
            style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
        )
    }
}

// =============================================================================
// Pure Logic Functions (PRESERVED EXACTLY)
// =============================================================================

private fun buildGoalsOverview(goals: List<SavingsGoalEntity>): GoalsOverview {
    val totalSaved = goals.sumOf { it.currentAmount }
    val totalTarget = goals.sumOf { it.targetAmount }
    val completedCount = goals.count { it.currentAmount >= it.targetAmount }
    val activeCount = goals.size - completedCount
    val overallProgress = if (totalTarget > 0.0) (totalSaved / totalTarget).toFloat() else 0f
    return GoalsOverview(totalSaved, totalTarget, activeCount, completedCount, overallProgress)
}

private fun goalProgress(goal: SavingsGoalEntity): Float {
    return if (goal.targetAmount > 0.0) (goal.currentAmount / goal.targetAmount).toFloat() else 0f
}

private fun formatMoney(amount: Double): String {
    return String.format(Locale.getDefault(), "%,.2f", amount)
}
