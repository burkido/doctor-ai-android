package com.medicineai.paywall.presentation

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adapty.Adapty
import com.adapty.models.AdaptyPaywall
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.models.AdaptyPurchaseParameters
import com.adapty.models.AdaptySubscriptionUpdateParameters
import com.adapty.ui.AdaptyUI
import com.adapty.utils.AdaptyResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

@HiltViewModel
class PaywallViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(PaywallState())
    val uiState: StateFlow<PaywallState> = _uiState.asStateFlow()

    fun loadPaywall(placementId: String) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            try {
                val paywall = getPaywall(placementId)
                if (paywall != null) {
                    val products = getPaywallProducts(paywall)
                    products.forEachIndexed { index, product ->
                    }
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        paywall = paywall,
                        products = products,
                        hasViewConfiguration = paywall.hasViewConfiguration
                    )

                    if (paywall.hasViewConfiguration) {
                        loadViewConfiguration()
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to load paywall"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }

    fun loadViewConfiguration() {
        val paywall = _uiState.value.paywall ?: return

        viewModelScope.launch {
            try {
                val viewConfig = getViewConfiguration(paywall)
                if (viewConfig != null) {
                    _uiState.value = _uiState.value.copy(
                        viewConfiguration = viewConfig
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        viewConfiguration = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to load view configuration: ${e.message}"
                )
            }
        }
    }

    fun makePurchase(activity: Activity, product: AdaptyPaywallProduct) {
        _uiState.value = _uiState.value.copy(isPurchasing = true)
        
        viewModelScope.launch {
            try {
                val result = makePurchaseSuspend(activity, product)
                _uiState.value = _uiState.value.copy(
                    isPurchasing = false,
                    purchaseResult = when (result) {
                        is AdaptyResult.Success -> {
                            "Purchase successful"
                        }
                        is AdaptyResult.Error -> {
                            result.error.message ?: "Purchase failed"
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isPurchasing = false,
                    purchaseResult = "Purchase failed: ${e.message}"
                )
            }
        }
    }

    fun makePurchaseWithSubscriptionUpdate(
        activity: Activity,
        product: AdaptyPaywallProduct,
        currentSubscription: AdaptyPaywallProduct,
        replacementMode: AdaptySubscriptionUpdateParameters.ReplacementMode
    ) {
        _uiState.value = _uiState.value.copy(isPurchasing = true)
        
        viewModelScope.launch {
            try {
                val vendorProductId: String
                val basePlanId: String?
                currentSubscription.vendorProductId.split(":").let { parts ->
                    vendorProductId = parts[0]
                    basePlanId = parts.getOrNull(1)
                }

                if (vendorProductId == product.vendorProductId && 
                    basePlanId == product.subscriptionDetails?.basePlanId) {
                    _uiState.value = _uiState.value.copy(
                        isPurchasing = false,
                        purchaseResult = "Can't change to same product"
                    )
                    return@launch
                }

                val purchaseParams = AdaptyPurchaseParameters.Builder()
                    .withSubscriptionUpdateParams(
                        AdaptySubscriptionUpdateParameters(
                            vendorProductId,
                            replacementMode,
                        )
                    )
                    .build()

                val result = makePurchaseSuspend(activity, product, purchaseParams)
                _uiState.value = _uiState.value.copy(
                    isPurchasing = false,
                    purchaseResult = when (result) {
                        is AdaptyResult.Success -> {
                            "Subscription updated successfully"
                        }
                        is AdaptyResult.Error -> {
                            result.error.message ?: "Subscription update failed"
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isPurchasing = false,
                    purchaseResult = "Subscription update failed: ${e.message}"
                )
            }
        }
    }

    fun restorePurchases() {
        _uiState.value = _uiState.value.copy(isRestoring = true)
        
        viewModelScope.launch {
            try {
                val result = restorePurchasesSuspend()
                _uiState.value = _uiState.value.copy(
                    isRestoring = false,
                    restoreResult = when (result) {
                        is AdaptyResult.Success -> {
                            "Purchases restored successfully"
                        }
                        is AdaptyResult.Error -> {
                            result.error.message ?: "Restore failed"
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isRestoring = false,
                    restoreResult = "Restore failed: ${e.message}"
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            purchaseResult = null,
            restoreResult = null,
            error = null
        )
    }

    private suspend fun getPaywall(placementId: String): AdaptyPaywall? =
        suspendCancellableCoroutine { continuation ->
            Adapty.getPaywall(placementId) { result ->
                when (result) {
                    is AdaptyResult.Success -> {
                        continuation.resume(result.value)
                    }
                    is AdaptyResult.Error -> {
                        continuation.resume(null)
                    }
                }
            }
        }

    private suspend fun getPaywallProducts(paywall: AdaptyPaywall): List<AdaptyPaywallProduct> =
        suspendCancellableCoroutine { continuation ->
            Adapty.getPaywallProducts(paywall) { result ->
                when (result) {
                    is AdaptyResult.Success -> {
                        continuation.resume(result.value)
                    }
                    is AdaptyResult.Error -> {
                        continuation.resume(emptyList())
                    }
                }
            }
        }

    private suspend fun getViewConfiguration(paywall: AdaptyPaywall): AdaptyUI.LocalizedViewConfiguration? =
        suspendCancellableCoroutine { continuation ->
            AdaptyUI.getViewConfiguration(paywall) { result ->
                when (result) {
                    is AdaptyResult.Success -> {
                        continuation.resume(result.value)
                    }
                    is AdaptyResult.Error -> {
                        continuation.resume(null)
                    }
                }
            }
        }

    private suspend fun makePurchaseSuspend(
        activity: Activity,
        product: AdaptyPaywallProduct,
        purchaseParams: AdaptyPurchaseParameters? = null
    ): AdaptyResult<Any> =
        suspendCancellableCoroutine { continuation ->
            if (purchaseParams != null) {
                Adapty.makePurchase(activity, product, purchaseParams) { result ->
                    continuation.resume(result)
                }
            } else {
                Adapty.makePurchase(activity, product) { result ->
                    continuation.resume(result)
                }
            }
        }

    private suspend fun restorePurchasesSuspend(): AdaptyResult<Any> =
        suspendCancellableCoroutine { continuation ->
            Adapty.restorePurchases { result ->
                continuation.resume(result)
            }
        }
}

data class PaywallState(
    val isLoading: Boolean = false,
    val isPurchasing: Boolean = false,
    val isRestoring: Boolean = false,
    val error: String? = null,
    val paywall: AdaptyPaywall? = null,
    val products: List<AdaptyPaywallProduct> = emptyList(),
    val hasViewConfiguration: Boolean = false,
    val viewConfiguration: AdaptyUI.LocalizedViewConfiguration? = null,
    val purchaseResult: String? = null,
    val restoreResult: String? = null
)