package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.service.LauncherAppearanceManager
import com.example.domain.model.AccessibilityScaleSpec
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.ActivityCondition
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeId
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentReport
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.ConsentValidationService
import com.example.domain.model.DeveloperCatalogueScenario
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.DeviceReadinessItem
import com.example.domain.model.FinalisationGateResult
import com.example.domain.model.JointSelfiePhase
import com.example.domain.model.JointSelfieState
import com.example.domain.model.LauncherAppearancePreset
import com.example.domain.model.LegalConsentState
import com.example.domain.model.LocalStorageInventory
import com.example.domain.model.LocationCaptureResult
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantGender
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.ParticipantProgressSummary
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PrivacySettings
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionPipelineStage
import com.example.domain.model.SessionRecordVersion
import com.example.domain.model.ThemeMode
import com.example.domain.model.TimeIntegritySnapshot
import com.example.domain.model.TimelineEvent
import com.example.domain.model.TimelineEventType
import com.example.domain.repository.BluetoothTransportService
import com.example.domain.repository.ConsentSessionRepository
import com.example.domain.repository.CryptographicSigningService
import com.example.domain.repository.DeviceLocationService
import com.example.domain.repository.DeviceReadinessRepository
import com.example.domain.repository.PartnerConnectionRepository
import com.example.domain.repository.ProfileRepository
import com.example.domain.repository.ReportDocumentExporter
import com.example.domain.repository.SelfieConfirmationRepository
import com.example.domain.repository.SettingsRepository
import com.example.ui.developer.DeveloperModeConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class ConsentMateUiState(
    val profile: ParticipantProfile = ParticipantProfile(),
    val legalConsent: LegalConsentState = LegalConsentState(),
    val readinessItems: List<DeviceReadinessItem> = emptyList(),
    val essentialPermissionsGranted: Boolean = false,
    val connectionState: PartnerConnectionState = PartnerConnectionState(),
    val selfieState: JointSelfieState = JointSelfieState(),
    val sessionState: ConsentSessionState = ConsentSessionState(),
    val parameters: List<ConsentParameter> = emptyList(),
    val timelineEvents: List<TimelineEvent> = emptyList(),
    val recordVersions: List<SessionRecordVersion> = emptyList(),
    val reports: List<ConsentReport> = emptyList(),
    val integritySnapshot: TimeIntegritySnapshot = TimeIntegritySnapshot(),
    val deviceKeyMetadata: DeviceKeyMetadata = DeviceKeyMetadata(),
    val publisherInfo: PublisherAttestationInfo = PublisherAttestationInfo(
        packageId = "com.consentmate.app",
        versionName = "1.0.0",
        versionCode = 1L,
        apkSigningCertSha256 = "Pending"
    ),
    val storageInventory: LocalStorageInventory = LocalStorageInventory(),
    val isRecordChainValid: Boolean = true,
    val privacySettings: PrivacySettings = PrivacySettings(),
    val previewAppTheme: AppThemeId? = null,
    val launchSplashDismissed: Boolean = false,
    val privateSelectionMode: Boolean = true,
    val latestFeedbackMessage: String? = null,
    val isDeveloperSandboxActive: Boolean = false,
    val isAppLockedOnResume: Boolean = false
) {
    // The developer simulator creates synthetic Bluetooth/selfie state so UI and report
    // workflows can be exercised on emulators that have no Bluetooth radio. This exception
    // is strictly active-sandbox scoped; it never changes the real permission
    // readiness state and is available in release builds only through the explicit developer entry point.
    private val developerSandboxMayBypassDeviceReadiness: Boolean
        get() = DeveloperModeConfig.isDeveloperModeAllowed() && isDeveloperSandboxActive

    val isSessionAccessUnlocked: Boolean
        get() = legalConsent.isAccepted &&
            (essentialPermissionsGranted || developerSandboxMayBypassDeviceReadiness) &&
            profile.isComplete &&
            connectionState.isAuthenticated &&
            selfieState.isAccessUnlocked

    // Allows staying in workspace after unlock during temporary Bluetooth drops or withdrawal
    // so participants can withdraw offline, inspect earlier reports, or trigger reconnect & reconciliation.
    // A synthetic sandbox may open the workspace without claiming that real device
    // permissions or Bluetooth hardware are available.
    val isWorkspaceAccessible: Boolean
        get() = legalConsent.isAccepted &&
            (essentialPermissionsGranted || developerSandboxMayBypassDeviceReadiness) &&
            profile.isComplete &&
            (
                (selfieState.isAccessUnlocked && (connectionState.isAuthenticated || connectionState.sessionLockedToTwoParticipants)) ||
                    sessionState.status == SessionLifecycleStatus.WITHDRAWN
                )

    val canEditOrConfirmSharedParameters: Boolean
        get() = isSessionAccessUnlocked &&
            !sessionState.requiresReconciliation &&
            sessionState.status != SessionLifecycleStatus.WITHDRAWN &&
            sessionState.status != SessionLifecycleStatus.ENDED

    val finalisationGate: FinalisationGateResult
        get() = ConsentFinalisationEvaluator.evaluate(
            parameters = parameters,
            sessionState = sessionState,
            connectionState = connectionState,
            selfieState = selfieState,
            latestVersion = recordVersions.firstOrNull()
        )

    val privacyAwareLocalLabel: String
        get() = when {
            privacySettings.discreetModeEnabled && profile.discreetAlias.isNotBlank() -> profile.discreetAlias
            privacySettings.discreetModeEnabled -> "Participant A (You)"
            profile.displayName.isNotBlank() -> "${profile.displayName} (You)"
            else -> "You"
        }

    val privacyAwarePartnerLabel: String
        get() = when {
            privacySettings.discreetModeEnabled -> "Authenticated Partner"
            sessionState.partnerDisplayName.isNotBlank() -> sessionState.partnerDisplayName
            else -> "Partner"
        }

    val localProgress: ParticipantProgressSummary
        get() = ParticipantProgressSummary.fromParameters(
            parameters = parameters,
            forLocal = true,
            participantLabel = privacyAwareLocalLabel
        )

    val partnerProgress: ParticipantProgressSummary
        get() = ParticipantProgressSummary.fromParameters(
            parameters = parameters,
            forLocal = false,
            participantLabel = privacyAwarePartnerLabel
        )

    val pipelineStage: SessionPipelineStage
        get() = when {
            !legalConsent.isAccepted ||
                (!essentialPermissionsGranted && !developerSandboxMayBypassDeviceReadiness) ||
                !profile.isComplete ->
                SessionPipelineStage.PROFILE_NOT_READY
            sessionState.status == SessionLifecycleStatus.WITHDRAWN ->
                SessionPipelineStage.WITHDRAWN
            sessionState.status == SessionLifecycleStatus.ENDED ->
                SessionPipelineStage.ENDED
            !selfieState.isAccessUnlocked -> when {
                !connectionState.isAuthenticated && !connectionState.sessionLockedToTwoParticipants ->
                    SessionPipelineStage.BLUETOOTH_DISCONNECTED
                connectionState.phase == ConnectionPhase.DISCONNECTED_RECOVERABLE ->
                    SessionPipelineStage.CONNECTION_INTERRUPTED_PAUSED
                selfieState.phase == JointSelfiePhase.REJECTED ->
                    SessionPipelineStage.SELFIE_REJECTED
                selfieState.phase == JointSelfiePhase.PENDING_DUAL_APPROVAL ->
                    SessionPipelineStage.SELFIE_PENDING_MUTUAL_APPROVAL
                else -> SessionPipelineStage.SELFIE_REQUIRED
            }
            connectionState.phase == ConnectionPhase.DISCONNECTED_RECOVERABLE || !connectionState.isAuthenticated ->
                SessionPipelineStage.CONNECTION_INTERRUPTED_PAUSED
            sessionState.requiresReconciliation ->
                SessionPipelineStage.RECONCILIATION_PENDING
            finalisationGate.isMutuallyFinalised ->
                SessionPipelineStage.REPORT_AVAILABLE
            else -> SessionPipelineStage.PARAMETERS_UNLOCKED
        }

    val evidenceCompletedChecks: Int
        get() {
            var count = 0
            if (legalConsent.isAccepted) count++
            if (essentialPermissionsGranted) count++
            if (profile.isComplete && profile.hasLocation) count++
            if (connectionState.isAuthenticated) count++
            if (selfieState.isAccessUnlocked) count++
            if (sessionState.bothConfirmedFinalParameters) count++
            if (recordVersions.isNotEmpty() && isRecordChainValid) count++
            if (reports.isNotEmpty()) count++
            return count
        }

    val evidenceTotalChecks: Int = 8

    val evidenceCompletenessFraction: Float
        get() = evidenceCompletedChecks.toFloat() / evidenceTotalChecks.toFloat()
}

class ConsentMateViewModel(
    private val profileRepository: ProfileRepository,
    private val settingsRepository: SettingsRepository,
    private val deviceReadinessRepository: DeviceReadinessRepository,
    private val deviceLocationService: DeviceLocationService,
    private val partnerConnectionRepository: PartnerConnectionRepository,
    private val bluetoothTransportService: BluetoothTransportService,
    private val selfieConfirmationRepository: SelfieConfirmationRepository,
    private val consentSessionRepository: ConsentSessionRepository,
    private val cryptographicSigningService: CryptographicSigningService,
    private val reportDocumentExporter: ReportDocumentExporter,
    private val launcherAppearanceManager: LauncherAppearanceManager,
    private val elapsedRealtimeProvider: () -> Long = { SystemClock.elapsedRealtime() }
) : ViewModel() {

    private val readinessFlow = MutableStateFlow(deviceReadinessRepository.evaluateReadiness())
    private val essentialPermsFlow = MutableStateFlow(deviceReadinessRepository.areEssentialPermissionsGranted())
    private val deviceKeyFlow = MutableStateFlow(cryptographicSigningService.inspectDeviceSigningKey())
    private val publisherInfoValue = cryptographicSigningService.getPublisherAttestationInfo()
    private val storageInventoryFlow = MutableStateFlow(consentSessionRepository.inspectLocalStorage())
    private val feedbackFlow = MutableStateFlow<String?>(null)
    private val previewThemeFlow = MutableStateFlow<AppThemeId?>(null)
    private val launchStartedElapsedMs: Long = elapsedRealtimeProvider()
    private val launchSplashDismissedFlow = MutableStateFlow(false)
    private val privateSelectionModeFlow = MutableStateFlow(true)
    private val developerSandboxActiveFlow = MutableStateFlow(false)
    private val appLockedOnResumeFlow = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            bluetoothTransportService.thirdPartyRejectionEvents.collect { alert ->
                if (!alert.isNullOrBlank()) {
                    consentSessionRepository.recordTimelineEvent(
                        type = TimelineEventType.CONNECTION,
                        title = "Blocked 3rd-Party Connection",
                        detail = alert,
                        isSimulated = false,
                        hasDiscrepancy = true,
                        verificationTag = "1TO1-LOCK",
                        profile = uiState.value.profile,
                        connectionState = uiState.value.connectionState
                    )
                    feedbackFlow.value = alert
                }
            }
        }

        // A withdrawal can arrive from the partner or from reconnect reconciliation,
        // without passing through this ViewModel's local withdraw action. Observe the
        // authoritative session state so either path revokes cached selfie access.
        viewModelScope.launch {
            consentSessionRepository.sessionState.collect { session ->
                if (session.status == SessionLifecycleStatus.WITHDRAWN ||
                    session.status == SessionLifecycleStatus.ENDED
                ) {
                    val selfie = selfieConfirmationRepository.selfieState.value
                    if (selfie.sessionId == session.sessionId &&
                        selfie.phase != JointSelfiePhase.CAMERA_READY
                    ) {
                        selfieConfirmationRepository.clearSessionSelfie()
                        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
                    }
                }
            }
        }

        var wasAuthenticated = false
        viewModelScope.launch {
            combine(
                profileRepository.profile,
                partnerConnectionRepository.connectionState
            ) { profile, conn ->
                profile to conn
            }.collect { (profile, conn) ->
                consentSessionRepository.syncParticipantContext(profile, conn)
                val selfieUnlocked = selfieConfirmationRepository.selfieState.value.isAccessUnlocked
                if (conn.isAuthenticated) {
                    if (!wasAuthenticated && conn.bluetoothInterruptionCount > 0 && selfieUnlocked) {
                        consentSessionRepository.onConnectionReauthenticatedNeedReconcile(profile, conn)
                    }
                    wasAuthenticated = true
                    consentSessionRepository.refreshIntegritySnapshot(profile, conn)
                } else {
                    if (wasAuthenticated &&
                        conn.phase == ConnectionPhase.DISCONNECTED_RECOVERABLE &&
                        selfieUnlocked
                    ) {
                        consentSessionRepository.onConnectionLostDuringSession(profile, conn)
                        feedbackFlow.value = "Bluetooth link dropped. Shared edits & confirmations are paused until reconnect."
                    }
                    wasAuthenticated = false
                }
            }
        }
    }

    private val userPrefsGroup = combine(
        profileRepository.profile,
        profileRepository.legalConsent,
        settingsRepository.settings,
        readinessFlow,
        essentialPermsFlow
    ) { profile, legal, settings, readiness, essentialGranted ->
        UserPrefsSnapshot(profile, legal, settings, readiness, essentialGranted)
    }

    private val sessionGroup = combine(
        partnerConnectionRepository.connectionState,
        selfieConfirmationRepository.selfieState,
        consentSessionRepository.sessionState,
        consentSessionRepository.parameters,
        consentSessionRepository.timelineEvents
    ) { connection, selfie, session, params, events ->
        SessionSnapshot(connection, selfie, session, params, events)
    }

    private val evidenceGroup = combine(
        consentSessionRepository.recordVersions,
        consentSessionRepository.reports,
        consentSessionRepository.latestIntegritySnapshot,
        deviceKeyFlow,
        storageInventoryFlow
    ) { versions, reports, integrity, keyMeta, inventory ->
        EvidenceSnapshot(versions, reports, integrity, keyMeta, inventory)
    }

    private val sandboxAndLockFlow = combine(
        developerSandboxActiveFlow,
        appLockedOnResumeFlow
    ) { sandboxActive, lockedOnResume ->
        sandboxActive to lockedOnResume
    }

    private val uiOverlayGroup = combine(
        feedbackFlow,
        previewThemeFlow,
        launchSplashDismissedFlow,
        privateSelectionModeFlow,
        sandboxAndLockFlow
    ) { feedback, previewTheme, launchDismissed, privateMode, (sandboxActive, lockedOnResume) ->
        UiOverlaySnapshot(
            feedback = feedback,
            previewTheme = previewTheme,
            launchSplashDismissed = launchDismissed,
            privateSelectionMode = privateMode,
            developerSandboxActive = sandboxActive,
            appLockedOnResume = lockedOnResume
        )
    }

    val uiState: StateFlow<ConsentMateUiState> = combine(
        userPrefsGroup,
        sessionGroup,
        evidenceGroup,
        uiOverlayGroup
    ) { userPrefs, sessionData, evidence, overlay ->
        val chainAndEventsValid = cryptographicSigningService.verifyRecordChain(evidence.versions) &&
            ConsentValidationService.verifyWorkspaceIntegrity(evidence.versions, sessionData.events)
        ConsentMateUiState(
            profile = userPrefs.profile,
            legalConsent = userPrefs.legalConsent,
            privacySettings = userPrefs.settings,
            readinessItems = userPrefs.readinessItems,
            essentialPermissionsGranted = userPrefs.essentialGranted,
            connectionState = sessionData.connection,
            selfieState = sessionData.selfie,
            sessionState = sessionData.session,
            parameters = sessionData.params,
            timelineEvents = sessionData.events,
            recordVersions = evidence.versions,
            reports = evidence.reports,
            integritySnapshot = evidence.integritySnapshot,
            deviceKeyMetadata = evidence.deviceKeyMetadata,
            publisherInfo = publisherInfoValue,
            storageInventory = evidence.storageInventory,
            isRecordChainValid = chainAndEventsValid,
            previewAppTheme = overlay.previewTheme,
            launchSplashDismissed = overlay.launchSplashDismissed,
            privateSelectionMode = overlay.privateSelectionMode,
            latestFeedbackMessage = overlay.feedback,
            isDeveloperSandboxActive = overlay.developerSandboxActive,
            isAppLockedOnResume = overlay.appLockedOnResume
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ConsentMateUiState(
            readinessItems = readinessFlow.value,
            essentialPermissionsGranted = essentialPermsFlow.value,
            deviceKeyMetadata = deviceKeyFlow.value,
            publisherInfo = publisherInfoValue,
            storageInventory = storageInventoryFlow.value
        )
    )

    fun remainingLaunchSplashMs(): Long {
        if (launchSplashDismissedFlow.value) return 0L
        val elapsed = (elapsedRealtimeProvider() - launchStartedElapsedMs).coerceAtLeast(0L)
        return (LAUNCH_SPLASH_DURATION_MS - elapsed).coerceAtLeast(0L)
    }

    fun dismissLaunchSplash() {
        launchSplashDismissedFlow.value = true
    }

    fun refreshReadiness() {
        readinessFlow.value = deviceReadinessRepository.evaluateReadiness()
        essentialPermsFlow.value = deviceReadinessRepository.areEssentialPermissionsGranted()
        partnerConnectionRepository.refreshDevices()
        refreshIntegrityAndStorage()
    }

    fun refreshIntegrityAndStorage() {
        val current = uiState.value
        consentSessionRepository.refreshIntegritySnapshot(current.profile, current.connectionState)
        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
        deviceKeyFlow.value = cryptographicSigningService.inspectDeviceSigningKey()
    }

    fun clearFeedbackMessage() {
        feedbackFlow.value = null
    }

    fun acceptLegalDisclaimer(
        acknowledgedRecordTool: Boolean,
        acknowledgedRevocable: Boolean,
        acknowledgedUnverifiedIdentity: Boolean
    ) {
        viewModelScope.launch {
            profileRepository.saveLegalConsent(
                acknowledgedRecordTool = acknowledgedRecordTool,
                acknowledgedRevocableConsent = acknowledgedRevocable,
                acknowledgedUnverifiedIdentity = acknowledgedUnverifiedIdentity
            )
            if (acknowledgedRecordTool && acknowledgedRevocable && acknowledgedUnverifiedIdentity) {
                consentSessionRepository.recordTimelineEvent(
                    type = TimelineEventType.LEGAL,
                    title = "Legal & Identity Disclosures Accepted",
                    detail = "Confirmed self-declared profile limits, revocable consent, and selfie scope.",
                    isSimulated = false,
                    verificationTag = "ACKNOWLEDGED",
                    profile = uiState.value.profile,
                    connectionState = uiState.value.connectionState
                )
            }
        }
    }

    suspend fun captureDeviceLocation(): Result<LocationCaptureResult> {
        return deviceLocationService.fetchCurrentLocation()
    }

    fun saveParticipantProfile(
        firstName: String,
        middleName: String,
        lastName: String,
        alias: String,
        dateOfBirthMillis: Long,
        gender: ParticipantGender,
        latitude: Double,
        longitude: Double,
        locationAccuracyMeters: Float?,
        locationProvider: String,
        locationCapturedAtMillis: Long,
        locationIsMocked: Boolean,
        adultDeclarationConfirmed: Boolean
    ) {
        viewModelScope.launch {
            val updated = uiState.value.profile.copy(
                firstName = firstName.trim(),
                middleName = middleName.trim(),
                lastName = lastName.trim(),
                alias = alias.trim(),
                dateOfBirthMillis = dateOfBirthMillis,
                gender = gender,
                meetingLatitude = latitude,
                meetingLongitude = longitude,
                locationAccuracyMeters = locationAccuracyMeters,
                locationProvider = locationProvider,
                locationCapturedAtMillis = locationCapturedAtMillis,
                locationIsMocked = locationIsMocked,
                adultDeclarationConfirmed = adultDeclarationConfirmed
            )
            profileRepository.saveProfile(updated)
            consentSessionRepository.refreshIntegritySnapshot(updated, uiState.value.connectionState)
            consentSessionRepository.recordTimelineEvent(
                type = TimelineEventType.SESSION,
                title = "Encrypted Local Profile Saved",
                detail = "Saved self-declared 18+ profile & coordinates (acc: ${locationAccuracyMeters?.toInt() ?: "N/A"} m) in Android Keystore storage.",
                hasDiscrepancy = locationIsMocked,
                verificationTag = "ENC-PROFILE",
                profile = updated,
                connectionState = uiState.value.connectionState
            )
            storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
        }
    }

    fun refreshBluetoothDevices() = partnerConnectionRepository.refreshDevices()
    fun startBluetoothScan() = partnerConnectionRepository.startDiscovery()
    fun stopBluetoothScan() = partnerConnectionRepository.stopDiscovery()
    fun startBluetoothHostListening() = partnerConnectionRepository.startHostListening(uiState.value.profile)
    fun connectToBluetoothPeer(peer: BluetoothPeer) =
        partnerConnectionRepository.connectToPeer(peer, uiState.value.profile)

    fun confirmBluetoothSasMatch() {
        partnerConnectionRepository.confirmSasMatch()
        consentSessionRepository.recordTimelineEvent(
            type = TimelineEventType.CONNECTION,
            title = "SAS Pairing Code Confirmed Locally",
            detail = "Confirmed matching 6-digit authentication code for 1-to-1 partner link.",
            verificationTag = "SAS-CONFIRMED",
            profile = uiState.value.profile,
            connectionState = uiState.value.connectionState
        )
    }

    fun reconnectLockedPartner() {
        val current = uiState.value
        if (current.connectionState.isAuthenticated) {
            consentSessionRepository.requestManualVersionReconciliation(current.profile, current.connectionState)
            feedbackFlow.value = "Reconciling latest parameter version with partner..."
        } else {
            partnerConnectionRepository.reconnectLockedPartner(current.profile)
        }
    }

    fun requestVersionReconciliation() {
        val current = uiState.value
        consentSessionRepository.requestManualVersionReconciliation(current.profile, current.connectionState)
        feedbackFlow.value = "Sent version synchronization snapshot to partner."
    }

    fun disconnectPartnerSession() {
        partnerConnectionRepository.disconnectSession()
        selfieConfirmationRepository.clearSessionSelfie()
        consentSessionRepository.linkPartnerName("No Partner Linked")
        consentSessionRepository.recordTimelineEvent(
            type = TimelineEventType.CONNECTION,
            title = "Partner Session Disconnected",
            detail = "Closed 1-to-1 Bluetooth partner link and cleared active session selfie.",
            verificationTag = "BT-CLOSED",
            profile = uiState.value.profile,
            connectionState = uiState.value.connectionState
        )
        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
    }

    fun processCapturedJointSelfie(bitmap: Bitmap, jpegBytes: ByteArray) {
        viewModelScope.launch {
            val sessionId = uiState.value.sessionState.sessionId
            selfieConfirmationRepository.processCapturedSelfie(sessionId, bitmap, jpegBytes)
            storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
        }
    }

    suspend fun loadDecryptedSelfieBitmap(): Bitmap? =
        selfieConfirmationRepository.loadDecryptedSelfieBitmap()

    fun approveLocalSelfie() {
        selfieConfirmationRepository.approveLocalSelfie()
        val result = selfieConfirmationRepository.selfieState.value
        if (result.localDecision != ApprovalDecision.APPROVED) {
            feedbackFlow.value = result.transferStatusMessage.ifBlank {
                "Approval was not recorded. Confirm the current selfie and authenticated partner connection, then retry."
            }
            return
        }
        consentSessionRepository.recordTimelineEvent(
            type = TimelineEventType.CONFIRMATION,
            title = "Joint Selfie Approval Sent",
            detail = "This device approved the exact joint selfie after the authenticated Bluetooth transport accepted the decision frame for transmission; remote receipt is not independently confirmed.",
            verificationTag = "SELFIE-OK",
            profile = uiState.value.profile,
            connectionState = uiState.value.connectionState
        )
    }

    fun rejectLocalSelfie() {
        selfieConfirmationRepository.rejectLocalSelfie()
        val result = selfieConfirmationRepository.selfieState.value
        if (result.phase != JointSelfiePhase.REJECTED ||
            result.localDecision != ApprovalDecision.REJECTED
        ) return
        consentSessionRepository.recordTimelineEvent(
            type = TimelineEventType.CONFIRMATION,
            title = "Joint Selfie Rejected Locally",
            detail = if (result.transferStatusMessage.contains("could not be delivered", ignoreCase = true)) {
                "This device rejected the joint selfie and invalidated local approvals. Partner notification could not be delivered; partner state requires reconciliation."
            } else {
                "This device rejected the joint selfie and invalidated local approvals; the rejection frame was accepted for transmission over the authenticated Bluetooth link; remote receipt is not independently confirmed."
            },
            verificationTag = "SELFIE-REJECT",
            profile = uiState.value.profile,
            connectionState = uiState.value.connectionState
        )
        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
    }

    fun resetJointSelfieForRetake() =
        selfieConfirmationRepository.resetForNewCapture(uiState.value.sessionState.sessionId)

    fun closeSessionFromRejectedSelfie() {
        selfieConfirmationRepository.clearSessionSelfie()
        partnerConnectionRepository.disconnectSession()
        consentSessionRepository.endSession(uiState.value.profile, uiState.value.connectionState)
        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
    }

    fun startOrResumeSession() {
        val current = uiState.value
        if (current.sessionState.status == SessionLifecycleStatus.WITHDRAWN ||
            current.sessionState.status == SessionLifecycleStatus.ENDED
        ) {
            selfieConfirmationRepository.resetForNewCapture(current.sessionState.sessionId)
            feedbackFlow.value = "Starting a new session phase requires a fresh joint selfie approved by both devices."
            return
        }
        if (!current.isSessionAccessUnlocked || current.sessionState.requiresReconciliation) {
            feedbackFlow.value = "Session locked until Bluetooth sync, version reconciliation, and dual-approved selfie are complete."
            return
        }
        consentSessionRepository.startOrResumeSession(current.profile, current.connectionState)
    }

    fun pauseSession() =
        consentSessionRepository.pauseSession(
            profile = uiState.value.profile,
            connectionState = uiState.value.connectionState
        )

    fun endSession() {
        val current = uiState.value
        selfieConfirmationRepository.clearSessionSelfie()
        partnerConnectionRepository.disconnectSession()
        consentSessionRepository.endSession(current.profile, current.connectionState)
        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
    }

    fun recordMutualCheckIn() {
        val current = uiState.value
        consentSessionRepository.recordMutualCheckIn(current.profile, current.connectionState)
        feedbackFlow.value = "Mutual check-in recorded with time & location telemetry."
    }

    fun setLocalParameterVote(id: String, vote: ParameterParticipantVote) {
        val current = uiState.value
        consentSessionRepository.setLocalParameterVote(
            parameterId = id,
            vote = vote,
            profile = current.profile,
            connectionState = current.connectionState,
            selfieState = current.selfieState
        )
    }

    fun updateParameterNote(id: String, note: String) {
        val current = uiState.value
        consentSessionRepository.updateParameterNote(
            parameterId = id,
            note = note,
            profile = current.profile,
            connectionState = current.connectionState,
            selfieState = current.selfieState
        )
    }

    fun togglePrivateSelectionMode(enabled: Boolean) {
        privateSelectionModeFlow.value = enabled
    }

    fun addCustomParameter(
        category: ConsentParameterCategory,
        title: String,
        description: String,
        flagDiscussFirst: Boolean = false
    ) {
        val current = uiState.value
        val result = consentSessionRepository.addCustomParameterResult(
            category = category,
            title = title,
            description = description,
            flagDiscussFirst = flagDiscussFirst,
            profile = current.profile,
            connectionState = current.connectionState,
            selfieState = current.selfieState
        )
        result.onSuccess {
            feedbackFlow.value = "Added \"${it.title}\" & synced to partner; awaiting mutual resolution & confirmation."
        }.onFailure { err ->
            feedbackFlow.value = err.message ?: "Unable to add custom agreement."
        }
    }

    fun addActivityCondition(
        parameterId: String,
        type: ConditionType,
        description: String
    ) {
        val current = uiState.value
        val result = consentSessionRepository.addActivityCondition(
            parameterId = parameterId,
            type = type,
            description = description,
            profile = current.profile,
            connectionState = current.connectionState,
            selfieState = current.selfieState
        )
        result.onSuccess {
            feedbackFlow.value = "Attached condition \"${type.label}\" & synced for independent partner review."
        }.onFailure { err ->
            feedbackFlow.value = err.message ?: "Unable to attach condition."
        }
    }

    fun respondToActivityCondition(
        parameterId: String,
        conditionId: String,
        ackStatus: ConditionAckStatus
    ) {
        val current = uiState.value
        consentSessionRepository.respondToActivityCondition(
            parameterId = parameterId,
            conditionId = conditionId,
            ack = ackStatus,
            profile = current.profile,
            connectionState = current.connectionState,
            selfieState = current.selfieState
        )
    }

    fun confirmFinalParametersLocally() {
        val current = uiState.value
        val gate = current.finalisationGate
        if (!gate.canConfirmLocally) {
            val localLabel = current.privacyAwareLocalLabel
            val partnerLabel = current.privacyAwarePartnerLabel
            feedbackFlow.value = if (gate.outstandingActivities.isNotEmpty()) {
                val outstanding = gate.outstandingActivities.joinToString("; ") { item ->
                    "${item.title} [${item.formatPendingParticipants(localLabel, partnerLabel)}]"
                }
                "${ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE} Outstanding: $outstanding."
            } else {
                gate.summaryMessage
            }
            return
        }

        val result = consentSessionRepository.confirmFinalParametersLocally(
            profile = current.profile,
            connectionState = current.connectionState,
            selfieState = current.selfieState
        )
        result.onSuccess { confirmedVersion ->
            val after = consentSessionRepository.sessionState.value
            feedbackFlow.value = if (after.bothConfirmedFinalParameters) {
                "Both participants independently confirmed version v${confirmedVersion.versionNumber}. Reports unlocked."
            } else {
                "Local confirmation signed (v${confirmedVersion.versionNumber}). Waiting for partner confirmation."
            }
        }.onFailure { err ->
            feedbackFlow.value = err.message ?: ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE
        }
    }

    fun withdrawConsent(reason: String) {
        val current = uiState.value
        consentSessionRepository.withdrawConsentLocally(
            reason = reason,
            profile = current.profile,
            connectionState = current.connectionState,
            selfieState = current.selfieState
        )
        // Withdrawal is effective locally immediately: remove the cached joint image and
        // its approval state so a previously unlocked selfie cannot remain viewable.
        selfieConfirmationRepository.clearSessionSelfie()
        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
        feedbackFlow.value = "Consent withdrawn immediately. Previous confirmations are no longer valid, and the local joint selfie has been cleared."
    }

    fun generateDeviceSigningKey() {
        val updatedKey = cryptographicSigningService.generateDeviceSigningKeyIfNeeded()
        deviceKeyFlow.value = updatedKey
        consentSessionRepository.recordTimelineEvent(
            type = TimelineEventType.VERSION,
            title = "Device Signing Key Ready in Android Keystore",
            detail = "Generated hardware-backed EC P-256 key (${updatedKey.publicKeySha256Preview}). Detached record signing remains reserved for multi-device PKI verification.",
            verificationTag = "KEYSTORE-EC",
            profile = uiState.value.profile,
            connectionState = uiState.value.connectionState
        )
        feedbackFlow.value = "Android Keystore EC P-256 public key registered locally."
    }

    fun generateReport(format: ReportFormat) {
        viewModelScope.launch {
            generateReportInternal(format = format, isSimulated = false)
        }
    }

    fun generateDeveloperSyntheticReport(format: ReportFormat) {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            enterDeveloperSandboxSync()
            generateReportInternal(format = format, isSimulated = true)
        }
    }

    private suspend fun generateReportInternal(format: ReportFormat, isSimulated: Boolean) {
        // Read the source repositories rather than relying on the combined UI
        // projection. A sandbox/profile/connection/selfie transition may already be
        // committed while uiState is still waiting for its next combine emission.
        // Reports must use one coherent, current source snapshot and never let
        // synthetic state escape without its watermark.
        val current = uiState.value
        val profile = profileRepository.profile.first()
        val connectionState = partnerConnectionRepository.connectionState.value
        val selfieState = selfieConfirmationRepository.selfieState.value
        val effectiveSimulated = isSimulated ||
            developerSandboxActiveFlow.value ||
            current.isDeveloperSandboxActive ||
            connectionState.partnerSummary?.installationId == "dev_partner_inst_999" ||
            selfieState.imageSha256 == "dev_test_image_sha256_abcdef0123456789"
        val result = consentSessionRepository.generateReport(
            format = format,
            profile = profile,
            connectionState = connectionState,
            selfieState = selfieState,
            deviceKeyMetadata = deviceKeyFlow.value,
            publisherInfo = publisherInfoValue,
            isSimulated = effectiveSimulated,
            languageCode = current.privacySettings.appLanguage.localeCode
        )
        result.onSuccess { report ->
            storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
            feedbackFlow.value = if (effectiveSimulated) {
                "Generated watermarked synthetic ${report.format.label} (${report.exportedFileName})."
            } else {
                "Generated ${report.format.label} (${report.exportedFileName})."
            }
        }.onFailure { err ->
            feedbackFlow.value = err.message ?: "Unable to generate report."
        }
    }

    fun getExportedReportFile(fileName: String): File? =
        reportDocumentExporter.getExportedFile(fileName)

    fun deleteReport(reportId: String) {
        consentSessionRepository.deleteReport(reportId)
        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
        feedbackFlow.value = "Report and exported local file removed."
    }

    fun purgeExportedFilesOnly() {
        reportDocumentExporter.wipeAllExportedFiles()
        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
        feedbackFlow.value = "Cleared app-private exported PDF/DOCX/XLSX copies."
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setAppTheme(theme: AppThemeId) {
        previewThemeFlow.value = null
        viewModelScope.launch { settingsRepository.setAppTheme(theme) }
    }

    fun startThemePreview(theme: AppThemeId) {
        previewThemeFlow.value = theme
    }

    fun applyThemePreview() {
        val chosen = previewThemeFlow.value ?: return
        previewThemeFlow.value = null
        viewModelScope.launch { settingsRepository.setAppTheme(chosen) }
    }

    fun cancelThemePreview() {
        previewThemeFlow.value = null
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { settingsRepository.setAppLanguage(language) }
    }

    fun setTextScalePercent(percent: Int?) {
        viewModelScope.launch {
            settingsRepository.setTextScalePercent(AccessibilityScaleSpec.sanitizePercent(percent))
        }
    }

    fun setHighContrastEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHighContrastEnabled(enabled) }
    }

    fun setReducedMotionEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setReducedMotionEnabled(enabled) }
    }

    fun setAlwaysShowStatusLabels(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAlwaysShowStatusLabels(enabled) }
    }

    fun setEnhancedFocusOutlines(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setEnhancedFocusOutlines(enabled) }
    }

    fun setScreenCaptureProtectionEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setScreenCaptureProtectionEnabled(enabled) }
    }

    fun resetAccessibilityPreferences() {
        viewModelScope.launch { settingsRepository.resetAccessibilityPreferences() }
    }

    fun setDiscreetMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDiscreetMode(enabled) }
    }

    fun setRequireLockOnResume(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRequireLockOnResume(enabled)
            if (!enabled) {
                appLockedOnResumeFlow.value = false
            }
        }
    }

    fun onAppBackgrounded() {
        if (uiState.value.privacySettings.requireLockOnResume) {
            appLockedOnResumeFlow.value = true
        }
    }

    fun unlockAppFromResume() {
        appLockedOnResumeFlow.value = false
    }

    fun setLocalRetentionDays(days: Int) {
        viewModelScope.launch { settingsRepository.setLocalRetentionDays(days) }
    }

    fun setLauncherPreset(preset: LauncherAppearancePreset) {
        viewModelScope.launch {
            settingsRepository.setLauncherPreset(preset)
            launcherAppearanceManager.applyPreset(preset)
            feedbackFlow.value = "Launcher preset updated to '${preset.label}'. Android launchers may take several seconds to refresh."
        }
    }

    fun resetSessionData() {
        viewModelScope.launch {
            selfieConfirmationRepository.clearSessionSelfie()
            partnerConnectionRepository.disconnectSession()
            consentSessionRepository.resetSessionData()
            storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
            feedbackFlow.value = "Session history, versions, selfie, and exports cleared."
        }
    }

    fun enterDeveloperSandbox() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            enterDeveloperSandboxSync()
        }
    }

    private suspend fun enterDeveloperSandboxSync() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        if (developerSandboxActiveFlow.value) return
        profileRepository.setSandboxMode(true)
        consentSessionRepository.setSandboxMode(true)
        selfieConfirmationRepository.setSandboxMode(true)
        partnerConnectionRepository.disconnectSession()
        developerSandboxActiveFlow.value = true
        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
    }

    private suspend fun performSimulateFullUnlock(): Triple<ParticipantProfile, PartnerConnectionState, JointSelfieState> {
        enterDeveloperSandboxSync()
        profileRepository.saveLegalConsent(
            acknowledgedRecordTool = true,
            acknowledgedRevocableConsent = true,
            acknowledgedUnverifiedIdentity = true
        )
        val dobMillis = System.currentTimeMillis() - 25L * 365L * 24L * 60L * 60L * 1000L
        val currentProfile = profileRepository.profile.first()
        val simulatedProfile = currentProfile.copy(
            firstName = "Jordan",
            middleName = "",
            lastName = "Smith",
            alias = "Developer Test",
            dateOfBirthMillis = dobMillis,
            gender = ParticipantGender.MALE,
            meetingLatitude = 12.9716,
            meetingLongitude = 77.5946,
            locationAccuracyMeters = 4.5f,
            locationProvider = "fused",
            locationCapturedAtMillis = System.currentTimeMillis(),
            locationIsMocked = false,
            adultDeclarationConfirmed = true
        )
        profileRepository.saveProfile(simulatedProfile)
        partnerConnectionRepository.simulateDeveloperAuthenticatedSession()
        selfieConfirmationRepository.simulateDeveloperApprovedSelfie()
        val conn = partnerConnectionRepository.connectionState.value
        val selfie = selfieConfirmationRepository.selfieState.value
        consentSessionRepository.syncParticipantContext(simulatedProfile, conn)
        consentSessionRepository.startOrResumeSession(simulatedProfile, conn)
        storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
        return Triple(simulatedProfile, conn, selfie)
    }

    fun simulateFullUnlock() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            performSimulateFullUnlock()
            feedbackFlow.value = "Developer Mode: Full 1-to-1 session unlocked successfully in isolated sandbox."
        }
    }

    fun simulateUnderageProfile() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            enterDeveloperSandboxSync()
            profileRepository.saveLegalConsent(true, true, true)
            val underageDob = System.currentTimeMillis() - 17L * 365L * 24L * 60L * 60L * 1000L
            val minorProfile = profileRepository.profile.first().copy(
                firstName = "Minor",
                middleName = "",
                lastName = "Test",
                alias = "Underage",
                dateOfBirthMillis = underageDob,
                gender = ParticipantGender.FEMALE,
                meetingLatitude = 12.9716,
                meetingLongitude = 77.5946,
                locationAccuracyMeters = 5.0f,
                locationProvider = "fused",
                locationCapturedAtMillis = System.currentTimeMillis(),
                locationIsMocked = false,
                adultDeclarationConfirmed = false
            )
            profileRepository.saveProfile(minorProfile)
            storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
            feedbackFlow.value = "Developer Mode: Underage profile saved (17 yrs). Eligibility rule correctly restricts session."
        }
    }

    fun simulateGpsMock() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            enterDeveloperSandboxSync()
            val dobMillis = System.currentTimeMillis() - 25L * 365L * 24L * 60L * 60L * 1000L
            val mockProfile = profileRepository.profile.first().copy(
                firstName = "Mock",
                middleName = "",
                lastName = "Location",
                alias = "MockGPS",
                dateOfBirthMillis = dobMillis,
                gender = ParticipantGender.MALE,
                meetingLatitude = 12.9716,
                meetingLongitude = 77.5946,
                locationAccuracyMeters = 1.0f,
                locationProvider = "mock",
                locationCapturedAtMillis = System.currentTimeMillis(),
                locationIsMocked = true,
                adultDeclarationConfirmed = true
            )
            profileRepository.saveProfile(mockProfile)
            consentSessionRepository.refreshIntegritySnapshot(mockProfile, uiState.value.connectionState)
            consentSessionRepository.recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Simulated GPS Mock Flag",
                detail = "Sandbox location flagged as mocked provider in integrity telemetry.",
                isSimulated = true,
                hasDiscrepancy = true,
                verificationTag = "DEV-MOCK-GPS",
                profile = mockProfile,
                connectionState = uiState.value.connectionState
            )
            storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
            feedbackFlow.value = "Developer Mode: GPS mock flag set and recorded in integrity telemetry."
        }
    }

    fun simulateBluetoothDrop() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            enterDeveloperSandboxSync()
            partnerConnectionRepository.simulateDeveloperBluetoothDrop()
            feedbackFlow.value = "Developer Mode: Bluetooth link dropped. Shared edits paused safely."
        }
    }

    fun simulateSelfieReject() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            enterDeveloperSandboxSync()
            selfieConfirmationRepository.simulateDeveloperRejectedSelfie()
            feedbackFlow.value = "Developer Mode: Joint selfie rejected. Approvals invalidated."
        }
    }

    fun simulateConflict() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            enterDeveloperSandboxSync()
            consentSessionRepository.requestManualVersionReconciliation(uiState.value.profile, uiState.value.connectionState)
            feedbackFlow.value = "Developer Mode: Version divergence simulated. Reconciliation prompt surfaced."
        }
    }

    fun simulateImmediateWithdrawal() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            enterDeveloperSandboxSync()
            withdrawConsent("Developer solo test withdrawal simulation")
            feedbackFlow.value = "Developer Mode: Consent withdrawn immediately offline."
        }
    }

    fun simulateDeveloperCatalogueScenario(scenario: DeveloperCatalogueScenario) {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            val (profile, conn, selfie) = if (!uiState.value.isSessionAccessUnlocked || !developerSandboxActiveFlow.value) {
                performSimulateFullUnlock()
            } else {
                Triple(uiState.value.profile, uiState.value.connectionState, uiState.value.selfieState)
            }
            consentSessionRepository.simulateDeveloperCatalogueScenario(
                scenario = scenario,
                profile = profile,
                connectionState = conn,
                selfieState = selfie
            )
            storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
            feedbackFlow.value = "Developer Mode: ${scenario.label}"
        }
    }

    fun exitDeveloperMode() {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        viewModelScope.launch {
            selfieConfirmationRepository.clearSessionSelfie()
            selfieConfirmationRepository.setSandboxMode(false)
            partnerConnectionRepository.disconnectSession()
            consentSessionRepository.setSandboxMode(false)
            profileRepository.setSandboxMode(false)
            developerSandboxActiveFlow.value = false
            storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
            feedbackFlow.value = "Exited Developer Mode. Production data preserved."
        }
    }

    fun wipeAllLocalData() {
        viewModelScope.launch {
            if (developerSandboxActiveFlow.value) {
                // Clear simulated selfie state, restore the genuine state, then clear it
                // as part of the user's explicit full-data wipe.
                selfieConfirmationRepository.clearSessionSelfie()
                selfieConfirmationRepository.setSandboxMode(false)
                consentSessionRepository.setSandboxMode(false)
                profileRepository.setSandboxMode(false)
                developerSandboxActiveFlow.value = false
            }
            selfieConfirmationRepository.clearSessionSelfie()
            partnerConnectionRepository.disconnectSession()
            consentSessionRepository.resetSessionData()
            profileRepository.clearProfileAndLegal()
            settingsRepository.resetDefaults()
            appLockedOnResumeFlow.value = false
            launcherAppearanceManager.applyPreset(LauncherAppearancePreset.DEFAULT)
            storageInventoryFlow.value = consentSessionRepository.inspectLocalStorage()
            feedbackFlow.value = "All encrypted profiles, photos, versions, and app-private exports deleted."
        }
    }

    private data class UiOverlaySnapshot(
        val feedback: String?,
        val previewTheme: AppThemeId?,
        val launchSplashDismissed: Boolean,
        val privateSelectionMode: Boolean,
        val developerSandboxActive: Boolean,
        val appLockedOnResume: Boolean
    )

    private data class UserPrefsSnapshot(
        val profile: ParticipantProfile,
        val legalConsent: LegalConsentState,
        val settings: PrivacySettings,
        val readinessItems: List<DeviceReadinessItem>,
        val essentialGranted: Boolean
    )

    private data class SessionSnapshot(
        val connection: PartnerConnectionState,
        val selfie: JointSelfieState,
        val session: ConsentSessionState,
        val params: List<ConsentParameter>,
        val events: List<TimelineEvent>
    )

    private data class EvidenceSnapshot(
        val versions: List<SessionRecordVersion>,
        val reports: List<ConsentReport>,
        val integritySnapshot: TimeIntegritySnapshot,
        val deviceKeyMetadata: DeviceKeyMetadata,
        val storageInventory: LocalStorageInventory
    )

    companion object {
        const val LAUNCH_SPLASH_DURATION_MS = 5_000L

        fun provideFactory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ConsentMateViewModel(
                        profileRepository = container.profileRepository,
                        settingsRepository = container.settingsRepository,
                        deviceReadinessRepository = container.deviceReadinessRepository,
                        deviceLocationService = container.deviceLocationService,
                        partnerConnectionRepository = container.partnerConnectionRepository,
                        bluetoothTransportService = container.bluetoothTransportService,
                        selfieConfirmationRepository = container.selfieConfirmationRepository,
                        consentSessionRepository = container.consentSessionRepository,
                        cryptographicSigningService = container.cryptographicSigningService,
                        reportDocumentExporter = container.reportDocumentExporter,
                        launcherAppearanceManager = container.launcherAppearanceManager
                    ) as T
                }
            }
    }
}
