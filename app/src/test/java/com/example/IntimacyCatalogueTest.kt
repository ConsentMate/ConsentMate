package com.example

import com.example.data.local.LocalEncryptedStorageManager
import com.example.data.repository.LocalConsentSessionRepository
import com.example.domain.model.AgreementStatus
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentReport
import com.example.domain.model.CustomActivityValidator
import com.example.domain.model.DeveloperCatalogueScenario
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.DeviceSignatureResult
import com.example.domain.model.FinalisationBlockReason
import com.example.domain.model.JointSelfiePhase
import com.example.domain.model.JointSelfieState
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantGender
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.ParticipantProgressSummary
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PartnerProfileSummary
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionRecordVersion
import com.example.domain.model.StandardIntimacyCatalogue
import com.example.domain.model.TimeIntegritySnapshot
import com.example.domain.repository.BluetoothTransportService
import com.example.domain.repository.CryptographicSigningService
import com.example.domain.repository.IncomingParameterSyncEnvelope
import com.example.domain.repository.IncomingParameterSyncEvent
import com.example.domain.repository.IncomingSelfieDecision
import com.example.domain.repository.IncomingSelfiePayload
import com.example.domain.repository.ReportDocumentExporter
import com.example.domain.repository.TimeAndIntegrityService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

@OptIn(ExperimentalCoroutinesApi::class)
class IntimacyCatalogueTest {

    private class FakeBtTransport : BluetoothTransportService {
        override val connectionState = MutableStateFlow(PartnerConnectionState())
        override val incomingSelfieFrame = MutableStateFlow<IncomingSelfiePayload?>(null)
        override val incomingSelfieDecision = MutableStateFlow<IncomingSelfieDecision?>(null)
        override val incomingSelfieReset = MutableStateFlow<String?>(null)
        override val incomingParameterSyncEvents = MutableStateFlow<IncomingParameterSyncEvent?>(null)
        var incomingEnvelopeSessionId: String = ""
        override val incomingParameterSyncStream: Flow<IncomingParameterSyncEnvelope>
            get() = incomingParameterSyncEvents.filterNotNull().map {
                val peer = connectionState.value.partnerSummary
                IncomingParameterSyncEnvelope(
                    event = it,
                    sessionId = incomingEnvelopeSessionId,
                    authenticatedPartnerInstallationId = peer?.installationId,
                    authenticatedPartnerSigningPublicKeyBase64 = peer?.signingPublicKeyBase64,
                    authenticatedPartnerSigningKeyFingerprint = peer?.signingPublicKeySha256
                )
            }
        override val thirdPartyRejectionEvents = MutableStateFlow<String?>(null)
        override fun refreshAdapterAndBondedDevices() {}
        override fun startDiscovery() {}
        override fun stopDiscovery() {}
        override fun startListeningAsHost(localProfile: ParticipantProfile) {}
        override fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile) {}
        override fun confirmSasMatch() {}
        override fun sendSelfieImage(sessionId: String, jpegBytes: ByteArray, sha256: String, faceCount: Int) = true
        override fun sendSelfieDecision(sessionId: String, imageSha256: String, approved: Boolean) = true
        override fun sendSelfieReset(sessionId: String) = true
        override fun sendParameterVote(parameterId: String, vote: ParameterParticipantVote, note: String) = true
        override fun sendCustomParameterAdded(parameter: ConsentParameter) = true
        override fun sendParameterFinalConfirmation(
            confirmed: Boolean,
            versionNumber: Int,
            canonicalDigest: String,
            signatureBase64: String?,
            signerPublicKeyBase64: String?,
            signerKeySha256: String?
        ) = true
        override fun sendConsentWithdrawal(reason: String) = true
        override fun sendVersionSyncSnapshot(
            sessionId: String,
            versionNumber: Int,
            status: SessionLifecycleStatus,
            withdrawalReason: String?,
            canonicalDigest: String,
            parameters: List<ConsentParameter>
        ) = true
        override fun reconnectLockedPartner(localProfile: ParticipantProfile) {}
        override fun closePartnerSession() {}
        override fun simulateDeveloperAuthenticatedSession() {}
        override fun simulateDeveloperBluetoothDrop() {}
    }

    private class JvmSigning : CryptographicSigningService {
        private val kp = KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp256r1"))
        }.generateKeyPair()
        private val pubB64 = Base64.getEncoder().encodeToString(kp.public.encoded)
        private val pubSha = MessageDigest.getInstance("SHA-256").digest(kp.public.encoded)
            .joinToString("") { "%02X".format(it) }

        override fun inspectDeviceSigningKey() = DeviceKeyMetadata(
            keyGenerated = true,
            publicKeyBase64 = pubB64,
            publicKeySha256Preview = pubSha.take(24)
        )
        override fun generateDeviceSigningKeyIfNeeded() = inspectDeviceSigningKey()
        override fun signConfirmationPayload(payload: ByteArray): DeviceSignatureResult {
            val sig = Signature.getInstance("SHA256withECDSA").apply {
                initSign(kp.private)
                update(payload)
            }.sign()
            return DeviceSignatureResult(
                publicKeyBase64 = pubB64,
                publicKeySha256 = pubSha,
                signatureBase64 = Base64.getEncoder().encodeToString(sig)
            )
        }
        override fun verifyConfirmationSignature(payload: ByteArray, signatureBase64: String, publicKeyBase64: String): Boolean {
            return runCatching {
                val key = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyBase64)))
                Signature.getInstance("SHA256withECDSA").apply {
                    initVerify(key)
                    update(payload)
                }.verify(Base64.getDecoder().decode(signatureBase64))
            }.getOrDefault(false)
        }
        override fun getPublisherAttestationInfo() = PublisherAttestationInfo(
            packageId = "com.consentmate.app",
            versionName = "1.0.0",
            versionCode = 1L,
            apkSigningCertSha256 = "CERT-DIGEST"
        )
        override fun verifyRecordChain(versions: List<SessionRecordVersion>): Boolean {
            if (versions.isEmpty()) return true
            val sorted = versions.sortedBy { it.versionNumber }
            return sorted.first().previousVersionSha256 == "GENESIS" &&
                sorted.zipWithNext().all { (a, b) -> b.previousVersionSha256 == a.recordSha256 }
        }
    }

    private class FakeTime : TimeAndIntegrityService {
        override fun captureSnapshot(
            profile: ParticipantProfile,
            bluetoothInterruptionCount: Int,
            clockSkewMillis: Long?
        ) = TimeIntegritySnapshot(
            capturedAtWallClockMillis = 1_700_000_000_000L,
            utcIsoTimestamp = "2023-11-14T22:13:20Z",
            timezoneId = "UTC",
            timezoneOffsetLabel = "+00:00",
            monotonicElapsedRealtimeMillis = 1000L,
            uptimeMillis = 900L,
            bootCount = 1
        )
    }

    private class TempExporter : ReportDocumentExporter {
        private val dir = Files.createTempDirectory("cm_cat_test_reports").toFile()
        override fun exportReport(
            format: ReportFormat,
            report: ConsentReport,
            version: SessionRecordVersion,
            profile: ParticipantProfile,
            connectionState: PartnerConnectionState,
            selfieState: JointSelfieState,
            deviceKeyMetadata: DeviceKeyMetadata,
            publisherInfo: PublisherAttestationInfo,
            languageCode: String
        ): Result<File> = runCatching {
            File(dir, "${report.id}.${format.extension}").apply {
                writeText("${report.title} sim=${report.isSimulated} sha=${report.recordSha256}")
            }
        }
        override fun getExportedFile(fileName: String) = File(dir, fileName).takeIf { it.exists() }
        override fun deleteExportedFile(fileName: String) { File(dir, fileName).delete() }
        override fun wipeAllExportedFiles() { dir.listFiles()?.forEach { it.delete() } }
        override fun inspectExportStorage() = 0 to 0L
    }

    private fun buildFixture(): Triple<LocalConsentSessionRepository, FakeBtTransport, JvmSigning> {
        val transport = FakeBtTransport()
        val partnerSigning = JvmSigning()
        val localSigning = JvmSigning()
        val repo = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTime(),
            bluetoothTransport = transport,
            encryptedStorage = LocalEncryptedStorageManager(Files.createTempDirectory("cm_cat_sec").toFile()),
            signingService = localSigning,
            reportExporter = TempExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        transport.connectionState.value = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = BluetoothPeer("11:22:33:44:55:66", "Partner", isBonded = true),
            partnerSummary = PartnerProfileSummary(
                installationId = "PARTNER-1",
                displayName = "Alex Partner",
                calculatedAge = 24,
                genderLabel = "Male",
                latitude = 12.97,
                longitude = 77.59,
                adultDeclared = true,
                signingPublicKeyBase64 = partnerSigning.inspectDeviceSigningKey().publicKeyBase64,
                signingPublicKeySha256 = partnerSigning.inspectDeviceSigningKey().publicKeySha256Preview
            ),
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        repo.syncParticipantContext(localProfile, transport.connectionState.value)
        transport.incomingEnvelopeSessionId = repo.sessionState.value.sessionId
        return Triple(repo, transport, partnerSigning)
    }

    private val localProfile = ParticipantProfile(
        firstName = "Jordan",
        lastName = "Local",
        dateOfBirthMillis = 900_000_000_000L,
        gender = ParticipantGender.FEMALE,
        meetingLatitude = 12.97,
        meetingLongitude = 77.59,
        adultDeclarationConfirmed = true,
        installationId = "LOCAL-1"
    )

    private val approvedSelfie = JointSelfieState(
        phase = JointSelfiePhase.APPROVED_BY_BOTH,
        sessionId = "SES-LOCAL-101",
        encryptedFilePath = "s.enc",
        imageSha256 = "SELFIE_HASH",
        detectedFaceCount = 2,
        localDecision = ApprovalDecision.APPROVED,
        partnerDecision = ApprovalDecision.APPROVED
    )

    @Test
    fun `standard catalogue contains all 12 categories and exact 83 neutral educational activities`() {
        assertEquals(12, ConsentParameterCategory.entries.size)
        assertEquals(83, StandardIntimacyCatalogue.allEntries.size)
        assertEquals(83, StandardIntimacyCatalogue.allEntries.map { it.id }.distinct().size)

        val expectedCounts = mapOf(
            ConsentParameterCategory.AFFECTION_ROMANTIC to 12,
            ConsentParameterCategory.NON_GENITAL_TOUCH to 11,
            ConsentParameterCategory.GENITAL_MANUAL to 6,
            ConsentParameterCategory.ORAL_SEXUAL to 4,
            ConsentParameterCategory.VAGINAL_SEXUAL to 3,
            ConsentParameterCategory.ANAL_SEXUAL to 5,
            ConsentParameterCategory.PROTECTION_CONTRACEPTION to 10,
            ConsentParameterCategory.INTIMATE_MEDIA to 10,
            ConsentParameterCategory.BOUNDARIES_RESTRICTIONS to 9,
            ConsentParameterCategory.SUBSTANCE_CAPACITY to 6,
            ConsentParameterCategory.AFTERCARE_PREFERENCES to 7,
            ConsentParameterCategory.CUSTOM_AGREEMENTS to 0
        )
        expectedCounts.forEach { (cat, count) ->
            assertEquals("Category $cat count mismatch", count, StandardIntimacyCatalogue.entriesForCategory(cat).size)
        }

        StandardIntimacyCatalogue.allEntries.forEach { entry ->
            assertTrue("Missing simpleDefinition on ${entry.id}", entry.simpleDefinition.isNotBlank())
            assertTrue("Missing explanation on ${entry.id}", entry.anatomicalOrPracticalExplanation.isNotBlank())
            assertTrue("Missing health info on ${entry.id}", entry.healthAndSafetyInfo.isNotBlank())
            assertTrue("Missing protection info on ${entry.id}", entry.protectionConsiderations.isNotBlank())
        }

        val initialParams = StandardIntimacyCatalogue.createInitialParameters(1000L)
        assertEquals(83, initialParams.size)
        assertTrue(initialParams.all {
            it.localVote == ParameterParticipantVote.NOT_DECIDED &&
                it.partnerVote == ParameterParticipantVote.NOT_DECIDED &&
                !it.hasLocalResponded &&
                !it.hasPartnerResponded &&
                it.isStandardCatalogueItem
        })
    }

    @Test
    fun `synonym and terminology search matches colloquial and clinical terms accurately`() {
        val params = StandardIntimacyCatalogue.createInitialParameters(1000L)

        val frenchHits = params.filter { StandardIntimacyCatalogue.matchesSearch(it, "french") }
        assertTrue(frenchHits.any { it.id == "aff-french-kissing" })

        val oralFemaleHits = params.filter { StandardIntimacyCatalogue.matchesSearch(it, "cunnilingus") }
        assertTrue(oralFemaleHits.any { it.id == "oral-female" })

        val oralMaleHits = params.filter { StandardIntimacyCatalogue.matchesSearch(it, "fellatio") }
        assertTrue(oralMaleHits.any { it.id == "oral-male" })

        val maleCondomHits = params.filter { StandardIntimacyCatalogue.matchesSearch(it, "prophylactic") }
        assertTrue(maleCondomHits.any { it.id == "prot-male-condom" })

        val dentalDamHits = params.filter { StandardIntimacyCatalogue.matchesSearch(it, "dental dam") }
        assertTrue(dentalDamHits.any { it.id == "prot-other-barrier" })

        val recordingHits = params.filter { StandardIntimacyCatalogue.matchesSearch(it, "recording") }
        assertTrue(recordingHits.any { it.id == "media-video" })
        assertTrue(recordingHits.any { it.id == "media-audio" })
    }

    @Test
    fun `activity conditions invalidate confirmation block pending or declined states and reflect in report`() {
        val (repo, transport, partnerSigning) = buildFixture()
        val conn = transport.connectionState.value

        // Resolve all 83 standard items
        repo.parameters.value.forEach { p ->
            repo.setLocalParameterVote(p.id, ParameterParticipantVote.AGREE, localProfile, conn, approvedSelfie)
            transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
                parameterId = p.id,
                partnerVote = ParameterParticipantVote.AGREE,
                note = "",
                receivedAtMillis = 1000L
            )
        }

        // Attach a CONDOM_REQUIRED condition to vaginal-intercourse -> partner ACK pending -> blocks finalisation
        repo.addActivityCondition(
            parameterId = "vag-intercourse",
            type = ConditionType.CONDOM_REQUIRED,
            description = "External latex or polyisoprene condom required before any penetration.",
            profile = localProfile,
            connectionState = conn,
            selfieState = approvedSelfie
        )

        val condId = repo.parameters.value.first { it.id == "vag-intercourse" }.conditions.first().id
        val pendingGate = ConsentFinalisationEvaluator.evaluate(
            repo.parameters.value, repo.sessionState.value, conn, approvedSelfie
        )
        assertFalse(pendingGate.canConfirmLocally)
        assertTrue(FinalisationBlockReason.UNRESOLVED_OR_CONFLICTING_CONDITIONS in pendingGate.blockReasons)
        assertEquals(ConsentFinalisationEvaluator.CONDITION_GATE_MESSAGE, pendingGate.summaryMessage)
        assertTrue(repo.confirmFinalParametersLocally(localProfile, conn, approvedSelfie).isFailure)

        // Partner declines condition -> stays blocked due to conflict
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerConditionAckUpdated(
            parameterId = "vag-intercourse",
            conditionId = condId,
            partnerAck = ConditionAckStatus.DECLINED,
            receivedAtMillis = 1100L
        )
        val conflictGate = ConsentFinalisationEvaluator.evaluate(
            repo.parameters.value, repo.sessionState.value, conn, approvedSelfie
        )
        assertFalse(conflictGate.canConfirmLocally)
        assertTrue(conflictGate.outstandingActivities.any { it.parameterId == "vag-intercourse" })

        // Partner changes mind and acknowledges condition -> gate unlocks cleanly
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerConditionAckUpdated(
            parameterId = "vag-intercourse",
            conditionId = condId,
            partnerAck = ConditionAckStatus.ACKNOWLEDGED,
            receivedAtMillis = 1200L
        )
        assertTrue(repo.confirmFinalParametersLocally(localProfile, conn, approvedSelfie).isSuccess)
        val digest = repo.sessionState.value.currentCanonicalParameterDigest
        val partnerSig = partnerSigning.signConfirmationPayload("${repo.sessionState.value.sessionId}|${repo.sessionState.value.currentVersionNumber}|$digest".toByteArray())
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
            confirmed = true,
            versionNumber = repo.sessionState.value.currentVersionNumber,
            canonicalDigest = digest,
            signatureBase64 = partnerSig.signatureBase64,
            signerPublicKeyBase64 = partnerSig.publicKeyBase64,
            signerKeySha256 = partnerSig.publicKeySha256,
            receivedAtMillis = 1300L
        )
        assertTrue(repo.sessionState.value.bothConfirmedFinalParameters)

        val report = repo.generateReport(
            ReportFormat.PDF, localProfile, conn, approvedSelfie,
            DeviceKeyMetadata(keyGenerated = true), partnerSigning.getPublisherAttestationInfo()
        ).getOrThrow()

        assertEquals(1, report.activeConditionCount)
        assertTrue(report.previewSections["5. Activity Breakdown & Classifications"]?.contains("Condom Required") == true)
        assertTrue(report.previewSections["10. Legal Scope, Medical & Non-Irrevocability Notice"]?.contains(ConsentFinalisationEvaluator.MEDICAL_AND_CAPACITY_NOTICE) == true)
    }

    @Test
    fun `category 12 custom entries validate wording avoid inheritance and require both resolutions`() {
        val (repo, transport, _) = buildFixture()
        val conn = transport.connectionState.value

        // Blank, short, or ambiguous custom entries must fail validation
        assertTrue(CustomActivityValidator.validate("   ", "").isValid.not())
        assertTrue(CustomActivityValidator.validate("ab", "").isValid.not())
        assertTrue(CustomActivityValidator.validate("tbd", "").isValid.not())
        assertTrue(CustomActivityValidator.validate("anything", "").isValid.not())
        assertTrue(repo.addCustomParameterResult(ConsentParameterCategory.CUSTOM_AGREEMENTS, "tbd", "", false, localProfile, conn, approvedSelfie).isFailure)

        // Resolve all 83 standard items as mutually agreed first
        repo.parameters.value.forEach { p ->
            repo.setLocalParameterVote(p.id, ParameterParticipantVote.AGREE, localProfile, conn, approvedSelfie)
            transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
                parameterId = p.id, partnerVote = ParameterParticipantVote.AGREE, note = "", receivedAtMillis = 1000L
            )
        }
        assertTrue(repo.confirmFinalParametersLocally(localProfile, conn, approvedSelfie).isSuccess)
        assertTrue(repo.sessionState.value.localParametersConfirmed)

        // Adding a Category 12 custom activity MUST invalidate previous confirmation & require its own independent votes
        val customAdded = repo.addCustomParameterResult(
            category = ConsentParameterCategory.CUSTOM_AGREEMENTS,
            title = "Quiet dimmed bedroom lighting only",
            description = "Keep room lights dimmed and phone notifications silenced.",
            flagDiscussFirst = false,
            profile = localProfile,
            connectionState = conn,
            selfieState = approvedSelfie
        ).getOrThrow()

        assertFalse(customAdded.isStandardCatalogueItem)
        assertFalse(repo.sessionState.value.localParametersConfirmed)
        assertEquals(ParameterParticipantVote.NOT_DECIDED, customAdded.localVote)
        assertEquals(ParameterParticipantVote.NOT_DECIDED, customAdded.partnerVote)
        assertTrue(repo.confirmFinalParametersLocally(localProfile, conn, approvedSelfie).isFailure)
    }

    @Test
    fun `progress summary counts reviewed and resolved separately without conflating with consent`() {
        val params = listOf(
            StandardIntimacyCatalogue.createInitialParameters(100L)[0].copy(
                localVote = ParameterParticipantVote.AGREE, hasLocalResponded = true
            ),
            StandardIntimacyCatalogue.createInitialParameters(100L)[1].copy(
                localVote = ParameterParticipantVote.DO_NOT_AGREE, hasLocalResponded = true
            ),
            StandardIntimacyCatalogue.createInitialParameters(100L)[2].copy(
                localVote = ParameterParticipantVote.DISCUSS_FIRST, hasLocalResponded = true
            ),
            StandardIntimacyCatalogue.createInitialParameters(100L)[3].copy(
                localVote = ParameterParticipantVote.NOT_DECIDED, hasLocalResponded = true
            ),
            StandardIntimacyCatalogue.createInitialParameters(100L)[4] // unanswered NOT_DECIDED
        )
        val summary = ParticipantProgressSummary.fromParameters(params, forLocal = true, participantLabel = "Participant A")
        assertEquals(5, summary.totalActivities)
        assertEquals(4, summary.reviewedCount)
        assertEquals(2, summary.resolvedCount)
        assertEquals(1, summary.agreedCount)
        assertEquals(1, summary.declinedCount)
        assertEquals(1, summary.discussFirstCount)
        assertEquals(1, summary.notDecidedExplicitCount)
        assertEquals(1, summary.notYetAnsweredCount)
    }

    @Test
    fun `developer catalogue scenarios simulate outcomes and synthetic watermark cleanly`() {
        val (repo, transport, signing) = buildFixture()
        val conn = transport.connectionState.value

        // Scenario: UNRESOLVED_DISCUSS_AND_CONDITIONS must block finalisation
        repo.simulateDeveloperCatalogueScenario(DeveloperCatalogueScenario.UNRESOLVED_DISCUSS_AND_CONDITIONS, localProfile, conn, approvedSelfie)
        assertTrue(repo.confirmFinalParametersLocally(localProfile, conn, approvedSelfie).isFailure)

        // Scenario: CUSTOM_AGREEMENT_AND_CONFLICT adds Category 12 item + declined condition -> blocks finalisation
        repo.simulateDeveloperCatalogueScenario(DeveloperCatalogueScenario.CUSTOM_AGREEMENT_AND_CONFLICT, localProfile, conn, approvedSelfie)
        assertTrue(repo.parameters.value.any { !it.isStandardCatalogueItem })
        assertTrue(repo.confirmFinalParametersLocally(localProfile, conn, approvedSelfie).isFailure)

        // Scenario: MIXED_DISAGREEMENTS_AND_DECLINES resolves all 83 with agreements, disagreements, declines + condition -> generates watermarked report
        repo.simulateDeveloperCatalogueScenario(DeveloperCatalogueScenario.MIXED_DISAGREEMENTS_AND_DECLINES, localProfile, conn, approvedSelfie)
        assertTrue(repo.sessionState.value.bothConfirmedFinalParameters)
        assertTrue(signing.verifyRecordChain(repo.recordVersions.value))

        val syntheticReport = repo.generateReport(
            ReportFormat.PDF,
            localProfile,
            conn,
            approvedSelfie,
            DeviceKeyMetadata(keyGenerated = true),
            signing.getPublisherAttestationInfo(),
            isSimulated = true
        ).getOrThrow()

        assertTrue(syntheticReport.isSimulated)
        assertNotNull(syntheticReport.previewSections["0. Developer Sandbox Watermark"])
        assertTrue(
            syntheticReport.previewSections["0. Developer Sandbox Watermark"]!!
                .contains("DEVELOPER TEST — SYNTHETIC DATA — NOT VALID EVIDENCE")
        )
        assertTrue(syntheticReport.rejectedCount > 0)
        assertTrue(syntheticReport.withdrawnCount > 0)
        assertNotEquals("GENESIS", syntheticReport.previousVersionSha256)
    }
}
