package com.burkido.core.datastore.serializer

import androidx.datastore.core.Serializer
import com.burkido.core.datastore.AdInfo
import com.burkido.core.datastore.security.Crypto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.util.Base64

class SecureAdInfoSerializer(private val crypto: Crypto) : Serializer<AdInfo> {
    override val defaultValue: AdInfo
        get() = AdInfo(
            adUnitId = "",
            name = "",
            lastUpdated = 0L
        )

    override suspend fun readFrom(input: InputStream): AdInfo {
        val encryptedBytes = withContext(Dispatchers.IO) {
            input.use { it.readBytes() }
        }

        if (encryptedBytes.isEmpty()) {
            return defaultValue
        }

        val encryptedBytesDecoded = try {
            Base64.getDecoder().decode(encryptedBytes)
        } catch (e: IllegalArgumentException) {
            return defaultValue
        }

        val decryptedBytes = crypto.decrypt(encryptedBytesDecoded)

        if (decryptedBytes.isEmpty()) {
            return defaultValue
        }

        val jsonString = decryptedBytes.decodeToString()
        return try {
            Json.decodeFromString<AdInfo>(jsonString)
        } catch (e: Exception) {
            defaultValue
        }
    }

    override suspend fun writeTo(t: AdInfo, output: OutputStream) {
        val jsonString = Json.encodeToString(AdInfo.serializer(), t)
        val jsonBytes = jsonString.toByteArray()

        val encryptedBytes = crypto.encrypt(jsonBytes)

        val encryptedBytesBase64 = Base64.getEncoder().encode(encryptedBytes)

        withContext(Dispatchers.IO) {
            output.use { it.write(encryptedBytesBase64) }
        }
    }
}