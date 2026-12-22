package com.example.data.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BluetoothTransportValidationTest {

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
