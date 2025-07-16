package com.medicineai.paywall.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import timber.log.Timber

@Composable
fun PaywallRoute(
    onCloseClick: () -> Unit,
    viewModel: PaywallViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val placementId = "yearly_weekly_paywall_placement"

    LaunchedEffect(Unit) {
        viewModel.loadPaywall(placementId)
    }

    PaywallScreen(
        state = state,
        onCloseClick = {
            Timber.d("[PAYWALL-SCREEN] Paywall closed")
            onCloseClick() },
        onRetry = { viewModel.loadPaywall(placementId) }
    )
}

@Composable
private fun PaywallScreen(
    state: PaywallState,
    onCloseClick: () -> Unit,
    onRetry: () -> Unit = {}
) {
    PaywallContent(
        state = state,
        onCloseClick = onCloseClick,
        onRetry = onRetry
    )
}

@Preview
@Composable
fun PaywallPreview() {
    MedicineAITheme {
        PaywallScreen(
            state = PaywallState(
                isLoading = false,
                error = null,
                paywall = null,
                products = emptyList()
            ),
            onCloseClick = {},
        )
    }
}

