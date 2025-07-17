package com.medicineai.paywall.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import timber.log.Timber

@Composable
fun PaywallRoute(
    onCloseClick: (Boolean) -> Unit,
    viewModel: PaywallViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val placementId = "yearly_weekly_paywall_placement"

    LaunchedEffect(Unit) {
        viewModel.loadPaywall(placementId)
    }

    PaywallScreen(
        state = state,
        onPurchaseSuccess = {
            viewModel.notifyServerForSuccessfulPurchase()
            onCloseClick(true) // User purchased subscription
        },
        onCloseClick = {
            onCloseClick(false) // User closed without purchasing
        },
        onRetry = { viewModel.loadPaywall(placementId) }
    )
}

@Composable
private fun PaywallScreen(
    state: PaywallState,
    onPurchaseSuccess: () -> Unit,
    onCloseClick: () -> Unit,
    onRetry: () -> Unit = {}
) {
    PaywallContent(
        state = state,
        onPurchaseSuccess = onPurchaseSuccess,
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
            onPurchaseSuccess = {},
            onCloseClick = {},
        )
    }
}

