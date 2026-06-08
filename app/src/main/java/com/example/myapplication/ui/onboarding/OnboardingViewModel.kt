package com.example.myapplication.ui.onboarding

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.model.ActivityLevel
import com.example.myapplication.domain.model.Gender
import com.example.myapplication.domain.model.Goal
import com.example.myapplication.domain.model.UserProfile
import com.example.myapplication.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    val currentStep = MutableLiveData(0)
    val selectedGender = MutableLiveData<Gender>()
    val age = MutableLiveData<Int>()
    val heightCm = MutableLiveData<Float>()
    val weightKg = MutableLiveData<Float>()
    val selectedActivity = MutableLiveData<ActivityLevel>()
    val selectedGoal = MutableLiveData<Goal>()
    val saved = MutableLiveData(false)

    fun nextStep() {
        currentStep.value = (currentStep.value ?: 0) + 1
    }

    fun prevStep() {
        val cur = currentStep.value ?: 0
        if (cur > 0) currentStep.value = cur - 1
    }

    fun saveProfile() {
        val profile = UserProfile(
            gender = selectedGender.value ?: Gender.MALE,
            age = age.value ?: 25,
            heightCm = heightCm.value ?: 170f,
            weightKg = weightKg.value ?: 65f,
            activityLevel = selectedActivity.value ?: ActivityLevel.MEDIUM,
            goal = selectedGoal.value ?: Goal.MAINTAIN
        )
        viewModelScope.launch {
            userRepository.saveUserProfile(profile)
            userRepository.setOnboardingComplete(true)
            saved.value = true
        }
    }
}

