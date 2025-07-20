package com.medicineai.ad.local

import com.burkido.core.datastore.AdInfo
import com.burkido.core.datastore.SecureAdDataStoreProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DataStoreLocalAdDataSource @Inject constructor(
    private val secureAdDataStoreProvider: SecureAdDataStoreProvider
) : LocalAdDataSource {

    override suspend fun saveAdUnitId(adName: String, adUnitId: String) {
        val adInfo = AdInfo(
            adUnitId = adUnitId,
            name = adName,
            lastUpdated = System.currentTimeMillis()
        )
        secureAdDataStoreProvider.addAd(adInfo)
    }

    override suspend fun getAdUnitId(adName: String): String? {
        return secureAdDataStoreProvider.getAd(adName)?.adUnitId
    }

    override fun getAdUnitIdStream(adName: String): Flow<String?> {
        return secureAdDataStoreProvider.getAdStream(adName).map { ad -> ad?.adUnitId }
    }
    
    override suspend fun getAllAds(): List<AdInfo> {
        return secureAdDataStoreProvider.getAllAds()
    }
    
    override fun getAllAdsStream(): Flow<List<AdInfo>> {
        return secureAdDataStoreProvider.getAllAdsStream()
    }
    
    override suspend fun deleteAd(adName: String) {
        secureAdDataStoreProvider.deleteAd(adName)
    }
    
    override suspend fun updateAd(adName: String, adUnitId: String) {
        val adInfo = AdInfo(
            adUnitId = adUnitId,
            name = adName,
            lastUpdated = System.currentTimeMillis()
        )
        secureAdDataStoreProvider.updateAd(adInfo)
    }
}