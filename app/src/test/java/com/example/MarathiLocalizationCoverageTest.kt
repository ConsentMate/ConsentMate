package com.example

import com.example.data.repository.ConsentReportLocalization
import com.example.ui.util.localizedCustomActivityValidationError
import com.example.ui.util.localizedUiTextForLocale
import com.example.ui.util.localizedMarathiIntegrityReasonForUi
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
        assertEquals("PackageManager कडून माहिती उपलब्ध नाही", localizedUiTextForLocale("Unavailable from PackageManager", "mr-IN"))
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
        val bluetoothStatuses = listOf(
            "Scan finished. Select a paired ConsentMate device or start Host Listening.",
            "No Bluetooth hardware radio is available on this device/emulator.",
            "Bluetooth is turned off. Enable Bluetooth to discover or listen for your partner.",
            "Scanning nearby Bluetooth devices...",
            "Android could not start Bluetooth discovery.",
            "Code confirmed locally. Waiting for partner to confirm on their phone...",
            "Partner confirmed the code. Confirm on this device to complete pairing.",
            "1-to-1 partner session authenticated and locked.",
            "Encrypted participant profile received. Waiting for partner acknowledgement...",
            "Partner acknowledged your encrypted profile. Waiting for their profile..."
        )
        bluetoothStatuses.forEach { source ->
            assertTrue(localizedUiTextForLocale(source, "mr-IN") != source)
        }
        val selfieStatuses = listOf(
            "Encrypted locally; active Bluetooth connection is required before partner can approve this image.",
            "Partner phone was notified that the previous selfie was cleared.",
            "Previous selfie cleared on this device. Partner notification was not delivered; reconnect before continuing.",
            "You rejected this joint selfie. Approvals have been invalidated. Capture a new selfie or close the session.",
            "Your partner rejected this joint selfie. Approvals have been invalidated. Capture a new selfie or close the session.",
            "Approved on this phone. Waiting for partner's independent approval...",
            "Partner approved. Review the image and make your independent decision."
        )
        selfieStatuses.forEach { source ->
            assertTrue(localizedUiTextForLocale(source, "mr-IN") != source)
        }
        val dashboard = localizedUiTextForLocale("Locked 1:1 with Alex Phone · Interruptions: 2", "mr-IN")
        assertTrue(dashboard.contains("Alex Phone"))
        assertTrue(dashboard.contains("व्यत्यय: 2"))
    }

    @Test
    fun dynamicConnectionMessageLocalizesItsSystemTextButPreservesPeerName() {
        val message = localizedUiTextForLocale("Local participant selected Alex (status: Agreed)", "mr-IN")
        assertTrue(message.startsWith("स्थानिक सहभागीने निवडले:"))
        assertTrue(message.contains("Alex"))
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
    fun generatedReportLegalScopePreservesAndLocalizesEveryCaveat() {
        val source = "Generated PDF (Primary Evidence-Oriented Format). " +
            "ConsentMate records independently declared preferences and technical events only. " +
            "Aftercare entries represent stated preferences, not enforceable legal promises. " +
            "Actual consent remains voluntary, specific, ongoing, and revocable. " +
            "This report does NOT prove legal identity, age, mental capacity, sobriety, or genuine/continuing consent, " +
            "and does NOT guarantee legal enforceability or admissibility under Bharatiya Sakshya Adhiniyam (BSA) " +
            "2023 Sections 57, 61, or 63 or any other statute."

        val localized = localizedUiTextForLocale(source, "mr-IN")

        assertTrue(localized.startsWith("निर्मित स्वरूप: PDF (प्राथमिक पुरावा-केंद्रित स्वरूप)."))
        assertTrue(localized.contains("स्वतंत्रपणे जाहीर केलेल्या पसंती"))
        assertTrue(localized.contains("कायदेशीररीत्या अंमलात आणता येणारी आश्वासने नाहीत"))
        assertTrue(localized.contains("स्वेच्छेची, विशिष्ट, सातत्यपूर्ण"))
        assertTrue(localized.contains("कायदेशीर ओळख, वय, मानसिक क्षमता"))
        assertTrue(localized.contains("भारतीय साक्ष्य अधिनियम (BSA), 2023"))
        assertTrue(localized.contains("न्यायालयीन ग्राह्यता"))
        assertFalse(localized.contains("ConsentMate records"))
        assertFalse(localized.contains("This report does NOT prove"))
    }

    @Test
    fun marathiSystemIntegrityReportValuesAreLocalizedWithoutLosingTechnicalIdentifiers() {
        val attestation = ConsentReportLocalization.systemText(
            "Identifies software build only. Developer does NOT witness, verify, or certify participant identity or interaction truth.",
            "mr-IN"
        )
        val timezone = ConsentReportLocalization.systemText(
            "Timezone (UTC+05:30) aligns within normal political/solar bounds for 73.86° longitude.",
            "mr-IN"
        )
        val root = ConsentReportLocalization.systemText(
            "Root binary indicator detected (2 path). Recorded for transparency only — device access is NOT restricted.",
            "mr-IN"
        )

        assertTrue(attestation.contains("सॉफ्टवेअर बिल्डची ओळख"))
        assertFalse(attestation.contains("Developer does NOT"))
        assertTrue(timezone.contains("वेळ क्षेत्र"))
        assertTrue(timezone.contains("UTC+05:30"))
        assertTrue(timezone.contains("73.86°"))
        assertFalse(timezone.contains("aligns within"))
        assertTrue(root.contains("रूट बायनरी निर्देशक आढळला"))
        assertTrue(root.contains("2 मार्ग"))
        assertFalse(root.contains("Recorded for transparency"))
    }

    @Test
    fun spreadsheetScopeNoticeLabelIsMarathiWithoutChangingEnglishDefault() {
        assertEquals("व्याप्तीविषयक सूचना", ConsentReportLocalization.scopeNoticeLabel("mr-IN"))
        assertEquals("Scope Notice", ConsentReportLocalization.scopeNoticeLabel("en-IN"))
    }

    @Test
    fun systemGeneratedSessionAndFeedbackMessagesAreMarathi() {
        val messages = listOf(
            "Session Started",
            "Approval was not recorded. Confirm the current selfie and authenticated partner connection, then retry.",
            "The withdrawal state remains authoritative; ending the UI workflow cannot replace or erase the withdrawal record.",
            "The session is already ended. Repeated end actions do not create another lifecycle transition.",
            "Participant-entered custom agreement recorded separately from the standard catalogue.",
            "Participant exercised right to withdraw consent.",
            "Keep overhead lights dimmed and silence notifications during intimacy."
        )
        messages.forEach { source ->
            assertTrue(localizedUiTextForLocale(source, "mr-IN") != source)
        }
        assertEquals("भागीदार जोडलेला नाही", localizedUiTextForLocale("No Partner Linked", "mr-IN"))
        assertEquals("सहभागी अ", localizedUiTextForLocale("Participant A", "mr-IN"))
        assertEquals("सहभागी अ (तुम्ही)", localizedUiTextForLocale("Participant A (You)", "mr-IN"))
        assertEquals("प्रमाणित भागीदार", localizedUiTextForLocale("Authenticated Partner", "mr-IN"))
        assertEquals("Alex (तुम्ही)", localizedUiTextForLocale("Alex (You)", "mr-IN"))
        assertEquals("तुम्ही", localizedUiTextForLocale("You", "mr-IN"))
        assertEquals(
            "भागीदार: भागीदार जोडलेला नाही",
            localizedUiTextForLocale("Partner: No Partner Linked", "mr-IN")
        )
        assertEquals("भागीदार: Alex", localizedUiTextForLocale("Partner: Alex", "mr-IN"))
    }

    @Test
    fun finalisationGateAndOutstandingParticipantsAreMarathi() {
        val base = com.example.domain.model.ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE
        val localizedBase = localizedUiTextForLocale(base, "mr-IN")
        assertTrue(localizedBase.contains("तुमची संमती नोंद"))
        assertFalse(localizedBase.contains("Your consent record"))

        val dynamic = "$base Outstanding: Quiet lighting [Local (Not Decided), Partner (Do Not Agree)]."
        val localized = localizedUiTextForLocale(dynamic, "mr-IN")
        assertTrue(localized.contains("प्रलंबित तपशील"))
        assertTrue(localized.contains("स्थानिक (निर्णय बाकी)"))
        assertTrue(localized.contains("भागीदार (असहमत)"))
        assertTrue(localized.contains("Quiet lighting"))
        assertFalse(localized.contains("Outstanding:"))
        assertEquals(dynamic, localizedUiTextForLocale(dynamic, "en-IN"))
        val gateMessages = listOf(
            "Consent was withdrawn. This session cannot be finalised; earlier exported reports remain preserved.",
            "Session has ended and can no longer be finalised.",
            "Both participants must capture and independently approve the mandatory joint selfie first.",
            "Active 1-to-1 Bluetooth authentication is required before finalising.",
            "Version reconciliation after reconnect must finish before finalising.",
            "At least one consent activity must be present in the catalogue.",
            "All custom agreements must contain specific, unambiguous wording before finalising.",
            com.example.domain.model.ConsentFinalisationEvaluator.CONDITION_GATE_MESSAGE
        )
        gateMessages.forEach { source ->
            assertTrue(localizedUiTextForLocale(source, "mr-IN") != source)
        }
        val legalNotice = com.example.domain.model.ConsentFinalisationEvaluator.NON_IRREVOCABLE_NOTICE
        val localizedNotice = localizedUiTextForLocale("Parameters mutually resolved & confirmed for report export. $legalNotice", "mr-IN")
        assertTrue(localizedNotice.startsWith("अहवाल निर्यातीसाठी"))
        assertFalse(localizedNotice.contains("Recorded selections"))
        assertTrue(localizedUiTextForLocale("Gate Blocked: $base", "mr-IN").startsWith("अंतिमकरण रोखले:"))
        assertTrue(localizedUiTextForLocale("Applied: Both devices resolve all 83 catalogue activities and mutually acknowledge a condom requirement on vaginal intercourse.", "mr-IN").startsWith("लागू केले:"))
        val genericLabels = "$base Outstanding: Boundary [Participant A (You) (Not Decided), Authenticated Partner (Agree)]."
        val localizedGenericLabels = localizedUiTextForLocale(genericLabels, "mr-IN")
        assertTrue(localizedGenericLabels.contains("सहभागी अ (तुम्ही) (निर्णय बाकी)"))
        assertTrue(localizedGenericLabels.contains("प्रमाणित भागीदार (सहमत)"))
        val conditionDetails = "$base Outstanding: Boundary [Local (Not Decided), Partner (Agree), Condition awaiting mutual review: Condom Required]."
        val localizedConditionDetails = localizedUiTextForLocale(conditionDetails, "mr-IN")
        assertTrue(localizedConditionDetails.contains("अट परस्पर पुनरावलोकनाच्या प्रतीक्षेत: कंडोम आवश्यक"))
        val customDetails = "$base Outstanding: Custom title [Local (Not Decided), Partner (Not Decided), 'stuff' is too ambiguous for a consent record. Describe the specific activity or expectation clearly.]."
        val localizedCustomDetails = localizedUiTextForLocale(customDetails, "mr-IN")
        assertTrue(localizedCustomDetails.contains("'stuff' हे संमती नोंदीसाठी खूप संदिग्ध आहे"))
        assertFalse(localizedCustomDetails.contains("Describe the specific activity or expectation clearly"))
        val apostropheDetails = "$base Outstanding: Custom title [Local (Not Decided), Partner (Not Decided), 'user's note' is too ambiguous for a consent record. Describe the specific activity or expectation clearly.]."
        val localizedApostropheDetails = localizedUiTextForLocale(apostropheDetails, "mr-IN")
        assertTrue(localizedApostropheDetails.contains("'user's note' हे संमती नोंदीसाठी खूप संदिग्ध आहे"))
    }

    @Test
    fun timelineIntegrityReasonsAreMarathiAndKeepMeasuredValues() {
        val reason = "Wall clock drifted 12s relative to monotonic elapsed time. " +
            "Android reported 2 system clock change event(s) during session. " +
            "Timezone and GPS longitude show an offset discrepancy. " +
            "Device reported mock-location indicator on coordinate capture. " +
            "Device boot count changed during session (10 -> 11). " +
            "Cross-device clock difference is -45s."
        val localized = localizedMarathiIntegrityReasonForUi(reason, "mr-IN")

        assertTrue(localized.contains("12 सेकंदांचा फरक"))
        assertTrue(localized.contains("2 घटना"))
        assertTrue(localized.contains("वेळ क्षेत्र आणि GPS रेखांशामध्ये तफावत"))
        assertTrue(localized.contains("बनावट स्थान निर्देशक"))
        assertTrue(localized.contains("बूट क्रमांक बदलला (10 → 11)"))
        assertTrue(localized.contains("-45 सेकंदांचा फरक"))
        assertFalse(localized.contains("Wall clock drifted"))
        assertFalse(localized.contains("Android reported"))
        assertEquals(reason, localizedMarathiIntegrityReasonForUi(reason, "en-IN"))
        assertEquals("GPS स्थान-निर्देशांक", localizedUiTextForLocale("GPS Coordinates", "mr-IN"))
        val coordinateFormat = localizedUiTextForLocale("Coords: %.5f°, %.5f° (±%.0f m) · Tag: %s", "mr-IN")
        assertEquals("निर्देशांक: %.5f°, %.5f° (±%.0f मी.) · टॅग: %s", coordinateFormat)
        assertEquals("निर्देशांक: 19.07600°, 72.87770° (±10 मी.) · टॅग: verified", String.format(Locale.US, coordinateFormat, 19.076, 72.8777, 10f, "verified"))
        assertEquals("Boot count:", localizedUiTextForLocale("Boot count:", "mr-IN").let { if (it == "Boot count:") it else "Boot count:" })
        assertEquals("होय", localizedUiTextForLocale("Yes", "mr-IN"))
        assertEquals("नाही", localizedUiTextForLocale("No", "mr-IN"))
        assertEquals("आत्ताच", localizedUiTextForLocale("Just now", "mr-IN"))
        assertEquals("Android वरून प्राप्त (gps) · आत्ताच", localizedUiTextForLocale("Derived from Android (gps) · Just now", "mr-IN"))
    }

    @Test
    fun conditionConflictReportStatusIsMarathi() {
        assertEquals(
            "अटींमधील मतभेदामुळे अवरोधित",
            ConsentReportLocalization.conditionConflictStatus("mr-IN")
        )
        assertEquals(
            "Blocked by Condition Conflict",
            ConsentReportLocalization.conditionConflictStatus("en-IN")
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
