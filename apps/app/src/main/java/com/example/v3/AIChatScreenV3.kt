package com.example.v3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BudgetEntity
import com.example.data.SavingsGoalEntity
import com.example.data.TransactionEntity
import com.example.ui.components.ChatBubble
import com.example.ui.components.TypingIndicator
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.Indigo400
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Indigo800
import com.example.ui.theme.Neutral400
import com.example.ui.theme.Neutral700
import com.example.ui.theme.Neutral800
import com.example.ui.theme.Neutral900
import com.example.ui.theme.Neutral950
import com.example.ui.theme.Radius
import com.example.ui.theme.Spacing
import com.example.ui.theme.Teal400
import com.example.ui.theme.Typography
import com.example.ui.viewmodel.AIPerformanceState
import com.example.ui.viewmodel.ApiPredictionState
import com.example.ui.viewmodel.FinSightViewModel
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Method
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.intrinsics.COROUTINE_SUSPENDED
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

// =============================================================================
// Constants & Pure Logic
// =============================================================================

private const val GeminiTimeoutMs = 30_000L

private val SuggestedQuestions = listOf(
    "Explain my Financial Health Score",
    "Analyse my spending",
    "Give me saving tips",
    "How can I improve my Financial Persona?",
    "Create a monthly budget"
)

private const val FinSightSystemInstruction = """
You are FinSight AI.
You are a Malaysian personal financial assistant.
Help users:
- understand spending
- improve financial health
- explain financial persona
- create budgets
- save money
- reach savings goals
Do not answer unrelated questions.
Politely redirect users back to personal finance.
"""

private const val TransactionDetectionInstruction = """
You detect Malaysian personal finance transactions from one user message.
Return ONLY valid JSON. Do not include markdown, explanations, comments, or extra text.
If the message contains an expense or income transaction, return:
{
  "intent":"add_transaction",
  "name":"merchant or income source",
  "amount":0,
  "category":"Food",
  "type":"Expense",
  "notes":""
}
Rules:
- intent must be "add_transaction" only for detected transactions.
- type must be "Expense" or "Income".
- amount must be a number without RM.
- category for income should be "Income".
- category for expense should be one of Food, Transport, Shopping, Entertainment, Education, Healthcare, Bills, Groceries, Others.
- notes can be empty.
- If no transaction is detected, return {"intent":"none"}.
"""

// =============================================================================
// Main UI Entry Point
// =============================================================================

@Composable
fun AIChatScreenV3(
    viewModel: FinSightViewModel,
    onBack: () -> Unit
) {
    val chatViewModel: AIChatScreenV3ViewModel = viewModel()
    val uiState by chatViewModel.uiState.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    val budgets by viewModel.allBudgets.collectAsState()
    val savingsGoals by viewModel.allSavingsGoals.collectAsState()
    val aiState by viewModel.aiState.collectAsState()
    val apiPrediction by viewModel.apiPrediction.collectAsState()
    val userName by viewModel.userName.collectAsState()

    val financialContext = remember(userName, transactions, budgets, savingsGoals, aiState, apiPrediction) {
        buildFinancialContext(userName, transactions, budgets, savingsGoals, aiState, apiPrediction)
    }

    uiState.pendingTransaction?.let { transaction ->
        TransactionDetectedDialog(
            transaction = transaction,
            onCancel = chatViewModel::dismissDetectedTransaction,
            onAddTransaction = {
                viewModel.addTransaction(transaction.name, transaction.amount, transaction.category, "", transaction.type, "", transaction.notes)
                chatViewModel.dismissDetectedTransaction()
            }
        )
    }

    Scaffold(
        containerColor = Neutral950,
        bottomBar = {
            ChatInputPanel(
                draft = uiState.draft,
                isLoading = uiState.isLoading,
                onDraftChange = chatViewModel::onDraftChange,
                onSend = { text -> chatViewModel.sendMessage(text, financialContext) }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = Spacing.screenHorizontal)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(Modifier.height(8.dp))
                ChatHeader(onBack = onBack)
                Spacer(Modifier.height(16.dp))
                ConversationPanel(
                    messages = uiState.messages,
                    isLoading = uiState.isLoading,
                    onSuggestionClick = { question -> chatViewModel.sendMessage(question, financialContext) }
                )
            }
        }
    }
}

// =============================================================================
// UI Components
// =============================================================================

@Composable
private fun ChatHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Indigo500.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Indigo400, modifier = Modifier.size(24.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "AI Financial Assistant",
                    style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Teal400))
                    Text(
                        text = "Powered by Gemini AI",
                        style = Typography.labelSmall.copy(color = Teal400)
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationPanel(
    messages: List<ChatMessageUi>,
    isLoading: Boolean,
    onSuggestionClick: (String) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isLoading) {
        val lastIndex = messages.size + if (isLoading) 1 else 0
        if (lastIndex > 0) {
            listState.animateScrollToItem(lastIndex - 1)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (messages.isEmpty()) {
            item {
                EmptyConversationCard(onSuggestionClick = onSuggestionClick)
            }
        }

        items(items = messages, key = { it.id }) { message ->
            ChatBubble(
                isUser = message.sender == MessageSender.User,
                message = message.text,
                timestamp = message.timestamp
            )
        }

        if (isLoading) {
            item(key = "typing") {
                TypingIndicator()
            }
        }
    }
}

@Composable
private fun EmptyConversationCard(onSuggestionClick: (String) -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Radius.lg)).background(Neutral800).padding(20.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(Radius.md)).background(Indigo500.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = Indigo400, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ask about your money",
                    style = Typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
                Text(
                    text = "Get guidance on spending, budgets, savings goals, financial health, and your persona.",
                    style = Typography.bodySmall.copy(color = Neutral400)
                )
                Spacer(Modifier.height(8.dp))
                SuggestionChips(onSuggestionClick = onSuggestionClick)
            }
        }
    }
}

@Composable
private fun ChatInputPanel(
    draft: String,
    isLoading: Boolean,
    onDraftChange: (String) -> Unit,
    onSend: (String) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth().background(Neutral950).imePadding().navigationBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = Spacing.screenHorizontal, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SuggestionChips(enabled = !isLoading, onSuggestionClick = onSend)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    modifier = Modifier.weight(1f).heightIn(min = 54.dp, max = 120.dp).clip(RoundedCornerShape(Radius.xl)).background(Neutral900).padding(horizontal = 4.dp)
                ) {
                    TextField(
                        value = draft,
                        onValueChange = onDraftChange,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        placeholder = { Text("Ask FinSight AI...", color = Neutral400, style = Typography.bodyMedium) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (!isLoading && draft.isNotBlank()) onSend(draft)
                            }
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            cursorColor = Indigo400,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }

                val scale by animateFloatAsState(
                    targetValue = if (draft.isNotBlank() || isLoading) 1f else 0.94f,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    label = "sendButtonScale"
                )

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(if (draft.isNotBlank() || isLoading) Indigo500 else Neutral800)
                        .clickable(enabled = draft.isNotBlank() && !isLoading) { onSend(draft) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = if (draft.isNotBlank()) Color.White else Neutral400, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionChips(enabled: Boolean = true, onSuggestionClick: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SuggestedQuestions.forEach { question ->
            FilterChip(
                selected = false,
                enabled = enabled,
                onClick = { onSuggestionClick(question) },
                label = { Text(question, style = Typography.labelMedium.copy(fontWeight = FontWeight.Bold)) },
                shape = RoundedCornerShape(Radius.lg),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = enabled, selected = false, borderColor = Indigo500.copy(alpha = 0.3f)
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Neutral900,
                    labelColor = Indigo400,
                    disabledContainerColor = Neutral900.copy(alpha = 0.5f),
                    disabledLabelColor = Neutral400
                )
            )
        }
    }
}

@Composable
private fun TransactionDetectedDialog(
    transaction: DetectedTransaction,
    onCancel: () -> Unit,
    onAddTransaction: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        shape = RoundedCornerShape(Radius.xl),
        containerColor = Neutral800,
        title = {
            Text(
                text = "Transaction Detected",
                style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color.White)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TransactionDialogRow(label = "Name", value = transaction.name)
                TransactionDialogRow(label = "Amount", value = "RM${formatMoney(transaction.amount)}")
                TransactionDialogRow(label = "Category", value = transaction.category)
                TransactionDialogRow(label = "Type", value = transaction.type)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(text = "Cancel", style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Neutral400)
            }
        },
        confirmButton = {
            Button(
                onClick = onAddTransaction,
                shape = RoundedCornerShape(Radius.md),
                colors = ButtonDefaults.buttonColors(containerColor = Indigo500)
            ) {
                Text(text = "Add Transaction", style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            }
        }
    )
}

@Composable
private fun TransactionDialogRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, style = Typography.bodyMedium, color = Neutral400)
        Text(text = value, style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// =============================================================================
// ViewModel & State
// =============================================================================

internal class AIChatScreenV3ViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AIChatUiState())
    val uiState: StateFlow<AIChatUiState> = _uiState.asStateFlow()

    private var nextMessageId = 0L

    fun onDraftChange(value: String) {
        _uiState.update { state -> state.copy(draft = value) }
    }

    fun sendMessage(rawMessage: String, financialContext: FinancialChatContext) {
        val message = rawMessage.trim()
        val currentState = _uiState.value

        if (message.isBlank() || currentState.isLoading) return

        val userMessage = ChatMessageUi(id = nextMessageId++, text = message, sender = MessageSender.User, timestamp = currentTimeLabel())

        _uiState.update { state -> state.copy(draft = "", isLoading = true, messages = state.messages + userMessage) }

        viewModelScope.launch {
            val detectedTransaction = runCatching {
                withTimeout(GeminiTimeoutMs) { GeminiServiceBridge.askGemini(prompt = buildTransactionDetectionPrompt(message)) }
            }.getOrNull()?.let(::parseDetectedTransactionJson)

            if (detectedTransaction != null) {
                _uiState.update { state -> state.copy(isLoading = false, pendingTransaction = detectedTransaction) }
                return@launch
            }

            val responseText = runCatching {
                withTimeout(GeminiTimeoutMs) { GeminiServiceBridge.askGemini(prompt = buildGeminiPrompt(message, financialContext)) }
            }.fold(
                onSuccess = { response -> response.trim().ifBlank { "I could not get a useful response from Gemini. Please try asking again with a little more detail." } },
                onFailure = ::friendlyErrorMessage
            )

            _uiState.update { state -> state.copy(isLoading = false, messages = state.messages + ChatMessageUi(id = nextMessageId++, text = responseText, sender = MessageSender.Gemini, timestamp = currentTimeLabel())) }
        }
    }

    fun dismissDetectedTransaction() {
        _uiState.update { state -> state.copy(pendingTransaction = null) }
    }
}

// =============================================================================
// Gemini Service Bridge (Preserved Exact Logic)
// =============================================================================

private object GeminiServiceBridge {
    private const val GeminiServiceClassName = "com.aistudio.finsight.GeminiService"

    suspend fun askGemini(prompt: String): String = withContext(Dispatchers.IO) {
        val serviceClass = Class.forName(GeminiServiceClassName)
        val serviceInstance = requireNotNull(serviceClass.getField("INSTANCE").get(null)) { "GeminiService object instance was not found." }
        val directMethod = serviceClass.methods.firstOrNull { it.name == "askGemini" && it.parameterTypes.size == 1 && it.parameterTypes[0] == String::class.java }

        if (directMethod != null) {
            directMethod.invoke(serviceInstance, prompt)?.toString().orEmpty()
        } else {
            val suspendMethod = serviceClass.methods.firstOrNull { it.name == "askGemini" && it.parameterTypes.size == 2 && it.parameterTypes[0] == String::class.java } ?: error("GeminiService.askGemini(prompt) was not found.")
            invokeSuspendAskGemini(suspendMethod, serviceInstance, prompt)
        }
    }

    private suspend fun invokeSuspendAskGemini(method: Method, serviceInstance: Any, prompt: String): String = suspendCancellableCoroutine { continuation ->
        val bridgeContinuation = object : Continuation<String> {
            override val context: CoroutineContext = continuation.context
            override fun resumeWith(result: Result<String>) {
                if (continuation.isActive) continuation.resumeWith(result)
            }
        }
        try {
            val immediateResult = method.invoke(serviceInstance, prompt, bridgeContinuation)
            if (immediateResult !== COROUTINE_SUSPENDED && continuation.isActive) {
                continuation.resumeWith(Result.success(immediateResult?.toString().orEmpty()))
            }
        } catch (exception: InvocationTargetException) {
            val cause = exception.targetException ?: exception
            if (continuation.isActive) continuation.resumeWith(Result.failure(cause))
        } catch (exception: Throwable) {
            if (continuation.isActive) continuation.resumeWith(Result.failure(exception))
        }
    }
}

// =============================================================================
// Helper Models & Functions (Preserved Exact Logic)
// =============================================================================

internal sealed interface FutureAiAction {
    data class AddTransactionDraft(val merchant: String, val amount: Double, val category: String) : FutureAiAction
    data class AddSavingsGoalDraft(val title: String, val targetAmount: Double) : FutureAiAction
    data class UpdateBudgetDraft(val category: String, val amount: Double) : FutureAiAction
}

internal data class FinancialChatContext(
    val userName: String,
    val income: Double,
    val expense: Double,
    val balance: Double,
    val topCategory: String,
    val topCategoryAmount: Double,
    val activeBudgetCount: Int,
    val activeGoalCount: Int,
    val healthScore: Int,
    val healthCategory: String,
    val persona: String,
    val recommendations: List<String>
)

internal data class AIChatUiState(
    val messages: List<ChatMessageUi> = emptyList(),
    val draft: String = "",
    val isLoading: Boolean = false,
    val pendingTransaction: DetectedTransaction? = null,
    val pendingAction: FutureAiAction? = null
)

internal data class ChatMessageUi(val id: Long, val text: String, val sender: MessageSender, val timestamp: String)

internal enum class MessageSender { User, Gemini }

internal data class DetectedTransaction(val name: String, val amount: Double, val category: String, val type: String, val notes: String)

private fun buildFinancialContext(
    userName: String, transactions: List<TransactionEntity>, budgets: List<BudgetEntity>, savingsGoals: List<SavingsGoalEntity>, aiState: AIPerformanceState, apiPrediction: ApiPredictionState
): FinancialChatContext {
    val income = transactions.filter { it.type == "Income" }.sumOf { it.amount }
    val expenses = transactions.filter { it.type == "Expense" }
    val expense = expenses.sumOf { it.amount }
    val topCategory = expenses.groupBy { it.category.ifBlank { "Others" } }.mapValues { (_, grouped) -> grouped.sumOf { it.amount } }.maxByOrNull { it.value }

    val recommendations = buildList {
        addAll(aiState.recommendations.filter { it.isNotBlank() })
        if (aiState.personaAdvice.isNotBlank()) add(aiState.personaAdvice)
        if (apiPrediction.advice.isNotBlank()) add(apiPrediction.advice)
    }.distinct().take(4)

    return FinancialChatContext(
        userName = userName.ifBlank { "FinSight User" },
        income = income, expense = expense, balance = income - expense,
        topCategory = topCategory?.key ?: "No spending category yet", topCategoryAmount = topCategory?.value ?: 0.0,
        activeBudgetCount = budgets.size, activeGoalCount = savingsGoals.count { it.currentAmount < it.targetAmount },
        healthScore = aiState.healthScore.coerceIn(0, 100), healthCategory = aiState.healthCategory.ifBlank { "Good" },
        persona = apiPrediction.persona.ifBlank { aiState.persona }.ifBlank { "Balanced Spender" },
        recommendations = recommendations
    )
}

private fun buildGeminiPrompt(userMessage: String, context: FinancialChatContext): String {
    return """
        $FinSightSystemInstruction
        Current user financial context:
        - Name: ${context.userName}
        - Total income: RM ${formatMoney(context.income)}
        - Total expenses: RM ${formatMoney(context.expense)}
        - Available balance: RM ${formatMoney(context.balance)}
        - Top spending category: ${context.topCategory} (RM ${formatMoney(context.topCategoryAmount)})
        - Active budgets: ${context.activeBudgetCount}
        - Active savings goals: ${context.activeGoalCount}
        - Financial Health Score: ${context.healthScore}/100 (${context.healthCategory})
        - Financial Persona: ${context.persona}
        - Existing app recommendations: ${context.recommendations.joinToString(separator = " | ").ifBlank { "None yet" }}
        Future action support:
        - The app may later support Add Transaction, Add Savings Goal, and Update Budget actions.
        - For now, give advice only. Do not claim an action has been completed.
        User question:
        $userMessage
    """.trimIndent()
}

private fun friendlyErrorMessage(throwable: Throwable): String {
    return when (throwable) {
        is TimeoutCancellationException -> "Gemini took too long to respond. Please try again in a moment."
        is ClassNotFoundException -> "The existing GeminiService is not available to this screen yet. Please check that GeminiService is included in the app source set."
        else -> {
            val message = throwable.cause?.message ?: throwable.message
            if (message.isNullOrBlank()) "Something went wrong while contacting Gemini. Please try again." else "Gemini request failed: $message"
        }
    }
}

private fun currentTimeLabel(): String = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

private fun formatMoney(amount: Double): String = String.format(Locale.getDefault(), "%,.2f", amount)

private fun buildTransactionDetectionPrompt(userMessage: String): String = "$TransactionDetectionInstruction\n\nUser message:\n$userMessage"

private fun parseDetectedTransactionJson(rawResponse: String): DetectedTransaction? {
    return runCatching {
        val json = JSONObject(rawResponse.trim())
        if (json.optString("intent") != "add_transaction") return null
        val name = json.optString("name").trim()
        val amount = json.optDouble("amount", Double.NaN)
        val category = json.optString("category").trim()
        val type = json.optString("type").trim()
        val notes = json.optString("notes").trim()
        if (name.isBlank() || amount.isNaN() || amount <= 0.0 || (type != "Expense" && type != "Income")) return null
        DetectedTransaction(name, amount, category.ifBlank { if (type == "Income") "Income" else "Others" }, type, notes)
    }.getOrNull()
}
