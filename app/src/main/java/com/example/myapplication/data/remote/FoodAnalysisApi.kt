package com.example.myapplication.data.remote

import com.example.myapplication.data.remote.dto.OpenAiRequest
import com.example.myapplication.data.remote.dto.OpenAiResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface FoodAnalysisApi {
    /**
     * OpenAI Chat Completions (Vision) 엔드포인트.
     * baseUrl: https://api.openai.com/v1/
     */
    @POST("chat/completions")
    suspend fun analyze(@Body request: OpenAiRequest): OpenAiResponse
}

