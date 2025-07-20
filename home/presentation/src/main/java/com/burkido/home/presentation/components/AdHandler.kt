package com.burkido.home.presentation.components

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.admanager.AdManagerAdRequest
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

@Stable
class AdHandler(
    private val context: Context,
    private val adUnitId: String,
    private val isPremium: Boolean,
    private val onRewardEarned: (Int) -> Unit
) {
    var rewardedAd by mutableStateOf<RewardedAd?>(null)
        private set
    
    var isAdLoading by mutableStateOf(false)
        private set
    
    var showAdTrigger by mutableStateOf(false)
        private set

    fun loadRewardedAd() {
        Log.d("AdHandler", "[AD HANDLER HOME] Loading rewarded ad, isPremium: $isPremium")
        if (!isPremium && rewardedAd == null && !isAdLoading) {
            Log.d("AdHandler", "[AD HANDLER HOME] Starting ad load process")
            isAdLoading = true
            val adRequest = AdManagerAdRequest.Builder().build()

            Log.d("AdHandler", "[AD HANDLER HOME] Requesting ad with unit ID: $adUnitId")
            RewardedAd.load(
                context,
                adUnitId,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        Log.d("AdHandler", "[AD HANDLER HOME] Failed to load ad: ${adError.message}")
                        rewardedAd = null
                        isAdLoading = false
                    }

                    override fun onAdLoaded(ad: RewardedAd) {
                        Log.d("AdHandler", "[AD HANDLER HOME] Ad loaded successfully")
                        rewardedAd = ad
                        isAdLoading = false
                        ad.fullScreenContentCallback = createFullScreenCallback()
                    }
                }
            )
        }
    }

    private fun createFullScreenCallback() = object : FullScreenContentCallback() {
        override fun onAdDismissedFullScreenContent() {
            rewardedAd = null
        }

        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
            rewardedAd = null
        }

        override fun onAdShowedFullScreenContent() {
            // Ad shown
        }
    }

    fun showAd() {
        Log.d("AdHandler", "[AD HANDLER HOME] Requesting to show ad")
        showAdTrigger = true
    }

    fun handleAdShow(): Boolean {
        if (!showAdTrigger) return false
        
        rewardedAd?.let { ad ->
            ad.show(context as Activity) { rewardItem ->
                val rewardAmount = rewardItem.amount
                onRewardEarned(rewardAmount)
            }
            showAdTrigger = false
            return true
        }
        
        showAdTrigger = false
        return false
    }
}

@Composable
fun rememberAdHandler(
    adUnitId: String,
    isPremium: Boolean,
    onRewardEarned: (Int) -> Unit
): AdHandler {
    val context = LocalContext.current

    return remember(adUnitId, isPremium) {
        AdHandler(
            context = context,
            adUnitId = adUnitId,
            isPremium = isPremium,
            onRewardEarned = onRewardEarned
        )
    }
}
