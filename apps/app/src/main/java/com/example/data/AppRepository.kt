package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AppRepository(private val appDao: AppDao) {

    val allTransactions: Flow<List<TransactionEntity>> = appDao.getAllTransactions()
    val allBudgets: Flow<List<BudgetEntity>> = appDao.getAllBudgets()
    val allSavingsGoals: Flow<List<SavingsGoalEntity>> = appDao.getAllSavingsGoals()

    suspend fun insertTransaction(transaction: TransactionEntity) {
        appDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        appDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        appDao.deleteTransaction(transaction)
    }

    suspend fun insertBudget(budget: BudgetEntity) {
        appDao.insertBudget(budget)
    }

    suspend fun insertSavingsGoal(goal: SavingsGoalEntity) {
        appDao.insertSavingsGoal(goal)
    }

    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        appDao.deleteSavingsGoal(goal)
    }

    suspend fun resetDatabase() {
        appDao.clearAllTransactions()
        appDao.clearAllBudgets()
        appDao.clearAllSavingsGoals()
        preseedAllDefaultData()
    }

    suspend fun preseedIfNecessary() {
        val budgetsEmpty = allBudgets.first().isEmpty()
        val txEmpty = allTransactions.first().isEmpty()
        if (budgetsEmpty && txEmpty) {
            preseedAllDefaultData()
        }
    }

    private suspend fun preseedAllDefaultData() {
        for (budget in PreseedData.initialBudgets) {
            appDao.insertBudget(budget)
        }
        for (goal in PreseedData.initialGoals) {
            appDao.insertSavingsGoal(goal)
        }
        for (tx in PreseedData.initialTransactions) {
            appDao.insertTransaction(tx)
        }
    }
}
