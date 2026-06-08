package com.example.myapplication.domain.usecase

import com.example.myapplication.data.remote.FoodAnalysisApi
import com.example.myapplication.data.remote.dto.AnalyzeResponse
import com.example.myapplication.data.remote.dto.Content
import com.example.myapplication.data.remote.dto.ImageUrl
import com.example.myapplication.data.remote.dto.Message
import com.example.myapplication.data.remote.dto.Nutrients
import com.example.myapplication.data.remote.dto.OpenAiRequest
import org.json.JSONObject
import javax.inject.Inject

class AnalyzeFoodUseCase @Inject constructor(
    private val api: FoodAnalysisApi
) {
    suspend operator fun invoke(imageBase64: String): AnalyzeResponse {
        val prompt = """
            너는 한국 음식 영양 분석 전문가야. 이 이미지에 보이는 음식을 식별하고 영양정보를 추정해.
            반드시 아래 JSON 형식 한 줄로만 답변하고, 설명/주석/코드블록은 절대 포함하지 마.
            {"foodName":"한국어 음식명","calories":정수,"carbs":실수,"protein":실수,"fat":실수,"confidence":0~1실수}

            규칙:
            - 100% 확신하지 못해도 가장 가능성이 높은 음식 이름을 추정해서 적어. confidence로 확신도를 표현해.
            - 여러 음식이 보이면 가장 큰/대표 음식 1개만 분석해.
            - 1인분 기준으로 calories(kcal 정수), carbs/protein/fat(g 실수)을 추정해.
            - foodName은 절대 "음식", "요리", "?" 같이 모호하게 쓰지 말고 구체적인 한국어 이름으로.
            - 진짜로 음식이 전혀 없는 사진(빈 접시, 풍경, 사람만 있음 등)일 때만 foodName을 "알 수 없음"으로 해.
        """.trimIndent()

        val request = OpenAiRequest(
            model = "gpt-5.4-mini",
            messages = listOf(
                Message(
                    role = "user",
                    content = listOf(
                        Content(type = "text", text = prompt),
                        Content(
                            type = "image_url",
                            imageUrl = ImageUrl(
                                url = "data:image/jpeg;base64,$imageBase64",
                                detail = "high"
                            )
                        )
                    )
                )
            )
        )

        val raw = api.analyze(request).choices.firstOrNull()?.message?.content
            ?: throw IllegalStateException("AI 응답이 비어있습니다")

        // GPT가 ```json ``` 코드블록으로 감싸는 경우 대비
        val json = raw.trim()
            .removePrefix("```json").removePrefix("```")
            .removeSuffix("```").trim()
            .let { it.substring(it.indexOf('{'), it.lastIndexOf('}') + 1) }

        val obj = JSONObject(json)
        return AnalyzeResponse(
            foodName = obj.optString("foodName", "알 수 없음"),
            confidence = obj.optDouble("confidence", 0.8).toFloat(),
            calories = obj.optInt("calories", 0),
            nutrients = Nutrients(
                carbs = obj.optDouble("carbs", 0.0).toFloat(),
                protein = obj.optDouble("protein", 0.0).toFloat(),
                fat = obj.optDouble("fat", 0.0).toFloat()
            )
        )
    }
}

