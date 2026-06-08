package com.example.myapplication.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.domain.model.ActivityLevel
import com.example.myapplication.domain.model.Gender
import com.example.myapplication.domain.model.Goal
import com.example.myapplication.domain.model.UserProfile

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val gender: String,
    val age: Int,
    val heightCm: Float,
    val weightKg: Float,
    val activityLevel: String,
    val goal: String
) {
    fun toDomain() = UserProfile(
        id = id,
        gender = Gender.valueOf(gender),
        age = age,
        heightCm = heightCm,
        weightKg = weightKg,
        activityLevel = ActivityLevel.valueOf(activityLevel),
        goal = Goal.valueOf(goal)
    )

    companion object {
        fun fromDomain(p: UserProfile) = UserProfileEntity(
            id = p.id,
            gender = p.gender.name,
            age = p.age,
            heightCm = p.heightCm,
            weightKg = p.weightKg,
            activityLevel = p.activityLevel.name,
            goal = p.goal.name
        )
    }
}

