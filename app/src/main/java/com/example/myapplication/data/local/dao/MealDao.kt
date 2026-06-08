package com.example.myapplication.data.local.dao

import androidx.room.*
import com.example.myapplication.data.local.entity.MealEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {
    @Query("""
        SELECT * FROM meal_records 
        WHERE timestamp >= :startOfDay AND timestamp <= :endOfDay 
        ORDER BY timestamp DESC
    """)
    fun getTodayMeals(startOfDay: Long, endOfDay: Long): Flow<List<MealEntity>>

    @Query("""
        SELECT * FROM meal_records 
        WHERE timestamp >= :startTime AND timestamp <= :endTime 
        ORDER BY timestamp DESC
    """)
    suspend fun getMealsByDateRange(startTime: Long, endTime: Long): List<MealEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meal: MealEntity): Long

    @Query("DELETE FROM meal_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}

