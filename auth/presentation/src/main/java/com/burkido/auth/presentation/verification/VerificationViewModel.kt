package com.burkido.auth.presentation.verification

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.presentation.extension.logResendCodeAttempt
import com.burkido.auth.presentation.extension.logResendCodeFailure
import com.burkido.auth.presentation.extension.logResendCodeSuccess
import com.burkido.auth.presentation.extension.logVerificationAttempt
import com.burkido.auth.presentation.extension.logVerificationFailure
import com.burkido.auth.presentation.extension.logVerificationSuccess
import com.burkido.auth.presentation.verification.components.CountDownTimerWrapper
import com.burkido.auth.presentation.verification.navigation.VerificationRoute
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.getServerErrorAsStringOrEmpty
import com.burkido.presentation.ui.UiText
import com.medicineai.auth.presentation.R
import com.medicineai.core.analytics.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerificationViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val logger: Logger,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val verificationCode = savedStateHandle.toRoute<VerificationRoute>().token

    private val _uiState = MutableStateFlow(VerificationState(verificationCodeValue = verificationCode.orEmpty()))
    val uiState: StateFlow<VerificationState> = _uiState.asStateFlow()

    private val _countdownSeconds = MutableStateFlow(60L)
    val countdownSeconds: StateFlow<Long> = _countdownSeconds.asStateFlow()

    private var countdownTimer: CountDownTimerWrapper? = null

    init {
        initTimer()
    }

    fun onAction(action: VerificationAction) {
        when (action) {
            is VerificationAction.OtpTextChanged -> otpTextChanged(action.text)
            is VerificationAction.Verify -> {
                verifyAccount()
            }

            is VerificationAction.Resend -> {
                resendVerificationCode()
            }

            is VerificationAction.OnConsumeUserMessageEvent -> onConsumeUserMessage()
            VerificationAction.OnConsumeSuccessResendCode -> onConsumeSuccessResendCode()
            VerificationAction.OnConsumeSuccessVerification -> onConsumeSuccessVerification()
        }
    }

    private fun otpTextChanged(updatedText: String) {
        _uiState.update {
            it.copy(
                verificationCodeValue = updatedText,
                verificationCodeError = UiText.Empty
            )
        }
    }

    private fun verifyAccount() {
        viewModelScope.launch {
            val currentOtp = uiState.value.verificationCodeValue

            if (currentOtp.length != 6) {
                _uiState.update {
                    it.copy(
                        verificationCodeError = UiText.StringResource(R.string.invalid_otp_digit),
                    )
                }
                return@launch
            }

            _uiState.update { it.copy(isLoading = true) }
            
            // Log verification attempt
            logger.logVerificationAttempt()

            when (val result = authRepository.verifyAccount(code = currentOtp)) {
                is Result.Failure -> {
                    val errorMessage = result.getServerErrorAsStringOrEmpty()
                    // Log verification failure
                    logger.logVerificationFailure(errorMessage)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userMessage = UiText.DynamicString(errorMessage)
                        )
                    }
                }

                is Result.Success -> {
                    // Log verification success
                    logger.logVerificationSuccess()
                    _uiState.update { it.copy(isLoading = false, verificationSuccess = true) }
                    resetTimer()
                }
            }
        }
    }

    private fun resendVerificationCode() {
        viewModelScope.launch {
            _uiState.update { it.copy(isResendingOtp = true) }
            
            // Log resend code attempt
            logger.logResendCodeAttempt()

            when (val result = authRepository.resendVerificationCode()) {
                is Result.Failure -> {
                    val errorMessage = result.error.toString()
                    // Log resend code failure
                    logger.logResendCodeFailure(errorMessage)
                    _uiState.update { it.copy(userMessage = UiText.DynamicString(errorMessage)) }
                }

                is Result.Success -> {
                    // Log resend code success
                    logger.logResendCodeSuccess()
                    _uiState.update {
                        it.copy(
                            isResendingOtp = false,
                            resendSuccess = true
                        )
                    }
                }
            }
        }
    }

    private fun onConsumeUserMessage() {
        _uiState.update { it.copy(userMessage = UiText.Empty) }
    }

    private fun onConsumeSuccessResendCode() {
        _uiState.update { it.copy(resendSuccess = false) }
    }

    private fun onConsumeSuccessVerification() {
        _uiState.update { it.copy(verificationSuccess = false) }
    }

    // Actions unrelated to UI

    private fun initTimer() {
        countdownTimer = CountDownTimerWrapper(
            totalTimeMillis = 60000L,
            onFinish = {
                _countdownSeconds.value = 0L
            }
        )

        viewModelScope.launch {
            countdownTimer?.timer?.collect { millisUntilFinished ->
                _countdownSeconds.value = millisUntilFinished / 1000
            }
        }
    }

    private fun resetTimer() {
        countdownTimer?.reset()
    }

    override fun onCleared() {
        countdownTimer?.cancel()
        super.onCleared()
    }
}
