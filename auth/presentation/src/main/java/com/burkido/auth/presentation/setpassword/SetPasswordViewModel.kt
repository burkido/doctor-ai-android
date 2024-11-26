package com.burkido.auth.presentation.setpassword

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SetPasswordViewModel @Inject constructor(

) : ViewModel() {

    private val _uiState = MutableStateFlow(SetPasswordState())
    val uiState: StateFlow<SetPasswordState> = _uiState.asStateFlow()

    fun onAction(action: SetPasswordAction) {
        when (action) {
            SetPasswordAction.OnTogglePasswordVisibilityClick -> onTogglePasswordVisibilityClick()
            SetPasswordAction.OnSetPasswordClick -> onSetPasswordClick()
            SetPasswordAction.OnConsumeLoginNavigationEvent -> onConsumeLoginNavigationEvent()
        }
    }

    private fun onTogglePasswordVisibilityClick() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    private fun onSetPasswordClick() {
        _uiState.update { it.copy(isSettingPassword = true) }
        // ...
        _uiState.update { it.copy(navigateToLogin = true) }
    }

    private fun onConsumeLoginNavigationEvent() {
        _uiState.update { it.copy(navigateToLogin = false) }
    }
}