package com.medicineai.paywall.presentation

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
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
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyProfile
import com.adapty.ui.AdaptyPaywallScreen
import com.adapty.ui.AdaptyUI
import com.adapty.ui.listeners.AdaptyUiDefaultEventListener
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
        onCloseClick = onCloseClick,
        onRetry = { viewModel.loadPaywall(placementId) }
    )
}

@Composable
private fun PaywallScreen(
    state: PaywallState,
    onCloseClick: () -> Unit,
    onRetry: () -> Unit = {}
) {
    var showPaywall by remember { mutableStateOf(true) }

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
                    if (showPaywall) {
                        AdaptyPaywallContent(
                            products = state.products,
                            viewConfiguration = state.viewConfiguration,
                            //onCloseClick = onCloseClick
                            onCloseClick = { showPaywall = false }
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            ElevatedButton(
                                onClick = { showPaywall = !showPaywall },
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text("Trigger Paywall")
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier,
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

@Composable
private fun AdaptyPaywallContent(
    products: List<AdaptyPaywallProduct>,
    viewConfiguration: AdaptyUI.LocalizedViewConfiguration?,
    onCloseClick: () -> Unit
) {
    if (viewConfiguration != null) {
        AdaptyPaywallScreen(
            viewConfiguration = viewConfiguration,
            products = products,
            eventListener = object : AdaptyUiDefaultEventListener() {
                override fun onActionPerformed(action: AdaptyUI.Action, context: Context) {
                    //super.onActionPerformed(action, context)
                    when (action) {
                        AdaptyUI.Action.Close -> {
                            Timber.d("Paywall closed by user")
                            onCloseClick()
                        }
                        else -> Unit
                    }
                }

                override fun onRestoreSuccess(
                    profile: AdaptyProfile,
                    context: Context
                ) {
                    // Check if user has premium access
                    if (profile.accessLevels["premium"]?.isActive == true) {
                        onCloseClick.invoke()
                    }
                }
            },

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
            ),

            onCloseClick = {},
        )
    }
}

