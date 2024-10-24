package com.burkido.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DatastoreProviderImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : DatastoreProvider {

    override suspend fun <T : Any> setValue(key: String, value: T) {
        dataStore.edit { preferences ->
            when (value) {
                is String -> preferences[stringPreferencesKey(key)] = value
                is Boolean -> preferences[booleanPreferencesKey(key)] = value
                is Double -> preferences[doublePreferencesKey(key)] = value
                is Int -> preferences[intPreferencesKey(key)] = value
                is Float -> preferences[floatPreferencesKey(key)] = value
                is Long -> preferences[longPreferencesKey(key)] = value
                else -> throw IllegalArgumentException("Type not supported")
            }
        }
    }

    override fun readStringValueStream(key: String, defaultValue: String): Flow<String> {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey] ?: defaultValue }
    }

    override fun readBooleanValueStream(key: String, defaultValue: Boolean): Flow<Boolean> {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey]?.toBoolean() ?: defaultValue }
    }

    override fun readDoubleValueStream(key: String, defaultValue: Double): Flow<Double> {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey]?.toDouble() ?: defaultValue }
    }

    override fun readIntValueStream(key: String, defaultValue: Int): Flow<Int> {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey]?.toInt() ?: defaultValue }
    }

    override fun readFloatValueStream(key: String, defaultValue: Float): Flow<Float> {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey]?.toFloat() ?: defaultValue }
    }

    override fun readLongValueStream(key: String, defaultValue: Long): Flow<Long> {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey]?.toLong() ?: defaultValue }
    }

    override suspend fun readStringValue(key: String, defaultValue: String): String {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey] ?: defaultValue }
            .first()
    }

    override suspend fun readBooleanValue(key: String, defaultValue: Boolean): Boolean {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey]?.toBoolean() ?: defaultValue }
            .first()
    }

    override suspend fun readDoubleValue(key: String, defaultValue: Double): Double {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey]?.toDouble() ?: defaultValue }
            .first()
    }

    override suspend fun readIntValue(key: String, defaultValue: Int): Int {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey]?.toInt() ?: defaultValue }
            .first()
    }

    override suspend fun readFloatValue(key: String, defaultValue: Float): Float {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey]?.toFloat() ?: defaultValue }
            .first()
    }

    override suspend fun readLongValue(key: String, defaultValue: Long): Long {
        val preferenceKey = stringPreferencesKey(key)
        return dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it[preferenceKey]?.toLong() ?: defaultValue }
            .first()
    }

}