package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.repository.MealRepository
import com.example.myapplication.util.DateUtils
import javax.inject.Inject

class GetStreakUseCase @Inject constructor(
    private val mealRepository: MealRepository
) {
    suspend operator fun invoke(): Int {
        var streak = 0
        val now = System.currentTimeMillis()
        var currentDay = now

        repeat(365) {
            val start = DateUtils.getDayStart(currentDay)
            val end = DateUtils.getDayEnd(currentDay)
            val meals = mealRepository.getMealsByDateRange(start, end)
            if (meals.isEmpty()) return streak
            streak++
            currentDay -= (24L * 60 * 60 * 1000)
        }
        return streak
    }
}

