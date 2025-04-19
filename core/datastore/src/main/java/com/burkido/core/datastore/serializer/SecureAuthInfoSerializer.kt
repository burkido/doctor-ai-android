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
        val encryptedBytes = withContext(Dispatchers.IO) {
            input.use { it.readBytes() }
        }
        
        if (encryptedBytes.isEmpty()) {
            return defaultValue
        }
        
        // Decode the Base64 data 
        val encryptedBytesDecoded = try {
            Base64.getDecoder().decode(encryptedBytes)
        } catch (e: IllegalArgumentException) {
            return defaultValue
        }
        
        // Decrypt the data
        val decryptedBytes = crypto.decrypt(encryptedBytesDecoded)
        
        if (decryptedBytes.isEmpty()) {
            return defaultValue
        }
        
        // Convert bytes to string and parse the JSON
        val jsonString = decryptedBytes.decodeToString()
        return try {
            Json.decodeFromString<AuthInfo>(jsonString)
        } catch (e: Exception) {
            defaultValue
        }
    }

    override suspend fun writeTo(t: AuthInfo, output: OutputStream) {
        // Convert the object to JSON
        val jsonString = Json.encodeToString(t)
        val jsonBytes = jsonString.toByteArray()
        
        // Encrypt the data
        val encryptedBytes = crypto.encrypt(jsonBytes)
        
        // Encode to Base64 for safe storage
        val encryptedBytesBase64 = Base64.getEncoder().encode(encryptedBytes)
        
        // Write to output stream
        withContext(Dispatchers.IO) {
            output.use { it.write(encryptedBytesBase64) }
        }
    }
}