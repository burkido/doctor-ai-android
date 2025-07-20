package com.burkido.core.datastore

import kotlinx.coroutines.flow.Flow

interface SecureAdDataStoreProvider {
    suspend fun addAd(adInfo: AdInfo)
    suspend fun updateAd(adInfo: AdInfo)
    suspend fun getAd(adName: String): AdInfo?
    suspend fun getAllAds(): List<AdInfo>
    suspend fun deleteAd(adName: String)
    fun getAdStream(adName: String): Flow<AdInfo?>
    fun getAllAdsStream(): Flow<List<AdInfo>>
}