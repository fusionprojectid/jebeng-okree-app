package com.jebengokree.pos.backup

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Enkripsi backup database menggunakan AES-256-GCM dengan kunci dari passphrase pemilik
 * (PBKDF2WithHmacSHA256), sehingga dapat di-restore di perangkat baru.
 */
object BackupCrypto {
    private const val SALT_LEN = 16
    private const val IV_LEN = 12
    private const val ITERATIONS = 20_000
    private const val KEY_BITS = 256
    private const val GCM_TAG_BITS = 128

    fun sha256Hex(data: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(data)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun encrypt(plainBytes: ByteArray, passphrase: String): ByteArray {
        require(passphrase.length >= 6) { "Passphrase minimal 6 karakter" }
        val rng = SecureRandom()
        val salt = ByteArray(SALT_LEN).also { rng.nextBytes(it) }
        val iv = ByteArray(IV_LEN).also { rng.nextBytes(it) }
        val key = deriveKey(passphrase, salt)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val cipherBytes = cipher.doFinal(plainBytes)

        // Format: [salt (16B)] + [iv (12B)] + [ciphertext]
        return salt + iv + cipherBytes
    }

    fun decrypt(encryptedBytes: ByteArray, passphrase: String): ByteArray {
        require(encryptedBytes.size > SALT_LEN + IV_LEN) { "File backup tidak valid" }
        val salt = encryptedBytes.copyOfRange(0, SALT_LEN)
        val iv = encryptedBytes.copyOfRange(SALT_LEN, SALT_LEN + IV_LEN)
        val cipherBytes = encryptedBytes.copyOfRange(SALT_LEN + IV_LEN, encryptedBytes.size)
        val key = deriveKey(passphrase, salt)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(cipherBytes)
    }

    private fun deriveKey(passphrase: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, ITERATIONS, KEY_BITS)
        val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, "AES")
    }
}
