package com.medicineai.paywall.presentation

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adapty.models.AdaptyPaywall
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyProfile
import com.adapty.ui.AdaptyPaywallScreen
import com.adapty.ui.AdaptyPaywallView
import com.adapty.ui.AdaptyUI
import com.adapty.ui.listeners.AdaptyUiDefaultEventListener
import com.burkido.presentation.designsystem.theme.MedicineAITheme

@Composable
fun PaywallRoute(
    onBackClick: (() -> Unit)? = null,
    viewModel: PaywallViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val placementId = "yearly_weekly_paywall_placement"

    LaunchedEffect(Unit) {
        viewModel.loadPaywall(placementId)
    }

    PaywallScreen(
        state = state,
        onBackClick = onBackClick,
        onRetry = { viewModel.loadPaywall(placementId) }
    )
}

@Composable
private fun PaywallScreen(
    state: PaywallState,
    onBackClick: (() -> Unit)? = null,
    onRetry: () -> Unit = {}
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            
            state.error != null -> {
                ErrorContent(
                    error = state.error,
                    onRetry = onRetry,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            
            state.paywall != null && state.products.isNotEmpty() -> {
                if (state.viewConfiguration != null) {
                    AdaptyPaywallContent(
                        paywall = state.paywall,
                        products = state.products,
                        viewConfiguration = state.viewConfiguration,
                        onBackClick = onBackClick
                    )
                } else {
                    // Show loading while waiting for view configuration
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Loading paywall...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdaptyPaywallContent(
    paywall: AdaptyPaywall,
    products: List<AdaptyPaywallProduct>,
    viewConfiguration: AdaptyUI.LocalizedViewConfiguration?,
    onBackClick: (() -> Unit)?
) {
    if (viewConfiguration != null) {
        AndroidView(
            factory = { context ->
                AdaptyPaywallView(context).apply {
                    val eventListener = object : AdaptyUiDefaultEventListener() {

                        override fun onRestoreSuccess(
                            profile: AdaptyProfile,
                            context: android.content.Context
                        ) {
                            // Check if user has premium access
                            if (profile.accessLevels["premium"]?.isActive == true) {
                                onBackClick?.invoke()
                            }
                        }
                        

                    }

                    // Custom tags for personalization
                    val customTags = mapOf(
                        "USERNAME" to "User",
                        "CITY" to "Unknown"
                    )

                    showPaywall(
                        viewConfiguration,
                        products,
                        eventListener,
                        tagResolver = { tag -> customTags[tag] }
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    } else {
        // Fallback UI when view configuration is not available
        ErrorContent(
            error = "Paywall view configuration not available",
            onRetry = {},
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = error,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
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
            )
        )
    }
}

