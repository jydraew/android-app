package com.example.myapplication.ui.result

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.model.MealRecord
import com.example.myapplication.domain.model.MealType
import com.example.myapplication.domain.usecase.SaveMealUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val saveMealUseCase: SaveMealUseCase
) : ViewModel() {

    val saved = MutableLiveData(false)
    val error = MutableLiveData<String?>()

    fun saveMeal(
        foodName: String,
        calories: Int,
        carbs: Float,
        protein: Float,
        fat: Float,
        mealType: MealType,
        imageUri: String?
    ) {
        viewModelScope.launch {
            try {
                val meal = MealRecord(
                    timestamp = System.currentTimeMillis(),
                    mealType = mealType,
                    foodName = foodName,
                    calories = calories,
                    carbs = carbs,
                    protein = protein,
                    fat = fat,
                    imageUri = imageUri
                )
                saveMealUseCase(meal)
                saved.value = true
            } catch (e: Exception) {
                error.value = e.message
            }
        }
    }
}

