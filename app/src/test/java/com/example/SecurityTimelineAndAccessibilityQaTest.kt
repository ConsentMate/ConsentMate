package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.local.LocalEncryptedStorageManager
import com.example.data.local.PreferencesDataStoreManager
import com.example.data.repository.LocalConsentSessionRepository
import com.example.data.repository.LocalProfileRepository
import com.example.data.repository.LocalSelfieConfirmationRepository
import com.example.data.repository.LocalSettingsRepository
import com.example.data.service.AndroidTimeAndIntegrityService
import com.example.data.service.BluetoothSessionCipher
import com.example.data.service.LauncherAppearanceManager
import com.example.data.service.LocalReportDocumentExporter
import com.example.domain.model.AppLanguage
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentValidationService
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.DeviceReadinessItem
import com.example.domain.model.DeviceSignatureResult
import com.example.domain.model.FaceDetectionResult
import com.example.domain.model.JointSelfiePhase
import com.example.domain.model.JointSelfieState
import com.example.domain.model.LocationCaptureResult
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantGender
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PartnerProfileSummary
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionRecordVersion
import com.example.domain.repository.BluetoothTransportService
import com.example.domain.repository.CryptographicSigningService
import com.example.domain.repository.DeviceLocationService
import com.example.domain.repository.DeviceReadinessRepository
import com.example.domain.repository.FaceDetectionService
import com.example.domain.repository.IncomingParameterSyncEvent
import com.example.domain.repository.IncomingSelfieDecision
import com.example.domain.repository.IncomingSelfiePayload
import com.example.domain.repository.PartnerConnectionRepository
import com.example.domain.repository.ProfileRepository
import com.example.domain.repository.SettingsRepository
import com.example.domain.model.LegalConsentState
import com.example.domain.model.ThemeMode
import com.example.domain.model.AppThemeId
import com.example.domain.model.LauncherAppearancePreset
import com.example.ui.navigation.ConsentMateAppShell
import com.example.ui.theme.ConsentMateTheme
import com.example.ui.viewmodel.ConsentMateViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import com.example.domain.model.ConsentFinalisationEvaluator

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class SecurityTimelineAndAccessibilityQaTest {

    private fun trustedPartnerSigningIdentity(): Pair<String, String> {
        val keyPair = KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp256r1"))
        }.generateKeyPair()
        val publicKey = Base64.getEncoder().encodeToString(keyPair.public.encoded)
        val fingerprint = java.security.MessageDigest.getInstance("SHA-256")
            .digest(keyPair.public.encoded)
            .take(12)
            .joinToString("") { "%02X".format(it) }
        return publicKey to fingerprint
    }

    @get:Rule
    val composeRule = createComposeRule()

    private class JvmEncryptedStorage(baseDir: File) : LocalEncryptedStorageManager(baseDir) {
        private val dir = baseDir.apply { mkdirs() }
        private val key: SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        override fun isKeystoreReady() = true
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
            val file = File(dir, fileName)
            if (!file.exists()) return null
            val payload = file.readBytes()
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

    private fun createVmHarness(): Pair<ConsentMateViewModel, LocalConsentSessionRepository> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val scope = TestScope(UnconfinedTestDispatcher())
        val enc = JvmEncryptedStorage(Files.createTempDirectory("qa_sec_enc").toFile())
        val profileRepo = object : ProfileRepository {
            override val profile = MutableStateFlow(
                ParticipantProfile(firstName = "Test", lastName = "User", adultDeclarationConfirmed = true)
            )
            override val legalConsent = MutableStateFlow(
                LegalConsentState(
                    acknowledgedRecordTool = true,
                    acknowledgedRevocableConsent = true,
                    acknowledgedUnverifiedIdentity = true,
                    acceptedAtMillis = System.currentTimeMillis()
                )
            )
            override suspend fun saveProfile(profile: ParticipantProfile) { this.profile.value = profile }
            override suspend fun saveLegalConsent(
                acknowledgedRecordTool: Boolean,
                acknowledgedRevocableConsent: Boolean,
                acknowledgedUnverifiedIdentity: Boolean
            ) {
                legalConsent.value = LegalConsentState(
                    acknowledgedRecordTool = acknowledgedRecordTool,
                    acknowledgedRevocableConsent = acknowledgedRevocableConsent,
                    acknowledgedUnverifiedIdentity = acknowledgedUnverifiedIdentity,
                    acceptedAtMillis = System.currentTimeMillis()
                )
            }
            override suspend fun clearProfileAndLegal() {
                legalConsent.value = LegalConsentState()
                profile.value = ParticipantProfile()
            }
            override suspend fun setSandboxMode(enabled: Boolean) {}
        }
        val settingsRepo = object : SettingsRepository {
            override val settings = MutableStateFlow(com.example.domain.model.PrivacySettings())
            override suspend fun setThemeMode(mode: ThemeMode) { settings.value = settings.value.copy(themeMode = mode) }
            override suspend fun setAppTheme(theme: AppThemeId) { settings.value = settings.value.copy(appTheme = theme) }
            override suspend fun setAppLanguage(language: AppLanguage) { settings.value = settings.value.copy(appLanguage = language) }
            override suspend fun setTextScalePercent(percent: Int?) { settings.value = settings.value.copy(textScalePercent = percent) }
            override suspend fun setHighContrastEnabled(enabled: Boolean) { settings.value = settings.value.copy(highContrastEnabled = enabled) }
            override suspend fun setReducedMotionEnabled(enabled: Boolean) { settings.value = settings.value.copy(reducedMotionEnabled = enabled) }
            override suspend fun setAlwaysShowStatusLabels(enabled: Boolean) { settings.value = settings.value.copy(alwaysShowStatusLabels = enabled) }
            override suspend fun setEnhancedFocusOutlines(enabled: Boolean) { settings.value = settings.value.copy(enhancedFocusOutlines = enabled) }
            override suspend fun setScreenCaptureProtectionEnabled(enabled: Boolean) { settings.value = settings.value.copy(screenCaptureProtectionEnabled = enabled) }
            override suspend fun resetAccessibilityPreferences() { settings.value = com.example.domain.model.PrivacySettings() }
            override suspend fun setDiscreetMode(enabled: Boolean) { settings.value = settings.value.copy(discreetModeEnabled = enabled) }
            override suspend fun setRequireLockOnResume(enabled: Boolean) { settings.value = settings.value.copy(requireLockOnResume = enabled) }
            override suspend fun setLocalRetentionDays(days: Int) { settings.value = settings.value.copy(localRetentionDays = days) }
            override suspend fun setLauncherPreset(preset: LauncherAppearancePreset) { settings.value = settings.value.copy(launcherPreset = preset) }
            override suspend fun resetDefaults() { settings.value = com.example.domain.model.PrivacySettings() }
        }
        val (partnerPublicKey, partnerFingerprint) = trustedPartnerSigningIdentity()
        val transport = object : BluetoothTransportService {
            override val connectionState = MutableStateFlow(
                PartnerConnectionState(
                    phase = ConnectionPhase.AUTHENTICATED,
                    connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:71", "Trusted Partner", isBonded = true),
                    partnerSummary = PartnerProfileSummary(
                        installationId = "SELFIE-TRUSTED-PARTNER",
                        displayName = "Trusted Partner",
                        calculatedAge = 25,
                        genderLabel = "Not specified",
                        latitude = 12.97,
                        longitude = 77.59,
                        adultDeclared = true,
                        signingPublicKeyBase64 = partnerPublicKey,
                        signingPublicKeySha256 = partnerFingerprint
                    ),
                    localSasConfirmed = true,
                    remoteSasConfirmed = true,
                    sessionLockedToTwoParticipants = true
                )
            )
            override val incomingSelfieFrame = MutableStateFlow<IncomingSelfiePayload?>(null)
            override val incomingSelfieDecision = MutableStateFlow<IncomingSelfieDecision?>(null)
            override val incomingSelfieReset = MutableStateFlow<String?>(null)
            override val incomingParameterSyncEvents = MutableStateFlow<IncomingParameterSyncEvent?>(null)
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
                confirmed: Boolean, versionNumber: Int, canonicalDigest: String,
                signatureBase64: String?, signerPublicKeyBase64: String?, signerKeySha256: String?
            ) = true
            override fun sendConsentWithdrawal(reason: String) = true
            override fun sendVersionSyncSnapshot(
                sessionId: String, versionNumber: Int, status: SessionLifecycleStatus,
                withdrawalReason: String?, canonicalDigest: String, parameters: List<ConsentParameter>
            ) = true
            override fun reconnectLockedPartner(localProfile: ParticipantProfile) {}
            override fun closePartnerSession() {}
            override fun simulateDeveloperAuthenticatedSession() {}
            override fun simulateDeveloperBluetoothDrop() {}
        }
        val signing = object : CryptographicSigningService {
            override fun inspectDeviceSigningKey() = DeviceKeyMetadata()
            override fun generateDeviceSigningKeyIfNeeded() = DeviceKeyMetadata()
            override fun signConfirmationPayload(payload: ByteArray): DeviceSignatureResult? = null
            override fun verifyConfirmationSignature(payload: ByteArray, signatureBase64: String, publicKeyBase64: String) = false
            override fun getPublisherAttestationInfo() = PublisherAttestationInfo("com.consentmate.app", "1.0.0", 1L, "CERT")
            override fun verifyRecordChain(versions: List<SessionRecordVersion>) = ConsentValidationService.verifyRecordChain(versions)
        }
        val exporter = LocalReportDocumentExporter(context)
        val selfieRepo = LocalSelfieConfirmationRepository(
            faceDetectionService = object : FaceDetectionService {
                override suspend fun detectFaces(bitmap: Bitmap): Result<FaceDetectionResult> =
                    Result.success(FaceDetectionResult(faceCount = 2))
            },
            encryptedStorage = enc,
            bluetoothTransport = transport,
            scope = scope
        )
        val sessionRepo = LocalConsentSessionRepository(
            timeAndIntegrityService = AndroidTimeAndIntegrityService(context),
            bluetoothTransport = transport,
            encryptedStorage = enc,
            signingService = signing,
            reportExporter = exporter,
            scope = scope
        )
        val partnerRepo = object : PartnerConnectionRepository {
            override val connectionState = transport.connectionState
            override fun refreshDevices() {}
            override fun startDiscovery() {}
            override fun stopDiscovery() {}
            override fun startHostListening(localProfile: ParticipantProfile) {}
            override fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile) {}
            override fun confirmSasMatch() {}
            override fun reconnectLockedPartner(localProfile: ParticipantProfile) {}
            override fun disconnectSession() {}
            override fun simulateDeveloperAuthenticatedSession() {}
            override fun simulateDeveloperBluetoothDrop() {}
        }
        val vm = ConsentMateViewModel(
            profileRepository = profileRepo,
            settingsRepository = settingsRepo,
            deviceReadinessRepository = object : DeviceReadinessRepository {
                override fun evaluateReadiness() = emptyList<DeviceReadinessItem>()
                override fun areEssentialPermissionsGranted() = true
            },
            deviceLocationService = object : DeviceLocationService {
                override suspend fun fetchCurrentLocation(): Result<LocationCaptureResult> =
                    Result.failure(UnsupportedOperationException())
            },
            partnerConnectionRepository = partnerRepo,
            bluetoothTransportService = transport,
            selfieConfirmationRepository = selfieRepo,
            consentSessionRepository = sessionRepo,
            cryptographicSigningService = signing,
            reportDocumentExporter = exporter,
            launcherAppearanceManager = LauncherAppearanceManager(context),
            elapsedRealtimeProvider = { 5_500L }
        )
        return vm to sessionRepo
    }

    @Test
    fun bluetoothSessionCipher_ecdhParityAeadAndReplayProtection() {
        val kpA = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val kpB = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val pubA = Base64.getEncoder().encodeToString(kpA.public.encoded)
        val pubB = Base64.getEncoder().encodeToString(kpB.public.encoded)

        val keyA = BluetoothSessionCipher.deriveSessionAesKey(
            localPrivateKey = kpA.private,
            peerPublicKeyBase64 = pubB,
            localEcdhPublicKeyBase64 = pubA,
            localInstallId = "INST-A",
            peerInstallId = "INST-B",
            localNonce = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            peerNonce = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
        )
        val keyB = BluetoothSessionCipher.deriveSessionAesKey(
            localPrivateKey = kpB.private,
            peerPublicKeyBase64 = pubA,
            localEcdhPublicKeyBase64 = pubB,
            localInstallId = "INST-B",
            peerInstallId = "INST-A",
            localNonce = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
            peerNonce = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
        )
        assertNotNull(keyA)
        assertNotNull(keyB)
        assertEquals(keyA!!.encoded.toList(), keyB!!.encoded.toList())

        val payload = JSONObject().put("type", "PARAM_VOTE").put("vote", "AGREE")
        val envelope = BluetoothSessionCipher.encryptFrame(payload, keyA, seq = 1L, msgId = "00000000-0000-4000-8000-000000000001")
        assertEquals(BluetoothSessionCipher.ENVELOPE_FORMAT, envelope.getString("enc"))

        val seen = mutableSetOf<String>()
        val decrypted = BluetoothSessionCipher.decryptFrame(envelope, keyB, lastAcceptedSeq = 0L, seenMsgIds = seen)
        assertNotNull(decrypted)
        assertEquals(1L, decrypted!!.first)
        assertEquals("PARAM_VOTE", decrypted.second.getString("type"))

        // Replay of same seq or msgId must be rejected
        assertNull(BluetoothSessionCipher.decryptFrame(envelope, keyB, lastAcceptedSeq = 1L, seenMsgIds = seen))
        assertNull(BluetoothSessionCipher.decryptFrame(envelope, keyB, lastAcceptedSeq = 0L, seenMsgIds = seen))

        // Tampered ciphertext must fail authentication tag check
        val tampered = JSONObject(envelope.toString()).put(
            "ct",
            Base64.getEncoder().encodeToString(ByteArray(32) { 7 })
        )
        assertNull(BluetoothSessionCipher.decryptFrame(tampered, keyB, lastAcceptedSeq = 1L, seenMsgIds = mutableSetOf()))
    }

    @Test
    fun tamperDetection_catchesModifiedVersionVotesAndDeletedTimelineEvents() = runTest {
        val (_, sessionRepo) = createVmHarness()
        val profile = ParticipantProfile(
            firstName = "A",
            lastName = "B",
            dateOfBirthMillis = System.currentTimeMillis() - 25L * 365L * 24L * 60L * 60L * 1000L,
            gender = ParticipantGender.MALE,
            meetingLatitude = 12.9,
            meetingLongitude = 77.5,
            adultDeclarationConfirmed = true,
            installationId = "LOCAL-1"
        )
        // createVmHarness seeds its transport with a separate ephemeral test identity.
        // Reset the empty test workspace so this test's authenticated peer becomes the
        // deliberate first binding rather than looking like an unexpected key rotation.
        sessionRepo.resetSessionData()
        val (partnerPublicKey, partnerFingerprint) = trustedPartnerSigningIdentity()
        val conn = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:FF", "P", isBonded = true),
            partnerSummary = PartnerProfileSummary(
                installationId = "PARTNER-1",
                displayName = "P",
                calculatedAge = 24,
                genderLabel = "Female",
                latitude = 12.9,
                longitude = 77.5,
                adultDeclared = true,
                signingPublicKeyBase64 = partnerPublicKey,
                signingPublicKeySha256 = partnerFingerprint
            ),
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        sessionRepo.syncParticipantContext(profile, conn)
        sessionRepo.startOrResumeSession(profile, conn)
        val selfie = JointSelfieState(
            phase = JointSelfiePhase.APPROVED_BY_BOTH,
            localDecision = ApprovalDecision.APPROVED,
            partnerDecision = ApprovalDecision.APPROVED,
            detectedFaceCount = 2,
            encryptedFilePath = "/tmp/selfie.enc",
            imageSha256 = "selfie_sha"
        )
        val firstId = sessionRepo.parameters.value.first().id
        sessionRepo.setLocalParameterVote(firstId, ParameterParticipantVote.AGREE, profile, conn, selfie)

        val validVersions = sessionRepo.recordVersions.value
        val validEvents = sessionRepo.timelineEvents.value
        assertTrue(ConsentValidationService.verifyWorkspaceIntegrity(validVersions, validEvents))

        // 1. Tamper parameter vote inside snapshot without updating hash -> caught
        val latest = validVersions.first()
        val tamperedVoteVersion = latest.copy(
            parameterSnapshot = latest.parameterSnapshot.mapIndexed { idx, p ->
                if (idx == 0) p.copy(localVote = ParameterParticipantVote.DO_NOT_AGREE) else p
            }
        )
        assertFalse(ConsentValidationService.verifyRecordChain(listOf(tamperedVoteVersion) + validVersions.drop(1)))

        // 2. Delete a timeline event referenced by version -> caught
        assertFalse(ConsentValidationService.verifyWorkspaceIntegrity(validVersions, validEvents.dropLast(1)))

        // 3. Reorder or delete middle version -> caught
        if (validVersions.size >= 2) {
            assertFalse(ConsentValidationService.verifyRecordChain(listOf(validVersions.first())))
        }
    }

    @Test
    fun lockOnResume_discreetModeAndFullDataWipe() {
        val (vm, _) = createVmHarness()
        vm.dismissLaunchSplash()

        composeRule.setContent {
            ConsentMateTheme {
                ConsentMateAppShell(viewModel = vm)
            }
        }

        vm.setRequireLockOnResume(true)
        vm.setDiscreetMode(true)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            val s = vm.uiState.value
            s.privacySettings.discreetModeEnabled && s.privacySettings.requireLockOnResume
        }
        assertEquals("Participant A (You)", vm.uiState.value.privacyAwareLocalLabel)
        assertEquals("Authenticated Partner", vm.uiState.value.privacyAwarePartnerLabel)

        vm.onAppBackgrounded()
        composeRule.waitUntil(timeoutMillis = 5_000) { vm.uiState.value.isAppLockedOnResume }
        composeRule.onNodeWithTag("lock_on_resume_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("lock_on_resume_unlock_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { !vm.uiState.value.isAppLockedOnResume }
        assertFalse(vm.uiState.value.isAppLockedOnResume)

        vm.wipeAllLocalData()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            !vm.uiState.value.privacySettings.discreetModeEnabled &&
                !vm.uiState.value.legalConsent.isAccepted
        }
        assertFalse(vm.uiState.value.legalConsent.isAccepted)
    }

    @Test
    fun accessibilityAndLocalization_all13LocalesRtlScalesAndHighContrastRenderCleanly() {
        composeRule.setContent {
            AppLanguage.values().forEach { lang ->
                ConsentMateTheme(
                    appLanguage = lang,
                    highContrastEnabled = true,
                    textScalePercent = 200
                ) {
                    Text(
                        text = lang.dropdownLabel,
                        modifier = Modifier.testTag("lang_${lang.name}")
                    )
                }
            }
            ConsentMateTheme(textScalePercent = 50) {
                Text("Min scale", modifier = Modifier.testTag("min_scale_text"))
            }
        }

        AppLanguage.values().forEach { lang ->
            composeRule.onNodeWithTag("lang_${lang.name}").assertIsDisplayed()
        }
        composeRule.onNodeWithTag("min_scale_text").assertIsDisplayed()
        assertTrue(AppLanguage.UR_IN.isRtl)
        assertEquals(13, AppLanguage.values().size)
    }

    @Test
    fun cryptographicVerification_aesGcmNonceUniquenessAndTamperProtection() {
        val encDir = Files.createTempDirectory("crypto_gap_test").toFile()
        val enc = JvmEncryptedStorage(encDir)
        val plainText = "SensitiveParticipantConsentRecord-Payload-42"

        // 1. Two successive encryptions of identical plaintext must yield distinct IVs/nonces
        val f1 = enc.writeEncryptedText("rec1.enc", plainText)
        val f2 = enc.writeEncryptedText("rec2.enc", plainText)
        val b1 = f1.readBytes()
        val b2 = f2.readBytes()
        val iv1Len = b1[0].toInt() and 0xFF
        val iv2Len = b2[0].toInt() and 0xFF
        val iv1 = b1.copyOfRange(1, 1 + iv1Len)
        val iv2 = b2.copyOfRange(1, 1 + iv2Len)
        assertEquals(12, iv1.size)
        assertEquals(12, iv2.size)
        assertFalse(iv1.contentEquals(iv2))

        // 2. Uncorrupted record decrypts cleanly
        assertEquals(plainText, enc.readEncryptedText("rec1.enc"))

        // 3. Corrupting ciphertext / auth tag byte must cause authenticated-decryption failure returning null
        val tamperedBytes = b1.copyOf()
        tamperedBytes[tamperedBytes.size - 1] = (tamperedBytes[tamperedBytes.size - 1].toInt() xor 0x01).toByte()
        f1.writeBytes(tamperedBytes)
        assertNull(enc.readEncryptedText("rec1.enc"))

        // 4. Truncated payload (< 14 bytes) safely returns null
        f1.writeBytes(ByteArray(8) { 0 })
        assertNull(enc.readEncryptedText("rec1.enc"))

        // 5. ECDSA EC P-256 signing and signature verification safeguards
        val kp1 = KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp256r1"))
        }.generateKeyPair()
        val kp2 = KeyPairGenerator.getInstance("EC").apply {
            initialize(ECGenParameterSpec("secp256r1"))
        }.generateKeyPair()

        val payload = "SESSION_123|CANONICAL_DIGEST_ABC_789".toByteArray(Charsets.UTF_8)
        val sig = Signature.getInstance("SHA256withECDSA").apply {
            initSign(kp1.private)
            update(payload)
        }.sign()

        // Valid signature verifies true
        val verifier = Signature.getInstance("SHA256withECDSA").apply {
            initVerify(kp1.public)
            update(payload)
        }
        assertTrue(verifier.verify(sig))

        // Altered payload must fail verification
        val alteredPayload = "SESSION_123|CANONICAL_DIGEST_XYZ_000".toByteArray(Charsets.UTF_8)
        val verifierAlteredPayload = Signature.getInstance("SHA256withECDSA").apply {
            initVerify(kp1.public)
            update(alteredPayload)
        }
        assertFalse(verifierAlteredPayload.verify(sig))

        // Different public key must fail verification
        val verifierWrongKey = Signature.getInstance("SHA256withECDSA").apply {
            initVerify(kp2.public)
            update(payload)
        }
        assertFalse(verifierWrongKey.verify(sig))
    }

    @Test
    fun consentIntegrity_recreationAndWithdrawalGuarantees() = runTest {
        val (partnerPublicKey, partnerFingerprint) = trustedPartnerSigningIdentity()
        val testConn = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:01", "Partner Device", isBonded = true),
            partnerSummary = PartnerProfileSummary(
                installationId = "CM-PARTNER-2",
                displayName = "Alex Partner",
                calculatedAge = 25,
                genderLabel = "Non-binary",
                latitude = 37.77,
                longitude = -122.41,
                adultDeclared = true,
                signingPublicKeyBase64 = partnerPublicKey,
                signingPublicKeySha256 = partnerFingerprint
            ),
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        val testSelfie = JointSelfieState(
            phase = JointSelfiePhase.APPROVED_BY_BOTH,
            sessionId = "SES-TEST-WITHDRAW",
            encryptedFilePath = "s.enc",
            imageSha256 = "SHA_TEST_SELFIE",
            detectedFaceCount = 2,
            localDecision = ApprovalDecision.APPROVED,
            partnerDecision = ApprovalDecision.APPROVED
        )

        // 1. Unresolved & Discuss-First prevent finalisation
        val unresolvedParams = listOf(
            ConsentParameter(
                id = "p-unresolved",
                category = com.example.domain.model.ConsentParameterCategory.AFFECTION_ROMANTIC,
                title = "Holding hands",
                description = "Hand holding",
                localVote = ParameterParticipantVote.DISCUSS_FIRST,
                partnerVote = ParameterParticipantVote.NOT_DECIDED,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        val gateUnresolved = ConsentFinalisationEvaluator.evaluate(
            parameters = unresolvedParams,
            sessionState = com.example.domain.model.ConsentSessionState(status = SessionLifecycleStatus.ACTIVE),
            connectionState = testConn,
            selfieState = testSelfie
        )
        assertFalse(gateUnresolved.isMutuallyFinalised)
        assertTrue(gateUnresolved.outstandingActivities.isNotEmpty())

        // 2. Voting outcomes: Agree + Do Not Agree -> NOT mutually agreed; Agree + Agree -> Mutually agreed
        val agreedParam = ConsentParameter(
            id = "p-agreed",
            category = com.example.domain.model.ConsentParameterCategory.AFFECTION_ROMANTIC,
            title = "Hugging",
            description = "Embrace",
            localVote = ParameterParticipantVote.AGREE,
            partnerVote = ParameterParticipantVote.AGREE,
            updatedAtMillis = System.currentTimeMillis()
        )
        val declinedParam = ConsentParameter(
            id = "p-declined",
            category = com.example.domain.model.ConsentParameterCategory.AFFECTION_ROMANTIC,
            title = "Prolonged kissing",
            description = "Kissing",
            localVote = ParameterParticipantVote.AGREE,
            partnerVote = ParameterParticipantVote.DO_NOT_AGREE,
            updatedAtMillis = System.currentTimeMillis()
        )
        assertEquals(com.example.domain.model.AgreementStatus.AGREED, agreedParam.status)
        assertEquals(com.example.domain.model.AgreementStatus.NOT_MUTUALLY_AGREED, declinedParam.status)

        // 3. Independent withdrawal immediately changes status, creates withdrawal version & preserves history
        val (_, sessionRepo) = createVmHarness()
        val adultProfile = ParticipantProfile(
            firstName = "Sam",
            lastName = "Taylor",
            dateOfBirthMillis = System.currentTimeMillis() - 25L * 365L * 24L * 60L * 60L * 1000L,
            gender = ParticipantGender.FEMALE,
            meetingLatitude = 37.77,
            meetingLongitude = -122.41,
            adultDeclarationConfirmed = true,
            installationId = "CM-LOCAL-SAM"
        )
        sessionRepo.syncParticipantContext(adultProfile, testConn)
        sessionRepo.startOrResumeSession(adultProfile, testConn)
        val initialEventsCount = sessionRepo.timelineEvents.value.size

        sessionRepo.withdrawConsentLocally(
            reason = "Withdrawing consent immediately offline",
            profile = adultProfile,
            connectionState = testConn,
            selfieState = testSelfie
        )
        val stateAfterWithdraw = sessionRepo.sessionState.value
        assertEquals(SessionLifecycleStatus.WITHDRAWN, stateAfterWithdraw.status)
        val latestVersion = sessionRepo.recordVersions.value.first()
        assertTrue(latestVersion.isWithdrawalVersion)
        assertTrue(sessionRepo.timelineEvents.value.size > initialEventsCount)
        assertTrue(ConsentValidationService.verifyRecordChain(sessionRepo.recordVersions.value))
    }

    @Test
    fun bluetoothTransportSecurity_comprehensiveAdversarialRejections() {
        val kpA = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val kpB = BluetoothSessionCipher.generateEphemeralEcKeyPair()
        val kpC = BluetoothSessionCipher.generateEphemeralEcKeyPair()

        val pubA = Base64.getEncoder().encodeToString(kpA.public.encoded)
        val pubB = Base64.getEncoder().encodeToString(kpB.public.encoded)
        val pubC = Base64.getEncoder().encodeToString(kpC.public.encoded)

        val keyAB = BluetoothSessionCipher.deriveSessionAesKey(
            kpA.private, pubB, pubA, "INST-A", "INST-B",
            "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
        )
        val keyCB = BluetoothSessionCipher.deriveSessionAesKey(
            kpC.private, pubB, pubC, "INST-C", "INST-B",
            "cccccccccccccccccccccccccccccccc", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
        )
        assertNotNull(keyAB)
        assertNotNull(keyCB)

        // 1. Rogue session key frame rejected
        val roguePayload = JSONObject().put("type", "PARAM_VOTE").put("vote", "AGREE")
        val rogueEnvelope = BluetoothSessionCipher.encryptFrame(roguePayload, keyCB!!, seq = 1L, msgId = "00000000-0000-4000-8000-000000000002")

        val seen = mutableSetOf<String>()
        val rejectedDecryption = BluetoothSessionCipher.decryptFrame(rogueEnvelope, keyAB!!, lastAcceptedSeq = 0L, seenMsgIds = seen)
        assertNull(rejectedDecryption)

        // 2. Corrupted envelope components
        val validPayload = JSONObject().put("type", "PARAM_VOTE").put("vote", "AGREE")
        val validEnvelope = BluetoothSessionCipher.encryptFrame(validPayload, keyAB, seq = 5L, msgId = "00000000-0000-4000-8000-000000000005")

        // Corrupted IV
        val badIv = JSONObject(validEnvelope.toString()).apply {
            put("iv", Base64.getEncoder().encodeToString(ByteArray(12) { 0 }))
        }
        assertNull(BluetoothSessionCipher.decryptFrame(badIv, keyAB, lastAcceptedSeq = 4L, seenMsgIds = seen))

        // Corrupted envelope format header
        val badEnc = JSONObject(validEnvelope.toString()).apply {
            put("enc", "PLAINTEXT")
        }
        assertNull(BluetoothSessionCipher.decryptFrame(badEnc, keyAB, lastAcceptedSeq = 4L, seenMsgIds = seen))

        // Blank msgId
        val blankMsgId = JSONObject(validEnvelope.toString()).apply {
            put("msgId", " ")
        }
        assertNull(BluetoothSessionCipher.decryptFrame(blankMsgId, keyAB, lastAcceptedSeq = 4L, seenMsgIds = seen))

        // 3. Out-of-order and non-increasing sequence numbers
        val validDecrypted = BluetoothSessionCipher.decryptFrame(validEnvelope, keyAB, lastAcceptedSeq = 4L, seenMsgIds = seen)
        assertNotNull(validDecrypted)
        assertEquals(5L, validDecrypted!!.first)

        // Attempt seq <= 5
        val oldSeqEnvelope = BluetoothSessionCipher.encryptFrame(validPayload, keyAB, seq = 3L, msgId = "00000000-0000-4000-8000-000000000003")
        assertNull(BluetoothSessionCipher.decryptFrame(oldSeqEnvelope, keyAB, lastAcceptedSeq = 5L, seenMsgIds = seen))

        // Duplicate seq = 5
        val dupSeqEnvelope = BluetoothSessionCipher.encryptFrame(validPayload, keyAB, seq = 5L, msgId = "00000000-0000-4000-8000-000000000006")
        assertNull(BluetoothSessionCipher.decryptFrame(dupSeqEnvelope, keyAB, lastAcceptedSeq = 5L, seenMsgIds = seen))

        // Higher sequence succeeds
        val higherSeqEnvelope = BluetoothSessionCipher.encryptFrame(validPayload, keyAB, seq = 6L, msgId = "00000000-0000-4000-8000-000000000007")
        val higherDecrypted = BluetoothSessionCipher.decryptFrame(higherSeqEnvelope, keyAB, lastAcceptedSeq = 5L, seenMsgIds = seen)
        assertNotNull(higherDecrypted)
        assertEquals(6L, higherDecrypted!!.first)
    }

    @Test
    fun selfieTransferSecurity_digestMismatchAndIndependentApprovalBoundaries() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = Files.createTempDirectory("selfie_qa").toFile()
        val enc = JvmEncryptedStorage(tempDir)

        val incomingFrameFlow = MutableStateFlow<IncomingSelfiePayload?>(null)
        val incomingDecisionFlow = MutableStateFlow<IncomingSelfieDecision?>(null)
        val incomingResetFlow = MutableStateFlow<String?>(null)

        val transport = object : BluetoothTransportService {
            override val connectionState = MutableStateFlow(
                run {
                    val (partnerPublicKey, partnerFingerprint) = trustedPartnerSigningIdentity()
                    PartnerConnectionState(
                        phase = ConnectionPhase.AUTHENTICATED,
                        connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:77", "Trusted Partner", isBonded = true),
                        partnerSummary = PartnerProfileSummary(
                            installationId = "SELFIE-PARTNER-1",
                            displayName = "Trusted Partner",
                            calculatedAge = 25,
                            genderLabel = "Unspecified",
                            latitude = 12.9,
                            longitude = 77.5,
                            adultDeclared = true,
                            signingPublicKeyBase64 = partnerPublicKey,
                            signingPublicKeySha256 = partnerFingerprint
                        ),
                        localSasConfirmed = true,
                        remoteSasConfirmed = true,
                        sessionLockedToTwoParticipants = true
                    )
                }
            )
            override val incomingSelfieFrame = incomingFrameFlow
            override val incomingSelfieDecision = incomingDecisionFlow
            override val incomingSelfieReset = incomingResetFlow
            override val incomingParameterSyncEvents = MutableStateFlow<IncomingParameterSyncEvent?>(null)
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
                confirmed: Boolean, versionNumber: Int, canonicalDigest: String,
                signatureBase64: String?, signerPublicKeyBase64: String?, signerKeySha256: String?
            ) = true
            override fun sendConsentWithdrawal(reason: String) = true
            override fun sendVersionSyncSnapshot(
                sessionId: String, versionNumber: Int, status: SessionLifecycleStatus,
                withdrawalReason: String?, canonicalDigest: String, parameters: List<ConsentParameter>
            ) = true
            override fun reconnectLockedPartner(localProfile: ParticipantProfile) {}
            override fun closePartnerSession() {}
            override fun simulateDeveloperAuthenticatedSession() {}
            override fun simulateDeveloperBluetoothDrop() {}
        }

        val testScope = TestScope(UnconfinedTestDispatcher())
        val selfieRepo = LocalSelfieConfirmationRepository(
            faceDetectionService = object : FaceDetectionService {
                override suspend fun detectFaces(bitmap: Bitmap): Result<FaceDetectionResult> =
                    Result.success(FaceDetectionResult(faceCount = 2))
            },
            encryptedStorage = enc,
            bluetoothTransport = transport,
            activeSessionIdProvider = { "SESSION-123" },
            scope = testScope
        )

        // 1. Transferred selfie with mismatched SHA-256 is rejected
        val fakeJpeg = ByteArray(64) { (it * 3).toByte() }
        incomingFrameFlow.value = IncomingSelfiePayload(
            sessionId = "SESSION-123",
            jpegBytes = fakeJpeg,
            sha256 = "0000000000000000000000000000000000000000000000000000000000000000",
            senderFaceCount = 2,
            receivedAtMillis = System.currentTimeMillis()
        )
        val stateAfterMismatch = selfieRepo.selfieState.value
        assertEquals(JointSelfiePhase.FACE_CHECK_FAILED, stateAfterMismatch.phase)
        assertTrue(stateAfterMismatch.statusMessage.contains("integrity check"))

        // 2. Transferred selfie with matching SHA-256 enters PENDING_DUAL_APPROVAL
        val messageDigest = java.security.MessageDigest.getInstance("SHA-256")
        val sampleBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        val sampleBaos = java.io.ByteArrayOutputStream()
        sampleBitmap.compress(Bitmap.CompressFormat.JPEG, 90, sampleBaos)
        val sampleJpeg = sampleBaos.toByteArray()
        val sampleSha256 = messageDigest.digest(sampleJpeg).joinToString("") { "%02x".format(it) }

        incomingFrameFlow.value = IncomingSelfiePayload(
            sessionId = "SESSION-123",
            jpegBytes = sampleJpeg,
            sha256 = sampleSha256,
            senderFaceCount = 2,
            receivedAtMillis = System.currentTimeMillis()
        )
        val stateAfterValid = selfieRepo.selfieState.value
        assertEquals(JointSelfiePhase.PENDING_DUAL_APPROVAL, stateAfterValid.phase)
        assertEquals(sampleSha256, stateAfterValid.imageSha256)
        assertEquals(ApprovalDecision.PENDING, stateAfterValid.localDecision)
        assertEquals(ApprovalDecision.PENDING, stateAfterValid.partnerDecision)
        assertFalse(stateAfterValid.isAccessUnlocked)

        // 3. Partner approval for WRONG imageSha256 is ignored
        incomingDecisionFlow.value = IncomingSelfieDecision(
            sessionId = "SESSION-123",
            imageSha256 = "DIFFERENT_HASH",
            approved = true,
            decidedAtMillis = System.currentTimeMillis()
        )
        assertEquals(ApprovalDecision.PENDING, selfieRepo.selfieState.value.partnerDecision)

        // 4. Partner rejection on matching imageSha256 sets partner decision to REJECTED
        incomingDecisionFlow.value = IncomingSelfieDecision(
            sessionId = "SESSION-123",
            imageSha256 = sampleSha256,
            approved = false,
            decidedAtMillis = System.currentTimeMillis()
        )
        assertEquals(ApprovalDecision.REJECTED, selfieRepo.selfieState.value.partnerDecision)
        assertFalse(selfieRepo.selfieState.value.isAccessUnlocked)

        // 5. Reset clears current selfie
        incomingResetFlow.value = "SESSION-123"
        assertEquals(JointSelfiePhase.CAMERA_READY, selfieRepo.selfieState.value.phase)
        assertNull(selfieRepo.selfieState.value.imageSha256)
    }
}
