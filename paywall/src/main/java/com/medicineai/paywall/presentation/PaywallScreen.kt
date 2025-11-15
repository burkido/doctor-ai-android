package com.medicineai.paywall.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.ui.HandleOneTimeEvent
import java.util.Collections.emptyList

@Composable
fun PaywallRoute(
    onCloseClick: (Boolean) -> Unit,
    viewModel: PaywallViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val placementId = "yearly_weekly_paywall_placement_2"

    LaunchedEffect(Unit) {
        viewModel.loadPaywall(placementId)
    }

    HandleOneTimeEvent(
        state = state,
        condition = { it.serverNotifiedSuccess },
        onEvent = {
            onCloseClick(true)
        },
        onClear = {
            viewModel.clearServerNotification()
        }
    )

    PaywallScreen(
        state = state,
        onPurchaseSuccess = { productId ->
            viewModel.notifyServerForSuccessfulPurchase()
            viewModel.logPurchaseSuccess(productId, placementId)
        },
        onPurchaseFailure = { errorMessage ->
            viewModel.logPurchaseFailure(errorMessage, placementId)
        },
        onCloseClick = {
            viewModel.logPaywallClosed(placementId)
            onCloseClick(false) // User closed without purchasing
        },
        onRetry = { viewModel.loadPaywall(placementId) }
    )
}

@Composable
private fun PaywallScreen(
    state: PaywallState,
    onPurchaseSuccess: (String?) -> Unit,
    onPurchaseFailure: (String) -> Unit,
    onCloseClick: () -> Unit,
    onRetry: () -> Unit = {}
) {
    PaywallContent(
        state = state,
        onPurchaseSuccess = onPurchaseSuccess,
        onPurchaseFailure = onPurchaseFailure,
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
            onPurchaseSuccess = { _ -> },
            onPurchaseFailure = { _ -> },
            onCloseClick = {},
        )
    }
}

