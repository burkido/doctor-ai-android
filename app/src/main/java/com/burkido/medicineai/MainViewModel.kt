package com.burkido.medicineai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.core.datastore.SecureDatastoreProvider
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
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val authRepository: AuthRepository,
    private val secureDataStore: SecureDatastoreProvider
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
            _uiState.update { it.copy(isCheckingAuth = true) }

            val startDestinationDeferred = async { userPreferences.getStartDestination() }
            val meDeferred = async { authRepository.fetchMe() }

            val startDestination = startDestinationDeferred.await()
            val me = meDeferred.await()

            Timber.d("ALOOOO Start destination: $startDestination")

            when (me) {
                is Result.Failure -> Unit
                is Result.Success -> { secureDataStore.setIsPremium(me.data) }
            }

            _uiState.update {
                it.copy(
                    startDestination = startDestination,
                    isCheckingAuth = false
                )
            }
        }
    }
}