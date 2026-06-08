package com.example.myapplication.ui.splash

import androidx.lifecycle.ViewModel
import com.example.myapplication.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    suspend fun isOnboardingComplete(): Boolean = userRepository.isOnboardingComplete()
}

