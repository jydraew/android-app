package com.example.myapplication.data.repository

import com.example.myapplication.data.local.DataStoreManager
import com.example.myapplication.data.local.dao.UserDao
import com.example.myapplication.data.local.entity.UserProfileEntity
import com.example.myapplication.domain.model.UserProfile
import com.example.myapplication.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val dataStoreManager: DataStoreManager
) : UserRepository {

    override fun getUserProfile(): Flow<UserProfile?> {
        return userDao.getUserProfile().map { it?.toDomain() }
    }

    override suspend fun saveUserProfile(profile: UserProfile) {
        userDao.insert(UserProfileEntity.fromDomain(profile))
    }

    override suspend fun isOnboardingComplete(): Boolean {
        return dataStoreManager.isOnboardingComplete.first()
    }

    override suspend fun setOnboardingComplete(complete: Boolean) {
        dataStoreManager.setOnboardingComplete(complete)
    }
}

