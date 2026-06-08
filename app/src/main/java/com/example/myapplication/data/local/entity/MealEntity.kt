package com.example.myapplication.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication.domain.model.MealRecord
import com.example.myapplication.domain.model.MealType

@Entity(tableName = "meal_records")
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val mealType: String,
    val foodName: String,
    val calories: Int,
    val carbs: Float,
    val protein: Float,
    val fat: Float,
    val imageUri: String?
) {
    fun toDomain() = MealRecord(
        id = id,
        timestamp = timestamp,
        mealType = MealType.valueOf(mealType),
        foodName = foodName,
        calories = calories,
        carbs = carbs,
        protein = protein,
        fat = fat,
        imageUri = imageUri
    )

    companion object {
        fun fromDomain(r: MealRecord) = MealEntity(
            id = r.id,
            timestamp = r.timestamp,
            mealType = r.mealType.name,
            foodName = r.foodName,
            calories = r.calories,
            carbs = r.carbs,
            protein = r.protein,
            fat = r.fat,
            imageUri = r.imageUri
        )
    }
}

