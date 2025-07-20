package com.burkido.core.datastore.security

import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.inject.Inject

/**
 * Implementation of the `Crypto` interface that provides encryption and decryption
 * functionality using a `CipherProvider` to manage cryptographic operations.
 *
 * @constructor Injects a `CipherProvider` instance to handle cipher and key management.
 * @param cipherProvider The provider responsible for creating and managing ciphers and keys.
 */
class CryptoImpl @Inject constructor(
    private val cipherProvider: CipherProvider
) : Crypto {

    /**
     * Encrypts the given byte array using a cipher and a secret key.
     * The initialization vector (IV) is prepended to the encrypted data
     * to allow proper decryption later.
     *
     * @param bytes The data to be encrypted as a byte array.
     * @return A byte array containing the IV followed by the encrypted data.
     *         Returns an empty byte array if the input is empty.
     */
    override fun encrypt(bytes: ByteArray): ByteArray {
        if (bytes.isEmpty()) {
            return ByteArray(0)
        }

        val cipher = cipherProvider.getCipher()
        val secretKey = cipherProvider.getOrCreateKey()
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)

        // Store the IV with the encrypted data
        val iv = cipher.iv
        val encrypted = cipher.doFinal(bytes)

        // Combine IV and encrypted data (IV needs to be stored for decryption)
        return iv + encrypted
    }

    /**
     * Decrypts the given byte array using a cipher and a secret key.
     * The method expects the input to contain the IV prepended to the encrypted data.
     *
     * @param bytes The data to be decrypted as a byte array.
     * @return A byte array containing the decrypted data.
     *         Returns an empty byte array if the input is empty or invalid.
     */
    override fun decrypt(bytes: ByteArray): ByteArray {
        if (bytes.isEmpty()) {
            return ByteArray(0)
        }

        val cipher = cipherProvider.getCipher()
        val blockSize = cipher.blockSize

        if (bytes.size <= blockSize) {
            return ByteArray(0)
        }

        // Extract the IV from the encrypted data
        val iv = bytes.copyOfRange(0, blockSize)
        val encryptedData = bytes.copyOfRange(blockSize, bytes.size)

        // Initialize cipher for decryption with the same IV used for encryption
        val secretKey = cipherProvider.getOrCreateKey()
        cipher.init(Cipher.DECRYPT_MODE, secretKey, IvParameterSpec(iv))

        return try {
            cipher.doFinal(encryptedData)
        } catch (e: Exception) {
            ByteArray(0)
        }
    }
}