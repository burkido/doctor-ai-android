package com.medicineai.paywall.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adapty.Adapty
import com.adapty.models.AdaptyPaywall
import com.adapty.models.AdaptyPaywallProduct
import com.adapty.ui.AdaptyUI
import com.adapty.utils.AdaptyResult
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.medicineai.paywall.domain.PaywallRepository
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
class PaywallViewModel @Inject constructor(
    private val paywallRepository: PaywallRepository,
    private val secureAuthDatastoreProvider: SecureAuthDatastoreProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaywallState())
    val uiState: StateFlow<PaywallState> = _uiState.asStateFlow()

    fun loadPaywall(placementId: String) {
        Timber.d("[PAYWALL] Starting to load paywall with placementId: $placementId")
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            try {
                Timber.d("[PAYWALL] Calling getPaywall for placementId: $placementId")
                val paywall = fetchPaywall(placementId)
                if (paywall != null) {
                    Timber.d("[PAYWALL] Paywall loaded successfully: ${paywall.placement.id}, hasViewConfiguration: ${paywall.hasViewConfiguration}")

                    Timber.d("[PAYWALL] Loading paywall products...")
                    val products = fetchPaywallProducts(paywall)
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

    fun notifyServerForSuccessfulPurchase() {
        viewModelScope.launch {
            val userId = secureAuthDatastoreProvider.readValue().userId

            val result = paywallRepository.notifyUserSubscriptionStatus()
            Timber.d("[PAYWALL] Notifying server for successful purchase for userId: $userId, result: $result")
        }
    }

    private fun loadViewConfiguration() {
        val paywall = _uiState.value.paywall ?: return
        Timber.d("[PAYWALL] Loading view configuration for paywall: ${paywall.placement.id}")

        viewModelScope.launch {
            try {
                val viewConfig = fetchViewConfiguration(paywall)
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

    private suspend fun fetchPaywall(placementId: String): AdaptyPaywall? =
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

    private suspend fun fetchPaywallProducts(paywall: AdaptyPaywall): List<AdaptyPaywallProduct> =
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

    private suspend fun fetchViewConfiguration(paywall: AdaptyPaywall): AdaptyUI.LocalizedViewConfiguration? =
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
}