package com.medicineai.paywall.presentation

import android.content.Context
import androidx.activity.compose.BackHandler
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
import com.adapty.errors.AdaptyError
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyProfile
import com.adapty.models.AdaptyPurchaseResult
import com.adapty.ui.AdaptyPaywallScreen
import com.adapty.ui.AdaptyUI
import com.adapty.ui.listeners.AdaptyUiDefaultEventListener
import timber.log.Timber

/**
 * Reusable PaywallContent composable that can be used in any screen
 */
@Composable
fun PaywallContent(
    modifier: Modifier = Modifier,
    state: PaywallState,
    onPurchaseSuccess: (String?) -> Unit,
    onPurchaseFailure: (String) -> Unit,
    onCloseClick: () -> Unit,
    onRetry: () -> Unit,
) {
    BackHandler { onCloseClick() }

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
                        onPurchaseSuccess = { productId ->
                            Timber.d("[PaywallContent] Purchase successful for product: $productId")
                            onPurchaseSuccess(productId)
                        },
                        onPurchaseFailure = { errorMessage ->
                            Timber.e("[PaywallContent] Purchase failed: $errorMessage")
                            onPurchaseFailure(errorMessage)
                        },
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
    onPurchaseSuccess: (String?) -> Unit,
    onPurchaseFailure: (String) -> Unit,
    onCloseClick: () -> Unit
) {
    AdaptyPaywallScreen(
        viewConfiguration = viewConfiguration,
        products = products,
        eventListener = object : AdaptyUiDefaultEventListener() {
            override fun onPurchaseFinished(
                purchaseResult: AdaptyPurchaseResult,
                product: AdaptyPaywallProduct,
                context: Context
            ) {
                when (purchaseResult) {
                    AdaptyPurchaseResult.Pending -> Unit
                    is AdaptyPurchaseResult.Success -> onPurchaseSuccess(product.vendorProductId)
                    AdaptyPurchaseResult.UserCanceled -> {
                        Timber.d("[PaywallContent] User canceled purchase for product: ${product.vendorProductId}")
                    }
                }
            }

            override fun onPurchaseFailure(
                error: AdaptyError,
                product: AdaptyPaywallProduct,
                context: Context
            ) {
                Timber.e("[PaywallContent] Purchase failed: ${error.message}")
                onPurchaseFailure(error.message ?: "Unknown error")
            }

            override fun onActionPerformed(action: AdaptyUI.Action, context: Context) {
                when (action) {
                    AdaptyUI.Action.Close -> {
                        onCloseClick()
                    }
                    else -> Unit
                }
            }

            override fun onRestoreSuccess(
                profile: AdaptyProfile,
                context: Context
            ) {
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
