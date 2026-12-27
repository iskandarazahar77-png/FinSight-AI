package com.aistudio.finsight

import com.example.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel

object GeminiService {

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun askGemini(prompt: String): String {
        return try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "No response"
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    suspend fun detectTransaction(message: String): String {
        return ""
    }
}
