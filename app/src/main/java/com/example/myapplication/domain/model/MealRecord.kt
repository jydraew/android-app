package com.example.myapplication.domain.model

data class MealRecord(
    val id: Long = 0,
    val timestamp: Long,
    val mealType: MealType,
    val foodName: String,
    val calories: Int,
    val carbs: Float,
    val protein: Float,
    val fat: Float,
    val imageUri: String? = null
)

