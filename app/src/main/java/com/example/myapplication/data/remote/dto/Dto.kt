package com.example.myapplication.data.remote.dto

import com.squareup.moshi.Json

// ===== OpenAI Chat Completions (Vision) 요청 =====
data class OpenAiRequest(
    val model: String = "gpt-5.4-mini",
    val messages: List<Message>,
    // GPT-5 계열은 max_completion_tokens 사용, temperature는 기본값만 허용되므로 보내지 않음
    @Json(name = "max_completion_tokens") val maxCompletionTokens: Int = 600
)

data class Message(
    val role: String = "user",
    val content: List<Content>
)

data class Content(
    val type: String,                                  // "text" 또는 "image_url"
    val text: String? = null,
    @Json(name = "image_url") val imageUrl: ImageUrl? = null
)

data class ImageUrl(
    val url: String,
    val detail: String = "high"
)

// ===== OpenAI 응답 =====
data class OpenAiResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: ResponseMessage
)

data class ResponseMessage(
    val role: String,
    val content: String
)

// ===== 앱 내부 모델 =====
data class Nutrients(
    val carbs: Float,
    val protein: Float,
    val fat: Float
)

data class AnalyzeResponse(
    val foodName: String,
    val confidence: Float,
    val calories: Int,
    val nutrients: Nutrients
)

