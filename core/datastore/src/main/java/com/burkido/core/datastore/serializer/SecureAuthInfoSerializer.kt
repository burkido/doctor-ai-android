package com.burkido.core.datastore.serializer

import androidx.datastore.core.Serializer
import com.burkido.core.datastore.AuthInfo
import com.burkido.core.datastore.security.Crypto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream
import java.util.Base64

class SecureSimpleDataSerializer(private val crypto: Crypto) : Serializer<AuthInfo> {
    override val defaultValue: AuthInfo
        get() = AuthInfo(
            accessToken = "",
            refreshToken = "",
            userId = "",
            isPremium = false,
            remainingCredits = 0
        )

    override suspend fun readFrom(input: InputStream): AuthInfo {
        val encryptedBytes = withContext(Dispatchers.IO) {  // TODO: Inject dispatcher
            input.use { it.readBytes() }
        }
        val encryptedBytesDecoded = Base64.getDecoder().decode(encryptedBytes)
        val decryptedBytes = crypto.decrypt(encryptedBytesDecoded)
        val decodedJsonString = decryptedBytes.decodeToString()
        return Json.decodeFromString(decodedJsonString)
    }

    override suspend fun writeTo(t: AuthInfo, output: OutputStream) {
        val json = Json.encodeToString(t)
        val bytes = json.toByteArray()
        val encryptedBytes = crypto.encrypt(bytes)
        val encryptedBytesBase64 = Base64.getEncoder().encode(encryptedBytes)
        withContext(Dispatchers.IO) {
            output.use {
                it.write(encryptedBytesBase64)
            }
        }
    }
}