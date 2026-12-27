package com.example.api

data class AIRequest(

    val pocket_money: Double,
    val wallet_balance: Double,

    val outing_today: Int,
    val exam_week: Int,

    val breakfast_cost: Double,
    val lunch_cost: Double,
    val dinner_cost: Double,
    val snack_cost: Double,

    val transport_cost: Double,
    val academic_cost: Double,
    val entertainment_cost: Double,
    val miscellaneous_cost: Double,

    val year: Int,
    val month: Int,
    val day: Int,
    val dayofweek: Int,

    val day_type: Int
)