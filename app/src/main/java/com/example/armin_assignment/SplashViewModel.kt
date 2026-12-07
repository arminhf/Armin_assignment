package com.example.armin_assignment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SplashViewModel : ViewModel() {
    private val mutableStateFlow = MutableStateFlow(true)

    val isLoading = mutableStateFlow.asStateFlow()

    init {
        viewModelScope.launch {
            delay(5000.milliseconds)
            mutableStateFlow.value = false
        }
    }
}