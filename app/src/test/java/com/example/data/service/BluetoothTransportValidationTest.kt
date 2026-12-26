package com.example.data.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BluetoothTransportValidationTest {


    @Test
    fun `accepts selfie payload only when size face count and sha256 match`() {
        val bytes = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0x01, 0x02, 0xFF.toByte(), 0xD9.toByte())
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }

        assertEquals(true, isValidBluetoothSelfiePayload(bytes, digest, 2))
        assertEquals(false, isValidBluetoothSelfiePayload(bytes, digest.uppercase(), 1))
        assertEquals(false, isValidBluetoothSelfiePayload(bytes, "0".repeat(64), 2))
        assertEquals(false, isValidBluetoothSelfiePayload(byteArrayOf(), digest, 2))
        assertEquals(false, isValidBluetoothSelfiePayload(byteArrayOf(1, 2, 3, 4, 5), digest, 2))
        assertEquals(false, isValidBluetoothSelfiePayload(
            byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 1, 2), digest, 2
        ))
        val badDigest = java.security.MessageDigest.getInstance("SHA-256").digest(byteArrayOf(1,2,3,4,5))
            .joinToString("") { "%02x".format(it) }
        assertEquals(false, isValidBluetoothSelfiePayload(bytes, badDigest, 2))
        assertEquals(false, isValidBluetoothSelfiePayload(
            ByteArray(MAX_BLUETOOTH_SELFIE_IMAGE_BYTES + 1), digest, 2
        ))
    }

    @Test
    fun `selfie base64 limit fits inside the maximum transport frame`() {
        assertEquals(true, MAX_BLUETOOTH_SELFIE_BASE64_CHARS < 12 * 1024 * 1024)
        assertEquals(11_184_812, MAX_BLUETOOTH_SELFIE_BASE64_CHARS)
    }

    @Test
    fun `session identifiers are bounded and reject control characters`() {
        assertEquals("session-1", strictBluetoothSessionId("session-1"))
        assertNull(strictBluetoothSessionId("x".repeat(129)))
        assertNull(strictBluetoothSessionId("session\nforged"))
        assertNull(strictBluetoothSessionId("session\u0000forged"))
    }

    @Test
    fun `sha256 parser accepts only exact typed hexadecimal digests`() {
        val digest = "a".repeat(64)
        assertEquals(digest, isValidBluetoothSha256(digest))
        assertEquals(digest.uppercase(), isValidBluetoothSha256(digest.uppercase()))
        assertNull(isValidBluetoothSha256(null))
        assertNull(isValidBluetoothSha256(123))
        assertNull(isValidBluetoothSha256("a".repeat(63)))
        assertNull(isValidBluetoothSha256("g".repeat(64)))
    }

    @Test
    fun `accepts only nonblank string session identifiers`() {
        assertEquals("SES-VALID-001", strictBluetoothSessionId("SES-VALID-001"))
        assertNull(strictBluetoothSessionId(null))
        assertNull(strictBluetoothSessionId(""))
        assertNull(strictBluetoothSessionId("   "))
    }

    @Test
    fun `rejects nonstring session identifiers instead of coercing them`() {
        assertNull(strictBluetoothSessionId(123))
        assertNull(strictBluetoothSessionId(123L))
        assertNull(strictBluetoothSessionId(true))
        assertNull(strictBluetoothSessionId(123.0))
    }

    @Test
    fun `bounded text rejects oversized and control character fields`() {
        assertEquals("short", strictBluetoothBoundedText("short", 10))
        assertEquals("", strictBluetoothBoundedText("", 10, allowEmpty = true))
        assertEquals("line\ncontinued", strictBluetoothBoundedText("line\ncontinued", 30, allowLineBreaks = true))
        assertNull(strictBluetoothBoundedText(null, 10))
        assertNull(strictBluetoothBoundedText(42, 10))
        assertNull(strictBluetoothBoundedText("x".repeat(11), 10))
        assertNull(strictBluetoothBoundedText("bad\nvalue", 20))
    }

    @Test
    fun `accepts only nonblank typed text values`() {
        assertEquals("peer-installation", strictBluetoothText("peer-installation"))
        assertNull(strictBluetoothText(null))
        assertNull(strictBluetoothText(""))
        assertNull(strictBluetoothText("   "))
        assertNull(strictBluetoothText(42))
        assertNull(strictBluetoothText(true))
    }

    @Test
    fun `accepts only nonnegative integral timestamp values`() {
        assertEquals(0L, strictBluetoothNonNegativeLong(0))
        assertEquals(42L, strictBluetoothNonNegativeLong(42L))
        assertNull(strictBluetoothNonNegativeLong(null))
        assertNull(strictBluetoothNonNegativeLong("42"))
        assertNull(strictBluetoothNonNegativeLong(-1L))
        assertNull(strictBluetoothNonNegativeLong(1.5))
        assertNull(strictBluetoothNonNegativeLong(Double.NaN))
    }

    @Test
    fun `accepts only finite coordinates inside geographic bounds`() {
        assertEquals(19.076, strictBluetoothFiniteDouble(19.076, -90.0, 90.0)!!, 0.000001)
        assertEquals(72.8777, strictBluetoothFiniteDouble(72.8777, -180.0, 180.0)!!, 0.000001)
        assertNull(strictBluetoothFiniteDouble(null, -90.0, 90.0))
        assertNull(strictBluetoothFiniteDouble("19.076", -90.0, 90.0))
        assertNull(strictBluetoothFiniteDouble(Double.NaN, -90.0, 90.0))
        assertNull(strictBluetoothFiniteDouble(Double.POSITIVE_INFINITY, -90.0, 90.0))
        assertNull(strictBluetoothFiniteDouble(91.0, -90.0, 90.0))
        assertNull(strictBluetoothFiniteDouble(-181.0, -180.0, 180.0))
    }

    @Test
    fun `accepts only positive integral version numbers within integer range`() {
        assertEquals(4, strictBluetoothPositiveInt(4))
        assertEquals(4, strictBluetoothPositiveInt(4L))
        assertEquals(4, strictBluetoothPositiveInt(4.0))
        assertNull(strictBluetoothPositiveInt(null))
        assertNull(strictBluetoothPositiveInt("4"))
        assertNull(strictBluetoothPositiveInt(0))
        assertNull(strictBluetoothPositiveInt(-1))
        assertNull(strictBluetoothPositiveInt(4.5))
        assertNull(strictBluetoothPositiveInt(Int.MAX_VALUE.toLong() + 1L))
    }
}
