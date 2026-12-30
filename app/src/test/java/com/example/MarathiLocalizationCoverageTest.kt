package com.example

import com.example.data.repository.ConsentReportLocalization
import com.example.ui.util.localizedCustomActivityValidationError
import com.example.ui.util.localizedUiTextForLocale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression coverage for Marathi presentation-only localization.
 *
 * Canonical identifiers, participant-authored content, protocol tokens, hashes,
 * signatures, timestamps and device names are deliberately not translated.
 */
class MarathiLocalizationCoverageTest {

    @Test
    fun developerAndReportUiLabelsAreMarathi() {
        assertEquals("डेव्हलपर मोड", localizedUiTextForLocale("Developer Mode", "mr-IN"))
        assertEquals("अहवाल तयार करा", localizedUiTextForLocale("Report Generate", "mr-IN"))
        assertEquals("चेहरे आढळले", localizedUiTextForLocale("Faces Detected", "mr-IN"))
        assertEquals(
            "अहवाल तयार करता आला नाही.",
            localizedUiTextForLocale("Unable to generate report.", "mr-IN")
        )
    }

    @Test
    fun bluetoothAndSelfieRuntimeMessagesAreMarathi() {
        val bluetooth = localizedUiTextForLocale(
            "Bluetooth link dropped. Shared edits & confirmations are paused until reconnect.",
            "mr-IN"
        )
        val selfie = localizedUiTextForLocale(
            "On-device face detection failed. Please retake in clear lighting.",
            "mr-IN"
        )

        assertTrue(bluetooth.startsWith("Bluetooth जोडणी तुटली."))
        assertTrue(selfie.startsWith("डिव्हाइसवरील चेहरा शोध अयशस्वी झाला."))
        assertFalse(bluetooth.contains("Shared edits"))
        assertFalse(selfie.contains("Please retake"))
    }

    @Test
    fun dynamicConnectionMessageLocalizesItsSystemTextButPreservesPeerName() {
        val message = localizedUiTextForLocale("Local participant selected Alex (status: Agreed)", "mr-IN")
        assertTrue(message.startsWith("स्थानिक सहभागीने निवडले:"))
        assertTrue(message.contains("Alex's phone"))
    }

    @Test
    fun validationErrorsAreMarathi() {
        assertEquals(
            "सानुकूल क्रियेचे वर्णन रिकामे ठेवता येणार नाही.",
            localizedCustomActivityValidationError(
                "Custom activity wording cannot be empty.",
                "mr-IN"
            )
        )
    }

    @Test
    fun generatedReportsUseMarathiLegalAndSyntheticNotices() {
        assertTrue(
            ConsentReportLocalization.syntheticWatermark("mr-IN")
                .contains("डेव्हलपर चाचणी")
        )
        assertTrue(
            ConsentReportLocalization.nonIrrevocableNotice("mr-IN")
                .contains("नोंदवलेल्या निवडी")
        )
        assertTrue(
            ConsentReportLocalization.medicalCapacityNotice("mr-IN")
                .contains("वैद्यकीय किंवा कायदेशीर सल्ला नाहीत")
        )
        assertEquals(
            "1. सहभागी व्यक्तींची घोषणापत्रे",
            ConsentReportLocalization.section(
                1,
                "Participant Declarations",
                "घोषणाएँ",
                "mr-IN"
            )
        )
    }

    @Test
    fun canonicalParticipantAuthoredTextIsNotRewritten() {
        val participantText = "Please call me Alex"
        assertEquals(participantText, localizedUiTextForLocale(participantText, "mr-IN"))
    }

    @Test
    fun englishDefaultLocaleRemainsUnchanged() {
        val source = "Developer Mode"
        assertEquals(source, localizedUiTextForLocale(source, "en-IN"))
    }
}
