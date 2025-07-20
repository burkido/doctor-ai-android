package com.burkido.core.datastore.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.inject.Inject
import javax.inject.Named

/**
 * AesCipherProvider is responsible for providing AES encryption and decryption capabilities.
 * It manages the creation and retrieval of AES keys stored in the Android Keystore system.
 *
 * @property keyName The name of the key used for encryption and decryption.
 * @property keyStore The KeyStore instance used to manage cryptographic keys.
 * @property keyStoreName The name of the KeyStore provider.
 */
class AesCipherProvider @Inject constructor(
    @Named(SecurityModule.KEY_NAME) private val keyName: String,
    private val keyStore: KeyStore,
    @Named(SecurityModule.KEY_STORE_NAME) private val keyStoreName: String
) : CipherProvider {

    /**
     * Provides a Cipher instance configured with the AES transformation.
     *
     * @return A Cipher instance for AES encryption/decryption.
     */
    override fun getCipher(): Cipher = Cipher.getInstance(TRANSFORMATION)

    override fun getOrCreateKey(): SecretKey {
        // Attempt to retrieve an existing key from the KeyStore
        val existingKey = keyStore
            .getEntry(keyName, null) as? KeyStore.SecretKeyEntry

        if (existingKey != null) {
            return existingKey.secretKey
        }

        // If the key doesn't exist, generate a new one
        return generateKey()
    }

    private fun generateKey(): SecretKey =
        KeyGenerator.getInstance(ALGORITHM, keyStoreName)
            .apply { init(keyGenParams) }
            .generateKey()

    private val keyGenParams =
        KeyGenParameterSpec.Builder(
            keyName,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(BLOCK_MODE)
            .setEncryptionPaddings(PADDING)
            .setRandomizedEncryptionRequired(true)
            .setUserAuthenticationRequired(false)
            .setKeySize(256) // Explicitly set key size for consistency
            .build()

    companion object {
        const val ALGORITHM = KeyProperties.KEY_ALGORITHM_AES
        const val BLOCK_MODE = KeyProperties.BLOCK_MODE_CBC
        const val PADDING = KeyProperties.ENCRYPTION_PADDING_PKCS7
        const val TRANSFORMATION = "$ALGORITHM/$BLOCK_MODE/$PADDING"
    }
}
