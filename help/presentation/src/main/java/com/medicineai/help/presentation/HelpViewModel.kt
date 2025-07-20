package com.medicineai.help.presentation

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.getServerErrorAsStringOrEmpty
import com.burkido.presentation.ui.UiText
import com.medicineai.help.domain.HelpRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val MAX_FEEDBACK_LENGTH = 500
private const val DEBOUNCE_DURATION = 300L // milliseconds

@OptIn(FlowPreview::class)
@HiltViewModel
class HelpViewModel @Inject constructor(
    private val helpRepository: HelpRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HelpState())
    val uiState: StateFlow<HelpState> = _uiState.asStateFlow()

    fun onAction(action: HelpAction) {
        when (action) {
            HelpAction.StartInputCollect -> startInputCollect()
            HelpAction.OnSendFeedback -> sendFeedback()
            HelpAction.SuccessDialogConsumed -> onSuccessDialogConsumed()
        }
    }

    private fun startInputCollect() {
        viewModelScope.launch {
            snapshotFlow { _uiState.value.feedbackState.text }
                .debounce(DEBOUNCE_DURATION)
                .collectLatest { feedback ->
                    _uiState.update {
                        it.copy(hitFeedbackContentLimit = feedback.length >= MAX_FEEDBACK_LENGTH)
                    }
                }
        }
    }

    private fun sendFeedback() {
        viewModelScope.launch {
            val feedback = _uiState.value.feedbackState.text.toString()
            
            if (feedback.isBlank()) {
                _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.empty_feedback_error)) }
                return@launch
            }

            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = helpRepository.sendFeedback(feedback)) {
                is Result.Success -> {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            showSuccessDialog = true,
                            feedbackState = TextFieldState()
                        ) 
                    }
                }
                is Result.Failure -> {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = UiText.DynamicString(result.getServerErrorAsStringOrEmpty())
                        ) 
                    }
                }
            }
        }
    }

    private fun onSuccessDialogConsumed() {
        _uiState.update { it.copy(showSuccessDialog = false) }
    }
}
