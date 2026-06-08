package com.example.myapplication.util

import android.content.Context
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.myapplication.domain.model.MealType

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun Fragment.toast(message: String) {
    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
}

fun MealType.toKorean(): String = when (this) {
    MealType.BREAKFAST -> "아침"
    MealType.LUNCH -> "점심"
    MealType.DINNER -> "저녁"
    MealType.SNACK -> "간식"
}

fun Int.toCalorieString(): String = "${this}kcal"

fun Float.toNutrientString(): String = String.format("%.1fg", this)

