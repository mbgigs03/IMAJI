package com.learn.imajireborn.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.learn.imajireborn.models.Step
import com.learn.imajireborn.utils.StepRepository
import kotlinx.coroutines.launch

class GuideViewModel(private val repository: StepRepository) : ViewModel() {

    private val _steps = MutableLiveData<List<Step>>()
    val steps: LiveData<List<Step>> = _steps

    fun loadSteps(templateName: String) {
        viewModelScope.launch {
            try {
                val result = repository.getSteps(templateName).map {
                    Step(
                        stepNumber = it.step_number,
                        imageUrl = "", // sementara kosong, nanti bisa disesuaikan jika Supabase menambahkan field imageUrl
                        description = it.description
                    )
                }
                _steps.postValue(result)
            } catch (e: Exception) {
                _steps.postValue(emptyList())
            }
        }
    }
}

