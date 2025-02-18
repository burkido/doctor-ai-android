package com.burkido.core.datastore.security

import javax.crypto.Cipher
import javax.crypto.SecretKey

interface CipherProvider {
    fun getCipher(): Cipher
    fun getOrCreateKey(): SecretKey
}