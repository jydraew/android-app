package com.example.myapplication.domain.repository

import com.example.myapplication.domain.model.MealRecord
import kotlinx.coroutines.flow.Flow

interface MealRepository {
    fun getTodayMeals(): Flow<List<MealRecord>>
    suspend fun getMealsByDateRange(startTime: Long, endTime: Long): List<MealRecord>
    suspend fun saveMeal(meal: MealRecord): Long
    suspend fun deleteMeal(id: Long)
}

