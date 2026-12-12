package com.winner.vpn.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Stores the serialized configuration collection as AES-256-GCM ciphertext.
 *
 * The Android Keystore key is non-exportable. Only ciphertext is written to
 * SharedPreferences; callers must never log the plaintext or share-link values.
 */
class SecureConfigStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )

    @Synchronized
    fun save(serializedConfigs: String) {
        require(serializedConfigs.isNotBlank()) { "Configuration data must not be empty" }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        cipher.updateAAD(AAD)
        val ciphertext = cipher.doFinal(serializedConfigs.toByteArray(Charsets.UTF_8))
        val encoded = listOf(
            FORMAT_VERSION,
            Base64.encodeToString(cipher.iv, Base64.NO_WRAP),
            Base64.encodeToString(ciphertext, Base64.NO_WRAP)
        ).joinToString(DELIMITER)
        check(preferences.edit().putString(STORAGE_KEY, encoded).commit()) {
            "Unable to persist encrypted configuration data"
        }
    }

    @Synchronized
    fun load(): String? {
        val encoded = preferences.getString(STORAGE_KEY, null) ?: return null
        val parts = encoded.split(DELIMITER)
        require(parts.size == 3 && parts[0] == FORMAT_VERSION) {
            "Unsupported or malformed encrypted configuration data"
        }
        val iv = Base64.decode(parts[1], Base64.NO_WRAP)
        val ciphertext = Base64.decode(parts[2], Base64.NO_WRAP)
        require(iv.size == GCM_IV_LENGTH_BYTES) { "Invalid encrypted configuration data" }

        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            cipher.updateAAD(AAD)
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: AEADBadTagException) {
            throw IllegalStateException("Encrypted configuration data failed authentication")
        }
    }

    @Synchronized
    fun clear() {
        check(preferences.edit().remove(STORAGE_KEY).commit()) {
            "Unable to clear encrypted configuration data"
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setKeySize(256)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val PREFERENCES_NAME = "winner_secure_configs"
        const val STORAGE_KEY = "encrypted_payload"
        const val KEY_ALIAS = "com.winner.vpn.configs.aes256gcm.v1"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val FORMAT_VERSION = "v1"
        const val DELIMITER = ":"
        const val GCM_IV_LENGTH_BYTES = 12
        const val GCM_TAG_LENGTH_BITS = 128
        val AAD = "WiNNER-VPN/configs/v1".toByteArray(Charsets.UTF_8)
    }
}
