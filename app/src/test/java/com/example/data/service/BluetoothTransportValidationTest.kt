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
}
