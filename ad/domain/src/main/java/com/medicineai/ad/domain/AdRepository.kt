package com.medicineai.ad.domain

import kotlinx.coroutines.flow.Flow

interface AdRepository {

    suspend fun fetchAdUnitId(adName: String): String

    fun fetchAdUnitIdStream(adName: String): Flow<String>

    suspend fun getAllAds(): List<AdInfo>

    fun getAllAdsStream(): Flow<List<AdInfo>>

    suspend fun deleteAd(adName: String)

    suspend fun forceRefreshAd(adName: String): String

    suspend fun isAdOutdated(adName: String): Boolean
}
