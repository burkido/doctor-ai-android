package com.medicineai.ad.remote

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.Result
import com.burkido.core.network.post
import io.ktor.client.HttpClient
import javax.inject.Inject

class KtorRemoteAdDataSource @Inject constructor(
    private val httpClient: HttpClient,
) : RemoteAdDataSource {

    override suspend fun fetchAdUnitId(adName: String): Result<AdResponse, DataError.Network> {
        return httpClient.post<AdRequest, AdResponse>(
            route = "ads/unit-id",
            body = AdRequest(adName)
        )
    }
}