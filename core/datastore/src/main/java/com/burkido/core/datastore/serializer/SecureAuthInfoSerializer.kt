package com.burkido.core.datastore.serializer

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.IOException
import androidx.datastore.core.Serializer
import com.burkido.core.datastore.di.AuthInfo
import com.burkido.core.datastore.security.Crypto
import java.io.InputStream
import java.io.OutputStream

//class SecureSimpleDataSerializer(private val crypto: Crypto) : Serializer<AuthInfo> {
//
//    override val defaultValue: AuthInfo
//        get() = AuthInfo("", "", "")
//
//    override suspend fun readFrom(input: InputStream): AuthInfo {
//        return if (input.available() != 0) {
//            try {
//
//                SimpleData.ADAPTER.decode(crypto.decrypt(input))
//            } catch (exception: IOException) {
//                throw CorruptionException("Cannot read proto", exception)
//            }
//        } else {
//            AuthInfo("", "", "")
//        }
//    }
//
//    override suspend fun writeTo(t: AuthInfo, output: OutputStream) {
//        crypto.encrypt(AuthInfo.ADAPTER.encode(t), output)
//    }
//}