package com.burkido.auth.presentation.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.auth.domain.AuthRepository
import com.burkido.auth.presentation.verification.components.CountDownTimerWrapper
import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.Result
import com.burkido.presentation.ui.UiText
import com.medicineai.auth.presentation.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerificationViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VerificationState())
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
                otpValue = updatedText,
                otpError = UiText.Empty
            )
        }
    }

    private fun verifyAccount() {
        viewModelScope.launch {
            val currentOtp = uiState.value.otpValue

            if (currentOtp.length != 6) {
                _uiState.update {
                    it.copy(
                        otpError = UiText.StringResource(R.string.invalid_otp_digit),
                    )
                }
                return@launch
            }

            _uiState.update { it.copy(isLoading = true) }

            val result = authRepository.verifyAccount(code = currentOtp)

            if (result is Result.Failure) {
                when (result.error) {
                    DataError.Network.NOT_FOUND -> _uiState.update {
                        it.copy(
                            userMessage = UiText.StringResource(
                                R.string.error_user_not_found
                            )
                        )
                    }

                    DataError.Network.CONFLICT -> _uiState.update {
                        it.copy(
                            userMessage = UiText.StringResource(
                                R.string.error_account_already_verified
                            )
                        )
                    }

                    DataError.Network.GONE -> _uiState.update {
                        it.copy(
                            userMessage = UiText.StringResource(
                                R.string.error_wrong_verification_code
                            )
                        )
                    }

                    else -> _uiState.update { it.copy(userMessage = UiText.StringResource(R.string.error_unknown)) }
                }
                return@launch
            }

            _uiState.update { it.copy(isLoading = false, verificationSuccess = true) }
        }
    }

    private fun resendVerificationCode() {
        viewModelScope.launch {
            _uiState.update { it.copy(isResendingOtp = true) }
            val result = authRepository.resendVerificationCode()

            if (result is Result.Failure) {
                when (result.error) {
                    DataError.Network.NOT_FOUND -> _uiState.update { it.copy(userMessage = UiText.StringResource(R.string.error_user_not_found)) }
                    else -> _uiState.update { it.copy(userMessage = UiText.StringResource(R.string.error_unknown)) }
                }
                return@launch
            }

            _uiState.update { it.copy(isResendingOtp = false, resendSuccess = true) }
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
