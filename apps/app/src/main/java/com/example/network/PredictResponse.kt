package com.example.network

data class PredictResponse(
    val spending_class: String,
    val future_spending: Double,
    val persona: String,
    val persona_description: String,
    val advice: String,
    val risk: String,
    val health_score: Int
)