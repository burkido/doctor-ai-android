package com.burkido.auth.presentation.verification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.presentation.ui.UiText
import com.medicineai.auth.presentation.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerificationViewModel @Inject constructor(

) : ViewModel() {

    private val _uiState = MutableStateFlow(VerificationState())
    val uiState: StateFlow<VerificationState> = _uiState.asStateFlow()

    private val _countdown = MutableStateFlow(120L)
    val countdown: StateFlow<Long> = _countdown.asStateFlow()

    fun onAction(action: VerificationAction) {
        when (action) {
            is VerificationAction.OtpTextChanged -> otpTextChanged(action.text)
            is VerificationAction.Verify -> { verifyOtp() }
            is VerificationAction.ResendOtp -> { resendOtp() }
            VerificationAction.OnCountdownFinish -> onCountDownFinish()
            is VerificationAction.OnConsumeUserMessageEvent -> onConsumeUserMessage()
        }
    }

    private fun onCountDownFinish() {
        _uiState.update {
            it.copy(

            )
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

    private fun verifyOtp() {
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

            try {
                delay(1500) // Just for demonstration

                // Mock successful verification
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        verificationSuccess = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userMessage = UiText.StringResource(R.string.error_generic)
                    )
                }
            }
        }
    }

    private fun resendOtp() {
        viewModelScope.launch {
            _uiState.update { it.copy(isResendingOtp = true) }

            try {
                // Simulate API call
                delay(1500) // Just for demonstration

                // Mock successful resending
                _uiState.update {
                    it.copy(
                        isResendingOtp = false,
                        resendSuccess = true,
                        userMessage = UiText.DynamicString("OTP code resent successfully")
                    )
                }
                
                // Reset and restart countdown timer
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isResendingOtp = false,
                        userMessage = UiText.DynamicString(e.message ?: "Failed to resend OTP")
                    )
                }
            }
        }
    }

    private fun startTimer() {

    }

    private fun onConsumeUserMessage() {
        _uiState.update { it.copy(userMessage = UiText.Empty) }
    }
}
