package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.MealRecord
import com.example.myapplication.domain.repository.MealRepository
import javax.inject.Inject

class SaveMealUseCase @Inject constructor(
    private val mealRepository: MealRepository
) {
    suspend operator fun invoke(meal: MealRecord): Long = mealRepository.saveMeal(meal)
}

