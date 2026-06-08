package com.example.myapplication.data.repository

import com.example.myapplication.data.local.dao.MealDao
import com.example.myapplication.data.local.entity.MealEntity
import com.example.myapplication.domain.model.MealRecord
import com.example.myapplication.domain.repository.MealRepository
import com.example.myapplication.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MealRepositoryImpl @Inject constructor(
    private val mealDao: MealDao
) : MealRepository {

    override fun getTodayMeals(): Flow<List<MealRecord>> {
        val start = DateUtils.getDayStart(System.currentTimeMillis())
        val end = DateUtils.getDayEnd(System.currentTimeMillis())
        return mealDao.getTodayMeals(start, end).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getMealsByDateRange(startTime: Long, endTime: Long): List<MealRecord> {
        return mealDao.getMealsByDateRange(startTime, endTime).map { it.toDomain() }
    }

    override suspend fun saveMeal(meal: MealRecord): Long {
        return mealDao.insert(MealEntity.fromDomain(meal))
    }

    override suspend fun deleteMeal(id: Long) {
        mealDao.deleteById(id)
    }
}

