package com.burkido.medicineai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.core.domain.SessionStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val sessionStorage: SessionStorage,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainState())
    val uiState = _uiState
        .onStart {
            checkIsLoggedIn()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = MainState()
        )

    private fun checkIsLoggedIn() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingAuth = true) }
            _uiState.value = MainState(isLoggedIn = sessionStorage.isUserLoggedIn())
        }
    }
}