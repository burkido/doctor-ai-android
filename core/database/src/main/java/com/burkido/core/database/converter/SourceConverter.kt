package com.burkido.core.database.converter

import androidx.room.TypeConverter
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class SourceConverter {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromSourceList(sources: List<SourceForTypeConverter>): String {
        return json.encodeToString(sources)
    }

    @TypeConverter
    fun toSourceList(sourceString: String): List<SourceForTypeConverter> {
        return if (sourceString.isNotEmpty()) {
            try {
                json.decodeFromString(sourceString)
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
}

@Serializable
data class SourceForTypeConverter(
    val authors: String,
    val bookTitle: String,
    val source: String,
    val score: Double,
    val similarityPercentage: Double
)