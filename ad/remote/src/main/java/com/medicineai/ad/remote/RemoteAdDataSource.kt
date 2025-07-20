package com.medicineai.ad.remote

import com.burkido.core.domain.result.DataError
import com.burkido.core.domain.result.Result

interface RemoteAdDataSource {
    suspend fun fetchAdUnitId(adName: String): Result<AdResponse, DataError.Network>
}