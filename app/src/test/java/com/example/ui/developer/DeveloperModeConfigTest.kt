package com.example.ui.developer

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeveloperModeConfigTest {
    @Test
    fun developerModeIsAvailableInAllBuildVariants() {
        assertTrue(DeveloperModeConfig.isDeveloperModeAllowed())
    }

    @Test
    fun localDeveloperCodeUnlocksOnlyWithExactEightDigitValue() {
        assertTrue(DeveloperModeConfig.isAccessCodeValid("12345678"))
        assertFalse(DeveloperModeConfig.isAccessCodeValid("1234567"))
        assertFalse(DeveloperModeConfig.isAccessCodeValid("87654321"))
        assertFalse(DeveloperModeConfig.isAccessCodeValid(""))
    }
}
