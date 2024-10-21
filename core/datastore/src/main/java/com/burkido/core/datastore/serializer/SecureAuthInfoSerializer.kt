package com.burkido.core.datastore.serializer

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import com.burkido.core.datastore.security.Crypto
import com.medicineai.core.datastoreproto.AuthInfoOuterClass.AuthInfo
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

class SecureSimpleDataSerializer(private val crypto: Crypto) : Serializer<AuthInfo> {

    override val defaultValue: AuthInfo
        get() = AuthInfo.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): AuthInfo {
        return try {
            val decryptedBytes = crypto.decrypt(input)
            AuthInfo.parseFrom(decryptedBytes)
        } catch (exception: IOException) {
            exception.printStackTrace()
            defaultValue
        }
    }

    override suspend fun writeTo(
        t: AuthInfo,
        output: OutputStream
    ) {
        val rawBytes = t.toByteArray()
        crypto.encrypt(rawBytes, output)
    }
}