package com.example

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LocalEncryptedStorageManager
import com.example.data.local.PreferencesDataStoreManager
import com.example.data.repository.LocalConsentSessionRepository
import com.example.data.repository.LocalProfileRepository
import com.example.data.repository.LocalSelfieConfirmationRepository
import com.example.data.repository.LocalSettingsRepository
import com.example.data.service.AndroidTimeAndIntegrityService
import com.example.data.service.LauncherAppearanceManager
import com.example.data.service.LocalReportDocumentExporter
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentValidationService
import com.example.domain.model.DeveloperCatalogueScenario
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.DeviceReadinessItem
import com.example.domain.model.DeviceSignatureResult
import com.example.domain.model.FaceDetectionResult
import com.example.domain.model.LocationCaptureResult
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantGender
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PartnerProfileSummary
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.ReconciliationStatus
import com.example.domain.model.ReportFormat
import com.example.domain.model.JointSelfiePhase
import com.example.domain.model.JointSelfieState
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionRecordVersion
import com.example.domain.repository.BluetoothTransportService
import com.example.domain.repository.CryptographicSigningService
import com.example.domain.repository.DeviceLocationService
import com.example.domain.repository.DeviceReadinessRepository
import com.example.domain.repository.FaceDetectionService
import com.example.domain.repository.IncomingParameterSyncEvent
import com.example.domain.repository.IncomingParameterSyncEnvelope
import com.example.domain.repository.IncomingSelfieDecision
import com.example.domain.repository.IncomingSelfiePayload
import com.example.domain.repository.PartnerConnectionRepository
import com.example.ui.developer.DeveloperAccessCode
import com.example.ui.developer.DeveloperModeConfig
import com.example.ui.viewmodel.ConsentMateViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import java.util.Calendar
import java.util.zip.ZipInputStream
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EndToEndIntegrationQaTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class JvmAesEncryptedStorage(baseDir: File) : LocalEncryptedStorageManager(baseDir) {
        private val dir = baseDir.apply { mkdirs() }
        private val key: SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

        override fun isKeystoreReady(): Boolean = true

        override fun writeEncryptedBytes(fileName: String, plainBytes: ByteArray): File {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv
            val ct = cipher.doFinal(plainBytes)
            val out = ByteArray(1 + iv.size + ct.size)
            out[0] = iv.size.toByte()
            System.arraycopy(iv, 0, out, 1, iv.size)
            System.arraycopy(ct, 0, out, 1 + iv.size, ct.size)
            return File(dir, fileName).apply { writeBytes(out) }
        }

        override fun readEncryptedBytes(fileName: String): ByteArray? = runCatching {
            val target = File(dir, fileName)
            if (!target.exists()) return null
            val payload = target.readBytes()
            val ivLen = payload[0].toInt() and 0xFF
            val iv = payload.copyOfRange(1, 1 + ivLen)
            val ct = payload.copyOfRange(1 + ivLen, payload.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            cipher.doFinal(ct)
        }.getOrNull()

        override fun deleteFile(fileName: String) {
            File(dir, fileName).delete()
        }
    }

    private class JvmEcdsaSigningService : CryptographicSigningService {
        private val keyPair = KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp256r1"))
        }.generateKeyPair()
        private val pubB64 = Base64.getEncoder().encodeToString(keyPair.public.encoded)
        private val pubSha = MessageDigest.getInstance("SHA-256")
            .digest(keyPair.public.encoded)
            .joinToString("") { "%02X".format(it) }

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
            val pubKey = KeyFactory.getInstance("EC")
                .generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyBase64)))
            Signature.getInstance("SHA256withECDSA").apply {
                initVerify(pubKey)
                update(payload)
            }.verify(Base64.getDecoder().decode(signatureBase64))
        }.getOrDefault(false)

        override fun getPublisherAttestationInfo() = PublisherAttestationInfo(
            packageId = "com.consentmate.app",
            versionName = "1.0.0",
            versionCode = 1L,
            apkSigningCertSha256 = "QA-TEST-CERT"
        )

        override fun verifyRecordChain(versions: List<SessionRecordVersion>): Boolean =
            ConsentValidationService.verifyRecordChain(versions)
    }

    private class QaBluetoothTransport(
        private val partnerSigningService: CryptographicSigningService
    ) : BluetoothTransportService {
        override val connectionState = MutableStateFlow(PartnerConnectionState())
        override val incomingSelfieFrame = MutableStateFlow<IncomingSelfiePayload?>(null)
        override val incomingSelfieDecision = MutableStateFlow<IncomingSelfieDecision?>(null)
        override val incomingSelfieReset = MutableStateFlow<String?>(null)
        override val incomingParameterSyncEvents = MutableStateFlow<IncomingParameterSyncEvent?>(null)
        private val _syncStream = MutableSharedFlow<IncomingParameterSyncEnvelope>(extraBufferCapacity = 256)
        var sessionIdProvider: () -> String = { "" }
        override val incomingParameterSyncStream: Flow<IncomingParameterSyncEnvelope> = _syncStream.asSharedFlow()
        override val thirdPartyRejectionEvents = MutableStateFlow<String?>(null)

        fun emitSync(event: IncomingParameterSyncEvent) {
            incomingParameterSyncEvents.value = event
            val peer = connectionState.value.partnerSummary
            _syncStream.tryEmit(
                IncomingParameterSyncEnvelope(
                    event = event,
                    sessionId = sessionIdProvider(),
                    authenticatedPartnerInstallationId = peer?.installationId,
                    authenticatedPartnerSigningPublicKeyBase64 = peer?.signingPublicKeyBase64,
                    authenticatedPartnerSigningKeyFingerprint = peer?.signingPublicKeySha256
                )
            )
        }

        override fun refreshAdapterAndBondedDevices() {}
        override fun startDiscovery() {}
        override fun stopDiscovery() {}
        override fun startListeningAsHost(localProfile: ParticipantProfile) {}
        override fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile) {}
        override fun confirmSasMatch() {}
        override fun sendSelfieImage(sessionId: String, jpegBytes: ByteArray, sha256: String, faceCount: Int) = true
        override fun sendSelfieDecision(sessionId: String, imageSha256: String, approved: Boolean) = true
        override fun sendSelfieReset(sessionId: String) = true
        override fun sendParameterVote(parameterId: String, vote: ParameterParticipantVote, note: String) =
            connectionState.value.isAuthenticated
        override fun sendCustomParameterAdded(parameter: ConsentParameter) = connectionState.value.isAuthenticated
        override fun sendParameterFinalConfirmation(
            confirmed: Boolean,
            versionNumber: Int,
            canonicalDigest: String,
            signatureBase64: String?,
            signerPublicKeyBase64: String?,
            signerKeySha256: String?
        ) = connectionState.value.isAuthenticated
        override fun sendConsentWithdrawal(reason: String) = connectionState.value.isAuthenticated
        override fun sendVersionSyncSnapshot(
            sessionId: String,
            versionNumber: Int,
            status: SessionLifecycleStatus,
            withdrawalReason: String?,
            canonicalDigest: String,
            parameters: List<ConsentParameter>
        ) = connectionState.value.isAuthenticated
        override fun reconnectLockedPartner(localProfile: ParticipantProfile) {}
        override fun closePartnerSession() {
            connectionState.value = PartnerConnectionState(phase = ConnectionPhase.IDLE)
        }
        override fun simulateDeveloperAuthenticatedSession() {
            // The production identity-continuity gate requires a structurally valid
            // EC P-256 signing identity even for synthetic peers. Reuse this fixture's
            // dedicated partner key rather than bypassing that security boundary.
            val partnerKey = partnerSigningService.inspectDeviceSigningKey()
            val summary = PartnerProfileSummary(
                installationId = "dev_partner_inst_999",
                displayName = "Alex (Synthetic Test)",
                calculatedAge = 27,
                genderLabel = "Female",
                latitude = 12.9716,
                longitude = 77.5946,
                adultDeclared = true,
                signingPublicKeyBase64 = partnerKey.publicKeyBase64,
                signingPublicKeySha256 = partnerKey.publicKeySha256Preview
            )
            connectionState.value = PartnerConnectionState(
                phase = ConnectionPhase.AUTHENTICATED,
                connectedPeer = BluetoothPeer("00:11:22:33:44:55", "Dev Partner", isBonded = true),
                partnerSummary = summary,
                sasVerificationCode = "482910",
                localSasConfirmed = true,
                remoteSasConfirmed = true,
                sessionLockedToTwoParticipants = true
            )
        }
        override fun simulateDeveloperBluetoothDrop() {
            connectionState.value = connectionState.value.copy(
                phase = ConnectionPhase.DISCONNECTED_RECOVERABLE,
                bluetoothInterruptionCount = connectionState.value.bluetoothInterruptionCount + 1
            )
        }
    }

    private fun buildQaHarness(): QaHarness {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val scope = TestScope(UnconfinedTestDispatcher())
        val encDir = Files.createTempDirectory("qa_enc").toFile()
        val encryptedStorage = JvmAesEncryptedStorage(encDir)
        val dataStore = PreferencesDataStoreManager(context)
        val profileRepo = LocalProfileRepository(dataStore, encryptedStorage)
        val settingsRepo = LocalSettingsRepository(dataStore)
        val readinessRepo = object : DeviceReadinessRepository {
            override fun evaluateReadiness() = emptyList<DeviceReadinessItem>()
            override fun areEssentialPermissionsGranted() = true
        }
        val locationService = object : DeviceLocationService {
            override suspend fun fetchCurrentLocation(): Result<LocationCaptureResult> =
                Result.failure(UnsupportedOperationException("Not used in unit fixture"))
        }
        val localSigning = JvmEcdsaSigningService()
        val partnerSigning = JvmEcdsaSigningService()
        val transport = QaBluetoothTransport(partnerSigning)
        val exporter = LocalReportDocumentExporter(context)
        val timeService = AndroidTimeAndIntegrityService(context)
        val selfieRepo = LocalSelfieConfirmationRepository(
            faceDetectionService = object : FaceDetectionService {
                override suspend fun detectFaces(bitmap: Bitmap): Result<FaceDetectionResult> =
                    Result.success(FaceDetectionResult(faceCount = 2))
            },
            encryptedStorage = encryptedStorage,
            bluetoothTransport = transport,
            scope = scope
        )
        val sessionRepo = LocalConsentSessionRepository(
            timeAndIntegrityService = timeService,
            bluetoothTransport = transport,
            encryptedStorage = encryptedStorage,
            signingService = localSigning,
            reportExporter = exporter,
            scope = scope
        )
        transport.sessionIdProvider = { sessionRepo.sessionState.value.sessionId }
        val partnerRepo = object : PartnerConnectionRepository {
            override val connectionState = transport.connectionState
            override fun refreshDevices() = transport.refreshAdapterAndBondedDevices()
            override fun startDiscovery() = transport.startDiscovery()
            override fun stopDiscovery() = transport.stopDiscovery()
            override fun startHostListening(localProfile: ParticipantProfile) = transport.startListeningAsHost(localProfile)
            override fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile) = transport.connectToPeer(peer, localProfile)
            override fun confirmSasMatch() = transport.confirmSasMatch()
            override fun reconnectLockedPartner(localProfile: ParticipantProfile) = transport.reconnectLockedPartner(localProfile)
            override fun disconnectSession() = transport.closePartnerSession()
            override fun simulateDeveloperAuthenticatedSession() = transport.simulateDeveloperAuthenticatedSession()
            override fun simulateDeveloperBluetoothDrop() = transport.simulateDeveloperBluetoothDrop()
        }
        val vm = ConsentMateViewModel(
            profileRepository = profileRepo,
            settingsRepository = settingsRepo,
            deviceReadinessRepository = readinessRepo,
            deviceLocationService = locationService,
            partnerConnectionRepository = partnerRepo,
            bluetoothTransportService = transport,
            selfieConfirmationRepository = selfieRepo,
            consentSessionRepository = sessionRepo,
            cryptographicSigningService = localSigning,
            reportDocumentExporter = exporter,
            launcherAppearanceManager = LauncherAppearanceManager(context),
            elapsedRealtimeProvider = { 5_500L }
        )
        return QaHarness(
            context, vm, profileRepo, sessionRepo, transport, partnerSigning, exporter, selfieRepo,
            encryptedStorage, localSigning, timeService
        )
    }

    private data class QaHarness(
        val context: Context,
        val vm: ConsentMateViewModel,
        val profileRepo: LocalProfileRepository,
        val sessionRepo: LocalConsentSessionRepository,
        val transport: QaBluetoothTransport,
        val partnerSigning: JvmEcdsaSigningService,
        val exporter: LocalReportDocumentExporter,
        val selfieRepo: LocalSelfieConfirmationRepository,
        val encryptedStorage: JvmAesEncryptedStorage,
        val localSigning: JvmEcdsaSigningService,
        val timeService: AndroidTimeAndIntegrityService
    )

    @Test
    fun scenarioD_terminalWithdrawalAndTrustedPartnerBindingSurviveWorkspaceRestore() = runTest {
        val h = buildQaHarness()
        val profile = ParticipantProfile(
            firstName = "Restore",
            lastName = "Tester",
            dateOfBirthMillis = System.currentTimeMillis() - 25L * 365L * 24L * 60L * 60L * 1000L,
            gender = ParticipantGender.FEMALE,
            meetingLatitude = 19.0760,
            meetingLongitude = 72.8777,
            adultDeclarationConfirmed = true,
            installationId = "CM-RESTORE-LOCAL"
        )
        val originalConnection = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:44", "Trusted Partner", isBonded = true),
            partnerSummary = PartnerProfileSummary(
                installationId = "CM-RESTORE-PARTNER",
                displayName = "Trusted Partner",
                calculatedAge = 29,
                genderLabel = "Male",
                latitude = 19.0760,
                longitude = 72.8777,
                adultDeclared = true,
                signingPublicKeyBase64 = h.partnerSigning.inspectDeviceSigningKey().publicKeyBase64,
                signingPublicKeySha256 = h.partnerSigning.inspectDeviceSigningKey().publicKeySha256Preview
            ),
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        h.transport.connectionState.value = originalConnection
        h.sessionRepo.syncParticipantContext(profile, originalConnection)
        h.sessionRepo.startOrResumeSession(profile, originalConnection)
        h.sessionRepo.withdrawConsentLocally(
            "Restore regression: participant withdrew while offline",
            profile,
            originalConnection.copy(phase = ConnectionPhase.DISCONNECTED_RECOVERABLE),
            h.selfieRepo.selfieState.value
        )
        val withdrawnSession = h.sessionRepo.sessionState.value
        val withdrawnVersion = h.sessionRepo.recordVersions.value.first()
        assertEquals(SessionLifecycleStatus.WITHDRAWN, withdrawnSession.status)
        assertEquals(withdrawnVersion.recordSha256, withdrawnSession.latestRecordSha256)

        // Recreate the repository over the same encrypted storage to model process death.
        val restoredRepository = LocalConsentSessionRepository(
            timeAndIntegrityService = h.timeService,
            bluetoothTransport = h.transport,
            encryptedStorage = h.encryptedStorage,
            signingService = h.localSigning,
            reportExporter = h.exporter,
            scope = TestScope(UnconfinedTestDispatcher())
        )
        val restored = restoredRepository.sessionState.value
        assertEquals(SessionLifecycleStatus.WITHDRAWN, restored.status)
        assertEquals(withdrawnSession.sessionId, restored.sessionId)
        assertEquals(withdrawnSession.withdrawalReason, restored.withdrawalReason)
        assertEquals(withdrawnSession.currentVersionNumber, restored.currentVersionNumber)
        assertEquals(withdrawnSession.latestRecordSha256, restored.latestRecordSha256)
        assertTrue(
            ConsentValidationService.verifyWorkspaceIntegrity(
                restoredRepository.recordVersions.value,
                restoredRepository.timelineEvents.value
            )
        )

        // A different authenticated installation must not inherit the persisted peer binding.
        val replacementConnection = originalConnection.copy(
            partnerSummary = originalConnection.partnerSummary!!.copy(
                installationId = "CM-UNTRUSTED-REPLACEMENT"
            )
        )
        restoredRepository.syncParticipantContext(profile, replacementConnection)
        assertTrue(restoredRepository.sessionState.value.requiresReconciliation)
        assertTrue(
            restoredRepository.timelineEvents.value.any {
                it.verificationTag == "PARTNER-IDENTITY-MISMATCH"
            }
        )

        // Even an authenticated replacement peer cannot reactivate a terminal session.
        restoredRepository.startOrResumeSession(profile, replacementConnection)
        assertEquals(SessionLifecycleStatus.WITHDRAWN, restoredRepository.sessionState.value.status)
        assertTrue(
            restoredRepository.timelineEvents.value.any {
                it.verificationTag == "TERMINAL-SESSION-REACTIVATION-BLOCKED"
            }
        )
        // Preserve the valid encrypted payload so corruption cases start from the same
        // known-good terminal workspace and can be compared byte-for-byte after restore.
        val validWorkspacePayload = h.encryptedStorage.readEncryptedBytes("session_workspace_v1.enc")!!
            .toString(Charsets.UTF_8)

        // Tamper only with the session's latest record pointer. The payload remains
        // syntactically valid and AES-GCM authenticated, so restore must catch the
        // cross-record inconsistency rather than relying on decryption failure.
        val tamperedLatestPointer = validWorkspacePayload.lineSequence().map { line ->
            if (line.startsWith("SESSION|")) {
                val fields = line.split('|').toMutableList()
                fields[5] = "A".repeat(64)
                fields.joinToString("|")
            } else line
        }.joinToString("\n")
        h.encryptedStorage.writeEncryptedBytes(
            "session_workspace_v1.enc",
            tamperedLatestPointer.toByteArray(Charsets.UTF_8)
        )
        val tamperedLatestCiphertext = h.encryptedStorage.readEncryptedBytes("session_workspace_v1.enc")!!
        val latestPointerRestore = LocalConsentSessionRepository(
            timeAndIntegrityService = h.timeService,
            bluetoothTransport = h.transport,
            encryptedStorage = h.encryptedStorage,
            signingService = h.localSigning,
            reportExporter = h.exporter,
            scope = TestScope(UnconfinedTestDispatcher())
        )
        assertTrue(latestPointerRestore.timelineEvents.value.any {
            it.verificationTag == "RESTORE-INTEGRITY-BLOCKED"
        })
        assertTrue(
            "Tampered latest-record pointer must not partially load the withdrawn session",
            latestPointerRestore.sessionState.value.status != SessionLifecycleStatus.WITHDRAWN &&
                latestPointerRestore.sessionState.value.currentVersionNumber == 0 &&
                latestPointerRestore.sessionState.value.withdrawalReason == null
        )
        assertTrue(
            "Restore must leave the encrypted tampered source untouched",
            tamperedLatestCiphertext.contentEquals(
                h.encryptedStorage.readEncryptedBytes("session_workspace_v1.enc")!!
            )
        )

        // Restore a second syntactically valid payload with a missing event reference.
        // This exercises the version/event cross-link check independently.
        val missingEventReference = validWorkspacePayload.lineSequence().map { line ->
            if (line.startsWith("VERSION|")) {
                val fields = line.split('|').toMutableList()
                fields[18] = "missing-event-reference"
                fields.joinToString("|")
            } else line
        }.joinToString("\n")
        h.encryptedStorage.writeEncryptedBytes(
            "session_workspace_v1.enc",
            missingEventReference.toByteArray(Charsets.UTF_8)
        )
        val missingReferenceCiphertext = h.encryptedStorage.readEncryptedBytes("session_workspace_v1.enc")!!
        val missingReferenceRestore = LocalConsentSessionRepository(
            timeAndIntegrityService = h.timeService,
            bluetoothTransport = h.transport,
            encryptedStorage = h.encryptedStorage,
            signingService = h.localSigning,
            reportExporter = h.exporter,
            scope = TestScope(UnconfinedTestDispatcher())
        )
        assertTrue(missingReferenceRestore.timelineEvents.value.any {
            it.verificationTag == "RESTORE-INTEGRITY-BLOCKED"
        })
        assertTrue(
            "Missing event reference must not partially load the withdrawn session",
            missingReferenceRestore.sessionState.value.status != SessionLifecycleStatus.WITHDRAWN &&
                missingReferenceRestore.sessionState.value.currentVersionNumber == 0 &&
                missingReferenceRestore.sessionState.value.withdrawalReason == null
        )
        assertTrue(
            "Restore must leave the encrypted missing-reference source untouched",
            missingReferenceCiphertext.contentEquals(
                h.encryptedStorage.readEncryptedBytes("session_workspace_v1.enc")!!
            )
        )

    }

    @Test
    fun scenarioA_fullEndToEndOnboardingCatalogueFinalisationAndReports() = runTest {
        val h = buildQaHarness()

        // 1. Verify age boundary checks via ConsentValidationService (17y vs exact 18y today)
        val cal17 = Calendar.getInstance().apply { add(Calendar.YEAR, -18); add(Calendar.DAY_OF_YEAR, 1) }
        val underageProfile = ParticipantProfile(
            firstName = "Under",
            lastName = "Age",
            dateOfBirthMillis = cal17.timeInMillis,
            gender = ParticipantGender.FEMALE,
            meetingLatitude = 12.9,
            meetingLongitude = 77.6,
            adultDeclarationConfirmed = true
        )
        assertFalse(underageProfile.isAdultByDob())
        assertTrue(ConsentValidationService.validateParticipantProfile(underageProfile).isNotEmpty())

        val cal18 = Calendar.getInstance().apply { add(Calendar.YEAR, -18) }
        val adultProfile = underageProfile.copy(
            firstName = "Maya",
            lastName = "Patel",
            dateOfBirthMillis = cal18.timeInMillis,
            installationId = "CM-LOCAL-A"
        )
        assertTrue(adultProfile.isAdultByDob())
        assertTrue(ConsentValidationService.validateParticipantProfile(adultProfile).isEmpty())

        // 2. Complete onboarding, BT 1:1 auth & dual-approved selfie
        h.profileRepo.saveLegalConsent(true, true, true)
        h.profileRepo.saveProfile(adultProfile)
        val partnerPub = h.partnerSigning.inspectDeviceSigningKey().publicKeyBase64!!
        val partnerPubSha = h.partnerSigning.inspectDeviceSigningKey().publicKeySha256Preview!!
        val peer = BluetoothPeer("AA:BB:CC:DD:EE:01", "Partner Device", isBonded = true)
        val partnerSummary = PartnerProfileSummary(
            installationId = "CM-PARTNER-B",
            displayName = "Rohan Sharma",
            calculatedAge = 26,
            genderLabel = "Male",
            latitude = 12.97,
            longitude = 77.59,
            adultDeclared = true,
            signingPublicKeyBase64 = partnerPub,
            signingPublicKeySha256 = partnerPubSha
        )
        assertTrue(ConsentValidationService.isPartnerEligible(partnerSummary))
        assertFalse(ConsentValidationService.isPartnerEligible(partnerSummary.copy(calculatedAge = 17)))
        h.transport.connectionState.value = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = peer,
            partnerSummary = partnerSummary,
            sasVerificationCode = "774411",
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        val selfie = JointSelfieState(
            phase = JointSelfiePhase.APPROVED_BY_BOTH,
            sessionId = "SES-REAL-101",
            encryptedFilePath = "selfie_real.enc",
            imageSha256 = "real_image_sha256_0123456789abcdef",
            capturedByLocalDevice = true,
            detectedFaceCount = 2,
            localDecision = ApprovalDecision.APPROVED,
            partnerDecision = ApprovalDecision.APPROVED,
            capturedAtMillis = System.currentTimeMillis()
        )
        val conn = h.transport.connectionState.value
        h.sessionRepo.syncParticipantContext(adultProfile, conn)
        h.sessionRepo.startOrResumeSession(adultProfile, conn)

        // 3. Verify all 11 standard catalogue categories (+1 custom = 12 enum values) & 83 activities, vote all local/partner
        val allParams = h.sessionRepo.parameters.value
        assertEquals(83, allParams.size)
        assertEquals(11, ConsentParameterCategory.values().count { it != ConsentParameterCategory.CUSTOM_AGREEMENTS })
        assertEquals(12, ConsentParameterCategory.values().size)
        assertTrue(h.sessionRepo.confirmFinalParametersLocally(adultProfile, conn, selfie).isFailure)

        // Set local votes: some AGREE, some DO NOT AGREE, 1 DISCUSS FIRST initially
        allParams.forEachIndexed { idx, param ->
            val localVote = when {
                idx == 0 -> ParameterParticipantVote.DISCUSS_FIRST
                idx % 7 == 0 -> ParameterParticipantVote.DO_NOT_AGREE
                else -> ParameterParticipantVote.AGREE
            }
            h.sessionRepo.setLocalParameterVote(param.id, localVote, adultProfile, conn, selfie)
            val partnerVote = if (idx % 11 == 0) ParameterParticipantVote.DO_NOT_AGREE else ParameterParticipantVote.AGREE
            h.transport.emitSync(
                IncomingParameterSyncEvent.PartnerVoteUpdated(
                    parameterId = param.id,
                    partnerVote = partnerVote,
                    note = "",
                    receivedAtMillis = 1_750_000_000_000L + idx
                )
            )
        }
        testScheduler.advanceUntilIdle()

        // Must block finalisation while idx == 0 is DISCUSS_FIRST
        val blockedResult = h.sessionRepo.confirmFinalParametersLocally(adultProfile, conn, selfie)
        assertTrue(blockedResult.isFailure)
        assertTrue(blockedResult.exceptionOrNull()?.message?.contains(ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE) == true)

        // Attach condition & verify pending condition also blocks
        val vagParamId = "vag-intercourse"
        val cond = h.sessionRepo.addActivityCondition(
            parameterId = vagParamId,
            type = ConditionType.CONDOM_REQUIRED,
            description = "External condom required throughout",
            profile = adultProfile,
            connectionState = conn,
            selfieState = selfie
        ).getOrThrow()

        // Resolve idx == 0 to AGREE, but keep condition PENDING -> still blocked
        h.sessionRepo.setLocalParameterVote(allParams.first().id, ParameterParticipantVote.AGREE, adultProfile, conn, selfie)
        assertTrue(h.sessionRepo.confirmFinalParametersLocally(adultProfile, conn, selfie).isFailure)

        // Partner acknowledges condition -> gate unlocks!
        h.transport.emitSync(
            IncomingParameterSyncEvent.PartnerConditionAckUpdated(
                parameterId = vagParamId,
                conditionId = cond.id,
                partnerAck = ConditionAckStatus.ACKNOWLEDGED,
                receivedAtMillis = 1_750_000_010_000L
            )
        )
        testScheduler.advanceUntilIdle()

        // Both confirm exact same version & digest
        val localConfirmed = h.sessionRepo.confirmFinalParametersLocally(adultProfile, conn, selfie).getOrThrow()
        val digest = h.sessionRepo.sessionState.value.currentCanonicalParameterDigest
        val signingPayload = "${h.sessionRepo.sessionState.value.sessionId}|${localConfirmed.versionNumber}|$digest".toByteArray(Charsets.UTF_8)
        val partnerSig = h.partnerSigning.signConfirmationPayload(signingPayload)
        h.transport.emitSync(
            IncomingParameterSyncEvent.PartnerFinalConfirmationChanged(
                confirmed = true,
                versionNumber = localConfirmed.versionNumber,
                canonicalDigest = digest,
                signatureBase64 = partnerSig.signatureBase64,
                signerPublicKeyBase64 = partnerSig.publicKeyBase64,
                signerKeySha256 = partnerSig.publicKeySha256,
                receivedAtMillis = 1_750_000_020_000L
            )
        )
        testScheduler.advanceUntilIdle()

        assertTrue(h.sessionRepo.sessionState.value.bothConfirmedFinalParameters)
        assertTrue(ConsentValidationService.verifyWorkspaceIntegrity(h.sessionRepo.recordVersions.value, h.sessionRepo.timelineEvents.value))

        // 4. Generate all 3 report formats & verify FileProvider + manifest compliance
        val pdfReport = h.sessionRepo.generateReport(
            ReportFormat.PDF, adultProfile, conn, selfie,
            DeviceKeyMetadata(keyGenerated = true), h.partnerSigning.getPublisherAttestationInfo(), false
        ).getOrThrow()
        val docxReport = h.sessionRepo.generateReport(
            ReportFormat.DOCX, adultProfile, conn, selfie,
            DeviceKeyMetadata(keyGenerated = true), h.partnerSigning.getPublisherAttestationInfo(), false
        ).getOrThrow()
        val xlsxReport = h.sessionRepo.generateReport(
            ReportFormat.XLSX, adultProfile, conn, selfie,
            DeviceKeyMetadata(keyGenerated = true), h.partnerSigning.getPublisherAttestationInfo(), false
        ).getOrThrow()

        assertFalse(pdfReport.isSimulated)
        val pdfFile = h.exporter.getExportedFile(pdfReport.exportedFileName!!)
        val docxFile = h.exporter.getExportedFile(docxReport.exportedFileName!!)
        val xlsxFile = h.exporter.getExportedFile(xlsxReport.exportedFileName!!)
        assertNotNull(pdfFile)
        assertNotNull(docxFile)
        assertNotNull(xlsxFile)
        assertTrue(pdfFile!!.length() > 0L)

        // Verify FileProvider resolution works for exported files
        val uri = FileProvider.getUriForFile(h.context, "${h.context.packageName}.fileprovider", pdfFile)
        assertTrue(uri.toString().contains(pdfFile.name))

        // Verify DOCX/XLSX ZIP entries contain expected OpenXML & NO synthetic watermark
        val docxEntries = readZipEntries(docxFile!!)
        assertTrue(docxEntries.containsKey("word/document.xml"))
        assertFalse(docxEntries["word/document.xml"]!!.contains("DEVELOPER TEST"))
        val xlsxEntries = readZipEntries(xlsxFile!!)
        assertTrue(xlsxEntries.containsKey("xl/workbook.xml"))

        // Verify Manifest has no INTERNET permission and allowBackup == false
        val manifestFile = File("app/src/main/AndroidManifest.xml")
        if (manifestFile.exists()) {
            assertFalse(manifestFile.readText().contains("android.permission.INTERNET"))
        }
        assertEquals(0, h.context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP)
    }

    @Test
    fun scenarioB_developerModeSandboxIsolationAndWatermarking() = runTest {
        // Developer sandbox is intentionally available in release-like variants too.
        org.junit.Assume.assumeTrue(
            "Developer sandbox must be enabled and its local access code must validate.",
            DeveloperModeConfig.isDeveloperModeAllowed() &&
                DeveloperModeConfig.isAccessCodeValid(DeveloperAccessCode.value)
        )

        val h = buildQaHarness()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            h.vm.uiState.collect {}
        }

        // Establish genuine production profile & data first
        val realProfile = ParticipantProfile(
            firstName = "RealUser",
            lastName = "Production",
            dateOfBirthMillis = System.currentTimeMillis() - 26L * 365L * 24L * 60L * 60L * 1000L,
            gender = ParticipantGender.FEMALE,
            meetingLatitude = 37.77,
            meetingLongitude = -122.41,
            adultDeclarationConfirmed = true,
            installationId = "CM-PROD-1"
        )
        h.profileRepo.saveLegalConsent(true, true, true)
        h.profileRepo.saveProfile(realProfile)

        // Enter Developer Sandbox & simulate unlocked catalogue + generate report via normal ReportCentre call
        h.vm.enterDeveloperSandbox()
        testScheduler.advanceUntilIdle()
        val sandboxActiveState = h.vm.uiState.first { it.isDeveloperSandboxActive }
        assertTrue(sandboxActiveState.isDeveloperSandboxActive)

        h.vm.simulateDeveloperCatalogueScenario(DeveloperCatalogueScenario.ALL_MUTUALLY_AGREED)
        testScheduler.advanceUntilIdle()
        assertEquals("Jordan", h.profileRepo.profile.first().firstName)

        // Even calling normal generateReport(DOCX) while in sandbox must enforce synthetic watermark!
        h.vm.generateReport(ReportFormat.DOCX)
        testScheduler.advanceUntilIdle()
        val devReports = h.sessionRepo.reports.value
        assertEquals("Report generation feedback: ${h.vm.uiState.value.latestFeedbackMessage}", 1, devReports.size)
        val devReport = devReports.first()
        assertTrue(devReport.isSimulated)
        val devDocx = h.exporter.getExportedFile(devReport.exportedFileName!!)
        assertNotNull(devDocx)
        val devXml = readZipEntries(devDocx!!)["word/document.xml"]!!
        assertTrue(devXml.contains("DEVELOPER TEST"))
        assertTrue(devXml.contains("SYNTHETIC DATA"))

        // Exit Developer Mode -> production profile is completely restored & sandbox files deleted
        h.vm.exitDeveloperMode()
        testScheduler.advanceUntilIdle()
        val restoredUiState = h.vm.uiState.first { !it.isDeveloperSandboxActive }
        assertFalse(restoredUiState.isDeveloperSandboxActive)
        val restoredProfile = h.profileRepo.profile.first()
        assertEquals("RealUser", restoredProfile.firstName)
        assertEquals("Production", restoredProfile.lastName)
        assertTrue(h.sessionRepo.reports.value.isEmpty())
        assertEquals(0, h.exporter.inspectExportStorage().first)
    }

    @Test
    fun scenarioCE_outOfOrderVotesInvalidCustomAndOfflineWithdrawalReconciliation() = runTest {
        val h = buildQaHarness()
        val profile = ParticipantProfile(
            firstName = "Local",
            lastName = "Tester",
            dateOfBirthMillis = System.currentTimeMillis() - 25L * 365L * 24L * 60L * 60L * 1000L,
            gender = ParticipantGender.MALE,
            meetingLatitude = 12.97,
            meetingLongitude = 77.59,
            adultDeclarationConfirmed = true,
            installationId = "CM-LOCAL-X"
        )
        val peer = BluetoothPeer("AA:BB:CC:DD:EE:99", "Partner", isBonded = true)
        val conn = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = peer,
            partnerSummary = PartnerProfileSummary(
                installationId = "CM-PARTNER-Y",
                displayName = "Partner Y",
                calculatedAge = 24,
                genderLabel = "Female",
                latitude = 12.97,
                longitude = 77.59,
                adultDeclared = true,
                signingPublicKeyBase64 = h.partnerSigning.inspectDeviceSigningKey().publicKeyBase64,
                signingPublicKeySha256 = h.partnerSigning.inspectDeviceSigningKey().publicKeySha256Preview
            ),
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        h.transport.connectionState.value = conn
        h.selfieRepo.simulateDeveloperApprovedSelfie()
        val selfie = h.selfieRepo.selfieState.value
        h.sessionRepo.syncParticipantContext(profile, conn)
        h.sessionRepo.startOrResumeSession(profile, conn)

        // 1. Out-of-order partner vote rejection
        val paramId = h.sessionRepo.parameters.value.first().id
        h.transport.emitSync(
            IncomingParameterSyncEvent.PartnerVoteUpdated(
                parameterId = paramId,
                partnerVote = ParameterParticipantVote.AGREE,
                note = "Partner fresh note",
                receivedAtMillis = 2_000_000L
            )
        )
        testScheduler.advanceUntilIdle()
        h.transport.emitSync(
            IncomingParameterSyncEvent.PartnerVoteUpdated(
                parameterId = paramId,
                partnerVote = ParameterParticipantVote.DO_NOT_AGREE,
                note = "",
                receivedAtMillis = 1_500_000L // strictly older
            )
        )
        testScheduler.advanceUntilIdle()
        val afterOutOfOrder = h.sessionRepo.parameters.value.first { it.id == paramId }
        assertEquals(ParameterParticipantVote.AGREE, afterOutOfOrder.partnerVote)
        assertTrue(h.sessionRepo.timelineEvents.value.any { it.verificationTag == "STALE-VOTE-IGNORED" })

        // 2. Invalid custom agreement sync blocked
        val invalidCustom = ConsentParameter(
            id = "custom-bad",
            category = ConsentParameterCategory.CUSTOM_AGREEMENTS,
            title = "ab", // too short
            description = "",
            localVote = ParameterParticipantVote.AGREE,
            partnerVote = ParameterParticipantVote.AGREE,
            updatedAtMillis = 2_000_000L,
            isStandardCatalogueItem = false
        )
        h.transport.emitSync(IncomingParameterSyncEvent.CustomParameterAdded(invalidCustom, 2_000_100L))
        testScheduler.advanceUntilIdle()
        assertFalse(h.sessionRepo.parameters.value.any { it.id == "custom-bad" })
        assertTrue(h.sessionRepo.timelineEvents.value.any { it.verificationTag == "INVALID-CUSTOM-SYNC-BLOCKED" })

        // 3. Reconnect with partner-added custom agreement NEVER pre-fills localVote = AGREE
        h.sessionRepo.updateParameterNote(paramId, "My local clarified boundary", profile, conn, selfie)
        h.sessionRepo.onConnectionLostDuringSession(profile, conn.copy(phase = ConnectionPhase.DISCONNECTED_RECOVERABLE))
        val forgedPartnerCustom = ConsentParameter(
            id = "custom-valid-from-partner",
            category = ConsentParameterCategory.CUSTOM_AGREEMENTS,
            title = "Dimmed lights and music paused",
            description = "Partner proposes dimmed lighting without music.",
            localVote = ParameterParticipantVote.AGREE, // hostile/buggy attempt to pre-set local AGREE
            partnerVote = ParameterParticipantVote.AGREE,
            updatedAtMillis = 2_000_200L,
            hasLocalResponded = true,
            hasPartnerResponded = true,
            isStandardCatalogueItem = false
        )
        h.transport.emitSync(
            IncomingParameterSyncEvent.VersionReconciliationReceived(
                sessionId = h.sessionRepo.sessionState.value.sessionId,
                partnerVersionNumber = 9,
                partnerStatus = SessionLifecycleStatus.ACTIVE,
                partnerWithdrawalReason = null,
                partnerCanonicalDigest = "PARTNER-DIFFERENT-DIGEST",
                partnerParameters = h.sessionRepo.parameters.value + forgedPartnerCustom,
                receivedAtMillis = 2_000_300L
            )
        )
        testScheduler.advanceUntilIdle()
        val reconciledCustom = h.sessionRepo.parameters.value.firstOrNull { it.id == "custom-valid-from-partner" }
        assertNotNull(reconciledCustom)
        assertEquals(ParameterParticipantVote.NOT_DECIDED, reconciledCustom!!.localVote)
        assertFalse(reconciledCustom.hasLocalResponded)
        assertEquals(
            "My local clarified boundary",
            h.sessionRepo.parameters.value.first { it.id == paramId }.note
        )
        assertEquals(ReconciliationStatus.CONFLICT_RESOLVED, h.sessionRepo.sessionState.value.reconciliationStatus)

        // 4. Offline withdrawal dominates partner ACTIVE state on reconnect
        h.sessionRepo.withdrawConsentLocally("Stopped during offline drop", profile, conn, selfie)
        h.transport.emitSync(
            IncomingParameterSyncEvent.VersionReconciliationReceived(
                sessionId = h.sessionRepo.sessionState.value.sessionId,
                partnerVersionNumber = 12,
                partnerStatus = SessionLifecycleStatus.ACTIVE,
                partnerWithdrawalReason = null,
                partnerCanonicalDigest = "SOME-ACTIVE-DIGEST",
                partnerParameters = h.sessionRepo.parameters.value,
                receivedAtMillis = 2_000_400L
            )
        )
        testScheduler.advanceUntilIdle()
        assertEquals(SessionLifecycleStatus.WITHDRAWN, h.sessionRepo.sessionState.value.status)
        assertFalse(h.sessionRepo.sessionState.value.localParametersConfirmed)
        assertFalse(h.sessionRepo.sessionState.value.partnerParametersConfirmed)
    }

    private fun readZipEntries(zipFile: File): Map<String, String> {
        val result = mutableMapOf<String, String>()
        ZipInputStream(zipFile.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    result[entry.name] = zis.readBytes().toString(Charsets.UTF_8)
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        return result
    }
}
