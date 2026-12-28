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
    fun debugCredentialIsAcceptedAndMalformedOrIncorrectCodesAreRejected() {
        assertTrue(DeveloperModeConfig.isAccessCodeValid(DeveloperAccessCode.value))
        assertFalse(DeveloperModeConfig.isAccessCodeValid("12345678"))
        assertFalse(DeveloperModeConfig.isAccessCodeValid("246813579135791"))
        assertFalse(DeveloperModeConfig.isAccessCodeValid("8765432109876543"))
        assertFalse(DeveloperModeConfig.isAccessCodeValid(""))
    }

    @Test
    fun pbkdf2VerifierUsesSaltAndRejectsWrongPassphrases() {
        val salt = "00112233445566778899aabbccddeeff"
        val verifier = "c1e2fe908b13d5fa1d99b40037eaf17a1fe506b80312337ce102e2480548bcd2"
        assertTrue(
            DeveloperModeConfig.verifyPassphrase(
                candidate = "2468135791357913",
                saltHex = salt,
                expectedHashHex = verifier,
                iterations = 310_000
            )
        )
        assertFalse(
            DeveloperModeConfig.verifyPassphrase(
                candidate = "2468135791357914",
                saltHex = salt,
                expectedHashHex = verifier,
                iterations = 310_000
            )
        )
    }
}
