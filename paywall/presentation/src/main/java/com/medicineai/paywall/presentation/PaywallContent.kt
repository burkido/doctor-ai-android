package com.medicineai.paywall.presentation

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyProfile
import com.adapty.ui.AdaptyPaywallScreen
import com.adapty.ui.AdaptyUI
import com.adapty.ui.listeners.AdaptyUiDefaultEventListener
import timber.log.Timber

/**
 * Reusable PaywallContent composable that can be used in any screen
 */
@Composable
fun PaywallContent(
    state: PaywallState,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
) {
    Box(
        modifier = modifier.fillMaxSize()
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
                        products = state.products,
                        viewConfiguration = state.viewConfiguration,
                        onCloseClick = onCloseClick
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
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
    viewConfiguration: AdaptyUI.LocalizedViewConfiguration,
    onCloseClick: () -> Unit
) {
    AdaptyPaywallScreen(
        viewConfiguration = viewConfiguration,
        products = products,
        eventListener = object : AdaptyUiDefaultEventListener() {
            override fun onActionPerformed(action: AdaptyUI.Action, context: Context) {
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
        }
    )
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
