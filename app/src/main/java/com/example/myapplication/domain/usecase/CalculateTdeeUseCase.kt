package com.example.myapplication.domain.usecase

import com.example.myapplication.domain.model.Gender
import com.example.myapplication.domain.model.UserProfile
import javax.inject.Inject

class CalculateTdeeUseCase @Inject constructor() {
    operator fun invoke(profile: UserProfile): Int {
        val bmr = if (profile.gender == Gender.MALE) {
            10.0 * profile.weightKg + 6.25 * profile.heightCm - 5.0 * profile.age + 5
        } else {
            10.0 * profile.weightKg + 6.25 * profile.heightCm - 5.0 * profile.age - 161
        }
        val tdee = bmr * profile.activityLevel.factor
        return (tdee + profile.goal.adjustment).toInt()
    }
}

