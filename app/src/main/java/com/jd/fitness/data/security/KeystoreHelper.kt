package com.jd.fitness.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts and decrypts sensitive local strings (e.g., Supabase anon key)
 * using an AES-256-GCM key stored in the Android Hardware-Backed Keystore.
 */
object KeystoreHelper {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "cadence_prefs_aes_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH = 128
    private const val PREFIX = "ENC_V1:"

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existingKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    fun encryptOrNull(plainText: String): String? {
        if (plainText.isBlank()) return ""
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val buffer = ByteBuffer.allocate(4 + iv.size + encrypted.size)
            buffer.putInt(iv.size)
            buffer.put(iv)
            buffer.put(encrypted)
            PREFIX + Base64.encodeToString(buffer.array(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    fun encrypt(plainText: String): String = encryptOrNull(plainText) ?: ""

    fun decryptOrNull(cipherText: String): String? {
        if (cipherText.isBlank()) return ""
        if (!cipherText.startsWith(PREFIX)) {
            // Legacy plaintext value before encryption upgrade
            return cipherText
        }
        return try {
            val raw = Base64.decode(cipherText.removePrefix(PREFIX), Base64.NO_WRAP)
            val buffer = ByteBuffer.wrap(raw)
            val ivLength = buffer.int
            if (ivLength <= 0 || ivLength > 32) return null
            val iv = ByteArray(ivLength)
            buffer.get(iv)
            val encrypted = ByteArray(buffer.remaining())
            buffer.get(encrypted)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_LENGTH, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    fun decrypt(cipherText: String): String = decryptOrNull(cipherText) ?: ""
}
