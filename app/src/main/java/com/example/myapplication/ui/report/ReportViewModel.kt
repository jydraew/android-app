package com.example.myapplication.ui.report

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.model.WeeklyReport
import com.example.myapplication.domain.usecase.GetWeeklyReportUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val getWeeklyReportUseCase: GetWeeklyReportUseCase
) : ViewModel() {

    val report = MutableLiveData<WeeklyReport?>()
    val isLoading = MutableLiveData(false)

    init { loadReport() }

    fun loadReport() {
        viewModelScope.launch {
            isLoading.value = true
            report.value = getWeeklyReportUseCase()
            isLoading.value = false
        }
    }
}

