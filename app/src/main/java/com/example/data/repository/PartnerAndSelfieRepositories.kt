package com.example.data.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.data.local.LocalEncryptedStorageManager
import com.example.data.service.MAX_BLUETOOTH_SELFIE_IMAGE_BYTES
import com.example.data.service.isValidBluetoothSelfiePayload
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.JointSelfiePhase
import com.example.domain.model.JointSelfieState
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.repository.BluetoothTransportService
import com.example.domain.repository.FaceDetectionService
import com.example.domain.repository.PartnerConnectionRepository
import com.example.domain.repository.SelfieConfirmationRepository
import com.example.ui.developer.DeveloperModeConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicLong

internal const val MAX_SELFIE_DECODE_PIXELS = 24_000_000L

internal fun isSafeSelfieImageDimensions(width: Int, height: Int): Boolean =
    width > 0 && height > 0 && width.toLong() * height.toLong() <= MAX_SELFIE_DECODE_PIXELS

class AndroidBluetoothPartnerRepository(
    private val transportService: BluetoothTransportService
) : PartnerConnectionRepository {

    override val connectionState: StateFlow<PartnerConnectionState> = transportService.connectionState

    override fun refreshDevices() = transportService.refreshAdapterAndBondedDevices()
    override fun startDiscovery() = transportService.startDiscovery()
    override fun stopDiscovery() = transportService.stopDiscovery()
    override fun startHostListening(localProfile: ParticipantProfile) =
        transportService.startListeningAsHost(localProfile)
    override fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile) =
        transportService.connectToPeer(peer, localProfile)
    override fun confirmSasMatch() = transportService.confirmSasMatch()
    override fun reconnectLockedPartner(localProfile: ParticipantProfile) =
        transportService.reconnectLockedPartner(localProfile)
    override fun disconnectSession() = transportService.closePartnerSession()
    override fun simulateDeveloperAuthenticatedSession() = transportService.simulateDeveloperAuthenticatedSession()
    override fun simulateDeveloperBluetoothDrop() = transportService.simulateDeveloperBluetoothDrop()
}

class LocalSelfieConfirmationRepository(
    private val faceDetectionService: FaceDetectionService,
    private val encryptedStorage: LocalEncryptedStorageManager,
    private val bluetoothTransport: BluetoothTransportService,
    private val activeSessionIdProvider: (() -> String)? = null,
    private val partnerIdentityValidator: ((String?, String?, String?) -> Boolean)? = null,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : SelfieConfirmationRepository {

    private fun expectedActiveSessionId(): String =
        activeSessionIdProvider?.invoke()?.orEmpty()
            ?: _selfieState.value.sessionId

    private fun isTrustedEventIdentity(id: String?, key: String?, fingerprint: String?): Boolean =
        partnerIdentityValidator?.invoke(id, key, fingerprint) ?: true

    private fun canSendToCurrentPartner(): Boolean {
        val connection = bluetoothTransport.connectionState.value
        if (!connection.isAuthenticated) return false
        val summary = connection.partnerSummary ?: return false
        return isTrustedEventIdentity(
            summary.installationId,
            summary.signingPublicKeyBase64,
            summary.signingPublicKeySha256
        )
    }

    private val captureGeneration = AtomicLong(0L)
    // Serializes local and inbound decision/reset transitions so two near-simultaneous
    // approvals, rejections, or retakes cannot both commit against the same stale state.
    private val stateLock = Any()
    @Volatile
    private var sandboxActive: Boolean = false
    private var productionSelfieState: JointSelfieState? = null
    private val _selfieState = MutableStateFlow(JointSelfieState())
    override val selfieState: StateFlow<JointSelfieState> = _selfieState.asStateFlow()

    init {
        // Handle incoming original selfie transferred from the connected partner phone
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            bluetoothTransport.incomingSelfieFrameStream.collect { envelope ->
                val payload = envelope.payload
                val eventPartnerId = envelope.authenticatedPartnerInstallationId
                val eventPartnerKey = envelope.authenticatedPartnerSigningPublicKeyBase64
                val eventPartnerFingerprint = envelope.authenticatedPartnerSigningKeyFingerprint
                if (!isTrustedEventIdentity(eventPartnerId, eventPartnerKey, eventPartnerFingerprint)) return@collect
                val expectedSessionId = expectedActiveSessionId()
                if (expectedSessionId.isBlank() || payload.sessionId != expectedSessionId) return@collect
                val payloadWithinBounds = payload.jpegBytes.size >= 5 &&
                    payload.jpegBytes.size <= MAX_BLUETOOTH_SELFIE_IMAGE_BYTES
                val payloadIntegrityValid = payloadWithinBounds &&
                    isValidBluetoothSelfiePayload(
                        payload.jpegBytes,
                        payload.sha256,
                        payload.senderFaceCount
                    )
                val actualSha = if (payloadWithinBounds) sha256Hex(payload.jpegBytes) else ""
                if (!payloadIntegrityValid ||
                    !actualSha.equals(payload.sha256, ignoreCase = true)
                ) {
                    // Reject malformed or digest-mismatched input without replacing an
                    // already validated image. When no valid image is present, expose
                    // the failure locally instead of silently leaving the UI unchanged.
                    synchronized(stateLock) {
                        if (_selfieState.value.imageSha256.isNullOrBlank()) {
                            _selfieState.value = JointSelfieState(
                                phase = JointSelfiePhase.FACE_CHECK_FAILED,
                                sessionId = payload.sessionId,
                                detectedFaceCount = payload.senderFaceCount,
                                statusMessage = "Received selfie failed its image integrity check or face-count validation. No image was accepted."
                            )
                        }
                    }
                    return@collect
                }

                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(payload.jpegBytes, 0, payload.jpegBytes.size, bounds)
                if (!isSafeSelfieImageDimensions(bounds.outWidth, bounds.outHeight)) {
                    _selfieState.update {
                        it.copy(
                            phase = JointSelfiePhase.FACE_CHECK_FAILED,
                            statusMessage = "Received selfie dimensions are invalid or exceed the safe on-device processing limit."
                        )
                    }
                    return@collect
                }
                val bitmap = BitmapFactory.decodeByteArray(payload.jpegBytes, 0, payload.jpegBytes.size)
                if (bitmap == null) {
                    _selfieState.update {
                        it.copy(
                            phase = JointSelfiePhase.FACE_CHECK_FAILED,
                            statusMessage = "Received selfie image could not be decoded."
                        )
                    }
                    return@collect
                }

                val eventGeneration = captureGeneration.incrementAndGet()
                deleteCurrentEncryptedSelfie()
                _selfieState.value = JointSelfieState(
                    phase = JointSelfiePhase.PROCESSING_CAPTURE,
                    sessionId = payload.sessionId,
                    statusMessage = "Validating partner selfie on this device..."
                )

                val detectionResult = try {
                    faceDetectionService.detectFaces(bitmap)
                } catch (error: Exception) {
                    Result.failure(error)
                } finally {
                    bitmap.recycle()
                }
                val detection = detectionResult.getOrNull()
                val faceCount = detection?.faceCount ?: 0
                if (!isCurrentCapture(eventGeneration, payload.sessionId) ||
                    !isTrustedEventIdentity(eventPartnerId, eventPartnerKey, eventPartnerFingerprint)
                ) return@collect
                if (faceCount != 2) {
                    _selfieState.update {
                        it.copy(
                            phase = JointSelfiePhase.FACE_CHECK_FAILED,
                            detectedFaceCount = faceCount,
                            faceBoxes = detection?.boundingBoxes.orEmpty(),
                            statusMessage = "Partner sent a selfie, but on-device detection found $faceCount face(s). Exactly two participants must be visible."
                        )
                    }
                    return@collect
                }

                val fileName = selfieFileName(payload.sessionId, eventGeneration)
                val encryptedFile = encryptedStorage.writeEncryptedBytes(fileName, payload.jpegBytes)
                if (!isCurrentCapture(eventGeneration, payload.sessionId) ||
                    !isTrustedEventIdentity(eventPartnerId, eventPartnerKey, eventPartnerFingerprint)
                ) {
                    runCatching { encryptedStorage.deleteFile(encryptedFile.name) }
                    return@collect
                }
                _selfieState.value = JointSelfieState(
                    phase = JointSelfiePhase.PENDING_DUAL_APPROVAL,
                    sessionId = payload.sessionId,
                    encryptedFilePath = encryptedFile.name,
                    imageSha256 = actualSha,
                    capturedByLocalDevice = false,
                    detectedFaceCount = faceCount,
                    faceBoxes = detection?.boundingBoxes.orEmpty(),
                    localDecision = ApprovalDecision.PENDING,
                    partnerDecision = ApprovalDecision.PENDING,
                    capturedAtMillis = payload.receivedAtMillis,
                    statusMessage = "Partner captured joint selfie ($faceCount faces detected). Both participants must independently approve this exact image.",
                    transferStatusMessage = "Original image received and encrypted locally (SHA-256: ${actualSha.take(12).uppercase()})."
                )
            }
        }

        // Handle independent approval or rejection from the partner's phone, strictly bound to exact imageSha256
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            bluetoothTransport.incomingSelfieDecisionStream.collect { envelope ->
                val decision = envelope.decision
                if (!isTrustedEventIdentity(
                    envelope.authenticatedPartnerInstallationId,
                    envelope.authenticatedPartnerSigningPublicKeyBase64,
                    envelope.authenticatedPartnerSigningKeyFingerprint
                )) return@collect
                synchronized(stateLock) {
                    val expectedSessionId = expectedActiveSessionId()
                    if (expectedSessionId.isBlank() || decision.sessionId != expectedSessionId) return@synchronized
                    val current = _selfieState.value
                    val sameSession = current.sessionId == decision.sessionId
                    val sameExactImage = !current.imageSha256.isNullOrBlank() &&
                        current.imageSha256.equals(decision.imageSha256, ignoreCase = true)
                    val reviewablePhase = current.phase == JointSelfiePhase.PENDING_DUAL_APPROVAL ||
                        current.phase == JointSelfiePhase.APPROVED_BY_BOTH
                    if (!sameSession || !sameExactImage || !reviewablePhase) return@synchronized

                    val partnerChoice = if (decision.approved) {
                        ApprovalDecision.APPROVED
                    } else {
                        ApprovalDecision.REJECTED
                    }
                    applyDecisionUpdate(local = current.localDecision, partner = partnerChoice)
                }
            }
        }

        // Clear any stale approvals if partner initiates a retake
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            bluetoothTransport.incomingSelfieResetStream.collect { envelope ->
                val resetSessionId = envelope.sessionId
                if (!isTrustedEventIdentity(
                    envelope.authenticatedPartnerInstallationId,
                    envelope.authenticatedPartnerSigningPublicKeyBase64,
                    envelope.authenticatedPartnerSigningKeyFingerprint
                )) return@collect
                synchronized(stateLock) {
                    val expectedSessionId = expectedActiveSessionId()
                    if (expectedSessionId.isBlank() || resetSessionId != expectedSessionId) return@synchronized
                    val current = _selfieState.value
                    if (current.sessionId == resetSessionId) {
                        captureGeneration.incrementAndGet()
                        deleteCurrentEncryptedSelfie()
                        _selfieState.value = JointSelfieState(
                            phase = JointSelfiePhase.CAMERA_READY,
                            sessionId = resetSessionId,
                            statusMessage = "Partner cleared prior selfie for a fresh capture. Capture a new joint selfie."
                        )
                    }
                }
            }
        }
    }

    override suspend fun processCapturedSelfie(
        sessionId: String,
        bitmap: Bitmap,
        jpegBytes: ByteArray
    ) {
        if (activeSessionIdProvider != null && sessionId != expectedActiveSessionId()) return
        val eventGeneration = captureGeneration.incrementAndGet()
        deleteCurrentEncryptedSelfie()
        _selfieState.value = JointSelfieState(
            phase = JointSelfiePhase.PROCESSING_CAPTURE,
            sessionId = sessionId,
            statusMessage = "Validating captured selfie on this device..."
        )
        if (jpegBytes.size < 5 || jpegBytes.size > MAX_BLUETOOTH_SELFIE_IMAGE_BYTES) {
            _selfieState.update {
                it.copy(
                    phase = JointSelfiePhase.FACE_CHECK_FAILED,
                    sessionId = sessionId,
                    statusMessage = "Captured image is empty or exceeds the 8 MiB transfer limit. Please retake the selfie."
                )
            }
            return
        }
        val detectionResult = try {
            faceDetectionService.detectFaces(bitmap)
        } catch (error: Exception) {
            Result.failure(error)
        }
        if (!isCurrentCapture(eventGeneration, sessionId)) return
        if (detectionResult.isFailure) {
            _selfieState.update {
                it.copy(
                    phase = JointSelfiePhase.FACE_CHECK_FAILED,
                    statusMessage = "On-device face detection failed. Please retake in clear lighting."
                )
            }
            return
        }

        val faces = detectionResult.getOrThrow()
        // Face detection suspends; do not let a capture from an old session overwrite the current one.
        if (!isCurrentCapture(eventGeneration, sessionId)) return
        if (faces.faceCount != 2) {
            _selfieState.update {
                it.copy(
                    phase = JointSelfiePhase.FACE_CHECK_FAILED,
                    detectedFaceCount = faces.faceCount,
                    faceBoxes = faces.boundingBoxes,
                    statusMessage = "Detected ${faces.faceCount} face(s). Exactly two participants' faces must be clearly detected before continuing."
                )
            }
            return
        }

        val sha256 = sha256Hex(jpegBytes)
        if (!isValidBluetoothSelfiePayload(jpegBytes, sha256, faces.faceCount)) {
            _selfieState.update {
                it.copy(
                    phase = JointSelfiePhase.FACE_CHECK_FAILED,
                    statusMessage = "Captured image is not a valid, integrity-checked JPEG. Please retake the selfie."
                )
            }
            return
        }
        val fileName = selfieFileName(sessionId, eventGeneration)
        val encryptedFile = withContext(Dispatchers.IO) {
            encryptedStorage.writeEncryptedBytes(fileName, jpegBytes)
        }
        if (!isCurrentCapture(eventGeneration, sessionId)) {
            runCatching { encryptedStorage.deleteFile(encryptedFile.name) }
            return
        }

        val transferred = canSendToCurrentPartner() && bluetoothTransport.sendSelfieImage(
            sessionId = sessionId,
            jpegBytes = jpegBytes,
            sha256 = sha256,
            faceCount = faces.faceCount
        )
        if (!isCurrentCapture(eventGeneration, sessionId)) {
            runCatching { encryptedStorage.deleteFile(encryptedFile.name) }
            return
        }

        _selfieState.value = JointSelfieState(
            phase = JointSelfiePhase.PENDING_DUAL_APPROVAL,
            sessionId = sessionId,
            encryptedFilePath = encryptedFile.name,
            imageSha256 = sha256,
            capturedByLocalDevice = true,
            detectedFaceCount = faces.faceCount,
            faceBoxes = faces.boundingBoxes,
            localDecision = ApprovalDecision.PENDING,
            partnerDecision = ApprovalDecision.PENDING,
            capturedAtMillis = System.currentTimeMillis(),
            statusMessage = "${faces.faceCount} faces detected. Review this image and confirm independently on both phones.",
            transferStatusMessage = if (transferred) {
                "Original image transferred to partner phone via Bluetooth (SHA-256: ${sha256.take(12).uppercase()})."
            } else {
                "Encrypted locally; active Bluetooth connection is required before partner can approve this image."
            }
        )
    }

    override suspend fun loadDecryptedSelfieBitmap(): Bitmap? = withContext(Dispatchers.IO) {
        val current = _selfieState.value
        if (current.sessionId.isBlank() ||
            (activeSessionIdProvider != null && current.sessionId != expectedActiveSessionId())
        ) return@withContext null
        val fileName = current.encryptedFilePath ?: return@withContext null
        val bytes = runCatching { encryptedStorage.readEncryptedBytes(fileName) }.getOrNull()
            ?: return@withContext null
        // Re-check after disk I/O so a session switch cannot return an old session's image.
        if (_selfieState.value.sessionId != current.sessionId ||
            (activeSessionIdProvider != null && current.sessionId != expectedActiveSessionId())
        ) return@withContext null
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    override fun approveLocalSelfie() = synchronized(stateLock) {
        val current = _selfieState.value
        val sha = current.imageSha256 ?: return@synchronized
        if (current.phase != JointSelfiePhase.PENDING_DUAL_APPROVAL ||
            (activeSessionIdProvider != null && current.sessionId != expectedActiveSessionId())
        ) return@synchronized
        // Do not record a transmitted partner-facing approval unless the authenticated
        // transport confirms that the exact image decision was actually sent.
        if (!canSendToCurrentPartner() ||
            !bluetoothTransport.sendSelfieDecision(current.sessionId, sha, approved = true)
        ) {
            _selfieState.update {
                if (it.sessionId == current.sessionId && it.imageSha256.equals(sha, ignoreCase = true)) {
                    it.copy(transferStatusMessage = "Approval was not sent to the partner phone. Reconnect and retry; this device has not recorded approval.")
                } else it
            }
            return@synchronized
        }
        applyDecisionUpdate(local = ApprovalDecision.APPROVED, partner = current.partnerDecision)
    }

    override fun rejectLocalSelfie() = synchronized(stateLock) {
        val current = _selfieState.value
        val sha = current.imageSha256
        if ((activeSessionIdProvider != null && current.sessionId != expectedActiveSessionId()) ||
            (current.phase != JointSelfiePhase.PENDING_DUAL_APPROVAL &&
                current.phase != JointSelfiePhase.APPROVED_BY_BOTH)
        ) return@synchronized
        val rejectionSent = !sha.isNullOrBlank() && canSendToCurrentPartner() &&
            bluetoothTransport.sendSelfieDecision(current.sessionId, sha, approved = false)
        applyDecisionUpdate(local = ApprovalDecision.REJECTED, partner = current.partnerDecision)
        if (!rejectionSent) {
            _selfieState.update {
                it.copy(transferStatusMessage = "This device rejected and cleared the selfie locally, but the rejection could not be delivered to the partner phone. Reconnect and reconcile before relying on the partner's displayed state.")
            }
        }
    }

    override fun resetForNewCapture(sessionId: String) = synchronized(stateLock) {
        if (activeSessionIdProvider != null && sessionId != expectedActiveSessionId()) return@synchronized
        captureGeneration.incrementAndGet()
        deleteCurrentEncryptedSelfie()
        val resetSent = canSendToCurrentPartner() && bluetoothTransport.sendSelfieReset(sessionId)
        _selfieState.value = JointSelfieState(
            phase = JointSelfiePhase.CAMERA_READY,
            sessionId = sessionId,
            statusMessage = "Position both participants clearly inside the live camera frame.",
            transferStatusMessage = if (resetSent) {
                "Partner phone was notified that the previous selfie was cleared."
            } else {
                "Previous selfie cleared on this device. Partner notification was not delivered; reconnect before continuing."
            }
        )
    }

    override fun clearSessionSelfie() = synchronized(stateLock) {
        captureGeneration.incrementAndGet()
        deleteCurrentEncryptedSelfie()
        _selfieState.value = JointSelfieState()
    }

    override fun setSandboxMode(enabled: Boolean) = synchronized(stateLock) {
        if (sandboxActive == enabled) return@synchronized
        captureGeneration.incrementAndGet()
        if (enabled) {
            // Preserve the genuine selfie state and its encrypted file. Developer
            // simulation gets a separate in-memory state and cannot delete the real file.
            productionSelfieState = _selfieState.value
            sandboxActive = true
            _selfieState.value = JointSelfieState()
        } else {
            // Delete only the currently displayed synthetic selfie, then restore the
            // genuine state and its still-encrypted file.
            deleteCurrentEncryptedSelfie()
            sandboxActive = false
            _selfieState.value = productionSelfieState ?: JointSelfieState()
            productionSelfieState = null
        }
    }

    override fun simulateDeveloperApprovedSelfie() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        _selfieState.value = JointSelfieState(
            phase = JointSelfiePhase.APPROVED_BY_BOTH,
            sessionId = "SES-DEV-TEST-101",
            encryptedFilePath = "selfie_dev_test.enc",
            imageSha256 = "dev_test_image_sha256_abcdef0123456789",
            capturedByLocalDevice = true,
            detectedFaceCount = 2,
            localDecision = ApprovalDecision.APPROVED,
            partnerDecision = ApprovalDecision.APPROVED,
            capturedAtMillis = System.currentTimeMillis(),
            statusMessage = "Developer Mode: Joint selfie approved by both participants (2 faces detected)."
        )
    }

    override fun simulateDeveloperRejectedSelfie() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        _selfieState.value = JointSelfieState(
            phase = JointSelfiePhase.REJECTED,
            sessionId = "SES-DEV-TEST-101",
            statusMessage = "Developer Mode: Joint selfie rejected. Approvals invalidated."
        )
    }

    private fun applyDecisionUpdate(local: ApprovalDecision, partner: ApprovalDecision) {
        when {
            local == ApprovalDecision.REJECTED || partner == ApprovalDecision.REJECTED -> {
                captureGeneration.incrementAndGet()
                deleteCurrentEncryptedSelfie()
                _selfieState.update {
                    it.copy(
                        phase = JointSelfiePhase.REJECTED,
                        encryptedFilePath = null,
                        imageSha256 = null,
                        localDecision = ApprovalDecision.REJECTED.takeIf { local == ApprovalDecision.REJECTED } ?: ApprovalDecision.PENDING,
                        partnerDecision = ApprovalDecision.REJECTED.takeIf { partner == ApprovalDecision.REJECTED } ?: ApprovalDecision.PENDING,
                        statusMessage = if (local == ApprovalDecision.REJECTED) {
                            "You rejected this joint selfie. Approvals have been invalidated. Capture a new selfie or close the session."
                        } else {
                            "Your partner rejected this joint selfie. Approvals have been invalidated. Capture a new selfie or close the session."
                        }
                    )
                }
            }
            local == ApprovalDecision.APPROVED && partner == ApprovalDecision.APPROVED -> {
                _selfieState.update {
                    it.copy(
                        phase = JointSelfiePhase.APPROVED_BY_BOTH,
                        localDecision = local,
                        partnerDecision = partner,
                        statusMessage = "Both participants independently approved the exact same joint selfie."
                    )
                }
            }
            else -> {
                _selfieState.update {
                    it.copy(
                        phase = JointSelfiePhase.PENDING_DUAL_APPROVAL,
                        localDecision = local,
                        partnerDecision = partner,
                        statusMessage = if (local == ApprovalDecision.APPROVED) {
                            "Approved on this phone. Waiting for partner's independent approval..."
                        } else {
                            "Partner approved. Review the image and make your independent decision."
                        }
                    )
                }
            }
        }
    }

    private fun deleteCurrentEncryptedSelfie() {
        _selfieState.value.encryptedFilePath?.let { path ->
            runCatching { encryptedStorage.deleteFile(path) }
        }
    }

    private fun isCurrentCapture(generation: Long, sessionId: String): Boolean =
        captureGeneration.get() == generation &&
            (activeSessionIdProvider == null || sessionId == expectedActiveSessionId())

    // Never interpolate an untrusted peer-supplied session ID into a filesystem path.
    // A per-capture generation also prevents concurrent retakes from overwriting each other.
    private fun selfieFileName(sessionId: String, generation: Long): String {
        val sessionToken = sha256Hex(sessionId.toByteArray(Charsets.UTF_8)).take(24)
        return "selfie_${sessionToken}_$generation.enc"
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
}
