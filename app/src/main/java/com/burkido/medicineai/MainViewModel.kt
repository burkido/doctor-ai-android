package com.burkido.medicineai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.core.datastore.DatastoreKeys
import com.burkido.core.datastore.DatastoreProvider
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.core.domain.result.Result
import com.medicineai.paywall.domain.PaywallRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val paywallRepository: PaywallRepository,
    private val dataStoreProvider: DatastoreProvider,
    private val secureDataStore: SecureAuthDatastoreProvider
) : ViewModel() {

    init {
        Timber.d("[Reinitializing Bug] MainViewModel initialized")
    }

    private val _uiState = MutableStateFlow(MainState())
    val uiState = _uiState
        .onStart { fetchInitialData() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = MainState()
        )

    private fun fetchInitialData() {
        viewModelScope.launch {
            launch { paywallRepository.notifyUserSubscriptionStatus() }

            val isOnboardingCompletedDeferred = async {
                dataStoreProvider.readBooleanValue(
                    key = DatastoreKeys.IS_ONBOARDING_COMPLETED,
                    defaultValue = false
                )
            }
            val authInfoDeferred = async { secureDataStore.readValue() }

            val isOnboardingCompleted = isOnboardingCompletedDeferred.await()

            if (!isOnboardingCompleted) {
                _uiState.update {
                    it.copy(startDestination = "ONBOARDING", isCheckingAuth = false)
                }
                return@launch
            }

            val authInfo = authInfoDeferred.await()
            val hasAccessToken = authInfo.accessToken.isNotEmpty()

            // Check if user is premium, if not show paywall
            if (hasAccessToken && !authInfo.isPremium) {
                _uiState.update {
                    it.copy(startDestination = "PAYWALL", isCheckingAuth = false)
                }
                return@launch
            }

            if (hasAccessToken) {
                _uiState.update {
                    it.copy(startDestination = "HOME", isCheckingAuth = false)
                }
            } else {
                val anonLoginResult = authRepository.anonymousLogin()
                val startDestination = if (anonLoginResult is Result.Success) {
                    val updatedAuthInfo = secureDataStore.readValue()
                    if (updatedAuthInfo.isPremium) "HOME" else "PAYWALL"
                } else "LOGIN"

                _uiState.update {
                    it.copy(
                        startDestination = startDestination,
                        isCheckingAuth = false
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        Timber.d("[Reinitializing Bug] onCleared called in MainViewModel")
    }
}
