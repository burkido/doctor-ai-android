package com.burkido.core.datastore

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SecureAdDataStoreProviderImpl @Inject constructor(
    private val dataStore: DataStore<AdList>,
) : SecureAdDataStoreProvider {

    override suspend fun addAd(adInfo: AdInfo) {
        dataStore.updateData { adList ->
            val currentAds = adList.ads.toMutableSet()
            currentAds.add(adInfo)
            adList.copy(ads = currentAds)
        }
    }

    override suspend fun updateAd(adInfo: AdInfo) {
        dataStore.updateData { adList ->
            val currentAds = adList.ads.toMutableSet()
            // Remove the old ad with the same name (if it exists)
            currentAds.removeIf { it.name == adInfo.name }
            // Add the new ad info
            currentAds.add(adInfo)
            adList.copy(ads = currentAds)
        }
    }

    override suspend fun getAd(adName: String): AdInfo? {
        val adList = dataStore.data.first()
        return adList.ads.find { it.name == adName }
    }

    override suspend fun getAllAds(): List<AdInfo> {
        return dataStore.data.first().ads.toList()
    }

    override suspend fun deleteAd(adName: String) {
        dataStore.updateData { adList ->
            val filteredAds = adList.ads.filterNot { it.name == adName }.toSet()
            adList.copy(ads = filteredAds)
        }
    }

    override fun getAdStream(adName: String): Flow<AdInfo?> {
        return dataStore.data.map { adList ->
            adList.ads.find { it.name == adName }
        }
    }

    override fun getAllAdsStream(): Flow<List<AdInfo>> {
        return dataStore.data.map { it.ads.toList() }
    }
}