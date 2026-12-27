package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.ml.KMeansConfig
import com.example.ml.MLPConfig
import com.example.ml.RandomForestConfig
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import com.example.firebase.FirebaseAuthManager
import com.example.firebase.FirestoreManager
import com.example.network.RetrofitClient
import com.example.network.PredictRequest
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar

enum class Screen {
    Dashboard,
    Transactions,
    Analytics,
    AIHub,
    Profile,
    Notifications,
    Settings,
    Help,
    TestLocation,
    BudgetPlanner,
    Goals,
    Reports,
    AIChat
}

data class AIPerformanceState(
    val healthScore: Int = 80,
    val healthCategory: String = "Good",
    val persona: String = "Balanced Spender",
    val personaDesc: String = "",
    val personaRisk: String = "Low",
    val personaAdvice: String = "",
    val rfClass: String = "Moderate Spending",
    val rfConfidence: Int = 80,
    val rfExplanation: String = "",
    val mlpFutureSpending: Double = 120.0,
    val mlpForecastTrend: String = "Stable",
    val mlpPercentageChange: Int = 0,
    val recommendations: List<String> = emptyList()
)

data class NotificationItem(
    val title: String,
    val message: String,
    val type: String, // "budget", "alert", "goal", "mlp", "recommendation"
    val timestamp: Long = System.currentTimeMillis()
)

data class ApiPredictionState(

    val spendingClass: String = "",

    val futureSpending: Double = 0.0,

    val persona: String = "",

    val personaDescription: String = "",

    val risk: String = "",

    val advice: String = "",

    val healthScore: Int = 0,

    val error: String = ""

)
class FinSightViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository
    private val authManager = FirebaseAuthManager()
    private val firestoreManager = FirestoreManager()

    val allTransactions: StateFlow<List<TransactionEntity>>
    val allBudgets: StateFlow<List<BudgetEntity>>
    val allSavingsGoals: StateFlow<List<SavingsGoalEntity>>

    var currentScreen = MutableStateFlow(Screen.Dashboard)
    var isDarkMode = MutableStateFlow(false)
    var userEmail = MutableStateFlow("")
    var userName = MutableStateFlow("FinSight User")
    var pocketMoneyPref = MutableStateFlow(1500.0)
    
    val aiState = MutableStateFlow(AIPerformanceState())
    private val _apiPrediction = MutableStateFlow(ApiPredictionState())
    val apiPrediction = _apiPrediction.asStateFlow()
    val notifications = MutableStateFlow<List<NotificationItem>>(emptyList())

    init {
        FirebaseAuth.getInstance().currentUser?.let { user ->
            user.email?.let { userEmail.value = it }
            userName.value = user.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "FinSight User"
        }
        val database = AppDatabase.getDatabase(application)
        val dao = database.appDao()
        repository = AppRepository(dao)

        allTransactions = repository.allTransactions.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        allBudgets = repository.allBudgets.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        allSavingsGoals = repository.allSavingsGoals.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        viewModelScope.launch {
            repository.preseedIfNecessary()
            allTransactions.combine(allBudgets) { txs, bgts -> Pair(txs, bgts) }
                .collect { (txs, bgts) ->
                    Log.d("FLOW", "collect triggered: ${txs.size}")
                    Log.d("FLOW", "Transactions updated: ${txs.size}")
                    recomputeAISubsystem(txs, bgts)
                }
        }
    }

    fun addTransaction(name: String, amount: Double, category: String, subCategory: String, type: String, dateStr: String, notes: String) {
        viewModelScope.launch {
            val tx = TransactionEntity(
                name = name, amount = amount, category = category, subCategory = subCategory,
                type = type, dateStr = if (dateStr.isEmpty()) getCurrentDateString() else dateStr, notes = notes
            )
            repository.insertTransaction(tx)
            authManager.currentUserId()?.let { uid ->
                try {
                    delay(500)
                    runFastApiPrediction(allTransactions.value)
                    firestoreManager.saveTransaction(
                        uid,
                        mapOf(
                            "name" to name,
                            "amount" to amount,
                            "category" to category,
                            "subCategory" to subCategory,
                            "type" to type,
                            "date" to tx.dateStr
                        )
                    )
                } catch (e: Exception) {
                    Log.e("FIRESTORE", "Save transaction failed", e)
                }
            }
            checkBudgetAlerts(category, type, amount)
        }
    }

    private fun checkBudgetAlerts(category: String, type: String, amount: Double) {
        if (type != "Expense") return
        val spent = allTransactions.value.filter { it.category == category && it.type == "Expense" }.sumOf { it.amount } + amount
        val limit = allBudgets.value.find { it.category == category }?.amountLimit ?: 0.0
        if (limit > 0 && spent > limit) {
            sendNotification("Budget Alert", "You've exceeded your $category budget limit!", "budget")
        }
    }

    fun deleteTransaction(tx: TransactionEntity) = viewModelScope.launch { repository.deleteTransaction(tx) }
    fun updateBudget(category: String, amount: Double) = viewModelScope.launch { repository.insertBudget(BudgetEntity(category, amount)) }
    
    fun addSavingsGoal(title: String, category: String, target: Double, current: Double, date: String) = viewModelScope.launch {
        repository.insertSavingsGoal(
            SavingsGoalEntity(
                title = title,
                category = category,
                targetAmount = target,
                currentAmount = current,
                targetDateStr = if (date.isEmpty()) "2026-12-31" else date
            )
        )
    }

    fun depositToSavingsGoal(goal: SavingsGoalEntity, amount: Double) = viewModelScope.launch {
        val updated = goal.copy(currentAmount = goal.currentAmount + amount)
        repository.insertSavingsGoal(updated)
        if (updated.currentAmount >= updated.targetAmount) sendNotification("Goal Hit! 🎉", "Target reached for ${goal.title}", "goal")
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) = viewModelScope.launch { repository.deleteSavingsGoal(goal) }
    fun resetAllDataByFYPDemo() = viewModelScope.launch { repository.resetDatabase(); notifications.value = emptyList() }
    
    private fun sendNotification(title: String, message: String, type: String) {
        val newList = ArrayList(notifications.value)
        newList.add(0, NotificationItem(title, message, type))
        notifications.value = newList
    }

    fun clearNotifications() { notifications.value = emptyList() }

    private fun recomputeAISubsystem(transactions: List<TransactionEntity>, budgets: List<BudgetEntity>) {
        if (transactions.isEmpty()) return
        val expenses = transactions.filter { it.type == "Expense" }
        val incomeTotal = transactions.filter { it.type == "Income" }.sumOf { it.amount }
        val expensesTotal = expenses.sumOf { it.amount }
        
        val kmeansFeatures = doubleArrayOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, expensesTotal)
        val clusterId = KMeansConfig.predict(kmeansFeatures)
        val persona = when (clusterId) { 0 -> "Budget Saver"; 1 -> "Balanced Spender"; else -> "Lifestyle Spender" }
        
        val predicted = MLPConfig.predict(1500.0, incomeTotal - expensesTotal, false, false, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
        
        aiState.value = AIPerformanceState(
            healthScore = 85, healthCategory = "Good", persona = persona, mlpFutureSpending = predicted,
            mlpForecastTrend = "Stable", recommendations = listOf("Maintain your current savings rate.")
        )
    }

    private fun runFastApiPrediction(transactions: List<TransactionEntity>) {

    Log.d("FASTAPI", "runFastApiPrediction()")

    viewModelScope.launch {

        try {

            val uid = authManager.currentUserId()

            if (uid == null) {
                Log.e("FASTAPI", "User not logged in")
                return@launch
            }

            val response = RetrofitClient.api.predict(
                PredictRequest(uid)
            )

        _apiPrediction.value = ApiPredictionState(

    spendingClass = response.spending_class,

    futureSpending = response.future_spending,

    persona = response.persona,

    personaDescription = response.persona_description,

    advice = response.advice,

    risk = response.risk,

    healthScore = response.health_score
)

            Log.d("FASTAPI", "Prediction Success")

        } catch (e: Exception) {

            Log.e("FASTAPI", "Prediction Failed", e)

        }
    }
}

    fun refreshUserProfile() {
        FirebaseAuth.getInstance().currentUser?.let { user ->
            user.email?.let { userEmail.value = it }
            userName.value = user.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "FinSight User"
        }
    }

    private fun getCurrentDateString() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}
