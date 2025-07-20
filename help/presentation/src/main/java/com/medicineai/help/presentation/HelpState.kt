package com.medicineai.help.presentation

import androidx.compose.foundation.text.input.TextFieldState
import com.burkido.presentation.ui.UiText

data class HelpState(
    val feedbackState: TextFieldState = TextFieldState(),
    val hitFeedbackContentLimit: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val showSuccessDialog: Boolean = false,
    val navigateBack: Boolean = false
)