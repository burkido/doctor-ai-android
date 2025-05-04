package com.medicineai.ad.domain

interface AdRepository {
    suspend fun fetchAdUnitId(): String
}