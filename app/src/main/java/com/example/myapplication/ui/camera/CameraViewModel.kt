package com.example.myapplication.ui.camera

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.remote.dto.AnalyzeResponse
import com.example.myapplication.domain.usecase.AnalyzeFoodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CameraUiState {
    object Idle : CameraUiState()
    object Analyzing : CameraUiState()
    data class Success(val response: AnalyzeResponse, val imageUri: String) : CameraUiState()
    data class Error(val message: String) : CameraUiState()
}

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val analyzeFoodUseCase: AnalyzeFoodUseCase
) : ViewModel() {

    val uiState = MutableLiveData<CameraUiState>(CameraUiState.Idle)

    fun analyzeFood(imageBase64: String, imageUri: String) {
        uiState.value = CameraUiState.Analyzing
        viewModelScope.launch {
            try {
                val result = analyzeFoodUseCase(imageBase64)
                uiState.value = CameraUiState.Success(result, imageUri)
            } catch (e: Exception) {
                uiState.value = CameraUiState.Error(e.message ?: "분석 중 오류가 발생했습니다")
            }
        }
    }
}

