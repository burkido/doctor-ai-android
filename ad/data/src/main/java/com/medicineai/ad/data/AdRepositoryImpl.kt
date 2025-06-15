package com.medicineai.ad.data

import com.burkido.core.domain.result.Result
import com.medicineai.ad.domain.AdInfo
import com.medicineai.ad.domain.AdRepository
import com.medicineai.ad.local.LocalAdDataSource
import com.medicineai.ad.remote.RemoteAdDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject

class AdRepositoryImpl @Inject constructor(
    private val localAdDataSource: LocalAdDataSource,
    private val remoteAdDataSource: RemoteAdDataSource
) : AdRepository {

    companion object {
        private const val REFRESH_THRESHOLD_MS = 24 * 60 * 60 * 1000L   // 24 hours
    }

    override suspend fun fetchAdUnitId(adName: String): String {
        val localAd = localAdDataSource.getAllAds().firstOrNull { it.name == adName }

        if (localAd != null && isAdFresh(localAd.lastUpdated)) {
            Timber.d("Using cached ad unit ID: ${localAd.adUnitId}")
            return localAd.adUnitId
        }

        return fetchRemoteAdUnitId(adName)
    }

    override fun fetchAdUnitIdStream(adName: String): Flow<String> = flow {
        emit("1")
        val localAd = localAdDataSource.getAllAds().firstOrNull { it.name == adName }

        if (isAdOutdated(adName)) {
            Timber.d("Fetching fresh ad unit ID for: $adName")
            val adUnitId = fetchRemoteAdUnitId(adName)
            emit(adUnitId)
        } else {
            Timber.d("Using cached ad unit ID: ${localAd!!.adUnitId}")
            emit(localAd.adUnitId)
        }
    }.catch { error ->
        Timber.e("Error in fetchAdUnitIdFlow: $error")
        localAdDataSource
            .getAdUnitId(adName)
            ?.let { emit(it) } ?: emit("")
    }

    override suspend fun getAllAds(): List<AdInfo> {
        return localAdDataSource.getAllAds().map { it.toDomainModel() }
    }

    override fun getAllAdsStream(): Flow<List<AdInfo>> {
        return localAdDataSource.getAllAdsStream().map { adInfoList ->
            adInfoList.map { it.toDomainModel() }
        }
    }

    override suspend fun deleteAd(adName: String) {
        localAdDataSource.deleteAd(adName)
        Timber.d("Deleted ad: $adName")
    }

    override suspend fun forceRefreshAd(adName: String): String {
        Timber.d("Force refreshing ad: $adName")
        return fetchRemoteAdUnitId(adName)
    }

    override suspend fun isAdOutdated(adName: String): Boolean {
        val localAd = localAdDataSource.getAllAds().firstOrNull { it.name == adName }
        return localAd == null || !isAdFresh(localAd.lastUpdated)
    }

    private suspend fun fetchRemoteAdUnitId(adName: String): String {
        Timber.d("Fetching ad unit ID from remote source for ad: $adName")
        return when (val result = remoteAdDataSource.fetchAdUnitId(adName)) {
            is Result.Success -> {
                val adUnitId = result.data.adUnitId
                localAdDataSource.saveAdUnitId(adName, adUnitId)
                adUnitId
            }
            is Result.Failure -> {
                Timber.e("Failed to fetch ad unit ID for $adName: ${result.error}")
                localAdDataSource.getAdUnitId(adName) ?: ""
            }
        }
    }

    private fun isAdFresh(lastUpdated: Long): Boolean {
        val currentTime = System.currentTimeMillis()
        val age = currentTime - lastUpdated
        return age < REFRESH_THRESHOLD_MS
    }
}