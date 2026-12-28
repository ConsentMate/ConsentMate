package com.example.ui.developer

import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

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

    // PBKDF2-HMAC-SHA256 implemented with the Android-supported Mac API so this
    // verifier works on ConsentMate's minimum supported API level (24) as well.
    internal fun verifyPassphrase(
        candidate: String,
        saltHex: String,
        expectedHashHex: String,
        iterations: Int
    ): Boolean {
        if (candidate.isEmpty() || iterations < 1) return false
        val salt = decodeHex(saltHex) ?: return false
        val expected = decodeHex(expectedHashHex) ?: return false
        if (salt.size < 16 || expected.size != 32) return false

        val passwordBytes = candidate.toByteArray(Charsets.UTF_8)
        val block = ByteArray(salt.size + 4)
        System.arraycopy(salt, 0, block, 0, salt.size)
        block[block.size - 1] = 1

        var previousU: ByteArray? = null
        var derived: ByteArray? = null
        return try {
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec(passwordBytes, "HmacSHA256"))
            var u = mac.doFinal(block)
            previousU = u
            val accumulator = u.copyOf()
            derived = accumulator
            for (iteration in 2..iterations) {
                u = mac.doFinal(u)
                previousU = u
                for (index in accumulator.indices) {
                    accumulator[index] = (accumulator[index].toInt() xor u[index].toInt()).toByte()
                }
            }
            MessageDigest.isEqual(expected, accumulator)
        } catch (_: Exception) {
            false
        } finally {
            passwordBytes.fill(0)
            block.fill(0)
            previousU?.fill(0)
            derived?.fill(0)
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
