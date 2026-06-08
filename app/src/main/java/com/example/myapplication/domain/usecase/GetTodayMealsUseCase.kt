package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.MealRecord
import com.example.myapplication.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTodayMealsUseCase @Inject constructor(
    private val mealRepository: MealRepository
) {
    operator fun invoke(): Flow<List<MealRecord>> = mealRepository.getTodayMeals()
}

