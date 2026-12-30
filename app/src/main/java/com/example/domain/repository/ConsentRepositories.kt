package com.example.domain.repository

import android.graphics.Bitmap
import com.example.domain.model.ActivityCondition
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeId
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentReport
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.DeveloperCatalogueScenario
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.DeviceReadinessItem
import com.example.domain.model.DeviceSignatureResult
import com.example.domain.model.FaceDetectionResult
import com.example.domain.model.JointSelfieState
import com.example.domain.model.LauncherAppearancePreset
import com.example.domain.model.LegalConsentState
import com.example.domain.model.LocalStorageInventory
import com.example.domain.model.LocationCaptureResult
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PrivacySettings
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionRecordVersion
import com.example.domain.model.ThemeMode
import com.example.domain.model.TimeIntegritySnapshot
import com.example.domain.model.TimelineEvent
import com.example.domain.model.TimelineEventType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import java.io.File

interface ProfileRepository {
    val profile: Flow<ParticipantProfile>
    val legalConsent: Flow<LegalConsentState>
    suspend fun saveProfile(profile: ParticipantProfile)
    suspend fun saveLegalConsent(
        acknowledgedRecordTool: Boolean,
        acknowledgedRevocableConsent: Boolean,
        acknowledgedUnverifiedIdentity: Boolean
    )
    suspend fun clearProfileAndLegal()
    suspend fun setSandboxMode(enabled: Boolean) {}
}

interface SettingsRepository {
    val settings: Flow<PrivacySettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setAppTheme(theme: AppThemeId)
    suspend fun setAppLanguage(language: AppLanguage)
    suspend fun setTextScalePercent(percent: Int?)
    suspend fun setHighContrastEnabled(enabled: Boolean)
    suspend fun setReducedMotionEnabled(enabled: Boolean)
    suspend fun setAlwaysShowStatusLabels(enabled: Boolean)
    suspend fun setEnhancedFocusOutlines(enabled: Boolean)
    suspend fun setScreenCaptureProtectionEnabled(enabled: Boolean)
    suspend fun resetAccessibilityPreferences()
    suspend fun setDiscreetMode(enabled: Boolean)
    suspend fun setRequireLockOnResume(enabled: Boolean)
    suspend fun setLocalRetentionDays(days: Int)
    suspend fun setLauncherPreset(preset: LauncherAppearancePreset)
    suspend fun resetDefaults()
}

interface DeviceReadinessRepository {
    fun evaluateReadiness(): List<DeviceReadinessItem>
    fun areEssentialPermissionsGranted(): Boolean
}

interface DeviceLocationService {
    suspend fun fetchCurrentLocation(): Result<LocationCaptureResult>
}

interface FaceDetectionService {
    suspend fun detectFaces(bitmap: Bitmap): Result<FaceDetectionResult>
}

interface TimeAndIntegrityService {
    fun captureSnapshot(
        profile: ParticipantProfile,
        bluetoothInterruptionCount: Int,
        clockSkewMillis: Long?
    ): TimeIntegritySnapshot
}

interface CryptographicSigningService {
    fun inspectDeviceSigningKey(): DeviceKeyMetadata
    fun generateDeviceSigningKeyIfNeeded(): DeviceKeyMetadata
    fun signConfirmationPayload(payload: ByteArray): DeviceSignatureResult?
    fun verifyConfirmationSignature(
        payload: ByteArray,
        signatureBase64: String,
        publicKeyBase64: String
    ): Boolean
    fun getPublisherAttestationInfo(): PublisherAttestationInfo
    fun verifyRecordChain(versions: List<SessionRecordVersion>): Boolean
}

interface ReportDocumentExporter {
    fun exportReport(
        format: ReportFormat,
        report: ConsentReport,
        version: SessionRecordVersion,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState,
        deviceKeyMetadata: DeviceKeyMetadata,
        publisherInfo: PublisherAttestationInfo,
        languageCode: String = "en-IN"
    ): Result<File>

    fun getExportedFile(fileName: String): File?
    fun deleteExportedFile(fileName: String)
    fun wipeAllExportedFiles()
    fun inspectExportStorage(): Pair<Int, Long>
    fun setSandboxMode(enabled: Boolean) {}
}

interface BluetoothTransportService {
    val connectionState: StateFlow<PartnerConnectionState>
    val incomingSelfieFrame: StateFlow<IncomingSelfiePayload?>
    val incomingSelfieDecision: StateFlow<IncomingSelfieDecision?>
    val incomingSelfieReset: StateFlow<String?>
    // Event streams preserve every accepted protocol event; StateFlow remains for legacy observers.
    val incomingSelfieFrameStream: Flow<IncomingSelfieFrameEnvelope>
        get() = incomingSelfieFrame.filterNotNull().map {
            IncomingSelfieFrameEnvelope(it, null, null, null)
        }
    val incomingSelfieDecisionStream: Flow<IncomingSelfieDecisionEnvelope>
        get() = incomingSelfieDecision.filterNotNull().map {
            IncomingSelfieDecisionEnvelope(it, null, null, null)
        }
    val incomingSelfieResetStream: Flow<IncomingSelfieResetEnvelope>
        get() = incomingSelfieReset.filterNotNull().map {
            IncomingSelfieResetEnvelope(it, null, null, null)
        }
    val incomingParameterSyncEvents: StateFlow<IncomingParameterSyncEvent?>
    val incomingParameterSyncStream: Flow<IncomingParameterSyncEnvelope>
        get() = incomingParameterSyncEvents.filterNotNull().map { IncomingParameterSyncEnvelope(it) }
    val thirdPartyRejectionEvents: StateFlow<String?>

    fun refreshAdapterAndBondedDevices()
    fun startDiscovery()
    fun stopDiscovery()
    fun startListeningAsHost(localProfile: ParticipantProfile)
    fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile)
    fun confirmSasMatch()
    fun sendSelfieImage(sessionId: String, jpegBytes: ByteArray, sha256: String, faceCount: Int): Boolean
    fun sendSelfieDecision(sessionId: String, imageSha256: String, approved: Boolean): Boolean
    fun sendSelfieReset(sessionId: String): Boolean
    fun sendParameterVote(parameterId: String, vote: ParameterParticipantVote, note: String): Boolean = false
    // Session-scoped methods must never fall back to legacy unscoped transports.
    // An implementation that has not adopted session binding fails closed.
    fun sendParameterVote(sessionId: String, parameterId: String, vote: ParameterParticipantVote, note: String): Boolean = false
    fun sendCustomParameterAdded(parameter: ConsentParameter): Boolean = false
    fun sendCustomParameterAdded(sessionId: String, parameter: ConsentParameter): Boolean = false
    fun sendActivityConditionAdded(parameterId: String, condition: ActivityCondition): Boolean = false
    fun sendActivityConditionAdded(sessionId: String, parameterId: String, condition: ActivityCondition): Boolean = false
    fun sendActivityConditionAck(parameterId: String, conditionId: String, ack: ConditionAckStatus): Boolean = false
    fun sendActivityConditionAck(sessionId: String, parameterId: String, conditionId: String, ack: ConditionAckStatus): Boolean = false
    fun sendParameterFinalConfirmation(
        confirmed: Boolean,
        versionNumber: Int,
        canonicalDigest: String,
        signatureBase64: String?,
        signerPublicKeyBase64: String?,
        signerKeySha256: String?
    ): Boolean = false
    fun sendParameterFinalConfirmation(
        sessionId: String,
        confirmed: Boolean,
        versionNumber: Int,
        canonicalDigest: String,
        signatureBase64: String?,
        signerPublicKeyBase64: String?,
        signerKeySha256: String?
    ): Boolean = false
    fun sendConsentWithdrawal(reason: String): Boolean = false
    fun sendConsentWithdrawal(sessionId: String, reason: String): Boolean = false
    fun sendVersionSyncSnapshot(
        sessionId: String,
        versionNumber: Int,
        status: SessionLifecycleStatus,
        withdrawalReason: String?,
        canonicalDigest: String,
        parameters: List<ConsentParameter>
    ): Boolean
    fun reconnectLockedPartner(localProfile: ParticipantProfile)
    fun closePartnerSession()
    fun simulateDeveloperAuthenticatedSession()
    fun simulateDeveloperBluetoothDrop()
}

data class IncomingSelfiePayload(
    val sessionId: String,
    val jpegBytes: ByteArray,
    val sha256: String,
    val senderFaceCount: Int,
    val receivedAtMillis: Long
)

data class IncomingSelfieDecision(
    val sessionId: String,
    val imageSha256: String,
    val approved: Boolean,
    val decidedAtMillis: Long
)

data class IncomingSelfieFrameEnvelope(
    val payload: IncomingSelfiePayload,
    val authenticatedPartnerInstallationId: String?,
    val authenticatedPartnerSigningPublicKeyBase64: String?,
    val authenticatedPartnerSigningKeyFingerprint: String?
)

data class IncomingSelfieDecisionEnvelope(
    val decision: IncomingSelfieDecision,
    val authenticatedPartnerInstallationId: String?,
    val authenticatedPartnerSigningPublicKeyBase64: String?,
    val authenticatedPartnerSigningKeyFingerprint: String?
)

data class IncomingSelfieResetEnvelope(
    val sessionId: String,
    val authenticatedPartnerInstallationId: String?,
    val authenticatedPartnerSigningPublicKeyBase64: String?,
    val authenticatedPartnerSigningKeyFingerprint: String?
)

data class IncomingParameterSyncEnvelope(
    val event: IncomingParameterSyncEvent,
    val sessionId: String? = null,
    val authenticatedPartnerInstallationId: String? = null,
    val authenticatedPartnerSigningPublicKeyBase64: String? = null,
    val authenticatedPartnerSigningKeyFingerprint: String? = null
)

sealed interface IncomingParameterSyncEvent {
    data class PartnerVoteUpdated(
        val parameterId: String,
        val partnerVote: ParameterParticipantVote,
        val note: String,
        val receivedAtMillis: Long
    ) : IncomingParameterSyncEvent

    data class CustomParameterAdded(
        val parameter: ConsentParameter,
        val receivedAtMillis: Long
    ) : IncomingParameterSyncEvent

    data class PartnerConditionAdded(
        val parameterId: String,
        val condition: ActivityCondition,
        val receivedAtMillis: Long
    ) : IncomingParameterSyncEvent

    data class PartnerConditionAckUpdated(
        val parameterId: String,
        val conditionId: String,
        val partnerAck: ConditionAckStatus,
        val receivedAtMillis: Long
    ) : IncomingParameterSyncEvent

    data class PartnerFinalConfirmationChanged(
        val confirmed: Boolean,
        val versionNumber: Int,
        val canonicalDigest: String,
        val signatureBase64: String?,
        val signerPublicKeyBase64: String?,
        val signerKeySha256: String?,
        val receivedAtMillis: Long
    ) : IncomingParameterSyncEvent

    data class PartnerWithdrewConsent(
        val reason: String,
        val receivedAtMillis: Long
    ) : IncomingParameterSyncEvent

    data class VersionReconciliationReceived(
        val sessionId: String,
        val partnerVersionNumber: Int,
        val partnerStatus: SessionLifecycleStatus,
        val partnerWithdrawalReason: String?,
        val partnerCanonicalDigest: String,
        val partnerParameters: List<ConsentParameter>,
        val receivedAtMillis: Long
    ) : IncomingParameterSyncEvent
}

interface PartnerConnectionRepository {
    val connectionState: StateFlow<PartnerConnectionState>
    fun refreshDevices()
    fun startDiscovery()
    fun stopDiscovery()
    fun startHostListening(localProfile: ParticipantProfile)
    fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile)
    fun confirmSasMatch()
    fun reconnectLockedPartner(localProfile: ParticipantProfile)
    fun disconnectSession()
    fun simulateDeveloperAuthenticatedSession()
    fun simulateDeveloperBluetoothDrop()
}

interface SelfieConfirmationRepository {
    val selfieState: StateFlow<JointSelfieState>
    suspend fun processCapturedSelfie(sessionId: String, bitmap: Bitmap, jpegBytes: ByteArray)
    suspend fun loadDecryptedSelfieBitmap(): Bitmap?
    fun approveLocalSelfie()
    fun rejectLocalSelfie()
    fun resetForNewCapture(sessionId: String)
    fun clearSessionSelfie()
    /** Switches the visible selfie state to/from the isolated synthetic sandbox. */
    fun setSandboxMode(enabled: Boolean) {}
    fun simulateDeveloperApprovedSelfie()
    fun simulateDeveloperRejectedSelfie()
}

interface ConsentSessionRepository {
    val sessionState: StateFlow<ConsentSessionState>
    val parameters: StateFlow<List<ConsentParameter>>
    val timelineEvents: StateFlow<List<TimelineEvent>>
    val recordVersions: StateFlow<List<SessionRecordVersion>>
    val reports: StateFlow<List<ConsentReport>>
    val latestIntegritySnapshot: StateFlow<TimeIntegritySnapshot>

    fun linkPartnerName(name: String)
    fun syncParticipantContext(profile: ParticipantProfile, connectionState: PartnerConnectionState)
    fun isTrustedIncomingPartnerIdentity(
        installationId: String?,
        signingPublicKeyBase64: String?,
        signingKeyFingerprint: String?
    ): Boolean = false
    fun onConnectionLostDuringSession(profile: ParticipantProfile, connectionState: PartnerConnectionState)
    fun onConnectionReauthenticatedNeedReconcile(profile: ParticipantProfile, connectionState: PartnerConnectionState)
    fun requestManualVersionReconciliation(profile: ParticipantProfile, connectionState: PartnerConnectionState)
    fun startOrResumeSession(profile: ParticipantProfile, connectionState: PartnerConnectionState)
    fun pauseSession(reason: String = "Session paused by participant", profile: ParticipantProfile, connectionState: PartnerConnectionState)
    fun endSession(profile: ParticipantProfile, connectionState: PartnerConnectionState)
    fun recordMutualCheckIn(profile: ParticipantProfile, connectionState: PartnerConnectionState)

    fun setLocalParameterVote(
        parameterId: String,
        vote: ParameterParticipantVote,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    )
    fun updateParameterNote(
        parameterId: String,
        note: String,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    )
    fun addCustomParameter(
        category: ConsentParameterCategory,
        title: String,
        description: String,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    )
    fun addCustomParameterResult(
        category: ConsentParameterCategory,
        title: String,
        description: String,
        flagDiscussFirst: Boolean = false,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ): Result<ConsentParameter> = Result.failure(UnsupportedOperationException("Not supported"))

    fun addActivityCondition(
        parameterId: String,
        type: ConditionType,
        description: String,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ): Result<ActivityCondition> = Result.failure(UnsupportedOperationException("Not supported"))

    fun respondToActivityCondition(
        parameterId: String,
        conditionId: String,
        ack: ConditionAckStatus,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ) {}

    fun simulateDeveloperCatalogueScenario(
        scenario: DeveloperCatalogueScenario,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ) {}

    fun confirmFinalParametersLocally(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ): Result<SessionRecordVersion>
    fun withdrawConsentLocally(
        reason: String,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    )

    fun refreshIntegritySnapshot(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    )

    fun recordTimelineEvent(
        type: TimelineEventType,
        title: String,
        detail: String,
        isSimulated: Boolean = false,
        hasDiscrepancy: Boolean = false,
        verificationTag: String,
        profile: ParticipantProfile = ParticipantProfile(),
        connectionState: PartnerConnectionState = PartnerConnectionState()
    )

    fun generateReport(
        format: ReportFormat,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState,
        deviceKeyMetadata: DeviceKeyMetadata,
        publisherInfo: PublisherAttestationInfo,
        isSimulated: Boolean = false,
        languageCode: String = "en-IN"
    ): Result<ConsentReport>

    fun deleteReport(reportId: String)
    fun resetSessionData()
    fun inspectLocalStorage(): LocalStorageInventory
    fun setSandboxMode(enabled: Boolean) {}
}
