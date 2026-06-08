package com.example.myapplication.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.model.MealRecord
import com.example.myapplication.domain.repository.MealRepository
import com.example.myapplication.domain.repository.UserRepository
import com.example.myapplication.domain.usecase.CalculateTdeeUseCase
import com.example.myapplication.domain.usecase.GetStreakUseCase
import com.example.myapplication.domain.usecase.GetTodayMealsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTodayMealsUseCase: GetTodayMealsUseCase,
    private val getStreakUseCase: GetStreakUseCase,
    private val userRepository: UserRepository,
    private val calculateTdeeUseCase: CalculateTdeeUseCase,
    private val mealRepository: MealRepository
) : ViewModel() {

    val todayMeals: LiveData<List<MealRecord>> = getTodayMealsUseCase().asLiveData()

    private val _streak = MutableLiveData(0)
    val streak: LiveData<Int> = _streak

    private val _goalCalories = MutableLiveData(2000)
    val goalCalories: LiveData<Int> = _goalCalories

    private val _consumedCalories = MutableLiveData(0)
    val consumedCalories: LiveData<Int> = _consumedCalories

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _streak.value = getStreakUseCase()
            val profile = userRepository.getUserProfile().first()
            _goalCalories.value = profile?.let { calculateTdeeUseCase(it) } ?: 2000
        }
    }

    fun updateConsumedCalories(meals: List<MealRecord>) {
        _consumedCalories.value = meals.sumOf { it.calories }
    }

    fun deleteMeal(meal: MealRecord) {
        viewModelScope.launch {
            mealRepository.deleteMeal(meal.id)
        }
    }
}

