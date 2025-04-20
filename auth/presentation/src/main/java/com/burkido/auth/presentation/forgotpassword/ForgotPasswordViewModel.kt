@file:OptIn(FlowPreview::class)

package com.burkido.auth.presentation.forgotpassword

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.UserDataValidator
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.getServerErrorAsStringOrEmpty
import com.burkido.presentation.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userDataValidator: UserDataValidator
) : ViewModel() {

    private val viewModelState = MutableStateFlow(ForgotPasswordViewModelState())
    val uiState = viewModelState
        .map { it.toUiState() }
        .onStart { startInputCollect() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = ForgotPasswordState.EmailNotSent()
        )

    fun onAction(action: ForgotPasswordAction) {
        when (action) {
            ForgotPasswordAction.StartInputCollect -> startInputCollect()
            ForgotPasswordAction.OnSendClick -> onSendClick()
            ForgotPasswordAction.OnBackClick -> onBackClick()
            ForgotPasswordAction.OnConsumeBackClick -> onConsumeBackClick()
        }
    }

    private fun startInputCollect() {
        viewModelScope.launch {
            snapshotFlow { viewModelState.value.emailState.text }
                .debounce(300)
                .collectLatest { email ->
                    val isValidEmail = userDataValidator.isValidEmail(email.toString())
                    viewModelState.update { it.copy(validEmail = isValidEmail) }
                }
        }
    }

    private fun onSendClick() {
        viewModelState.update { it.copy(isSending = true, isEmailSent = false) }
        viewModelScope.launch {
            val email = viewModelState.value.emailState.text.toString()
            when (val result = authRepository.forgotPassword(email)) {
                is Result.Success -> {
                    viewModelState.update { it.copy(isSending = false, isEmailSent = true) }
                }

                is Result.Failure -> {
                    viewModelState.update {
                        it.copy(
                            isSending = false,
                            userMessage = UiText.DynamicString(result.getServerErrorAsStringOrEmpty())
                        )
                    }
                }
            }
        }
    }

    private fun onBackClick() {
        viewModelState.update { it.copy(navigateToBack = true) }
    }

    private fun onConsumeBackClick() {
        viewModelState.update { it.copy(navigateToBack = false) }
    }
}