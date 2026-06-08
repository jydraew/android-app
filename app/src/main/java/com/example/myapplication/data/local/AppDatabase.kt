package com.example.myapplication.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myapplication.data.local.dao.MealDao
import com.example.myapplication.data.local.dao.UserDao
import com.example.myapplication.data.local.entity.MealEntity
import com.example.myapplication.data.local.entity.UserProfileEntity

@Database(
    entities = [MealEntity::class, UserProfileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mealDao(): MealDao
    abstract fun userDao(): UserDao
}

