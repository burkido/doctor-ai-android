package com.burkido.core.datastore.security

import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.inject.Inject

class CryptoImpl @Inject constructor(
    private val cipherProvider: CipherProvider
) : Crypto {

    override fun encrypt(bytes: ByteArray): ByteArray {
        val cipher = cipherProvider.getCipher()
        cipher.init(Cipher.ENCRYPT_MODE, cipherProvider.getOrCreateKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(bytes)
        return iv + encrypted
    }

    override fun decrypt(bytes: ByteArray): ByteArray {
        val cipher = cipherProvider.getCipher()
        val iv = bytes.copyOfRange(0, cipher.blockSize)
        val data = bytes.copyOfRange(cipher.blockSize, bytes.size)
        cipher.init(Cipher.DECRYPT_MODE, cipherProvider.getOrCreateKey(), IvParameterSpec(iv))
        return cipher.doFinal(data)
    }
}