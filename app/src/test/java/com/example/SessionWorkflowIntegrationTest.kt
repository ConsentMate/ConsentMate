package com.example

import android.graphics.Bitmap
import com.example.data.local.LocalEncryptedStorageManager
import com.example.data.repository.LocalConsentSessionRepository
import com.example.data.repository.LocalSelfieConfirmationRepository
import com.example.data.repository.isSafeSelfieImageDimensions
import com.example.data.repository.MAX_SELFIE_DECODE_PIXELS
import com.example.domain.model.ActivityCondition
import com.example.domain.model.AgreementStatus
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentReport
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.DeviceSignatureResult
import com.example.domain.model.FaceDetectionResult
import com.example.domain.model.JointSelfiePhase
import com.example.domain.model.JointSelfieState
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantGender
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PartnerProfileSummary
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.ReconciliationStatus
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionRecordVersion
import com.example.domain.model.SignatureArchitectureStatus
import com.example.domain.model.TimeIntegritySnapshot
import com.example.domain.repository.BluetoothTransportService
import com.example.domain.repository.CryptographicSigningService
import com.example.domain.repository.FaceDetectionService
import com.example.domain.repository.IncomingParameterSyncEvent
import com.example.domain.repository.IncomingParameterSyncEnvelope
import com.example.domain.repository.IncomingSelfieFrameEnvelope
import com.example.domain.repository.IncomingSelfieDecisionEnvelope
import com.example.domain.repository.IncomingSelfieResetEnvelope
import com.example.domain.repository.IncomingSelfieDecision
import com.example.domain.repository.IncomingSelfiePayload
import com.example.domain.repository.ReportDocumentExporter
import com.example.domain.repository.TimeAndIntegrityService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import sun.misc.Unsafe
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
class SessionWorkflowIntegrationTest {

    // Repository workflow tests exercise persistence semantics, not Android Keystore
    // or AtomicFile framework plumbing. Those storage primitives have dedicated
    // Robolectric coverage in ExampleRobolectricTest.
    private class FileBackedWorkspaceStorage(private val directory: File) :
        LocalEncryptedStorageManager(directory) {
        override fun writeEncryptedText(fileName: String, plainText: String): File {
            val target = File(directory, fileName)
            target.writeText(plainText, Charsets.UTF_8)
            return target
        }

        override fun readEncryptedText(fileName: String): String? =
            File(directory, fileName).takeIf { it.isFile }?.readText(Charsets.UTF_8)

        override fun deleteFile(fileName: String) {
            File(directory, fileName).delete()
        }

        override fun wipeAllEncryptedFiles() {
            directory.listFiles()?.forEach { it.delete() }
        }
    }

    private class FakeBluetoothTransport : BluetoothTransportService {
        override val connectionState = MutableStateFlow(PartnerConnectionState())
        override val incomingSelfieFrame = MutableStateFlow<IncomingSelfiePayload?>(null)
        override val incomingSelfieDecision = MutableStateFlow<IncomingSelfieDecision?>(null)
        override val incomingSelfieReset = MutableStateFlow<String?>(null)
        private val queuedSelfieFrames = MutableSharedFlow<IncomingSelfieFrameEnvelope>(extraBufferCapacity = 16)
        private val queuedSelfieDecisions = MutableSharedFlow<IncomingSelfieDecisionEnvelope>(extraBufferCapacity = 16)
        private val queuedSelfieResets = MutableSharedFlow<IncomingSelfieResetEnvelope>(extraBufferCapacity = 16)
        override val incomingSelfieFrameStream: Flow<IncomingSelfieFrameEnvelope> = merge(
            incomingSelfieFrame.filterNotNull().map { IncomingSelfieFrameEnvelope(it, null, null, null) },
            queuedSelfieFrames
        )
        override val incomingSelfieDecisionStream: Flow<IncomingSelfieDecisionEnvelope> = merge(
            incomingSelfieDecision.filterNotNull().map { IncomingSelfieDecisionEnvelope(it, null, null, null) },
            queuedSelfieDecisions
        )
        override val incomingSelfieResetStream: Flow<IncomingSelfieResetEnvelope> = merge(
            incomingSelfieReset.filterNotNull().map { IncomingSelfieResetEnvelope(it, null, null, null) },
            queuedSelfieResets
        )
        fun emitQueuedSelfieDecision(decision: IncomingSelfieDecision): Boolean =
            queuedSelfieDecisions.tryEmit(IncomingSelfieDecisionEnvelope(decision, null, null, null))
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

        var selfieDecisionSendSucceeds = true
        var versionSyncSendSucceeds = true
        var sentConfirmations = 0
        var sentWithdrawals = 0
        var sentVersionSyncs = 0
        var lastSentDigest: String? = null
        val sentSessionScopedMessageIds = mutableListOf<String>()

        private fun recordSessionScopedSend(sessionId: String): Boolean {
            if (!connectionState.value.isAuthenticated || sessionId.isBlank()) return false
            sentSessionScopedMessageIds += sessionId
            return true
        }

        override fun refreshAdapterAndBondedDevices() {}
        override fun startDiscovery() {}
        override fun stopDiscovery() {}
        override fun startListeningAsHost(localProfile: ParticipantProfile) {}
        override fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile) {}
        override fun confirmSasMatch() {}
        override fun sendSelfieImage(sessionId: String, jpegBytes: ByteArray, sha256: String, faceCount: Int) = true
        override fun sendSelfieDecision(sessionId: String, imageSha256: String, approved: Boolean) = selfieDecisionSendSucceeds
        override fun sendSelfieReset(sessionId: String) = true
        override fun sendParameterVote(parameterId: String, vote: ParameterParticipantVote, note: String) =
            connectionState.value.isAuthenticated
        override fun sendCustomParameterAdded(parameter: ConsentParameter) = connectionState.value.isAuthenticated
        override fun sendParameterVote(sessionId: String, parameterId: String, vote: ParameterParticipantVote, note: String) =
            recordSessionScopedSend(sessionId)
        override fun sendCustomParameterAdded(sessionId: String, parameter: ConsentParameter) =
            recordSessionScopedSend(sessionId)
        override fun sendActivityConditionAdded(sessionId: String, parameterId: String, condition: ActivityCondition) =
            recordSessionScopedSend(sessionId)
        override fun sendActivityConditionAck(sessionId: String, parameterId: String, conditionId: String, ack: ConditionAckStatus) =
            recordSessionScopedSend(sessionId)
        override fun sendParameterFinalConfirmation(
            sessionId: String,
            confirmed: Boolean,
            versionNumber: Int,
            canonicalDigest: String,
            signatureBase64: String?,
            signerPublicKeyBase64: String?,
            signerKeySha256: String?
        ): Boolean {
            if (!recordSessionScopedSend(sessionId)) return false
            sentConfirmations++
            lastSentDigest = canonicalDigest
            return true
        }
        override fun sendParameterFinalConfirmation(
            confirmed: Boolean,
            versionNumber: Int,
            canonicalDigest: String,
            signatureBase64: String?,
            signerPublicKeyBase64: String?,
            signerKeySha256: String?
        ): Boolean {
            sentConfirmations++
            lastSentDigest = canonicalDigest
            return true
        }
        override fun sendConsentWithdrawal(reason: String): Boolean {
            sentWithdrawals++
            return connectionState.value.isAuthenticated
        }
        override fun sendConsentWithdrawal(sessionId: String, reason: String): Boolean {
            if (!recordSessionScopedSend(sessionId)) return false
            sentWithdrawals++
            return true
        }
        override fun sendVersionSyncSnapshot(
            sessionId: String,
            versionNumber: Int,
            status: SessionLifecycleStatus,
            withdrawalReason: String?,
            canonicalDigest: String,
            parameters: List<ConsentParameter>
        ): Boolean {
            sentVersionSyncs++
            return connectionState.value.isAuthenticated && versionSyncSendSucceeds
        }
        override fun reconnectLockedPartner(localProfile: ParticipantProfile) {}
        override fun closePartnerSession() {}
        override fun simulateDeveloperAuthenticatedSession() {}
        override fun simulateDeveloperBluetoothDrop() {}
    }

    private class JvmEcdsaSigningService : CryptographicSigningService {
        private val keyPair = KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp256r1"))
        }.generateKeyPair()
        private val pubB64 = Base64.getEncoder().encodeToString(keyPair.public.encoded)
        private val pubSha = sha256Hex(keyPair.public.encoded)

        override fun inspectDeviceSigningKey() = DeviceKeyMetadata(
            keyGenerated = true,
            publicKeyBase64 = pubB64,
            publicKeySha256Preview = pubSha.take(24)
        )

        override fun generateDeviceSigningKeyIfNeeded() = inspectDeviceSigningKey()

        override fun signConfirmationPayload(payload: ByteArray): DeviceSignatureResult {
            val sig = Signature.getInstance("SHA256withECDSA").apply {
                initSign(keyPair.private)
                update(payload)
            }.sign()
            return DeviceSignatureResult(
                publicKeyBase64 = pubB64,
                publicKeySha256 = pubSha,
                signatureBase64 = Base64.getEncoder().encodeToString(sig)
            )
        }

        override fun verifyConfirmationSignature(
            payload: ByteArray,
            signatureBase64: String,
            publicKeyBase64: String
        ): Boolean = runCatching {
            val pubBytes = Base64.getDecoder().decode(publicKeyBase64)
            val sigBytes = Base64.getDecoder().decode(signatureBase64)
            val pubKey = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(pubBytes))
            Signature.getInstance("SHA256withECDSA").apply {
                initVerify(pubKey)
                update(payload)
            }.verify(sigBytes)
        }.getOrDefault(false)

        override fun getPublisherAttestationInfo() = PublisherAttestationInfo(
            packageId = "com.consentmate.app",
            versionName = "1.0.0",
            versionCode = 1L,
            apkSigningCertSha256 = "TEST-APK-DIGEST"
        )

        override fun verifyRecordChain(versions: List<SessionRecordVersion>): Boolean {
            if (versions.isEmpty()) return true
            val ascending = versions.sortedBy { it.versionNumber }
            return ascending.first().previousVersionSha256 == "GENESIS" &&
                ascending.zipWithNext().all { (a, b) -> b.previousVersionSha256 == a.recordSha256 }
        }

        private fun sha256Hex(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02X".format(it) }
    }

    private class FailingLocalSigningService(
        private val delegate: CryptographicSigningService
    ) : CryptographicSigningService by delegate {
        override fun signConfirmationPayload(payload: ByteArray): DeviceSignatureResult? = null
    }

    private class FakeTimeIntegrityService : TimeAndIntegrityService {
        override fun captureSnapshot(
            profile: ParticipantProfile,
            bluetoothInterruptionCount: Int,
            clockSkewMillis: Long?
        ) = TimeIntegritySnapshot(
            capturedAtWallClockMillis = 1_700_000_000_000L,
            utcIsoTimestamp = "2023-11-14T22:13:20Z",
            timezoneId = "UTC",
            timezoneOffsetLabel = "+00:00",
            monotonicElapsedRealtimeMillis = 5000L,
            uptimeMillis = 4000L,
            bootCount = 1,
            bluetoothInterruptionCount = bluetoothInterruptionCount,
            crossDeviceClockSkewMillis = clockSkewMillis
        )
    }

    private class TempReportExporter : ReportDocumentExporter {
        private val tempDir: File = Files.createTempDirectory("cm_test_reports").toFile()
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
            File(tempDir, "${report.id}.${format.extension}").apply {
                writeText("Report ${report.id} v${report.versionNumber} sha=${report.recordSha256}")
            }
        }
        override fun getExportedFile(fileName: String) = File(tempDir, fileName).takeIf { it.exists() }
        override fun deleteExportedFile(fileName: String) { File(tempDir, fileName).delete() }
        override fun wipeAllExportedFiles() { tempDir.listFiles()?.forEach { it.delete() } }
        override fun inspectExportStorage() = 0 to 0L
    }

    private fun fixture(): Triple<LocalConsentSessionRepository, FakeBluetoothTransport, JvmEcdsaSigningService> {
        val transport = FakeBluetoothTransport()
        val partnerSigning = JvmEcdsaSigningService()
        val localSigning = JvmEcdsaSigningService()
        val scope = TestScope(UnconfinedTestDispatcher())
        val repo = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = transport,
            encryptedStorage = FileBackedWorkspaceStorage(Files.createTempDirectory("cm_secure").toFile()),
            signingService = localSigning,
            reportExporter = TempReportExporter(),
            scope = scope
        )

        val peer = BluetoothPeer("AA:BB:CC:DD:EE:FF", "Partner Pixel", isBonded = true)
        val partnerSummary = PartnerProfileSummary(
            installationId = "CM-PARTNER-B",
            displayName = "Alex Partner",
            calculatedAge = 24,
            genderLabel = "Male",
            latitude = 37.77,
            longitude = -122.41,
            adultDeclared = true,
            signingPublicKeyBase64 = partnerSigning.inspectDeviceSigningKey().publicKeyBase64,
            signingPublicKeySha256 = partnerSigning.inspectDeviceSigningKey().publicKeySha256Preview
        )
        transport.connectionState.value = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = peer,
            partnerSummary = partnerSummary,
            sasVerificationCode = "123456",
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        val profile = ParticipantProfile(
            firstName = "Jordan",
            lastName = "Local",
            dateOfBirthMillis = 900_000_000_000L,
            gender = ParticipantGender.FEMALE,
            meetingLatitude = 37.77,
            meetingLongitude = -122.41,
            adultDeclarationConfirmed = true,
            installationId = "CM-LOCAL-A"
        )
        repo.syncParticipantContext(profile, transport.connectionState.value)
        transport.incomingEnvelopeSessionId = repo.sessionState.value.sessionId
        return Triple(repo, transport, partnerSigning)
    }

    private val localProfile = ParticipantProfile(
        firstName = "Jordan",
        lastName = "Local",
        dateOfBirthMillis = 900_000_000_000L,
        gender = ParticipantGender.FEMALE,
        meetingLatitude = 37.77,
        meetingLongitude = -122.41,
        adultDeclarationConfirmed = true,
        installationId = "CM-LOCAL-A"
    )

    private val approvedSelfie = JointSelfieState(
        phase = JointSelfiePhase.APPROVED_BY_BOTH,
        sessionId = "SES-LOCAL-101",
        encryptedFilePath = "selfie_SES-LOCAL-101.enc",
        imageSha256 = "AABBCCDD11223344",
        detectedFaceCount = 2,
        localDecision = ApprovalDecision.APPROVED,
        partnerDecision = ApprovalDecision.APPROVED
    )

    @Test
    fun `queued Bluetooth update from another consent session is rejected`() {
        val (repo, transport, _) = fixture()
        val activeSessionId = repo.sessionState.value.sessionId
        transport.incomingEnvelopeSessionId = activeSessionId
        val parameter = repo.parameters.value.first()
        val originalVote = parameter.partnerVote

        transport.incomingEnvelopeSessionId = "SES-STALE-PREVIOUS"
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
            parameterId = parameter.id,
            partnerVote = if (originalVote == ParameterParticipantVote.AGREE) {
                ParameterParticipantVote.entries.first { it != ParameterParticipantVote.AGREE }
            } else {
                ParameterParticipantVote.AGREE
            },
            note = "stale update must not cross session boundary",
            receivedAtMillis = 1_800_000_000_000L
        )

        assertEquals(
            originalVote,
            repo.parameters.value.first { it.id == parameter.id }.partnerVote
        )
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "QUEUED-EVENT-SESSION-MISMATCH"
        })

        // Missing session identity is also rejected; it must never fall back to partner-only trust.
        transport.incomingEnvelopeSessionId = ""
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
            parameterId = parameter.id,
            partnerVote = originalVote,
            note = "missing session identity must be rejected",
            receivedAtMillis = 1_800_000_000_001L
        )
        assertTrue(repo.timelineEvents.value.count {
            it.verificationTag == "QUEUED-EVENT-SESSION-MISMATCH"
        } >= 2)
    }

    @Test
    fun `outbound Bluetooth updates use the active consent session identifier`() {
        val (repo, transport, _) = fixture()
        val activeSessionId = repo.sessionState.value.sessionId
        val parameter = repo.parameters.value.first()

        repo.setLocalParameterVote(
            parameter.id,
            ParameterParticipantVote.AGREE,
            localProfile,
            transport.connectionState.value,
            approvedSelfie
        )
        repo.withdrawConsentLocally(
            "Session-scoped withdrawal regression test",
            localProfile,
            transport.connectionState.value,
            approvedSelfie
        )

        assertTrue(transport.sentSessionScopedMessageIds.isNotEmpty())
        assertTrue(transport.sentSessionScopedMessageIds.all { it == activeSessionId })
    }

    @Test
    fun `different partner installation is rejected until deliberate workspace wipe`() {
        val (repo, transport, _) = fixture()
        val original = transport.connectionState.value
        val replacement = original.copy(
            partnerSummary = original.partnerSummary!!.copy(
                installationId = "CM-PARTNER-REPLACEMENT",
                displayName = "Replacement Partner"
            )
        )

        transport.connectionState.value = replacement
        transport.connectionState.value = replacement
        repo.syncParticipantContext(localProfile, replacement)
        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "PARTNER-IDENTITY-MISMATCH"
        })
        assertEquals("Alex Partner", repo.sessionState.value.partnerDisplayName)
        val guardedParameterId = repo.parameters.value.first().id
        val untouchedVote = repo.parameters.value.first { it.id == guardedParameterId }.partnerVote
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
            parameterId = guardedParameterId,
            partnerVote = ParameterParticipantVote.AGREE,
            note = "must not be accepted from a changed installation",
            receivedAtMillis = 1_800_000_000_000L
        )
        assertEquals(
            untouchedVote,
            repo.parameters.value.first { it.id == guardedParameterId }.partnerVote
        )

        val eventsBeforeReconnect = repo.timelineEvents.value.size
        repo.onConnectionReauthenticatedNeedReconcile(localProfile, replacement)
        assertEquals(0, transport.sentVersionSyncs)
        // The same rejected peer was already recorded; repeated reconnect attempts
        // must remain blocked without flooding the tamper-evident timeline.
        assertEquals(eventsBeforeReconnect, repo.timelineEvents.value.size)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "PARTNER-IDENTITY-MISMATCH"
        })

        // A deliberate full local wipe removes the previous partner binding.
        repo.resetSessionData()
        repo.syncParticipantContext(localProfile, replacement)
        assertFalse(repo.timelineEvents.value.any {
            it.verificationTag == "PARTNER-INSTALLATION-MISMATCH"
        })
        assertEquals("Replacement Partner", repo.sessionState.value.partnerDisplayName)
    }


    @Test
    fun `same partner installation cannot silently replace its trusted signing key`() {
        val (repo, transport, _) = fixture()
        val replacementSigning = JvmEcdsaSigningService()
        val replacementKey = replacementSigning.inspectDeviceSigningKey()
        val original = transport.connectionState.value
        val substituted = original.copy(
            partnerSummary = original.partnerSummary!!.copy(
                signingPublicKeyBase64 = replacementKey.publicKeyBase64,
                signingPublicKeySha256 = replacementKey.publicKeySha256Preview
            )
        )

        repo.syncParticipantContext(localProfile, substituted)
        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "PARTNER-IDENTITY-MISMATCH"
        })
        assertEquals("Alex Partner", repo.sessionState.value.partnerDisplayName)
        assertEquals(0, transport.sentVersionSyncs)

        repo.resetSessionData()
        repo.syncParticipantContext(localProfile, substituted)
        assertFalse(repo.timelineEvents.value.any {
            it.verificationTag == "PARTNER-IDENTITY-MISMATCH"
        })
        assertEquals("Alex Partner", repo.sessionState.value.partnerDisplayName)
    }

    @Test
    fun `authenticated partner metadata with a non EC key is rejected before trust`() {
        val (repo, transport, _) = fixture()
        val invalidIdentity = transport.connectionState.value.copy(
            partnerSummary = transport.connectionState.value.partnerSummary!!.copy(
                signingPublicKeyBase64 = Base64.getEncoder().encodeToString("not-an-ec-key".toByteArray()),
                signingPublicKeySha256 = "AABBCCDDEEFF001122334455"
            )
        )

        repo.syncParticipantContext(localProfile, invalidIdentity)

        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "PARTNER-IDENTITY-MISMATCH"
        })
        assertEquals("Alex Partner", repo.sessionState.value.partnerDisplayName)
    }

    @Test
    fun `authenticated partner with missing installation ID is rejected`() {
        val (repo, transport, _) = fixture()
        val missingId = transport.connectionState.value.copy(
            partnerSummary = transport.connectionState.value.partnerSummary!!.copy(
                installationId = ""
            )
        )

        repo.syncParticipantContext(localProfile, missingId)

        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertEquals("Alex Partner", repo.sessionState.value.partnerDisplayName)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "PARTNER-IDENTITY-MISMATCH" &&
                it.detail.contains("installation ID missing")
        })
    }

    @Test
    fun `authenticated partner without summary is rejected`() {
        val (repo, transport, _) = fixture()
        val missingSummary = transport.connectionState.value.copy(partnerSummary = null)

        repo.syncParticipantContext(localProfile, missingSummary)

        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertEquals("Alex Partner", repo.sessionState.value.partnerDisplayName)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "PARTNER-IDENTITY-MISMATCH"
        })
    }

    @Test
    fun `trusted partner signing identity survives workspace restore and rejects same install key substitution`() {
        val tempDir = Files.createTempDirectory("cm_partner_key_restore").toFile()
        val fakeStorage = object : LocalEncryptedStorageManager(tempDir) {
            override fun writeEncryptedText(fileName: String, plainText: String): File =
                File(tempDir, fileName).apply { writeText(plainText, Charsets.UTF_8) }
            override fun readEncryptedText(fileName: String): String? =
                File(tempDir, fileName).takeIf { it.exists() }?.readText(Charsets.UTF_8)
        }
        val originalPartnerSigning = JvmEcdsaSigningService()
        val replacementPartnerSigning = JvmEcdsaSigningService()
        val localSigning = JvmEcdsaSigningService()
        val originalKey = originalPartnerSigning.inspectDeviceSigningKey()
        val originalTransport = FakeBluetoothTransport()
        val originalConnection = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:FF", "Partner Pixel", isBonded = true),
            partnerSummary = PartnerProfileSummary(
                installationId = "CM-PARTNER-PERSISTED",
                displayName = "Alex Partner",
                calculatedAge = 24,
                genderLabel = "Male",
                latitude = 37.77,
                longitude = -122.41,
                adultDeclared = true,
                signingPublicKeyBase64 = originalKey.publicKeyBase64,
                signingPublicKeySha256 = originalKey.publicKeySha256Preview
            ),
            sasVerificationCode = "123456",
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        originalTransport.connectionState.value = originalConnection
        val firstRepository = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = originalTransport,
            encryptedStorage = fakeStorage,
            signingService = localSigning,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        firstRepository.syncParticipantContext(localProfile, originalConnection)
        assertTrue(File(tempDir, "session_workspace_v1.enc").exists())
        firstRepository.startOrResumeSession(localProfile, originalConnection)

        val matchingTransport = FakeBluetoothTransport()
        matchingTransport.connectionState.value = originalConnection
        val matchingRepository = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = matchingTransport,
            encryptedStorage = fakeStorage,
            signingService = localSigning,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        matchingRepository.syncParticipantContext(localProfile, originalConnection)
        assertFalse(matchingRepository.sessionState.value.requiresReconciliation)
        assertFalse(matchingRepository.timelineEvents.value.any {
            it.verificationTag == "PARTNER-IDENTITY-MISMATCH"
        })

        val restoredTransport = FakeBluetoothTransport()
        val replacementKey = replacementPartnerSigning.inspectDeviceSigningKey()
        val replacementConnection = originalConnection.copy(
            partnerSummary = originalConnection.partnerSummary!!.copy(
                signingPublicKeyBase64 = replacementKey.publicKeyBase64,
                signingPublicKeySha256 = replacementKey.publicKeySha256Preview
            )
        )
        restoredTransport.connectionState.value = replacementConnection
        val restoredRepository = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = restoredTransport,
            encryptedStorage = fakeStorage,
            signingService = localSigning,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )

        restoredRepository.syncParticipantContext(localProfile, replacementConnection)

        assertTrue(restoredRepository.sessionState.value.requiresReconciliation)
        assertEquals("Alex Partner", restoredRepository.sessionState.value.partnerDisplayName)
        assertTrue(restoredRepository.timelineEvents.value.any {
            it.verificationTag == "PARTNER-IDENTITY-MISMATCH"
        })
    }

    @Test
    fun `rejects stale partner confirmation and tampered signature before gating report export`() {
        val (repo, transport, partnerSigning) = fixture()
        val conn = transport.connectionState.value

        repo.parameters.value.forEach { param ->
            repo.setLocalParameterVote(param.id, ParameterParticipantVote.AGREE, localProfile, conn, approvedSelfie)
            transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
                parameterId = param.id,
                partnerVote = ParameterParticipantVote.AGREE,
                note = "",
                receivedAtMillis = 1_700_000_000_500L
            )
        }
        val versionBeforeChange = repo.sessionState.value.currentVersionNumber
        val digestAtV1 = repo.sessionState.value.currentCanonicalParameterDigest

        // Partner tries confirming with a stale digest -> must be rejected
        val staleSig = partnerSigning.signConfirmationPayload("SES-LOCAL-101|OLD_DIGEST".toByteArray())
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
            confirmed = true,
            versionNumber = 1,
            canonicalDigest = "OLD_DIGEST",
            signatureBase64 = staleSig.signatureBase64,
            signerPublicKeyBase64 = staleSig.publicKeyBase64,
            signerKeySha256 = staleSig.publicKeySha256,
            receivedAtMillis = 1_700_000_001_000L
        )
        assertFalse(repo.sessionState.value.partnerParametersConfirmed)
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "STALE-CONFIRM-BLOCKED" })

        // Unsigned partner confirmations are rejected.
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
            confirmed = true,
            versionNumber = versionBeforeChange,
            canonicalDigest = digestAtV1,
            signatureBase64 = null,
            signerPublicKeyBase64 = null,
            signerKeySha256 = null,
            receivedAtMillis = 1_700_000_001_500L
        )
        assertFalse(repo.sessionState.value.partnerParametersConfirmed)
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "SIG-VERIFY-MISSING" })

        // A different key cannot substitute for the key established during pairing.
        val impostorSigning = JvmEcdsaSigningService()
        val impostorSig = impostorSigning.signConfirmationPayload("SES-LOCAL-101|$versionBeforeChange|$digestAtV1".toByteArray())
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
            confirmed = true,
            versionNumber = versionBeforeChange,
            canonicalDigest = digestAtV1,
            signatureBase64 = impostorSig.signatureBase64,
            signerPublicKeyBase64 = impostorSig.publicKeyBase64,
            signerKeySha256 = impostorSig.publicKeySha256,
            receivedAtMillis = 1_700_000_001_750L
        )
        assertFalse(repo.sessionState.value.partnerParametersConfirmed)
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "SIG-KEY-MISMATCH" })

        // A valid signature for an older version cannot be replayed against the current digest.
        val staleVersion = versionBeforeChange - 1
        val staleVersionSig = partnerSigning.signConfirmationPayload(
            "SES-LOCAL-101|$staleVersion|$digestAtV1".toByteArray()
        )
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
            confirmed = true,
            versionNumber = staleVersion,
            canonicalDigest = digestAtV1,
            signatureBase64 = staleVersionSig.signatureBase64,
            signerPublicKeyBase64 = staleVersionSig.publicKeyBase64,
            signerKeySha256 = staleVersionSig.publicKeySha256,
            receivedAtMillis = 1_700_000_001_875L
        )
        assertFalse(repo.sessionState.value.partnerParametersConfirmed)
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "STALE-CONFIRM-BLOCKED" })

        // Partner sends a valid digest signed by wrong payload -> ECDSA signature check blocks it
        val tamperedSig = partnerSigning.signConfirmationPayload("SES-LOCAL-101|$versionBeforeChange|WRONG".toByteArray())
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
            confirmed = true,
            versionNumber = versionBeforeChange,
            canonicalDigest = digestAtV1,
            signatureBase64 = tamperedSig.signatureBase64,
            signerPublicKeyBase64 = tamperedSig.publicKeyBase64,
            signerKeySha256 = tamperedSig.publicKeySha256,
            receivedAtMillis = 1_700_000_002_000L
        )
        assertFalse(repo.sessionState.value.partnerParametersConfirmed)
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "SIG-VERIFY-FAILED" })

        // Matching canonical digest with valid ECDSA signature + local confirm unlocks export
        val validPartnerSig = partnerSigning.signConfirmationPayload("SES-LOCAL-101|$versionBeforeChange|$digestAtV1".toByteArray())
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
            confirmed = true,
            versionNumber = versionBeforeChange,
            canonicalDigest = digestAtV1,
            signatureBase64 = validPartnerSig.signatureBase64,
            signerPublicKeyBase64 = validPartnerSig.publicKeyBase64,
            signerKeySha256 = validPartnerSig.publicKeySha256,
            receivedAtMillis = 1_700_000_003_000L
        )
        assertTrue(repo.sessionState.value.partnerParametersConfirmed)

        // Report still locked until local participant also confirms
        assertTrue(
            repo.generateReport(
                ReportFormat.PDF,
                localProfile,
                conn,
                approvedSelfie,
                DeviceKeyMetadata(),
                partnerSigning.getPublisherAttestationInfo()
            ).isFailure
        )

        repo.confirmFinalParametersLocally(localProfile, conn, approvedSelfie)
        assertTrue(repo.sessionState.value.bothConfirmedFinalParameters)

        val v1Report = repo.generateReport(
            ReportFormat.PDF,
            localProfile,
            conn,
            approvedSelfie,
            DeviceKeyMetadata(keyGenerated = true),
            partnerSigning.getPublisherAttestationInfo()
        ).getOrThrow()
        assertEquals(SignatureArchitectureStatus.SIGNED_BY_BOTH_DEVICES, v1Report.signatureStatus)

        // Changing a confirmed parameter creates a new version, resets confirmations, and preserves earlier report unchanged
        repo.setLocalParameterVote("aft-communication", ParameterParticipantVote.DO_NOT_AGREE, localProfile, conn, approvedSelfie)
        assertFalse(repo.sessionState.value.bothConfirmedFinalParameters)
        assertFalse(repo.sessionState.value.localParametersConfirmed)
        assertFalse(repo.sessionState.value.partnerParametersConfirmed)
        assertEquals(versionBeforeChange + 1, repo.sessionState.value.currentVersionNumber)
        assertEquals(1, repo.reports.value.size)
        assertEquals(v1Report.recordSha256, repo.reports.value.first().recordSha256)
        assertNotEquals(digestAtV1, repo.sessionState.value.currentCanonicalParameterDigest)
    }

    @Test
    fun `disconnection pauses shared edits requires reconciliation on reconnect and preserves offline withdrawal`() {
        val (repo, transport, partnerSigning) = fixture()
        val connected = transport.connectionState.value

        repo.setLocalParameterVote("aft-communication", ParameterParticipantVote.AGREE, localProfile, connected, approvedSelfie)
        val digestBeforeDrop = repo.sessionState.value.currentCanonicalParameterDigest

        // Connection drops
        val disconnected = connected.copy(
            phase = ConnectionPhase.DISCONNECTED_RECOVERABLE,
            bluetoothInterruptionCount = 1
        )
        transport.connectionState.value = disconnected
        repo.onConnectionLostDuringSession(localProfile, disconnected)
        assertTrue(repo.sessionState.value.requiresReconciliation)

        // Shared parameter vote must be paused while disconnected
        val versionBeforePausedAttempt = repo.sessionState.value.currentVersionNumber
        repo.setLocalParameterVote("bound-physical", ParameterParticipantVote.AGREE, localProfile, disconnected, approvedSelfie)
        assertEquals(versionBeforePausedAttempt, repo.sessionState.value.currentVersionNumber)
        assertEquals(ParameterParticipantVote.NOT_DECIDED, repo.parameters.value.first { it.id == "bound-physical" }.localVote)

        // Reconnect requires reconciliation before unlocking edits
        val reconnected = connected.copy(bluetoothInterruptionCount = 1)
        transport.connectionState.value = reconnected
        repo.onConnectionReauthenticatedNeedReconcile(localProfile, reconnected)
        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertEquals(ReconciliationStatus.AWAITING_PARTNER_SYNC, repo.sessionState.value.reconciliationStatus)

        // An incomplete same-session snapshot must not unlock the workspace.
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.VersionReconciliationReceived(
            sessionId = "SES-LOCAL-101",
            partnerVersionNumber = 1,
            partnerStatus = SessionLifecycleStatus.ACTIVE,
            partnerWithdrawalReason = null,
            partnerCanonicalDigest = digestBeforeDrop,
            partnerParameters = emptyList(),
            receivedAtMillis = 1_700_000_004_850L
        )
        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "RECONCILE-SNAPSHOT-INVALID" })

        // A snapshot from a different session must not reconcile or unlock this workspace.
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.VersionReconciliationReceived(
            sessionId = "SES-UNRELATED",
            partnerVersionNumber = 1,
            partnerStatus = SessionLifecycleStatus.ACTIVE,
            partnerWithdrawalReason = null,
            partnerCanonicalDigest = digestBeforeDrop,
            partnerParameters = repo.parameters.value,
            receivedAtMillis = 1_700_000_004_900L
        )
        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "RECONCILE-SESSION-MISMATCH" })

        // Partner replies with matching digest -> unlocks cleanly
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.VersionReconciliationReceived(
            sessionId = "SES-LOCAL-101",
            partnerVersionNumber = 1,
            partnerStatus = SessionLifecycleStatus.ACTIVE,
            partnerWithdrawalReason = null,
            partnerCanonicalDigest = digestBeforeDrop,
            partnerParameters = repo.parameters.value,
            receivedAtMillis = 1_700_000_005_000L
        )
        assertFalse(repo.sessionState.value.requiresReconciliation)
        assertEquals(ReconciliationStatus.RECONCILED, repo.sessionState.value.reconciliationStatus)

        // Now drop connection again and test immediate offline withdrawal without partner approval
        transport.connectionState.value = disconnected.copy(bluetoothInterruptionCount = 2)
        repo.withdrawConsentLocally("Want to stop immediately offline", localProfile, disconnected, approvedSelfie)
        assertEquals(SessionLifecycleStatus.WITHDRAWN, repo.sessionState.value.status)
        assertEquals(
            ParameterParticipantVote.DO_NOT_AGREE,
            repo.parameters.value.first { it.id == "aft-communication" }.localVote
        )
        assertTrue(repo.recordVersions.value.first().isWithdrawalVersion)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "WITHDRAWAL-DELIVERY-PENDING"
        })
        // PDF export strictly blocked after withdrawal
        assertTrue(
            repo.generateReport(
                ReportFormat.PDF,
                localProfile,
                disconnected,
                approvedSelfie,
                DeviceKeyMetadata(keyGenerated = true),
                partnerSigning.getPublisherAttestationInfo()
            ).isFailure
        )
    }

    @Test
    fun `rejected selfie invalidates prior approvals deletes encrypted image and blocks mismatched hash decisions`() = runTest {
        val tempDir = Files.createTempDirectory("cm_selfie_test").toFile()
        val fakeStorage = object : LocalEncryptedStorageManager(tempDir) {
            override fun writeEncryptedBytes(fileName: String, plainBytes: ByteArray): File =
                File(tempDir, fileName).apply { writeBytes(plainBytes) }
            override fun deleteFile(fileName: String) {
                File(tempDir, fileName).delete()
            }
        }
        val fakeDetector = object : FaceDetectionService {
            override suspend fun detectFaces(bitmap: Bitmap) =
                Result.success(FaceDetectionResult(faceCount = 2))
        }
        val transport = FakeBluetoothTransport()
        transport.connectionState.value = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:FF", "Partner", isBonded = true),
            partnerSummary = PartnerProfileSummary(
                installationId = "CM-PARTNER-SELFIE",
                displayName = "Partner",
                calculatedAge = 24,
                genderLabel = "Not specified",
                latitude = 0.0,
                longitude = 0.0,
                adultDeclared = true
            ),
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        var activeSessionId = "SES-SELFIE-1"
        val selfieRepo = LocalSelfieConfirmationRepository(
            faceDetectionService = fakeDetector,
            encryptedStorage = fakeStorage,
            bluetoothTransport = transport,
            activeSessionIdProvider = { activeSessionId },
            scope = TestScope(dispatcher)
        )

        val unsafeField = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }
        val dummyBitmap = (unsafeField.get(null) as Unsafe).allocateInstance(Bitmap::class.java) as Bitmap

        // Malformed image bytes must be rejected before encrypted storage or transfer.
        selfieRepo.processCapturedSelfie("SES-SELFIE-1", dummyBitmap, "not-a-jpeg".toByteArray())
        assertEquals(JointSelfiePhase.FACE_CHECK_FAILED, selfieRepo.selfieState.value.phase)
        assertTrue(tempDir.listFiles().orEmpty().isEmpty())

        // Capture selfie 1 with a JPEG-shaped payload.
        selfieRepo.processCapturedSelfie("SES-SELFIE-1", dummyBitmap, byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0x11, 0xFF.toByte(), 0xD9.toByte()))
        val firstSha = selfieRepo.selfieState.value.imageSha256!!
        val firstFileName = selfieRepo.selfieState.value.encryptedFilePath!!
        assertFalse(firstFileName.contains("SES-SELFIE-1"))
        assertEquals(JointSelfiePhase.PENDING_DUAL_APPROVAL, selfieRepo.selfieState.value.phase)
        assertTrue(File(tempDir, firstFileName).exists())

        // A stale screen/session must not allow a local rejection to mutate an old image.
        activeSessionId = "SES-OTHER-SESSION"
        selfieRepo.rejectLocalSelfie()
        assertEquals(JointSelfiePhase.PENDING_DUAL_APPROVAL, selfieRepo.selfieState.value.phase)
        assertTrue(File(tempDir, firstFileName).exists())
        activeSessionId = ""
        selfieRepo.rejectLocalSelfie()
        assertEquals(JointSelfiePhase.PENDING_DUAL_APPROVAL, selfieRepo.selfieState.value.phase)
        assertTrue(File(tempDir, firstFileName).exists())

        // Even a matching image hash from a now-obsolete session must be ignored.
        transport.incomingSelfieDecision.value = IncomingSelfieDecision(
            sessionId = "SES-SELFIE-1",
            imageSha256 = firstSha,
            approved = true,
            decidedAtMillis = 1_700_000_000_400L
        )
        assertEquals(ApprovalDecision.PENDING, selfieRepo.selfieState.value.partnerDecision)
        transport.incomingSelfieReset.value = "SES-SELFIE-1"
        assertTrue(File(tempDir, firstFileName).exists())
        activeSessionId = "SES-SELFIE-1"

        // A different session cannot inject a valid-looking approval or clear this session's image.
        transport.incomingSelfieDecision.value = IncomingSelfieDecision(
            sessionId = "SES-OTHER-SESSION",
            imageSha256 = firstSha,
            approved = true,
            decidedAtMillis = 1_700_000_000_500L
        )
        assertEquals(ApprovalDecision.PENDING, selfieRepo.selfieState.value.partnerDecision)
        transport.incomingSelfieReset.value = "SES-OTHER-SESSION"
        assertEquals("SES-SELFIE-1", selfieRepo.selfieState.value.sessionId)
        assertTrue(File(tempDir, firstFileName).exists())

        // A local approval must not be recorded when delivery to the partner fails.
        transport.selfieDecisionSendSucceeds = false
        selfieRepo.approveLocalSelfie()
        assertEquals(ApprovalDecision.PENDING, selfieRepo.selfieState.value.localDecision)
        assertTrue(selfieRepo.selfieState.value.transferStatusMessage.contains("not sent"))
        transport.selfieDecisionSendSucceeds = true

        // Local device approves selfie 1 only after the transport accepts delivery.
        selfieRepo.approveLocalSelfie()
        assertEquals(ApprovalDecision.APPROVED, selfieRepo.selfieState.value.localDecision)

        // Partner decision referencing a stale / mismatched imageSha256 MUST be ignored
        transport.incomingSelfieDecision.value = IncomingSelfieDecision(
            sessionId = "SES-SELFIE-1",
            imageSha256 = "STALE_WRONG_HASH",
            approved = true,
            decidedAtMillis = 1_700_000_000_000L
        )
        assertEquals(ApprovalDecision.PENDING, selfieRepo.selfieState.value.partnerDecision)
        assertFalse(selfieRepo.selfieState.value.isAccessUnlocked)

        // Partner rejects exact selfie 1 -> invalidates local approval and wipes encrypted image
        transport.incomingSelfieDecision.value = IncomingSelfieDecision(
            sessionId = "SES-SELFIE-1",
            imageSha256 = firstSha,
            approved = false,
            decidedAtMillis = 1_700_000_001_000L
        )
        val rejectedState = selfieRepo.selfieState.value
        assertEquals(JointSelfiePhase.REJECTED, rejectedState.phase)
        assertFalse(rejectedState.isAccessUnlocked)
        assertNull(rejectedState.imageSha256)
        assertNull(rejectedState.encryptedFilePath)
        assertNotEquals(ApprovalDecision.APPROVED, rejectedState.localDecision)
        assertEquals(ApprovalDecision.REJECTED, rejectedState.partnerDecision)
        assertFalse(File(tempDir, firstFileName).exists())

        // Retake requires fresh capture before stale approval can apply, then fresh dual approval unlocks
        selfieRepo.resetForNewCapture("SES-SELFIE-1")
        assertEquals(JointSelfiePhase.CAMERA_READY, selfieRepo.selfieState.value.phase)
        selfieRepo.processCapturedSelfie("SES-SELFIE-1", dummyBitmap, byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0x22, 0xFF.toByte(), 0xD9.toByte()))
        val secondSha = selfieRepo.selfieState.value.imageSha256!!
        val secondFileName = selfieRepo.selfieState.value.encryptedFilePath!!
        assertNotEquals(firstFileName, secondFileName)
        assertNotEquals(firstSha, secondSha)

        // Stale approval for the first image hash must be ignored after a new capture
        transport.incomingSelfieDecision.value = IncomingSelfieDecision(
            sessionId = "SES-SELFIE-1",
            imageSha256 = firstSha,
            approved = true,
            decidedAtMillis = 1_700_000_002_000L
        )
        assertEquals(ApprovalDecision.PENDING, selfieRepo.selfieState.value.partnerDecision)

        // Dual approval on identical secondSha unlocks
        selfieRepo.approveLocalSelfie()
        transport.incomingSelfieDecision.value = IncomingSelfieDecision(
            sessionId = "SES-SELFIE-1",
            imageSha256 = secondSha,
            approved = true,
            decidedAtMillis = 1_700_000_003_000L
        )
        assertEquals(JointSelfiePhase.APPROVED_BY_BOTH, selfieRepo.selfieState.value.phase)
        assertTrue(selfieRepo.selfieState.value.isAccessUnlocked)

        // Developer simulation must never delete or overwrite the genuine selfie.
        val genuineSelfieState = selfieRepo.selfieState.value
        selfieRepo.setSandboxMode(true)
        assertEquals(JointSelfieState(), selfieRepo.selfieState.value)
        assertTrue(File(tempDir, secondFileName).exists())
        selfieRepo.simulateDeveloperApprovedSelfie()
        assertEquals(JointSelfiePhase.APPROVED_BY_BOTH, selfieRepo.selfieState.value.phase)
        selfieRepo.clearSessionSelfie()
        assertTrue(File(tempDir, secondFileName).exists())
        selfieRepo.setSandboxMode(false)
        assertEquals(genuineSelfieState, selfieRepo.selfieState.value)
        assertTrue(File(tempDir, secondFileName).exists())

        // A local rejection is effective locally even if delivery fails, and the UI must disclose that limitation.
        transport.selfieDecisionSendSucceeds = false
        selfieRepo.rejectLocalSelfie()
        assertEquals(JointSelfiePhase.REJECTED, selfieRepo.selfieState.value.phase)
        assertTrue(selfieRepo.selfieState.value.transferStatusMessage.contains("could not be delivered"))
        assertFalse(File(tempDir, secondFileName).exists())
    }

    @Test
    fun `incoming selfie events require the persisted authenticated partner identity`() {
        val (repo, transport, partnerSigning) = fixture()
        val partnerKey = partnerSigning.inspectDeviceSigningKey()
        val partnerId = transport.connectionState.value.partnerSummary!!.installationId
        val fingerprint = partnerKey.publicKeySha256Preview

        assertTrue(repo.isTrustedIncomingPartnerIdentity(partnerId, partnerKey.publicKeyBase64, fingerprint))
        assertFalse(repo.isTrustedIncomingPartnerIdentity("CM-UNTRUSTED", partnerKey.publicKeyBase64, fingerprint))
        assertFalse(repo.isTrustedIncomingPartnerIdentity(partnerId, "invalid-key", fingerprint))
        assertFalse(repo.isTrustedIncomingPartnerIdentity(partnerId, partnerKey.publicKeyBase64, "000000000000000000000000"))
        transport.connectionState.value = PartnerConnectionState(phase = ConnectionPhase.DISCONNECTED_RECOVERABLE)
        assertFalse(repo.isTrustedIncomingPartnerIdentity(partnerId, partnerKey.publicKeyBase64, fingerprint))
    }

    @Test
    fun `selfie event stream preserves multiple decisions in arrival order`() = runTest {
        val transport = FakeBluetoothTransport()
        val received = mutableListOf<Long>()
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            transport.incomingSelfieDecisionStream.take(2).collect { received.add(it.decision.decidedAtMillis) }
        }
        assertTrue(transport.emitQueuedSelfieDecision(
            IncomingSelfieDecision("SES-STREAM", "a".repeat(64), true, 101L)
        ))
        assertTrue(transport.emitQueuedSelfieDecision(
            IncomingSelfieDecision("SES-STREAM", "a".repeat(64), false, 102L)
        ))
        collector.join()
        assertEquals(listOf(101L, 102L), received)
    }

    @Test
    fun `a reset invalidates an in-flight selfie capture before it can persist`() = runTest {
        val tempDir = Files.createTempDirectory("cm_selfie_race_test").toFile()
        val fakeStorage = object : LocalEncryptedStorageManager(tempDir) {
            override fun writeEncryptedBytes(fileName: String, plainBytes: ByteArray): File =
                File(tempDir, fileName).apply { writeBytes(plainBytes) }
            override fun deleteFile(fileName: String) {
                File(tempDir, fileName).delete()
            }
        }
        val detectorStarted = CompletableDeferred<Unit>()
        val releaseDetection = CompletableDeferred<Result<FaceDetectionResult>>()
        val detector = object : FaceDetectionService {
            override suspend fun detectFaces(bitmap: Bitmap): Result<FaceDetectionResult> {
                detectorStarted.complete(Unit)
                return releaseDetection.await()
            }
        }
        val transport = FakeBluetoothTransport()
        val sessionId = "SES-RACE-1"
        val repo = LocalSelfieConfirmationRepository(
            faceDetectionService = detector,
            encryptedStorage = fakeStorage,
            bluetoothTransport = transport,
            activeSessionIdProvider = { sessionId },
            scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        )
        val unsafeField = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }
        val dummyBitmap = (unsafeField.get(null) as Unsafe).allocateInstance(Bitmap::class.java) as Bitmap
        val capture = async(UnconfinedTestDispatcher(testScheduler)) {
            repo.processCapturedSelfie(
                sessionId,
                dummyBitmap,
                byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0x33, 0xFF.toByte(), 0xD9.toByte())
            )
        }
        detectorStarted.await()
        repo.resetForNewCapture(sessionId)
        releaseDetection.complete(Result.success(FaceDetectionResult(faceCount = 2)))
        capture.await()

        assertEquals(JointSelfiePhase.CAMERA_READY, repo.selfieState.value.phase)
        assertNull(repo.selfieState.value.encryptedFilePath)
        assertTrue(tempDir.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun `remote session identifiers are never used as selfie file path components`() = runTest {
        val tempDir = Files.createTempDirectory("cm_selfie_path_test").toFile()
        val fakeStorage = object : LocalEncryptedStorageManager(tempDir) {
            override fun writeEncryptedBytes(fileName: String, plainBytes: ByteArray): File =
                File(tempDir, fileName).apply { writeBytes(plainBytes) }
            override fun deleteFile(fileName: String) {
                File(tempDir, fileName).delete()
            }
        }
        val detector = object : FaceDetectionService {
            override suspend fun detectFaces(bitmap: Bitmap) =
                Result.success(FaceDetectionResult(faceCount = 2))
        }
        val transport = FakeBluetoothTransport()
        val hostileSessionId = "../../outside/consentmate"
        val repo = LocalSelfieConfirmationRepository(
            faceDetectionService = detector,
            encryptedStorage = fakeStorage,
            bluetoothTransport = transport,
            activeSessionIdProvider = { hostileSessionId },
            scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        )
        val unsafeField = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }
        val dummyBitmap = (unsafeField.get(null) as Unsafe).allocateInstance(Bitmap::class.java) as Bitmap

        repo.processCapturedSelfie(
            hostileSessionId,
            dummyBitmap,
            byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0x44, 0xFF.toByte(), 0xD9.toByte())
        )
        val storedName = repo.selfieState.value.encryptedFilePath!!
        assertTrue(storedName.startsWith("selfie_"))
        assertFalse(storedName.contains("/"))
        assertTrue(File(tempDir, storedName).exists())
        assertTrue(tempDir.listFiles().orEmpty().all { it.canonicalPath.startsWith(tempDir.canonicalPath + File.separator) })
    }

    @Test
    fun `selfie image dimensions are bounded before bitmap allocation`() {
        assertTrue(isSafeSelfieImageDimensions(4_000, 3_000))
        assertTrue(isSafeSelfieImageDimensions(6_000, 4_000))
        assertFalse(isSafeSelfieImageDimensions(0, 100))
        assertFalse(isSafeSelfieImageDimensions(-1, 100))
        assertFalse(isSafeSelfieImageDimensions(10_000, 10_000))
        assertEquals(24_000_000L, MAX_SELFIE_DECODE_PIXELS)
    }

    @Test
    fun `discuss first and not decided block both direct confirmation and incoming partner confirmation`() {
        val (repo, transport, partnerSigning) = fixture()
        val conn = transport.connectionState.value

        // Resolve 5 items as AGREE/AGREE, leave 1 DISCUSS_FIRST (local) and 1 NOT_DECIDED (partner)
        val params = repo.parameters.value
        params.dropLast(2).forEach { p ->
            repo.setLocalParameterVote(p.id, ParameterParticipantVote.AGREE, localProfile, conn, approvedSelfie)
            transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
                parameterId = p.id,
                partnerVote = ParameterParticipantVote.AGREE,
                note = "",
                receivedAtMillis = 1_700_000_000_100L
            )
        }
        val discussParam = params[params.size - 2]
        val notDecidedParam = params.last()

        repo.setLocalParameterVote(discussParam.id, ParameterParticipantVote.DISCUSS_FIRST, localProfile, conn, approvedSelfie)
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
            parameterId = discussParam.id,
            partnerVote = ParameterParticipantVote.AGREE,
            note = "",
            receivedAtMillis = 1_700_000_000_200L
        )
        repo.setLocalParameterVote(notDecidedParam.id, ParameterParticipantVote.AGREE, localProfile, conn, approvedSelfie)

        // Direct call bypass attempt -> must return failure with exact gate message + outstanding names
        val confirmAttempt = repo.confirmFinalParametersLocally(localProfile, conn, approvedSelfie)
        assertTrue(confirmAttempt.isFailure)
        val errorMsg = confirmAttempt.exceptionOrNull()?.message.orEmpty()
        assertTrue(errorMsg.contains(ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE))
        assertTrue(errorMsg.contains(discussParam.title))
        assertTrue(errorMsg.contains(notDecidedParam.title))
        assertFalse(repo.sessionState.value.localParametersConfirmed)

        // Incoming partner confirmation attempt while unresolved -> blocked & logged
        val digestNow = repo.sessionState.value.currentCanonicalParameterDigest
        val sig = partnerSigning.signConfirmationPayload("SES-LOCAL-101|${repo.sessionState.value.currentVersionNumber}|$digestNow".toByteArray())
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
            confirmed = true,
            versionNumber = repo.sessionState.value.currentVersionNumber,
            canonicalDigest = digestNow,
            signatureBase64 = sig.signatureBase64,
            signerPublicKeyBase64 = sig.publicKeyBase64,
            signerKeySha256 = sig.publicKeySha256,
            receivedAtMillis = 1_700_000_000_300L
        )
        assertFalse(repo.sessionState.value.partnerParametersConfirmed)
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "UNRESOLVED-CONFIRM-BLOCKED" })

        // Direct report export bypass attempt -> must fail
        val reportAttempt = repo.generateReport(
            format = ReportFormat.PDF,
            profile = localProfile,
            connectionState = conn,
            selfieState = approvedSelfie,
            deviceKeyMetadata = DeviceKeyMetadata(keyGenerated = true),
            publisherInfo = partnerSigning.getPublisherAttestationInfo()
        )
        assertTrue(reportAttempt.isFailure)
    }

    @Test
    fun `disagreements and mutual declines are allowed to resolve without blocking or mislabeling as consent`() {
        val (repo, transport, partnerSigning) = fixture()
        val conn = transport.connectionState.value
        val params = repo.parameters.value

        // 0: AGREE + AGREE -> Mutually Agreed
        // 1: DO_NOT_AGREE + AGREE -> Not Mutually Agreed (declining NOT blocked because partner agreed)
        // 2: DO_NOT_AGREE + DO_NOT_AGREE -> Mutually Declined
        // rest: AGREE + AGREE
        params.forEachIndexed { idx, p ->
            when (idx) {
                1 -> {
                    transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
                        parameterId = p.id,
                        partnerVote = ParameterParticipantVote.AGREE,
                        note = "",
                        receivedAtMillis = 1_700_000_000_100L + idx
                    )
                    // Local must NOT be prevented from selecting DO_NOT_AGREE when partner chose AGREE
                    repo.setLocalParameterVote(p.id, ParameterParticipantVote.DO_NOT_AGREE, localProfile, conn, approvedSelfie)
                }
                2 -> {
                    repo.setLocalParameterVote(p.id, ParameterParticipantVote.DO_NOT_AGREE, localProfile, conn, approvedSelfie)
                    transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
                        parameterId = p.id,
                        partnerVote = ParameterParticipantVote.DO_NOT_AGREE,
                        note = "",
                        receivedAtMillis = 1_700_000_000_100L + idx
                    )
                }
                else -> {
                    repo.setLocalParameterVote(p.id, ParameterParticipantVote.AGREE, localProfile, conn, approvedSelfie)
                    transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
                        parameterId = p.id,
                        partnerVote = ParameterParticipantVote.AGREE,
                        note = "",
                        receivedAtMillis = 1_700_000_000_100L + idx
                    )
                }
            }
        }

        val resolvedParams = repo.parameters.value
        assertEquals(AgreementStatus.AGREED, resolvedParams[0].status)
        assertEquals(AgreementStatus.NOT_MUTUALLY_AGREED, resolvedParams[1].status)
        assertEquals(AgreementStatus.MUTUALLY_DECLINED, resolvedParams[2].status)

        assertTrue(repo.confirmFinalParametersLocally(localProfile, conn, approvedSelfie).isSuccess)
        val digest = repo.sessionState.value.currentCanonicalParameterDigest
        val partnerSig = partnerSigning.signConfirmationPayload("SES-LOCAL-101|${repo.sessionState.value.currentVersionNumber}|$digest".toByteArray())
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
            confirmed = true,
            versionNumber = repo.sessionState.value.currentVersionNumber,
            canonicalDigest = digest,
            signatureBase64 = partnerSig.signatureBase64,
            signerPublicKeyBase64 = partnerSig.publicKeyBase64,
            signerKeySha256 = partnerSig.publicKeySha256,
            receivedAtMillis = 1_700_000_001_000L
        )
        assertTrue(repo.sessionState.value.bothConfirmedFinalParameters)

        val report = repo.generateReport(
            format = ReportFormat.PDF,
            profile = localProfile,
            connectionState = conn,
            selfieState = approvedSelfie,
            deviceKeyMetadata = DeviceKeyMetadata(keyGenerated = true),
            publisherInfo = partnerSigning.getPublisherAttestationInfo()
        ).getOrThrow()

        val totalCount = params.size
        assertEquals(totalCount - 2, report.agreedCount)
        assertEquals(1, report.rejectedCount)
        assertEquals(1, report.withdrawnCount)
        assertEquals(0, report.pendingCount)
        assertEquals(totalCount - 2, report.localAgreedCount)
        assertEquals(2, report.localDeclinedCount)
        assertEquals(totalCount - 1, report.partnerAgreedCount)
        assertEquals(1, report.partnerDeclinedCount)
        assertTrue(report.unresolvedDraftHistoryCount > 0)
        assertTrue(report.versionChangeCount > 0)

        val breakdownSection = report.previewSections["5. Activity Breakdown & Classifications"].orEmpty()
        assertTrue(breakdownSection.contains("Mutually Declined Activities — Non-Consent (1)"))
        assertTrue(breakdownSection.contains("Participant Disagreements — Not Consent (1)"))
        assertTrue(breakdownSection.contains("Prior Draft Unresolved Entries"))

        val legalSection = report.previewSections["10. Legal Scope, Medical & Non-Irrevocability Notice"].orEmpty()
        assertTrue(legalSection.contains(ConsentFinalisationEvaluator.NON_IRREVOCABLE_NOTICE))
    }

    @Test
    fun `incomplete discuss first and not decided selections persist cleanly as encrypted drafts across reload`() {
        val tempDir = Files.createTempDirectory("cm_draft_persist").toFile()
        val fakeStorage = object : LocalEncryptedStorageManager(tempDir) {
            override fun writeEncryptedText(fileName: String, plainText: String): File =
                File(tempDir, fileName).apply { writeText(plainText, Charsets.UTF_8) }
            override fun readEncryptedText(fileName: String): String? =
                File(tempDir, fileName).takeIf { it.exists() }?.readText(Charsets.UTF_8)
        }
        val transport1 = FakeBluetoothTransport()
        val signing = JvmEcdsaSigningService()
        val conn = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:FF", "Partner Pixel", isBonded = true),
            partnerSummary = PartnerProfileSummary(
                installationId = "CM-PARTNER-B",
                displayName = "Alex Partner",
                calculatedAge = 24,
                genderLabel = "Male",
                latitude = 37.77,
                longitude = -122.41,
                adultDeclared = true
            ),
            sasVerificationCode = "123456",
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        transport1.connectionState.value = conn

        val repo1 = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = transport1,
            encryptedStorage = fakeStorage,
            signingService = signing,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        repo1.setLocalParameterVote("aft-communication", ParameterParticipantVote.DISCUSS_FIRST, localProfile, conn, approvedSelfie)
        repo1.setLocalParameterVote("bound-physical", ParameterParticipantVote.AGREE, localProfile, conn, approvedSelfie)

        // Simulate returning to app later with a fresh repository instance backed by the same storage
        val repo2 = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = FakeBluetoothTransport(),
            encryptedStorage = fakeStorage,
            signingService = signing,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        assertEquals(
            ParameterParticipantVote.DISCUSS_FIRST,
            repo2.parameters.value.first { it.id == "aft-communication" }.localVote
        )
        assertEquals(
            ParameterParticipantVote.AGREE,
            repo2.parameters.value.first { it.id == "bound-physical" }.localVote
        )
        assertEquals(
            ParameterParticipantVote.NOT_DECIDED,
            repo2.parameters.value.first { it.id == "aft-hygiene" }.localVote
        )
    }

    @Test
    fun `local confirmation fails closed when Android Keystore signing is unavailable`() {
        val (sourceRepo, transport, _) = fixture()
        val conn = transport.connectionState.value
        val signingFailureRepo = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = transport,
            encryptedStorage = FileBackedWorkspaceStorage(Files.createTempDirectory("cm_signing_failure").toFile()),
            signingService = FailingLocalSigningService(JvmEcdsaSigningService()),
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        signingFailureRepo.syncParticipantContext(localProfile, conn)

        sourceRepo.parameters.value.forEachIndexed { index, parameter ->
            signingFailureRepo.setLocalParameterVote(
                parameter.id,
                ParameterParticipantVote.AGREE,
                localProfile,
                conn,
                approvedSelfie
            )
            transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
                parameterId = parameter.id,
                partnerVote = ParameterParticipantVote.AGREE,
                note = "",
                receivedAtMillis = 1_700_000_001_000L + index
            )
        }

        val result = signingFailureRepo.confirmFinalParametersLocally(localProfile, conn, approvedSelfie)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("Keystore signing is unavailable"))
        assertFalse(signingFailureRepo.sessionState.value.localParametersConfirmed)
        assertEquals(0, transport.sentConfirmations)
        assertTrue(signingFailureRepo.recordVersions.value.none { it.confirmedByLocal })
    }

    @Test
    fun `pause and end actions cannot overwrite terminal lifecycle states`() {
        val (withdrawnRepo, withdrawnTransport, _) = fixture()
        val withdrawnConn = withdrawnTransport.connectionState.value
        withdrawnRepo.withdrawConsentLocally("Withdrawal wins", localProfile, withdrawnConn, approvedSelfie)
        val withdrawalVersion = withdrawnRepo.sessionState.value.currentVersionNumber
        withdrawnRepo.pauseSession("late UI callback", localProfile, withdrawnConn)
        withdrawnRepo.endSession(localProfile, withdrawnConn)
        assertEquals(SessionLifecycleStatus.WITHDRAWN, withdrawnRepo.sessionState.value.status)
        assertEquals("Withdrawal wins", withdrawnRepo.sessionState.value.withdrawalReason)
        assertEquals(withdrawalVersion, withdrawnRepo.sessionState.value.currentVersionNumber)
        assertTrue(withdrawnRepo.timelineEvents.value.any {
            it.verificationTag == "TERMINAL-SESSION-TRANSITION-BLOCKED"
        })

        val (endedRepo, endedTransport, _) = fixture()
        val endedConn = endedTransport.connectionState.value
        val beforeEndVersion = endedRepo.sessionState.value.currentVersionNumber
        endedRepo.endSession(localProfile, endedConn)
        assertTrue(endedRepo.sessionState.value.currentVersionNumber > beforeEndVersion)
        assertFalse(endedRepo.sessionState.value.localParametersConfirmed)
        assertFalse(endedRepo.sessionState.value.partnerParametersConfirmed)
        assertFalse(endedRepo.recordVersions.value.first().isWithdrawalVersion)
        assertFalse(endedRepo.recordVersions.value.first().confirmedByLocal)
        assertFalse(endedRepo.recordVersions.value.first().confirmedByPartner)
        assertTrue(endedRepo.recordVersions.value.first().changeSummary.contains("Session ended locally"))
        endedRepo.pauseSession("late pause callback", localProfile, endedConn)
        val endedVersion = endedRepo.sessionState.value.currentVersionNumber
        endedRepo.endSession(localProfile, endedConn)
        assertEquals(SessionLifecycleStatus.ENDED, endedRepo.sessionState.value.status)
        assertEquals(endedVersion, endedRepo.sessionState.value.currentVersionNumber)
        assertTrue(endedRepo.timelineEvents.value.any {
            it.verificationTag == "TERMINAL-SESSION-TRANSITION-BLOCKED"
        })
    }

    @Test
    fun `critical Bluetooth delivery is withheld when encrypted persistence fails`() {
        val tempDir = Files.createTempDirectory("cm_storage_failure").toFile()
        val failingStorage = object : LocalEncryptedStorageManager(tempDir) {
            override fun writeEncryptedText(fileName: String, plainText: String): File {
                throw IllegalStateException("simulated encrypted storage failure")
            }
            override fun readEncryptedText(fileName: String): String? = null
        }
        val transport = FakeBluetoothTransport()
        val repo = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = transport,
            encryptedStorage = failingStorage,
            signingService = JvmEcdsaSigningService(),
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        repo.syncParticipantContext(localProfile, transport.connectionState.value)
        repo.onConnectionLostDuringSession(localProfile, transport.connectionState.value)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "BT-DROP-PERSISTENCE-FAILED"
        })
        repo.onConnectionReauthenticatedNeedReconcile(localProfile, transport.connectionState.value)
        assertEquals(0, transport.sentVersionSyncs)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "RECONCILE-PERSISTENCE-FAILED"
        })

        repo.withdrawConsentLocally(
            "Storage failure withdrawal test",
            localProfile,
            transport.connectionState.value,
            approvedSelfie
        )
        assertEquals(SessionLifecycleStatus.WITHDRAWN, repo.sessionState.value.status)
        assertEquals(0, transport.sentWithdrawals)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "WITHDRAWAL-PERSISTENCE-FAILED"
        })
    }

    @Test
    fun `offline withdrawal and pending partner sync survive repository recreation`() {
        val tempDir = Files.createTempDirectory("cm_withdrawal_recovery").toFile()
        val storage = object : LocalEncryptedStorageManager(tempDir) {
            override fun writeEncryptedText(fileName: String, plainText: String): File =
                File(tempDir, fileName).apply { writeText(plainText, Charsets.UTF_8) }
            override fun readEncryptedText(fileName: String): String? =
                File(tempDir, fileName).takeIf { it.exists() }?.readText(Charsets.UTF_8)
        }
        val transport = FakeBluetoothTransport()
        val signing = JvmEcdsaSigningService()
        val repo = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = transport,
            encryptedStorage = storage,
            signingService = signing,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        repo.syncParticipantContext(localProfile, transport.connectionState.value)
        repo.withdrawConsentLocally(
            "Offline recovery withdrawal",
            localProfile,
            transport.connectionState.value,
            approvedSelfie
        )
        repo.onConnectionLostDuringSession(localProfile, transport.connectionState.value)
        assertEquals(SessionLifecycleStatus.WITHDRAWN, repo.sessionState.value.status)
        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertTrue(repo.recordVersions.value.first().isWithdrawalVersion)
        assertTrue(File(tempDir, "session_workspace_v1.enc").exists())

        val restored = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = FakeBluetoothTransport(),
            encryptedStorage = storage,
            signingService = signing,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        assertEquals(SessionLifecycleStatus.WITHDRAWN, restored.sessionState.value.status)
        assertEquals("Offline recovery withdrawal", restored.sessionState.value.withdrawalReason)
        assertTrue(restored.sessionState.value.requiresReconciliation)
        assertEquals(
            ReconciliationStatus.AWAITING_PARTNER_SYNC,
            restored.sessionState.value.reconciliationStatus
        )
        assertTrue(restored.recordVersions.value.first().isWithdrawalVersion)
    }

    @Test
    fun `failed reconciliation snapshot remains pending after repository recreation`() {
        val tempDir = Files.createTempDirectory("cm_reconcile_send_recovery").toFile()
        val storage = object : LocalEncryptedStorageManager(tempDir) {
            override fun writeEncryptedText(fileName: String, plainText: String): File =
                File(tempDir, fileName).apply { writeText(plainText, Charsets.UTF_8) }
            override fun readEncryptedText(fileName: String): String? =
                File(tempDir, fileName).takeIf { it.exists() }?.readText(Charsets.UTF_8)
        }
        val transport = FakeBluetoothTransport()
        val signing = JvmEcdsaSigningService()
        val repo = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = transport,
            encryptedStorage = storage,
            signingService = signing,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        repo.syncParticipantContext(localProfile, transport.connectionState.value)
        transport.versionSyncSendSucceeds = false
        repo.onConnectionReauthenticatedNeedReconcile(localProfile, transport.connectionState.value)
        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "RECONCILE-SNAPSHOT-DELIVERY-PENDING"
        })

        val restored = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = FakeBluetoothTransport(),
            encryptedStorage = storage,
            signingService = signing,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        assertTrue(restored.sessionState.value.requiresReconciliation)
        assertEquals(
            ReconciliationStatus.AWAITING_PARTNER_SYNC,
            restored.sessionState.value.reconciliationStatus
        )
        assertTrue(restored.timelineEvents.value.any {
            it.verificationTag == "RECONCILE-SNAPSHOT-DELIVERY-PENDING"
        })
    }

    @Test
    fun `reconciliation lock survives repository recreation after Bluetooth loss`() {
        val tempDir = Files.createTempDirectory("cm_reconcile_recovery").toFile()
        val storage = object : LocalEncryptedStorageManager(tempDir) {
            override fun writeEncryptedText(fileName: String, plainText: String): File =
                File(tempDir, fileName).apply { writeText(plainText, Charsets.UTF_8) }
            override fun readEncryptedText(fileName: String): String? =
                File(tempDir, fileName).takeIf { it.exists() }?.readText(Charsets.UTF_8)
        }
        val firstTransport = FakeBluetoothTransport()
        val signing = JvmEcdsaSigningService()
        val firstRepo = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = firstTransport,
            encryptedStorage = storage,
            signingService = signing,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        firstRepo.syncParticipantContext(localProfile, firstTransport.connectionState.value)
        val disconnected = firstTransport.connectionState.value.copy(
            phase = ConnectionPhase.DISCONNECTED_RECOVERABLE,
            bluetoothInterruptionCount = 1
        )
        firstTransport.connectionState.value = disconnected
        firstRepo.onConnectionLostDuringSession(localProfile, disconnected)
        assertTrue(File(tempDir, "session_workspace_v1.enc").exists())

        val restoredRepo = LocalConsentSessionRepository(
            timeAndIntegrityService = FakeTimeIntegrityService(),
            bluetoothTransport = FakeBluetoothTransport(),
            encryptedStorage = storage,
            signingService = signing,
            reportExporter = TempReportExporter(),
            scope = TestScope(UnconfinedTestDispatcher())
        )
        assertTrue(restoredRepo.sessionState.value.requiresReconciliation)
        assertEquals(
            ReconciliationStatus.AWAITING_PARTNER_SYNC,
            restoredRepo.sessionState.value.reconciliationStatus
        )
        assertTrue(restoredRepo.timelineEvents.value.any {
            it.verificationTag == "BT-DROP-PAUSE"
        })
    }

    @Test
    fun `ended session state dominates stale active reconciliation snapshots`() {
        val (locallyEndedRepo, localTransport, _) = fixture()
        val localConn = localTransport.connectionState.value
        locallyEndedRepo.endSession(localProfile, localConn)
        val localSessionId = locallyEndedRepo.sessionState.value.sessionId
        val localVersion = locallyEndedRepo.sessionState.value.currentVersionNumber
        locallyEndedRepo.onConnectionReauthenticatedNeedReconcile(localProfile, localConn)
        localTransport.incomingEnvelopeSessionId = localSessionId
        localTransport.incomingParameterSyncEvents.value =
            IncomingParameterSyncEvent.VersionReconciliationReceived(
                sessionId = localSessionId,
                partnerVersionNumber = 1,
                partnerStatus = SessionLifecycleStatus.ACTIVE,
                partnerWithdrawalReason = null,
                partnerCanonicalDigest = "STALE-ACTIVE-SNAPSHOT",
                partnerParameters = locallyEndedRepo.parameters.value,
                receivedAtMillis = System.currentTimeMillis()
            )
        assertEquals(SessionLifecycleStatus.ENDED, locallyEndedRepo.sessionState.value.status)
        assertEquals(localVersion, locallyEndedRepo.sessionState.value.currentVersionNumber)
        assertFalse(locallyEndedRepo.sessionState.value.requiresReconciliation)
        assertTrue(locallyEndedRepo.timelineEvents.value.any {
            it.verificationTag == "RECONCILE-ENDED"
        })

        val (partnerEndedRepo, partnerTransport, _) = fixture()
        val partnerSessionId = partnerEndedRepo.sessionState.value.sessionId
        val beforeVersion = partnerEndedRepo.sessionState.value.currentVersionNumber
        partnerTransport.incomingEnvelopeSessionId = partnerSessionId
        partnerTransport.incomingParameterSyncEvents.value =
            IncomingParameterSyncEvent.VersionReconciliationReceived(
                sessionId = partnerSessionId,
                partnerVersionNumber = 2,
                partnerStatus = SessionLifecycleStatus.ENDED,
                partnerWithdrawalReason = null,
                partnerCanonicalDigest = "PARTNER-ENDED-SNAPSHOT",
                partnerParameters = partnerEndedRepo.parameters.value,
                receivedAtMillis = System.currentTimeMillis()
            )
        assertEquals(SessionLifecycleStatus.ENDED, partnerEndedRepo.sessionState.value.status)
        assertTrue(partnerEndedRepo.sessionState.value.currentVersionNumber > beforeVersion)
        assertFalse(partnerEndedRepo.sessionState.value.localParametersConfirmed)
        assertFalse(partnerEndedRepo.sessionState.value.partnerParametersConfirmed)
        assertFalse(partnerEndedRepo.sessionState.value.requiresReconciliation)
    }

    @Test
    fun `repeated local and partner withdrawals do not create duplicate versions`() {
        val (localRepo, localTransport, _) = fixture()
        val localConn = localTransport.connectionState.value
        localRepo.withdrawConsentLocally("Stop now", localProfile, localConn, approvedSelfie)
        val localVersionCount = localRepo.recordVersions.value.size
        localRepo.withdrawConsentLocally("Stop now", localProfile, localConn, approvedSelfie)
        assertEquals(localVersionCount, localRepo.recordVersions.value.size)
        assertTrue(localRepo.timelineEvents.value.any {
            it.verificationTag == "DUPLICATE-WITHDRAWAL-IGNORED"
        })

        val (partnerRepo, partnerTransport, _) = fixture()
        partnerTransport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerWithdrewConsent(
            reason = "Partner stopped",
            receivedAtMillis = 1_700_000_010_000L
        )
        val partnerVersionCount = partnerRepo.recordVersions.value.size
        partnerTransport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerWithdrewConsent(
            reason = "Partner stopped",
            receivedAtMillis = 1_700_000_010_500L
        )
        assertEquals(partnerVersionCount, partnerRepo.recordVersions.value.size)
        assertEquals(SessionLifecycleStatus.WITHDRAWN, partnerRepo.sessionState.value.status)
        assertTrue(partnerRepo.timelineEvents.value.any {
            it.verificationTag == "DUPLICATE-WITHDRAWAL-IGNORED"
        })
    }

    @Test
    fun `delayed partner parameter updates cannot mutate a withdrawn session`() {
        val (repo, transport, _) = fixture()
        val conn = transport.connectionState.value
        repo.withdrawConsentLocally("Local withdrawal is final", localProfile, conn, approvedSelfie)
        val parameter = repo.parameters.value.first()
        val voteAfterWithdrawal = parameter.partnerVote
        val versionCountAfterWithdrawal = repo.recordVersions.value.size
        val digestAfterWithdrawal = repo.sessionState.value.currentCanonicalParameterDigest

        transport.incomingEnvelopeSessionId = repo.sessionState.value.sessionId
        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
            parameterId = parameter.id,
            partnerVote = if (voteAfterWithdrawal == ParameterParticipantVote.AGREE) {
                ParameterParticipantVote.DO_NOT_AGREE
            } else {
                ParameterParticipantVote.AGREE
            },
            note = "delayed update after withdrawal",
            receivedAtMillis = System.currentTimeMillis() + 10_000
        )

        assertEquals(SessionLifecycleStatus.WITHDRAWN, repo.sessionState.value.status)
        assertEquals(voteAfterWithdrawal, repo.parameters.value.first { it.id == parameter.id }.partnerVote)
        assertEquals(versionCountAfterWithdrawal, repo.recordVersions.value.size)
        assertEquals(digestAfterWithdrawal, repo.sessionState.value.currentCanonicalParameterDigest)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "TERMINAL-SESSION-UPDATE-BLOCKED"
        })
    }

    @Test
    fun `failed reconnect snapshot delivery remains visibly pending and locked`() {
        val (repo, transport, _) = fixture()
        val conn = transport.connectionState.value
        transport.versionSyncSendSucceeds = false

        repo.onConnectionReauthenticatedNeedReconcile(localProfile, conn)

        assertTrue(repo.sessionState.value.requiresReconciliation)
        assertEquals(ReconciliationStatus.AWAITING_PARTNER_SYNC, repo.sessionState.value.reconciliationStatus)
        assertEquals(1, transport.sentVersionSyncs)
        assertTrue(repo.timelineEvents.value.any {
            it.verificationTag == "RECONCILE-SNAPSHOT-DELIVERY-PENDING"
        })
    }

    @Test
    fun `withdrawn and ended sessions cannot be reactivated in place`() {
        val (withdrawnRepo, withdrawnTransport, _) = fixture()
        val conn = withdrawnTransport.connectionState.value
        withdrawnRepo.withdrawConsentLocally("Participant withdrew", localProfile, conn, approvedSelfie)
        val withdrawnSessionId = withdrawnRepo.sessionState.value.sessionId
        val withdrawnVersion = withdrawnRepo.sessionState.value.currentVersionNumber

        withdrawnRepo.startOrResumeSession(localProfile, conn)

        assertEquals(SessionLifecycleStatus.WITHDRAWN, withdrawnRepo.sessionState.value.status)
        assertEquals("Participant withdrew", withdrawnRepo.sessionState.value.withdrawalReason)
        assertEquals(withdrawnSessionId, withdrawnRepo.sessionState.value.sessionId)
        assertEquals(withdrawnVersion, withdrawnRepo.sessionState.value.currentVersionNumber)
        assertTrue(withdrawnRepo.timelineEvents.value.any {
            it.verificationTag == "TERMINAL-SESSION-REACTIVATION-BLOCKED"
        })

        val (endedRepo, endedTransport, _) = fixture()
        val endedConn = endedTransport.connectionState.value
        endedRepo.endSession(localProfile, endedConn)
        val endedSessionId = endedRepo.sessionState.value.sessionId
        val endedVersion = endedRepo.sessionState.value.currentVersionNumber

        endedRepo.startOrResumeSession(localProfile, endedConn)

        assertEquals(SessionLifecycleStatus.ENDED, endedRepo.sessionState.value.status)
        assertEquals(endedSessionId, endedRepo.sessionState.value.sessionId)
        assertEquals(endedVersion, endedRepo.sessionState.value.currentVersionNumber)
        assertTrue(endedRepo.timelineEvents.value.any {
            it.verificationTag == "TERMINAL-SESSION-REACTIVATION-BLOCKED"
        })
    }

    @Test
    fun `partner withdrawal immediately revokes active consent without requiring local approval`() {
        val (repo, transport, _) = fixture()
        val conn = transport.connectionState.value

        repo.parameters.value.forEach { p ->
            repo.setLocalParameterVote(p.id, ParameterParticipantVote.AGREE, localProfile, conn, approvedSelfie)
            transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerVoteUpdated(
                parameterId = p.id,
                partnerVote = ParameterParticipantVote.AGREE,
                note = "",
                receivedAtMillis = 1_700_000_000_100L
            )
        }
        assertEquals(repo.parameters.value.size, repo.parameters.value.count { it.status == AgreementStatus.AGREED })

        transport.incomingParameterSyncEvents.value = IncomingParameterSyncEvent.PartnerWithdrewConsent(
            reason = "Partner chose to stop",
            receivedAtMillis = 1_700_000_005_000L
        )
        assertEquals(SessionLifecycleStatus.WITHDRAWN, repo.sessionState.value.status)
        assertEquals("Partner chose to stop", repo.sessionState.value.withdrawalReason)
        assertFalse(repo.sessionState.value.localParametersConfirmed)
        assertFalse(repo.sessionState.value.partnerParametersConfirmed)
        assertFalse(repo.sessionState.value.bothConfirmedFinalParameters)
        assertTrue(repo.parameters.value.none { it.status == AgreementStatus.AGREED })
        assertTrue(repo.recordVersions.value.first().isWithdrawalVersion)
        assertTrue(repo.recordVersions.value.first().changeSummary.contains("Partner chose to stop"))
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "PARTNER-WITHDREW" })
    }

    @Test
    fun `partner withdrawal received during reconciliation overrides stale active snapshot`() {
        val (repo, transport, _) = fixture()
        val connection = transport.connectionState.value
        val sessionId = repo.sessionState.value.sessionId
        val beforeVersionCount = repo.recordVersions.value.size

        repo.onConnectionReauthenticatedNeedReconcile(localProfile, connection)
        assertTrue(repo.sessionState.value.requiresReconciliation)

        transport.incomingEnvelopeSessionId = sessionId
        transport.incomingParameterSyncEvents.value =
            IncomingParameterSyncEvent.VersionReconciliationReceived(
                sessionId = sessionId,
                partnerVersionNumber = 4,
                partnerStatus = SessionLifecycleStatus.WITHDRAWN,
                partnerWithdrawalReason = "Partner withdrew while offline",
                partnerCanonicalDigest = "PARTNER-WITHDRAWN-SNAPSHOT",
                partnerParameters = repo.parameters.value.map { parameter ->
                    parameter.copy(partnerVote = ParameterParticipantVote.AGREE)
                },
                receivedAtMillis = System.currentTimeMillis()
            )

        assertEquals(SessionLifecycleStatus.WITHDRAWN, repo.sessionState.value.status)
        assertEquals("Partner withdrew while offline", repo.sessionState.value.withdrawalReason)
        assertFalse(repo.sessionState.value.localParametersConfirmed)
        assertFalse(repo.sessionState.value.partnerParametersConfirmed)
        assertFalse(repo.sessionState.value.requiresReconciliation)
        assertEquals(ReconciliationStatus.RECONCILED, repo.sessionState.value.reconciliationStatus)
        assertTrue(repo.recordVersions.value.size > beforeVersionCount)
        assertTrue(repo.recordVersions.value.first().isWithdrawalVersion)
        assertTrue(repo.parameters.value.none { it.partnerVote == ParameterParticipantVote.AGREE })
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "RECONCILE-WITHDRAW" })
    }

    @Test
    fun `local withdrawal remains authoritative against stale active reconciliation snapshot`() {
        val (repo, transport, _) = fixture()
        val connection = transport.connectionState.value
        val sessionId = repo.sessionState.value.sessionId

        repo.withdrawConsentLocally(
            "Local participant withdrew before reconnect",
            localProfile,
            connection,
            approvedSelfie
        )
        val withdrawalVersionCount = repo.recordVersions.value.size
        val withdrawalVersionNumber = repo.sessionState.value.currentVersionNumber

        repo.onConnectionReauthenticatedNeedReconcile(localProfile, connection)
        transport.incomingEnvelopeSessionId = sessionId
        transport.incomingParameterSyncEvents.value =
            IncomingParameterSyncEvent.VersionReconciliationReceived(
                sessionId = sessionId,
                partnerVersionNumber = 7,
                partnerStatus = SessionLifecycleStatus.ACTIVE,
                partnerWithdrawalReason = null,
                partnerCanonicalDigest = "STALE-ACTIVE-PARTNER-SNAPSHOT",
                partnerParameters = repo.parameters.value,
                receivedAtMillis = System.currentTimeMillis()
            )

        assertEquals(SessionLifecycleStatus.WITHDRAWN, repo.sessionState.value.status)
        assertEquals("Local participant withdrew before reconnect", repo.sessionState.value.withdrawalReason)
        assertEquals(withdrawalVersionNumber, repo.sessionState.value.currentVersionNumber)
        assertEquals(withdrawalVersionCount, repo.recordVersions.value.size)
        assertTrue(repo.recordVersions.value.first().isWithdrawalVersion)
        assertFalse(repo.sessionState.value.localParametersConfirmed)
        assertFalse(repo.sessionState.value.partnerParametersConfirmed)
        assertFalse(repo.sessionState.value.requiresReconciliation)
        assertTrue(repo.timelineEvents.value.any { it.verificationTag == "RECONCILE-WITHDRAW" })
    }

}
