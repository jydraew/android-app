package com.example.myapplication.ui.settings

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.model.ActivityLevel
import com.example.myapplication.domain.model.Gender
import com.example.myapplication.domain.model.Goal
import com.example.myapplication.domain.model.UserProfile
import com.example.myapplication.domain.repository.UserRepository
import com.example.myapplication.domain.usecase.CalculateTdeeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val calculateTdeeUseCase: CalculateTdeeUseCase
) : ViewModel() {

    val userProfile = userRepository.getUserProfile().asLiveData()
    val saved = MutableLiveData(false)
    val tdee = MutableLiveData(0)

    init {
        viewModelScope.launch {
            val profile = userRepository.getUserProfile().first()
            if (profile != null) tdee.value = calculateTdeeUseCase(profile)
        }
    }

    fun saveProfile(
        gender: Gender, age: Int, heightCm: Float, weightKg: Float,
        activityLevel: ActivityLevel, goal: Goal
    ) {
        val profile = UserProfile(
            gender = gender, age = age, heightCm = heightCm,
            weightKg = weightKg, activityLevel = activityLevel, goal = goal
        )
        viewModelScope.launch {
            userRepository.saveUserProfile(profile)
            tdee.value = calculateTdeeUseCase(profile)
            saved.value = true
        }
    }
}

