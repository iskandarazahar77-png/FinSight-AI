package com.example.firebase

data class UserProfile(

    val pocketMoney: Double = 0.0,

    val dailySpending: Double = 0.0,

    val eatOutside: String = "",

    val entertainment: Double = 0.0,

    val transport: String = "",

    val savingRate: Int = 0,

    val completedOnboarding: Boolean = true
)