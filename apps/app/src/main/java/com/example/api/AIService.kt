package com.example.api

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface AIService {

    @POST("predict")
    fun predict(
        @Body request: AIRequest
    ): Call<AIResponse>

}