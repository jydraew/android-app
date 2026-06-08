package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.DailyCalorie
import com.example.myapplication.domain.model.WeeklyReport
import com.example.myapplication.domain.repository.MealRepository
import com.example.myapplication.domain.repository.UserRepository
import com.example.myapplication.util.DateUtils
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetWeeklyReportUseCase @Inject constructor(
    private val mealRepository: MealRepository,
    private val userRepository: UserRepository,
    private val calculateTdeeUseCase: CalculateTdeeUseCase
) {
    suspend operator fun invoke(): WeeklyReport {
        val profile = userRepository.getUserProfile().first()
        val goalCalories = profile?.let { calculateTdeeUseCase(it) } ?: 2000

        val now = System.currentTimeMillis()
        val sevenDaysAgo = now - (7L * 24 * 60 * 60 * 1000)
        val meals = mealRepository.getMealsByDateRange(sevenDaysAgo, now)

        val grouped = meals.groupBy { DateUtils.toDateString(it.timestamp) }
        val dailyCalories = (6 downTo 0).map { i ->
            val dayMs = now - (i.toLong() * 24 * 60 * 60 * 1000)
            val dateStr = DateUtils.toDateString(dayMs)
            DailyCalorie(dateStr, grouped[dateStr]?.sumOf { it.calories } ?: 0, goalCalories)
        }

        val avgCalories = if (dailyCalories.isNotEmpty())
            dailyCalories.sumOf { it.calories } / dailyCalories.size else 0
        val avgCarbs = if (meals.isNotEmpty()) meals.sumOf { it.carbs.toDouble() }.toFloat() / 7 else 0f
        val avgProtein = if (meals.isNotEmpty()) meals.sumOf { it.protein.toDouble() }.toFloat() / 7 else 0f
        val avgFat = if (meals.isNotEmpty()) meals.sumOf { it.fat.toDouble() }.toFloat() / 7 else 0f
        val achievementRate = if (goalCalories > 0) avgCalories.toFloat() / goalCalories * 100 else 0f

        val topFoods = meals.groupBy { it.foodName }
            .mapValues { it.value.size }
            .entries.sortedByDescending { it.value }
            .take(3)
            .map { it.key to it.value }

        return WeeklyReport(
            dailyCalories = dailyCalories,
            avgCalories = avgCalories,
            avgCarbs = avgCarbs,
            avgProtein = avgProtein,
            avgFat = avgFat,
            goalCalories = goalCalories,
            achievementRate = achievementRate,
            topFoods = topFoods,
            aiComment = generateComment(achievementRate, avgCalories, goalCalories)
        )
    }

    private fun generateComment(rate: Float, avg: Int, goal: Int): String = when {
        avg == 0 -> "이번 주 식사 기록이 없어요. 오늘부터 시작해 보세요! 💪"
        rate < 70 -> "이번 주는 목표 칼로리보다 부족하게 드셨어요. 균형 잡힌 식단을 유지해 주세요! 🥗"
        rate in 70f..110f -> "훌륭해요! 🎉 이번 주 식단이 목표에 딱 맞았습니다. 이 페이스를 유지하세요!"
        else -> "이번 주는 목표를 초과했어요. 다음 주에는 채소와 단백질 위주로 조절해 보세요. 🥦"
    }
}

