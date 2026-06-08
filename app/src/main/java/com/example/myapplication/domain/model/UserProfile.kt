package com.example.myapplication.domain.model

data class UserProfile(
    val id: Int = 1,
    val gender: Gender,
    val age: Int,
    val heightCm: Float,
    val weightKg: Float,
    val activityLevel: ActivityLevel,
    val goal: Goal
)

