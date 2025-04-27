package com.burkido.chat.presentation.components

import android.app.Activity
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
    private val context: Activity,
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
        if (!isPremium && rewardedAd == null && !isAdLoading) {
            isAdLoading = true
            val adRequest = AdManagerAdRequest.Builder().build()
            
            RewardedAd.load(
                context,
                adUnitId,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        rewardedAd = null
                        isAdLoading = false
                    }

                    override fun onAdLoaded(ad: RewardedAd) {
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
        showAdTrigger = true
    }

    fun handleAdShow(): Boolean {
        if (!showAdTrigger) return false
        
        rewardedAd?.let { ad ->
            ad.show(context) { rewardItem ->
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
    val activity = androidx.activity.compose.LocalActivity.current
        ?: throw IllegalStateException("LocalActivity not available")

    return remember(adUnitId, isPremium) {
        AdHandler(
            context = activity,
            adUnitId = adUnitId,
            isPremium = isPremium,
            onRewardEarned = onRewardEarned
        )
    }
}