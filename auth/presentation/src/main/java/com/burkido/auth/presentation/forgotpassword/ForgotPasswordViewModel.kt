package com.burkido.auth.presentation.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(

) : ViewModel() {

    private val viewModelState = MutableStateFlow(ForgotPasswordViewModelState())
    val uiState = viewModelState
        .map { it.toUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = ForgotPasswordState.EmailNotSent()
        )

    fun onAction(action: ForgotPasswordAction) {
        when (action) {
            ForgotPasswordAction.OnSendClick -> onSendClick()
            ForgotPasswordAction.OnBackClick -> onBackClick()
            ForgotPasswordAction.OnConsumeBackClick -> onConsumeBackClick()
        }
    }


    private fun onSendClick() {
        viewModelState.update { it.copy(isSending = true) }
        // ...
    }

    private fun onBackClick() {
        viewModelState.update { it.copy(navigateToBack = true) }
    }

    private fun onConsumeBackClick() {
        viewModelState.update { it.copy(navigateToBack = false) }
    }
}