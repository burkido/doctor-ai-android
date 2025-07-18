package com.burkido.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.core.datastore.DatastoreKeys
import com.burkido.core.datastore.DatastoreProvider
import com.burkido.core.domain.result.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val dataStoreProvider: DatastoreProvider,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingState())
    val uiState = _uiState
        .onStart { onOnboardingOpened() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = OnboardingState()
        )

    fun onAction(action: OnboardingAction) {
        when (action) {
            OnboardingAction.OnOnboardingCompleted -> onOnboardingCompleted()
        }
    }

    private fun onOnboardingCompleted() {
        viewModelScope.launch {
            dataStoreProvider.setValue(
                key = DatastoreKeys.IS_ONBOARDING_COMPLETED,
                value = true
            )
            _uiState.update { it.copy(isCompleted = true) }
        }
    }

    private fun onOnboardingOpened() {
        viewModelScope.launch {
            when (authRepository.anonymousLogin()) {
                is Result.Failure -> {
                    _uiState.update { it.copy(screenToNavigate = "LOGIN") }
                }

                is Result.Success -> {
                    _uiState.update { it.copy(screenToNavigate = "PAYWALL") }
                }
            }
        }
    }
}