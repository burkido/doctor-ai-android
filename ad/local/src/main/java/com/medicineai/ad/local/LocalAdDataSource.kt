package com.medicineai.ad.local

import com.burkido.core.datastore.AdInfo
import kotlinx.coroutines.flow.Flow

interface LocalAdDataSource {
    suspend fun saveAdUnitId(adName: String, adUnitId: String)
    suspend fun getAdUnitId(adName: String): String?
    fun getAdUnitIdStream(adName: String): Flow<String?>
    
    // New methods for multiple ads
    suspend fun getAllAds(): List<AdInfo>
    fun getAllAdsStream(): Flow<List<AdInfo>>
    suspend fun deleteAd(adName: String)
    suspend fun updateAd(adName: String, adUnitId: String)
}