package com.medicineai.ad.data

import com.medicineai.ad.domain.AdInfo
import com.burkido.core.datastore.AdInfo as DataStoreAdInfo

fun DataStoreAdInfo.toDomainModel(): AdInfo {
    return AdInfo(
        adUnitId = this.adUnitId,
        name = this.name,
        lastUpdated = this.lastUpdated
    )
}