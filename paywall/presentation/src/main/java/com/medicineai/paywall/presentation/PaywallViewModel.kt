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
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.resume

@HiltViewModel
class PaywallViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(PaywallState())
    val uiState: StateFlow<PaywallState> = _uiState.asStateFlow()

    init {
        Timber.d("[PAYWALL] PaywallViewModel initialized")
    }

    fun loadPaywall(placementId: String) {
        Timber.d("[PAYWALL] Starting to load paywall with placementId: $placementId")
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            try {
                Timber.d("[PAYWALL] Calling getPaywall for placementId: $placementId")
                val paywall = getPaywall(placementId)
                if (paywall != null) {
                    Timber.d("[PAYWALL] Paywall loaded successfully: ${paywall.placement.id}, hasViewConfiguration: ${paywall.hasViewConfiguration}")

                    Timber.d("[PAYWALL] Loading paywall products...")
                    val products = getPaywallProducts(paywall)
                    Timber.d("[PAYWALL] Products loaded: ${products.size} products found")
                    products.forEachIndexed { index, product ->
                        Timber.d("[PAYWALL] Product $index: vendorProductId=${product.vendorProductId}, localizedTitle=${product.localizedTitle}")
                    }
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        paywall = paywall,
                        products = products,
                        hasViewConfiguration = paywall.hasViewConfiguration
                    )
                    Timber.d("[PAYWALL] UI State updated with paywall data")

                    if (paywall.hasViewConfiguration) {
                        Timber.d("[PAYWALL] Paywall has view configuration, loading it...")
                        loadViewConfiguration()
                    } else {
                        Timber.d("[PAYWALL] Paywall does not have view configuration")
                    }
                } else {
                    Timber.e("[PAYWALL] Failed to load paywall - paywall is null")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to load paywall"
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "[PAYWALL] Exception occurred while loading paywall")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }

    fun loadViewConfiguration() {
        val paywall = _uiState.value.paywall ?: return
        Timber.d("[PAYWALL] Loading view configuration for paywall: ${paywall.placement.id}")

        viewModelScope.launch {
            try {
                val viewConfig = getViewConfiguration(paywall)
                if (viewConfig != null) {
                    Timber.d("[PAYWALL] View configuration loaded successfully")
                    _uiState.value = _uiState.value.copy(
                        viewConfiguration = viewConfig
                    )
                } else {
                    Timber.w("[PAYWALL] View configuration is null")
                    _uiState.value = _uiState.value.copy(
                        viewConfiguration = null
                    )
                }
            } catch (e: Exception) {
                Timber.e(e, "[PAYWALL] Exception occurred while loading view configuration")
                _uiState.value = _uiState.value.copy(
                    error = "Failed to load view configuration: ${e.message}"
                )
            }
        }
    }

    fun makePurchase(activity: Activity, product: AdaptyPaywallProduct) {
        Timber.d("[PAYWALL] Starting purchase for product: ${product.vendorProductId}")
        _uiState.value = _uiState.value.copy(isPurchasing = true)
        
        viewModelScope.launch {
            try {
                val result = makePurchaseSuspend(activity, product)
                Timber.d("[PAYWALL] Purchase result: $result")
                _uiState.value = _uiState.value.copy(
                    isPurchasing = false,
                    purchaseResult = when (result) {
                        is AdaptyResult.Success -> {
                            Timber.d("[PAYWALL] Purchase successful")
                            "Purchase successful"
                        }
                        is AdaptyResult.Error -> {
                            Timber.e("[PAYWALL] Purchase failed: ${result.error.message}")
                            result.error.message ?: "Purchase failed"
                        }
                    }
                )
            } catch (e: Exception) {
                Timber.e(e, "[PAYWALL] Exception during purchase")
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
        Timber.d("[PAYWALL] Starting subscription update - new product: ${product.vendorProductId}, current: ${currentSubscription.vendorProductId}")
        _uiState.value = _uiState.value.copy(isPurchasing = true)
        
        viewModelScope.launch {
            try {
                val vendorProductId: String
                val basePlanId: String?
                currentSubscription.vendorProductId.split(":").let { parts ->
                    vendorProductId = parts[0]
                    basePlanId = parts.getOrNull(1)
                }
                Timber.d("[PAYWALL] Current subscription details - vendorProductId: $vendorProductId, basePlanId: $basePlanId")

                if (vendorProductId == product.vendorProductId && 
                    basePlanId == product.subscriptionDetails?.basePlanId) {
                    Timber.w("[PAYWALL] Attempted to change to same product")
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
                Timber.d("[PAYWALL] Created purchase parameters for subscription update")

                val result = makePurchaseSuspend(activity, product, purchaseParams)
                Timber.d("[PAYWALL] Subscription update result: $result")
                _uiState.value = _uiState.value.copy(
                    isPurchasing = false,
                    purchaseResult = when (result) {
                        is AdaptyResult.Success -> {
                            Timber.d("[PAYWALL] Subscription updated successfully")
                            "Subscription updated successfully"
                        }
                        is AdaptyResult.Error -> {
                            Timber.e("[PAYWALL] Subscription update failed: ${result.error.message}")
                            result.error.message ?: "Subscription update failed"
                        }
                    }
                )
            } catch (e: Exception) {
                Timber.e(e, "[PAYWALL] Exception during subscription update")
                _uiState.value = _uiState.value.copy(
                    isPurchasing = false,
                    purchaseResult = "Subscription update failed: ${e.message}"
                )
            }
        }
    }

    fun restorePurchases() {
        Timber.d("[PAYWALL] Starting to restore purchases")
        _uiState.value = _uiState.value.copy(isRestoring = true)
        
        viewModelScope.launch {
            try {
                val result = restorePurchasesSuspend()
                Timber.d("[PAYWALL] Restore purchases result: $result")
                _uiState.value = _uiState.value.copy(
                    isRestoring = false,
                    restoreResult = when (result) {
                        is AdaptyResult.Success -> {
                            Timber.d("[PAYWALL] Purchases restored successfully")
                            "Purchases restored successfully"
                        }
                        is AdaptyResult.Error -> {
                            Timber.e("[PAYWALL] Restore purchases failed: ${result.error.message}")
                            result.error.message ?: "Restore failed"
                        }
                    }
                )
            } catch (e: Exception) {
                Timber.e(e, "[PAYWALL] Exception during restore purchases")
                _uiState.value = _uiState.value.copy(
                    isRestoring = false,
                    restoreResult = "Restore failed: ${e.message}"
                )
            }
        }
    }

    fun clearMessages() {
        Timber.d("[PAYWALL] Clearing all messages")
        _uiState.value = _uiState.value.copy(
            purchaseResult = null,
            restoreResult = null,
            error = null
        )
    }

    private suspend fun getPaywall(placementId: String): AdaptyPaywall? =
        suspendCancellableCoroutine { continuation ->
            Timber.d("[PAYWALL] Requesting paywall from Adapty SDK for placementId: $placementId")
            Adapty.getPaywall(placementId) { result ->
                when (result) {
                    is AdaptyResult.Success -> {
                        Timber.d("[PAYWALL] Adapty.getPaywall SUCCESS - received paywall: ${result.value.placement.id}")
                        continuation.resume(result.value)
                    }
                    is AdaptyResult.Error -> {
                        Timber.e("[PAYWALL] Adapty.getPaywall ERROR - ${result.error.message}")
                        continuation.resume(null)
                    }
                }
            }
        }

    private suspend fun getPaywallProducts(paywall: AdaptyPaywall): List<AdaptyPaywallProduct> =
        suspendCancellableCoroutine { continuation ->
            Timber.d("[PAYWALL] Requesting paywall products from Adapty SDK for paywall: ${paywall.placement.id}")
            Adapty.getPaywallProducts(paywall) { result ->
                when (result) {
                    is AdaptyResult.Success -> {
                        Timber.d("[PAYWALL] Adapty.getPaywallProducts SUCCESS - received ${result.value.size} products")
                        continuation.resume(result.value)
                    }
                    is AdaptyResult.Error -> {
                        Timber.e("[PAYWALL] Adapty.getPaywallProducts ERROR - message: ${result.error. message}, original error: ${result.error.originalError}, code: ${result.error.adaptyErrorCode}")
                        continuation.resume(emptyList())
                    }
                }
            }
        }

    private suspend fun getViewConfiguration(paywall: AdaptyPaywall): AdaptyUI.LocalizedViewConfiguration? =
        suspendCancellableCoroutine { continuation ->
            Timber.d("[PAYWALL] Requesting view configuration from AdaptyUI for paywall: ${paywall.placement.id}")
            AdaptyUI.getViewConfiguration(paywall) { result ->
                when (result) {
                    is AdaptyResult.Success -> {
                        Timber.d("[PAYWALL] AdaptyUI.getViewConfiguration SUCCESS - view configuration received")
                        continuation.resume(result.value)
                    }
                    is AdaptyResult.Error -> {
                        Timber.e("[PAYWALL] AdaptyUI.getViewConfiguration ERROR - ${result.error.message}")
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
            Timber.d("[PAYWALL] Making purchase - product: ${product.vendorProductId}, hasParams: ${purchaseParams != null}")
            if (purchaseParams != null) {
                Adapty.makePurchase(activity, product, purchaseParams) { result ->
                    Timber.d("[PAYWALL] Adapty.makePurchase (with params) completed with result: $result")
                    continuation.resume(result)
                }
            } else {
                Adapty.makePurchase(activity, product) { result ->
                    Timber.d("[PAYWALL] Adapty.makePurchase (no params) completed with result: $result")
                    continuation.resume(result)
                }
            }
        }

    private suspend fun restorePurchasesSuspend(): AdaptyResult<Any> =
        suspendCancellableCoroutine { continuation ->
            Timber.d("[PAYWALL] Calling Adapty.restorePurchases")
            Adapty.restorePurchases { result ->
                Timber.d("[PAYWALL] Adapty.restorePurchases completed with result: $result")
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