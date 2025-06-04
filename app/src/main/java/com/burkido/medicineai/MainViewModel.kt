package com.burkido.medicineai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.core.datastore.DatastoreKeys
import com.burkido.core.datastore.DatastoreProvider
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.core.domain.UserPreferences
import com.burkido.core.domain.result.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val dataStoreProvider: DatastoreProvider,
    private val secureDataStore: SecureAuthDatastoreProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainState())
    val uiState = _uiState
        .onStart { fetchInitialData() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = MainState()
        )

    private fun fetchInitialData() {
        viewModelScope.launch {
            val onboardingDeferred = async {
                dataStoreProvider.readBooleanValue(
                    key = DatastoreKeys.IS_ONBOARDING_COMPLETED,
                    defaultValue = false
                )
            }
            val meDeferred = async { authRepository.fetchMe() }

            val isOnboardingCompleted = onboardingDeferred.await()

            if (!isOnboardingCompleted) {
                _uiState.update {
                    it.copy(startDestination = "ONBOARDING", isCheckingAuth = false)
                }
                return@launch
            }

            when (val meResult = meDeferred.await()) {
                is Result.Success -> {
                    secureDataStore.setIsPremium(meResult.data.isPremium)
                    secureDataStore.setIsAnonymous(meResult.data.isAnonymous)

                    _uiState.update {
                        it.copy(startDestination = "HOME", isCheckingAuth = false)
                    }
                }

                is Result.Failure -> {
                    val anonLoginResult = authRepository.anonymousLogin()

                    _uiState.update {
                        it.copy(
                            startDestination = if (anonLoginResult is Result.Success) "HOME" else "LOGIN",
                            isCheckingAuth = false
                        )
                    }
                }
            }
        }
    }
}