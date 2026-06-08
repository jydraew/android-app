package com.example.myapplication.domain.model

data class DailyCalorie(
    val date: String,
    val calories: Int,
    val goal: Int
)

data class WeeklyReport(
    val dailyCalories: List<DailyCalorie>,
    val avgCalories: Int,
    val avgCarbs: Float,
    val avgProtein: Float,
    val avgFat: Float,
    val goalCalories: Int,
    val achievementRate: Float,
    val topFoods: List<Pair<String, Int>>,
    val aiComment: String
)

