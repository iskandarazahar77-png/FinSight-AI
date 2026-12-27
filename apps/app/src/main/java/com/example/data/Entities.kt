package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dateStr: String, // "YYYY-MM-DD" style
    val category: String, // "Food", "Transport", "Education", "Entertainment", "Shopping", "Bills", "Healthcare", "Others"
    val subCategory: String = "", // Used for Food ("Breakfast", "Lunch", "Dinner", "Snack") or general notes
    val amount: Double,
    val type: String, // "Expense" or "Income"
    val notes: String = ""
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val category: String, // e.g. "Food", "Transport", "Entertainment", "Education", "Others"
    val amountLimit: Double
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "Emergency Fund", "Vacation", "Laptop", "Car", "Education", "Custom Goal"
    val targetAmount: Double,
    val currentAmount: Double,
    val targetDateStr: String // "YYYY-MM-DD" format
)
