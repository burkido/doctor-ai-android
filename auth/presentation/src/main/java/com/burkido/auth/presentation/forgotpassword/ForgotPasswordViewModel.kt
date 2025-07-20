@file:OptIn(FlowPreview::class)

package com.burkido.auth.presentation.forgotpassword

import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.domain.UserDataValidator
import com.burkido.auth.presentation.extension.logForgotPasswordAttempt
import com.burkido.auth.presentation.extension.logForgotPasswordBackClick
import com.burkido.auth.presentation.extension.logForgotPasswordFailure
import com.burkido.auth.presentation.extension.logForgotPasswordSuccess
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.getServerErrorAsStringOrEmpty
import com.burkido.presentation.ui.UiText
import com.medicineai.core.analytics.Logger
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
    private val userDataValidator: UserDataValidator,
    private val logger: Logger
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
        if (!viewModelState.value.validEmail) return

        viewModelState.update { it.copy(isSending = true, isEmailSent = false) }
        viewModelScope.launch {
            val email = viewModelState.value.emailState.text.toString()
            
            // Log forgot password attempt
            logger.logForgotPasswordAttempt()
            
            val result = authRepository.forgotPassword(email)
            viewModelState.update {
                when (result) {
                    is Result.Success -> {
                        // Log forgot password success
                        logger.logForgotPasswordSuccess()
                        it.copy(isSending = false, isEmailSent = true)
                    }
                    is Result.Failure -> {
                        // Log forgot password failure
                        val errorMessage = result.getServerErrorAsStringOrEmpty()
                        logger.logForgotPasswordFailure(errorMessage)
                        it.copy(
                            isSending = false,
                            userMessage = UiText.DynamicString(errorMessage)
                        )
                    }
                }
            }
        }
    }

    private fun onBackClick() {
        logger.logForgotPasswordBackClick()
        viewModelState.update { it.copy(navigateToBack = true) }
    }

    private fun onConsumeBackClick() {
        viewModelState.update { it.copy(navigateToBack = false) }
    }
}