package com.jebengokree.pos.util

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Utilitas keamanan untuk hashing dan verifikasi PIN/password pengguna
 * menggunakan PBKDF2WithHmacSHA256 dengan salt acak 16-byte.
 */
object SecurityUtils {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    fun hashCredential(rawPinOrPassword: String): String {
        require(rawPinOrPassword.isNotEmpty()) { "PIN tidak boleh kosong" }
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val hash = pbkdf2(rawPinOrPassword.toCharArray(), salt)
        val encoder = Base64.getEncoder()
        return "${encoder.encodeToString(salt)}:${encoder.encodeToString(hash)}"
    }

    fun verifyCredential(rawPinOrPassword: String, storedHash: String): Boolean {
        if (rawPinOrPassword.isEmpty()) return false
        val parts = storedHash.split(":")
        if (parts.size != 2) return false
        return try {
            val decoder = Base64.getDecoder()
            val salt = decoder.decode(parts[0])
            val expectedHash = decoder.decode(parts[1])
            val actualHash = pbkdf2(rawPinOrPassword.toCharArray(), salt)
            MessageDigest.isEqual(expectedHash, actualHash)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun pbkdf2(chars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_LENGTH_BITS)
        return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
    }
}
