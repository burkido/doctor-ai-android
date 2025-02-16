package com.burkido.core.datastore.security

import javax.crypto.Cipher

interface CipherProvider {
    val encryptCipher: Cipher
    fun decryptCipher(cipher: ByteArray): Cipher
}