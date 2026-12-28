package com.example.ui.developer

import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object DeveloperModeConfig {
    /**
     * Developer Mode is intentionally present in every distribution build.
     * It only enables isolated synthetic data paths; it never authorizes or
     * modifies a real participant session.
     */
    fun isDeveloperModeAllowed(): Boolean = true

    /** Production access is verified locally; the passcode itself is never packaged. */
    fun isAccessCodeValid(candidate: String): Boolean =
        candidate.length == 16 &&
            candidate.all { it in '0'..'9' } &&
            verifyPassphrase(
                candidate = candidate,
                saltHex = DeveloperAccessCode.saltHex,
                expectedHashHex = DeveloperAccessCode.verifierHex,
                iterations = DeveloperAccessCode.iterations
            )

    internal fun verifyPassphrase(
        candidate: String,
        saltHex: String,
        expectedHashHex: String,
        iterations: Int
    ): Boolean {
        if (candidate.isEmpty() || iterations < 1) return false
        val salt = decodeHex(saltHex) ?: return false
        val expected = decodeHex(expectedHashHex) ?: return false
        if (salt.size < 16 || expected.isEmpty()) return false

        val passwordChars = candidate.toCharArray()
        val spec = PBEKeySpec(passwordChars, salt, iterations, expected.size * 8)
        return try {
            val actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
            MessageDigest.isEqual(expected, actual)
        } catch (_: Exception) {
            false
        } finally {
            spec.clearPassword()
            passwordChars.fill('\u0000')
        }
    }

    private fun decodeHex(value: String): ByteArray? {
        if (value.isEmpty() || value.length % 2 != 0) return null
        if (value.any { it.digitToIntOrNull(16) == null }) return null
        return ByteArray(value.length / 2) { index ->
            val high = value[index * 2].digitToInt(16)
            val low = value[index * 2 + 1].digitToInt(16)
            ((high shl 4) or low).toByte()
        }
    }
}
