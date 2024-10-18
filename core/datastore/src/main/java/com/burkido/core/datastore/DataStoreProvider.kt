package com.burkido.core.datastore

import kotlinx.coroutines.flow.Flow

interface DataStoreProvider {
    suspend fun <T : Any> setValue(key: String, value: T)
    fun readStringValueStream(key: String, defaultValue: String): Flow<String>
    fun readBooleanValueStream(key: String, defaultValue: Boolean): Flow<Boolean>
    fun readDoubleValueStream(key: String, defaultValue: Double): Flow<Double>
    fun readIntValueStream(key: String, defaultValue: Int): Flow<Int>
    fun readFloatValueStream(key: String, defaultValue: Float): Flow<Float>
    fun readLongValueStream(key: String, defaultValue: Long): Flow<Long>
    suspend fun readStringValue(key: String, defaultValue: String): String
    suspend fun readBooleanValue(key: String, defaultValue: Boolean): Boolean
    suspend fun readDoubleValue(key: String, defaultValue: Double): Double
    suspend fun readIntValue(key: String, defaultValue: Int): Int
    suspend fun readFloatValue(key: String, defaultValue: Float): Float
    suspend fun readLongValue(key: String, defaultValue: Long): Long
}