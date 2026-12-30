package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import com.example.data.service.LocalReportDocumentExporter
import com.example.data.repository.ConsentReportBuilder
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentReport
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.DeveloperCatalogueScenario
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.JointSelfiePhase
import com.example.domain.model.JointSelfieState
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantGender
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PartnerProfileSummary
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionRecordVersion
import com.example.domain.model.SignatureArchitectureStatus
import com.example.domain.model.StandardIntimacyCatalogue
import com.example.domain.model.TimeIntegritySnapshot
import com.example.ui.screens.ConsentParametersScreen
import com.example.ui.screens.DeveloperTestDashboardScreen
import com.example.ui.theme.ConsentMateTheme
import com.example.ui.viewmodel.ConsentMateUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.zip.ZipFile

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class CatalogueUiAndReportTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testConn = PartnerConnectionState(
        phase = ConnectionPhase.AUTHENTICATED,
        connectedPeer = BluetoothPeer("11:22:33:44:55:66", "Partner", isBonded = true),
        partnerSummary = PartnerProfileSummary(
            installationId = "PARTNER-1",
            displayName = "Alex Partner",
            calculatedAge = 24,
            genderLabel = "Male",
            latitude = 12.97,
            longitude = 77.59,
            adultDeclared = true
        ),
        localSasConfirmed = true,
        remoteSasConfirmed = true,
        sessionLockedToTwoParticipants = true
    )

    private val testSelfie = JointSelfieState(
        phase = JointSelfiePhase.APPROVED_BY_BOTH,
        sessionId = "SES-1",
        encryptedFilePath = "s.enc",
        imageSha256 = "ABC123",
        detectedFaceCount = 2,
        localDecision = ApprovalDecision.APPROVED,
        partnerDecision = ApprovalDecision.APPROVED
    )

    @Test
    fun reportSignatureStatus_requiresCompleteRecordedConfirmationMetadata() {
        val base = SessionRecordVersion(
            versionNumber = 1,
            createdAtMillis = 100L,
            utcIsoTimestamp = "2026-12-23T00:00:00Z",
            changeSummary = "Test",
            previousVersionSha256 = "GENESIS",
            recordSha256 = "RECORD",
            confirmedByLocal = true,
            confirmedByPartner = true,
            selfieSha256 = null,
            parameterSnapshot = emptyList(),
            eventSequenceIds = emptyList(),
            integritySnapshot = TimeIntegritySnapshot(
                capturedAtWallClockMillis = 100L,
                utcIsoTimestamp = "2026-12-23T00:00:00Z",
                timezoneId = "Asia/Kolkata",
                timezoneOffsetLabel = "+05:30"
            )
        )
        val key = DeviceKeyMetadata(keyGenerated = true)
        assertEquals(
            SignatureArchitectureStatus.SIGNATURE_METADATA_INCOMPLETE,
            ConsentReportBuilder.signatureArchitectureStatus(base, key)
        )

        val localOnly = base.copy(
            confirmedByPartner = false,
            localConfirmTimestampMillis = 101L,
            localSignatureBase64 = "local-signature",
            localSignerKeySha256 = "LOCAL-FINGERPRINT"
        )
        assertEquals(
            SignatureArchitectureStatus.LOCAL_KEY_REGISTERED_UNVERIFIED,
            ConsentReportBuilder.signatureArchitectureStatus(localOnly, key)
        )

        val both = localOnly.copy(
            confirmedByPartner = true,
            partnerConfirmTimestampMillis = 102L,
            partnerSignatureBase64 = "partner-signature",
            partnerSignerKeySha256 = "PARTNER-FINGERPRINT"
        )
        assertEquals(
            SignatureArchitectureStatus.SIGNED_BY_BOTH_DEVICES,
            ConsentReportBuilder.signatureArchitectureStatus(both, key)
        )

        val partnerOnly = base.copy(
            confirmedByLocal = false,
            localConfirmTimestampMillis = null,
            partnerConfirmTimestampMillis = 102L,
            localSignatureBase64 = null,
            localSignerKeySha256 = null,
            partnerSignatureBase64 = "partner-signature",
            partnerSignerKeySha256 = "PARTNER-FINGERPRINT"
        )
        assertEquals(
            SignatureArchitectureStatus.PARTNER_SIGNATURE_RECORDED_UNVERIFIED,
            ConsentReportBuilder.signatureArchitectureStatus(partnerOnly, key)
        )
    }

    @Test
    fun catalogueUi_supportsKeywordSearchEducationDiagramPrivateModeAndCustomValidation() {
        val params = StandardIntimacyCatalogue.createInitialParameters(1000L).map { p ->
            if (p.id == "aff-french-kissing") {
                // Partner answered AGREE while Local has NOT answered yet
                p.copy(partnerVote = ParameterParticipantVote.AGREE, hasPartnerResponded = true)
            } else p
        }
        val session = ConsentSessionState(status = SessionLifecycleStatus.ACTIVE)
        val gate = ConsentFinalisationEvaluator.evaluate(params, session, testConn, testSelfie)

        var lastCustomAddedTitle: String? = null

        composeRule.setContent {
            ConsentMateTheme {
                ConsentParametersScreen(
                    parameters = params,
                    sessionState = session,
                    finalisationGate = gate,
                    localParticipantLabel = "Participant A",
                    partnerParticipantLabel = "Partner B",
                    privateSelectionMode = true,
                    isSelfieAccessUnlocked = true,
                    isBluetoothAuthenticated = true,
                    canEditOrConfirmShared = true,
                    onReconnectPartner = {},
                    onRequestReconciliation = {},
                    onLocalVoteChange = { _, _ -> },
                    onNoteChange = { _, _ -> },
                    onAddCustomParameter = { _, title, _, _ -> lastCustomAddedTitle = title },
                    onConfirmFinalParameters = {},
                    onWithdrawConsent = {}
                )
            }
        }

        // Verify progress summary + medical notice appear
        composeRule.onNodeWithTag("params_lazy_column").performScrollToKey("__progress_and_privacy__")
        composeRule.onNodeWithTag("catalogue_progress_card").assertIsDisplayed()

        // Search for "tongue contact" -> isolates French kissing & verifies Private Selection Mode masks partner choice
        composeRule.onNodeWithTag("catalogue_search_input").performTextInput("tongue contact")
        composeRule.onNodeWithTag("params_lazy_column").performScrollToKey("aff-french-kissing")
        composeRule.onNodeWithTag("param_partner_status_aff-french-kissing")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Partner B: Hidden until you select your response")

        // Open educational info bottom sheet & toggle clinical schematic diagram
        composeRule.onNodeWithTag("param_info_aff-french-kissing").performScrollTo().performClick()
        composeRule.onNodeWithTag("education_sheet_container").assertIsDisplayed()
        composeRule.onNodeWithText("Plain-Language Definition").assertIsDisplayed()
        composeRule.onNodeWithTag("edu_diagram_toggle").performScrollTo().performClick()
        composeRule.onNodeWithTag("edu_diagram_card").assertIsDisplayed()
    }

    @Test
    fun customActivityDialog_rejectsAmbiguousWordingAndAcceptsExplicitEntry() {
        val params = StandardIntimacyCatalogue.createInitialParameters(1000L).take(2)
        val session = ConsentSessionState(status = SessionLifecycleStatus.ACTIVE)
        val gate = ConsentFinalisationEvaluator.evaluate(params, session, testConn, testSelfie)

        var addedCategory: ConsentParameterCategory? = null
        var addedTitle: String? = null
        var addedDiscussFirst = false

        composeRule.setContent {
            ConsentMateTheme {
                ConsentParametersScreen(
                    parameters = params,
                    sessionState = session,
                    finalisationGate = gate,
                    localParticipantLabel = "Participant A",
                    partnerParticipantLabel = "Partner B",
                    isSelfieAccessUnlocked = true,
                    isBluetoothAuthenticated = true,
                    canEditOrConfirmShared = true,
                    onReconnectPartner = {},
                    onRequestReconciliation = {},
                    onLocalVoteChange = { _, _ -> },
                    onNoteChange = { _, _ -> },
                    onAddCustomParameter = { cat, title, _, flag ->
                        addedCategory = cat
                        addedTitle = title
                        addedDiscussFirst = flag
                    },
                    onConfirmFinalParameters = {},
                    onWithdrawConsent = {}
                )
            }
        }

        composeRule.onNodeWithTag("params_add_fab").performClick()
        composeRule.onNodeWithTag("add_param_title_input").performTextInput("tbd")
        composeRule.onNodeWithTag("add_param_submit_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("add_param_error_text").assertIsDisplayed()
        assertEquals(null, addedTitle)

        // Replace with explicit custom wording + Discuss First flag
        composeRule.onNodeWithTag("add_param_title_input").performTextInput(" specific boundary")
        composeRule.onNodeWithTag("add_param_discuss_checkbox").performClick()
        composeRule.onNodeWithTag("add_param_submit_button").performScrollTo().performClick()
        assertEquals(ConsentParameterCategory.CUSTOM_AGREEMENTS, addedCategory)
        assertTrue(addedTitle?.contains("specific boundary") == true)
        assertTrue(addedDiscussFirst)
    }

    @Test
    fun developerDashboard_rendersCatalogueScenarioControls() {
        var invokedScenario: DeveloperCatalogueScenario? = null
        composeRule.setContent {
            ConsentMateTheme {
                DeveloperTestDashboardScreen(
                    uiState = ConsentMateUiState(),
                    onSimulateFullUnlock = {},
                    onSimulateUnderageProfile = {},
                    onSimulateGpsMock = {},
                    onSimulateBluetoothDrop = {},
                    onSimulateSelfieReject = {},
                    onSimulateConflict = {},
                    onSimulateImmediateWithdrawal = {},
                    onSimulateCatalogueScenario = { invokedScenario = it },
                    onGenerateSyntheticReport = {},
                    onResetTestEnvironment = {},
                    onExitDeveloperMode = {},
                    onOpenSessionDashboard = {}
                )
            }
        }

        composeRule.onNodeWithTag("dev_scenario_all_mutually_agreed").performScrollTo().performClick()
        assertEquals(DeveloperCatalogueScenario.ALL_MUTUALLY_AGREED, invokedScenario)

        composeRule.onNodeWithTag("dev_scenario_custom_agreement_and_conflict").performScrollTo().performClick()
        assertEquals(DeveloperCatalogueScenario.CUSTOM_AGREEMENT_AND_CONFLICT, invokedScenario)
    }

    @Test
    fun reportBuilder_localizesAllKannadaEvidenceSectionsAndPreservesRecordIdentifiers() {
        val timestamp = "2026-12-30T00:00:00Z"
        val version = SessionRecordVersion(
            versionNumber = 2,
            createdAtMillis = 1_798_588_800_000L,
            utcIsoTimestamp = timestamp,
            changeSummary = "ಕನ್ನಡ ಪರೀಕ್ಷಾ ಬದಲಾವಣೆ",
            previousVersionSha256 = "PREVIOUS_HASH",
            recordSha256 = "RECORD_HASH",
            confirmedByLocal = true,
            confirmedByPartner = true,
            selfieSha256 = "SELFIE_HASH",
            parameterSnapshot = emptyList(),
            eventSequenceIds = emptyList(),
            integritySnapshot = TimeIntegritySnapshot(
                capturedAtWallClockMillis = 1_798_588_800_000L,
                utcIsoTimestamp = timestamp,
                timezoneId = "Asia/Kolkata",
                timezoneOffsetLabel = "+05:30"
            )
        )
        val report = ConsentReportBuilder.buildReport(
            format = ReportFormat.PDF,
            committedVersion = version,
            currentSession = ConsentSessionState(status = SessionLifecycleStatus.ACTIVE),
            allVersions = listOf(version),
            allEvents = emptyList(),
            profile = ParticipantProfile(firstName = "ಕನ್ನಡ", adultDeclarationConfirmed = true),
            connectionState = testConn,
            selfieState = testSelfie,
            deviceKeyMetadata = DeviceKeyMetadata(),
            publisherInfo = PublisherAttestationInfo("com.consentmate.app", "1.0.0", 1L, "CERT"),
            isSimulated = true,
            languageCode = "kn-IN"
        )

        assertTrue(report.title.contains("ದಾಖಲೆ ಆವೃತ್ತಿ"))
        assertEquals("RECORD_HASH", report.recordSha256)
        assertEquals("PREVIOUS_HASH", report.previousVersionSha256)
        assertEquals(11, report.previewSections.size)
        report.previewSections.forEach { (heading, body) ->
            assertTrue("Expected Kannada heading: $heading", heading.any { it in '\u0C80'..'\u0CFF' })
            assertTrue("Expected Kannada report body in section: $heading", body.any { it in '\u0C80'..'\u0CFF' })
        }
        assertTrue(report.previewSections.values.joinToString("\\n").contains("SHA-256"))
        assertTrue(report.previewSections.values.joinToString("\\n").contains(timestamp))
        val combinedBody = report.previewSections.values.joinToString("\\n")
        assertTrue(combinedBody.contains("ಸೌರ ಸಮಯ ವಲಯ ಹೊಂದಾಣಿಕೆಯನ್ನು ಮೌಲ್ಯಮಾಪನ ಮಾಡಲು ಸಾಧನದ ಸ್ಥಳ ಅಗತ್ಯ"))
        assertTrue(combinedBody.contains("ರೂಟ್ ಮಾಡಿದ ಸಾಧನಗಳನ್ನು ನಿರ್ಬಂಧಿಸಲಾಗುವುದಿಲ್ಲ"))
        assertTrue(combinedBody.contains("ಸಾಫ್ಟ್‌ವೇರ್ ಬಿಲ್ಡ್ ಅನ್ನು ಮಾತ್ರ ಗುರುತಿಸುತ್ತದೆ"))
        assertFalse(combinedBody.contains("Location required to evaluate solar timezone alignment"))
        assertFalse(combinedBody.contains("Informational check only; rooted devices are not blocked"))
        assertFalse(combinedBody.contains("Identifies software build only"))
    }

    @Test
    fun reportExporter_embedsSyntheticWatermarkInDocxAndXlsx() {
        val ctx = RuntimeEnvironment.getApplication()
        val exporter = LocalReportDocumentExporter(ctx)
        exporter.wipeAllExportedFiles()

        val params = listOf(
            StandardIntimacyCatalogue.createInitialParameters(1000L).first().copy(
                localVote = ParameterParticipantVote.AGREE,
                partnerVote = ParameterParticipantVote.AGREE
            )
        )
        val snap = TimeIntegritySnapshot(
            capturedAtWallClockMillis = 1_700_000_000_000L,
            utcIsoTimestamp = "2023-11-14T22:13:20Z",
            timezoneId = "UTC",
            timezoneOffsetLabel = "+00:00"
        )
        val version = SessionRecordVersion(
            versionNumber = 1,
            createdAtMillis = 1_700_000_000_000L,
            utcIsoTimestamp = "2023-11-14T22:13:20Z",
            changeSummary = "Synthetic verified",
            previousVersionSha256 = "GENESIS",
            recordSha256 = "SHA256_TEST_RECORD",
            confirmedByLocal = true,
            confirmedByPartner = true,
            selfieSha256 = "SELFIE_SHA",
            parameterSnapshot = params,
            eventSequenceIds = emptyList(),
            integritySnapshot = snap
        )
        val report = ConsentReport(
            id = "RPT-SIM-1",
            title = "Synthetic Sandbox Record",
            format = ReportFormat.DOCX,
            createdAtMillis = 1_700_000_000_000L,
            utcIsoTimestamp = "2023-11-14T22:13:20Z",
            sessionId = "SES-1",
            versionNumber = 1,
            recordSha256 = "SHA256_TEST_RECORD",
            previousVersionSha256 = "GENESIS",
            participantsSummary = "Jordan & Alex",
            agreedCount = 1,
            pendingCount = 0,
            rejectedCount = 0,
            withdrawnCount = 0,
            timelineCount = 1,
            selfieSha256Preview = "SELFIE_SHA",
            isSimulated = true
        )
        val profile = ParticipantProfile(
            firstName = "Jordan",
            lastName = "Local",
            dateOfBirthMillis = 900_000_000_000L,
            gender = ParticipantGender.FEMALE,
            meetingLatitude = 12.97,
            meetingLongitude = 77.59,
            adultDeclarationConfirmed = true
        )
        val pub = PublisherAttestationInfo("com.consentmate.app", "1.0.0", 1L, "CERT")

        val docxFile = exporter.exportReport(
            ReportFormat.DOCX, report, version, profile, testConn, testSelfie, DeviceKeyMetadata(), pub,
            languageCode = "hi-IN"
        ).getOrThrow()
        ZipFile(docxFile).use { zip ->
            val docXml = zip.getInputStream(zip.getEntry("word/document.xml")).bufferedReader().readText()
            assertTrue(docXml.contains("डेवलपर परीक्षण"))
            assertTrue(docXml.contains("वैध साक्ष्य नहीं"))
            assertTrue(docXml.contains("w:lang w:val=\"hi-IN\""))
        }

        val kannadaDocxFile = exporter.exportReport(
            ReportFormat.DOCX, report.copy(format = ReportFormat.DOCX), version, profile, testConn, testSelfie, DeviceKeyMetadata(), pub,
            languageCode = "kn-IN"
        ).getOrThrow()
        ZipFile(kannadaDocxFile).use { zip ->
            val docXml = zip.getInputStream(zip.getEntry("word/document.xml")).bufferedReader().readText()
            assertTrue(docXml.contains("ಡೆವಲಪರ್ ಪರೀಕ್ಷೆ"))
            assertTrue(docXml.contains("ಮಾನ್ಯ ಸಾಕ್ಷ್ಯವಲ್ಲ"))
            assertTrue(docXml.contains("w:lang w:val=\"kn-IN\""))
        }

        val kannadaXlsxFile = exporter.exportReport(
            ReportFormat.XLSX, report.copy(format = ReportFormat.XLSX), version, profile, testConn, testSelfie, DeviceKeyMetadata(), pub,
            languageCode = "kn-IN"
        ).getOrThrow()
        ZipFile(kannadaXlsxFile).use { zip ->
            val sheetXml = zip.getInputStream(zip.getEntry("xl/worksheets/sheet1.xml")).bufferedReader().readText()
            assertTrue(sheetXml.contains("ಡೆವಲಪರ್ ಪರೀಕ್ಷೆ"))
            assertTrue(sheetXml.contains("ಮಾನ್ಯ ಸಾಕ್ಷ್ಯವಲ್ಲ"))
        }

        val xlsxFile = exporter.exportReport(
            ReportFormat.XLSX, report.copy(format = ReportFormat.XLSX), version, profile, testConn, testSelfie, DeviceKeyMetadata(), pub,
            languageCode = "hi-IN"
        ).getOrThrow()
        ZipFile(xlsxFile).use { zip ->
            val sheetXml = zip.getInputStream(zip.getEntry("xl/worksheets/sheet1.xml")).bufferedReader().readText()
            assertTrue(sheetXml.contains("डेवलपर परीक्षण"))
            assertTrue(sheetXml.contains("वैध साक्ष्य नहीं"))
        }

        exporter.wipeAllExportedFiles()
    }
}
