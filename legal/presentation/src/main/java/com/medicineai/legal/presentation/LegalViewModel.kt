package com.medicineai.legal.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class LegalViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val title: String = savedStateHandle.toRoute<LegalRoute>().title
    private val url: String = savedStateHandle.toRoute<LegalRoute>().url

    private val _uiState = MutableStateFlow(LegalState(title = title, url = url))
    val uiState: StateFlow<LegalState> = _uiState.asStateFlow()

    fun onAction(action: LegalAction) {
        when (action) {
            is LegalAction.OnBackClick -> onBackClick()
        }
    }

    private fun onBackClick() {
        // Handle back navigation in parent composable
    }
}

data class LegalState(
    val title: String,
    val url: String,
    val isLoading: Boolean = false
)

sealed interface LegalAction {
    data object OnBackClick : LegalAction
}