package com.example.data.repository

import com.example.data.local.LocalEncryptedStorageManager
import com.example.data.service.BluetoothSessionCipher
import com.example.domain.model.ActivityCondition
import com.example.domain.model.AgreementStatus
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentReport
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.ConsentValidationService
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.CustomActivityValidator
import com.example.domain.model.DeveloperCatalogueScenario
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.JointSelfieState
import com.example.domain.model.LocalStorageInventory
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.ReconciliationStatus
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionRecordVersion
import com.example.domain.model.StandardIntimacyCatalogue
import com.example.domain.model.TimeIntegritySnapshot
import com.example.domain.model.TimelineEvent
import com.example.domain.model.TimelineEventType
import com.example.domain.repository.BluetoothTransportService
import com.example.domain.repository.ConsentSessionRepository
import com.example.domain.repository.CryptographicSigningService
import com.example.domain.repository.IncomingParameterSyncEvent
import com.example.domain.repository.IncomingParameterSyncEnvelope
import com.example.domain.repository.ReportDocumentExporter
import com.example.domain.repository.TimeAndIntegrityService
import com.example.ui.developer.DeveloperModeConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class LocalConsentSessionRepository(
    private val timeAndIntegrityService: TimeAndIntegrityService,
    private val bluetoothTransport: BluetoothTransportService,
    private val encryptedStorage: LocalEncryptedStorageManager,
    private val signingService: CryptographicSigningService,
    private val reportExporter: ReportDocumentExporter,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : ConsentSessionRepository {

    private val initialTimestamp = System.currentTimeMillis()
    private val defaultParams = defaultParameters(initialTimestamp)

    private val _sessionState = MutableStateFlow(
        ConsentSessionState(
            currentCanonicalParameterDigest = computeCanonicalDigest(
                parameters = defaultParams,
                localInstallationId = "",
                partnerInstallationId = ""
            )
        )
    )
    override val sessionState: StateFlow<ConsentSessionState> = _sessionState.asStateFlow()

    private val _parameters = MutableStateFlow(defaultParams)
    override val parameters: StateFlow<List<ConsentParameter>> = _parameters.asStateFlow()

    private val _latestIntegritySnapshot = MutableStateFlow(
        timeAndIntegrityService.captureSnapshot(
            profile = ParticipantProfile(),
            bluetoothInterruptionCount = 0,
            clockSkewMillis = null
        )
    )
    override val latestIntegritySnapshot: StateFlow<TimeIntegritySnapshot> =
        _latestIntegritySnapshot.asStateFlow()

    private val _timelineEvents = MutableStateFlow(
        listOf(
            createTimelineEvent(
                type = TimelineEventType.SESSION,
                title = "Local Workspace Initialized",
                detail = "Prepared offline session workspace with monotonic and UTC time tracking.",
                isSimulated = false,
                hasDiscrepancy = false,
                verificationTag = "LOCAL-INIT",
                snapshot = _latestIntegritySnapshot.value,
                profile = ParticipantProfile()
            )
        )
    )
    override val timelineEvents: StateFlow<List<TimelineEvent>> = _timelineEvents.asStateFlow()

    private val _recordVersions = MutableStateFlow<List<SessionRecordVersion>>(emptyList())
    override val recordVersions: StateFlow<List<SessionRecordVersion>> = _recordVersions.asStateFlow()

    private val _reports = MutableStateFlow<List<ConsentReport>>(emptyList())
    override val reports: StateFlow<List<ConsentReport>> = _reports.asStateFlow()

    @Volatile
    private var lastKnownLocalInstallId: String = ""

    @Volatile
    private var lastKnownPartnerInstallId: String = ""

    @Volatile
    private var lastKnownPartnerSigningPublicKeyBase64: String = ""

    @Volatile
    private var lastKnownPartnerSigningKeyFingerprint: String = ""

    @Volatile
    private var sandboxActive: Boolean = false

    private val lastPartnerVoteTimestampMs = mutableMapOf<String, Long>()

    private fun activeStorageFile(): String =
        if (sandboxActive) SANDBOX_STORAGE_FILE else WORKSPACE_STORAGE_FILE

    init {
        restoreWorkspaceState()
        scope.launch {
            bluetoothTransport.incomingParameterSyncStream.collect { envelope ->
                handleIncomingPartnerSync(envelope)
            }
        }
    }

    override fun setSandboxMode(enabled: Boolean) {
        if (enabled && !DeveloperModeConfig.isDeveloperModeAllowed()) return
        if (sandboxActive == enabled) return
        if (enabled) {
            sandboxActive = true
            reportExporter.setSandboxMode(true)
            lastPartnerVoteTimestampMs.clear()
            // Sandbox has its own workspace identity and must not inherit production pairing.
            lastKnownLocalInstallId = ""
            lastKnownPartnerInstallId = ""
            lastKnownPartnerSigningPublicKeyBase64 = ""
            lastKnownPartnerSigningKeyFingerprint = ""
            resetInMemoryWorkspaceState(title = "Developer Sandbox Workspace", detail = "Isolated sandbox workspace active; production data preserved separately.")
        } else {
            reportExporter.setSandboxMode(false)
            runCatching { encryptedStorage.deleteFile(SANDBOX_STORAGE_FILE) }
            sandboxActive = false
            lastPartnerVoteTimestampMs.clear()
            lastKnownLocalInstallId = ""
            lastKnownPartnerInstallId = ""
            lastKnownPartnerSigningPublicKeyBase64 = ""
            lastKnownPartnerSigningKeyFingerprint = ""
            resetInMemoryWorkspaceState(title = "Local Workspace Initialized", detail = "Prepared offline session workspace with monotonic and UTC time tracking.")
            restoreWorkspaceState()
        }
    }

    override fun linkPartnerName(name: String) {
        val cleanName = name.ifBlank { "No Partner Linked" }
        _sessionState.update { it.copy(partnerDisplayName = cleanName) }
    }

    override fun isTrustedIncomingPartnerIdentity(
        installationId: String?,
        signingPublicKeyBase64: String?,
        signingKeyFingerprint: String?
    ): Boolean {
        val current = bluetoothTransport.connectionState.value
        if (!current.isAuthenticated) return false
        val summary = current.partnerSummary ?: return false
        val incomingId = installationId?.takeIf { it.isNotBlank() } ?: return false
        val incomingKey = signingPublicKeyBase64?.takeIf { it.isNotBlank() } ?: return false
        val incomingFingerprint = signingKeyFingerprint?.takeIf { it.isNotBlank() } ?: return false
        val computedFingerprint = BluetoothSessionCipher.publicKeySha256(incomingKey) ?: return false
        fun matchesComputedFingerprint(candidate: String): Boolean = when (candidate.length) {
            64 -> candidate.equals(computedFingerprint, ignoreCase = true)
            24 -> computedFingerprint.startsWith(candidate, ignoreCase = true)
            else -> false
        }
        return incomingId == lastKnownPartnerInstallId &&
            incomingKey == lastKnownPartnerSigningPublicKeyBase64 &&
            matchesComputedFingerprint(incomingFingerprint) &&
            matchesComputedFingerprint(lastKnownPartnerSigningKeyFingerprint) &&
            summary.installationId == incomingId &&
            summary.signingPublicKeyBase64 == incomingKey &&
            summary.signingPublicKeySha256?.let(::matchesComputedFingerprint) == true &&
            WorkspaceSerializer.isValidTrustedPartnerSigningKey(incomingKey, lastKnownPartnerSigningKeyFingerprint)
    }

    override fun syncParticipantContext(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        if (rejectUnexpectedPartnerInstallation(profile, connectionState)) return
        updateKnownIds(profile, connectionState)
        val partnerName = connectionState.partnerSummary?.displayName
        if (connectionState.isAuthenticated && !partnerName.isNullOrBlank()) {
            _sessionState.update { it.copy(partnerDisplayName = partnerName) }
        } else if (!connectionState.sessionLockedToTwoParticipants) {
            _sessionState.update { it.copy(partnerDisplayName = "No Partner Linked") }
        }
        refreshCanonicalDigest()
        // Persist the authenticated partner key binding immediately, before any
        // parameter edit or confirmation can happen to trigger a later save.
        persistWorkspaceState()
    }

    override fun onConnectionLostDuringSession(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        if (_sessionState.value.requiresReconciliation &&
            _sessionState.value.reconciliationStatus == ReconciliationStatus.AWAITING_PARTNER_SYNC
        ) {
            // A prior save may have failed. Repeated disconnect notifications are a
            // safe opportunity to retry the durable lock rather than returning silently.
            if (!persistWorkspaceState()) {
                recordTimelineEvent(
                    type = TimelineEventType.INTEGRITY,
                    title = "Reconciliation Lock Persistence Still Failing",
                    detail = "The workspace remains locked in memory, but encrypted storage has not confirmed a durable reconciliation lock. Avoid force-closing the app until storage recovery succeeds.",
                    hasDiscrepancy = true,
                    verificationTag = "BT-DROP-PERSISTENCE-FAILED",
                    profile = profile,
                    connectionState = connectionState
                )
            }
            return
        }
        _sessionState.update {
            it.copy(
                requiresReconciliation = true,
                reconciliationStatus = ReconciliationStatus.AWAITING_PARTNER_SYNC
            )
        }
        recordTimelineEvent(
            type = TimelineEventType.CONNECTION,
            title = "Bluetooth Link Dropped — Edits Paused",
            detail = "Shared parameter edits and confirmations paused until reconnection and version reconciliation complete. Offline withdrawal remains enabled.",
            hasDiscrepancy = true,
            verificationTag = "BT-DROP-PAUSE",
            profile = profile,
            connectionState = connectionState
        )
        // Persist the lock before any process death can erase the reconciliation requirement.
        if (!persistWorkspaceState()) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Reconciliation Lock Persistence Failed",
                detail = "The session is paused in memory, but encrypted storage did not confirm a durable reconciliation lock. Avoid force-closing the app until storage recovery succeeds.",
                hasDiscrepancy = true,
                verificationTag = "BT-DROP-PERSISTENCE-FAILED",
                profile = profile,
                connectionState = connectionState
            )
        }
    }

    override fun onConnectionReauthenticatedNeedReconcile(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        if (rejectUnexpectedPartnerInstallation(profile, connectionState)) return
        lastKnownLocalInstallId = profile.installationId
        lastKnownPartnerInstallId = connectionState.partnerSummary?.installationId ?: lastKnownPartnerInstallId
        val currentDigest = refreshCanonicalDigest()
        _sessionState.update {
            it.copy(
                requiresReconciliation = true,
                reconciliationStatus = ReconciliationStatus.AWAITING_PARTNER_SYNC
            )
        }
        // Commit the pending state before network I/O. A crash or failed write after this
        // point must not make a reconnect appear reconciled on the next launch.
        if (!persistWorkspaceState()) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Reconciliation State Persistence Failed",
                detail = "The pending reconciliation lock could not be confirmed in encrypted storage. Version snapshot delivery was withheld until durable local state can be saved.",
                hasDiscrepancy = true,
                verificationTag = "RECONCILE-PERSISTENCE-FAILED",
                profile = profile,
                connectionState = connectionState
            )
            return
        }
        val snapshotSent = bluetoothTransport.sendVersionSyncSnapshot(
            sessionId = _sessionState.value.sessionId,
            versionNumber = _sessionState.value.currentVersionNumber,
            status = _sessionState.value.status,
            withdrawalReason = _sessionState.value.withdrawalReason,
            canonicalDigest = currentDigest,
            parameters = _parameters.value
        )
        if (!snapshotSent) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Reconciliation Snapshot Delivery Pending",
                detail = "The authenticated reconnect did not accept the current version snapshot. Shared edits remain paused; retry reconciliation before resuming.",
                hasDiscrepancy = true,
                verificationTag = "RECONCILE-SNAPSHOT-DELIVERY-PENDING",
                profile = profile,
                connectionState = connectionState
            )
        }
        persistWorkspaceState()
    }

    override fun requestManualVersionReconciliation(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        onConnectionReauthenticatedNeedReconcile(profile, connectionState)
    }

    override fun refreshIntegritySnapshot(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        val snap = timeAndIntegrityService.captureSnapshot(
            profile = profile,
            bluetoothInterruptionCount = connectionState.bluetoothInterruptionCount,
            clockSkewMillis = connectionState.clockSkewMillis
        )
        _latestIntegritySnapshot.value = snap
    }

    override fun startOrResumeSession(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        val currentStatus = _sessionState.value.status
        if (currentStatus == SessionLifecycleStatus.WITHDRAWN ||
            currentStatus == SessionLifecycleStatus.ENDED
        ) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Terminal Session Cannot Be Reactivated",
                detail = "A withdrawn or ended session cannot be resumed. Start a separate session after the existing session has been closed.",
                hasDiscrepancy = true,
                verificationTag = "TERMINAL-SESSION-REACTIVATION-BLOCKED",
                profile = profile,
                connectionState = connectionState
            )
            persistWorkspaceState()
            return
        }
        val now = System.currentTimeMillis()
        val wasPaused = currentStatus == SessionLifecycleStatus.PAUSED
        _sessionState.update {
            it.copy(
                status = SessionLifecycleStatus.ACTIVE,
                startedAtMillis = it.startedAtMillis ?: now,
                lastCheckInMillis = now
            )
        }
        recordTimelineEvent(
            type = TimelineEventType.SESSION,
            title = if (wasPaused) "Session Resumed" else "Session Started",
            detail = "Mutual session marked active on device. Prior confirmations remain unverified until re-confirmed.",
            isSimulated = false,
            verificationTag = if (wasPaused) "RESUMED" else "STARTED",
            profile = profile,
            connectionState = connectionState
        )
        persistWorkspaceState()
    }

    override fun pauseSession(
        reason: String,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        val status = _sessionState.value.status
        if (status == SessionLifecycleStatus.WITHDRAWN || status == SessionLifecycleStatus.ENDED) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Terminal Session Pause Ignored",
                detail = "A withdrawn or ended session cannot transition back to a paused state.",
                hasDiscrepancy = true,
                verificationTag = "TERMINAL-SESSION-TRANSITION-BLOCKED",
                profile = profile,
                connectionState = connectionState
            )
            persistWorkspaceState()
            return
        }
        _sessionState.update { it.copy(status = SessionLifecycleStatus.PAUSED) }
        recordTimelineEvent(
            type = TimelineEventType.SESSION,
            title = "Session Paused",
            detail = reason,
            verificationTag = "PAUSED",
            profile = profile,
            connectionState = connectionState
        )
        persistWorkspaceState()
    }

    override fun endSession(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        val status = _sessionState.value.status
        if (status == SessionLifecycleStatus.WITHDRAWN || status == SessionLifecycleStatus.ENDED) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Terminal Session End Transition Ignored",
                detail = if (status == SessionLifecycleStatus.WITHDRAWN) {
                    "The withdrawal state remains authoritative; ending the UI workflow cannot replace or erase the withdrawal record."
                } else {
                    "The session is already ended. Repeated end actions do not create another lifecycle transition."
                },
                hasDiscrepancy = false,
                verificationTag = "TERMINAL-SESSION-TRANSITION-BLOCKED",
                profile = profile,
                connectionState = connectionState
            )
            persistWorkspaceState()
            return
        }
        _sessionState.update {
            it.copy(
                status = SessionLifecycleStatus.ENDED,
                localParametersConfirmed = false,
                partnerParametersConfirmed = false,
                localConfirmedDigest = null,
                partnerConfirmedDigest = null
            )
        }
        recordTimelineEvent(
            type = TimelineEventType.SESSION,
            title = "Session Concluded",
            detail = "Session closed. Retained version history is tamper-evident, not immutable; exported drafts remain available locally.",
            verificationTag = "ENDED",
            profile = profile,
            connectionState = connectionState
        )
        appendImmutableVersion(
            changeSummary = "Session ended locally. Final parameter confirmations invalidated.",
            isWithdrawal = false,
            confirmedByLocal = false,
            confirmedByPartner = false,
            selfieSha256 = null,
            profile = profile,
            connectionState = connectionState
        )
        persistWorkspaceState()
    }

    override fun recordMutualCheckIn(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        val now = System.currentTimeMillis()
        _sessionState.update {
            it.copy(
                lastCheckInMillis = now,
                checkInCount = it.checkInCount + 1
            )
        }
        recordTimelineEvent(
            type = TimelineEventType.CONFIRMATION,
            title = "Mutual Check-In Recorded",
            detail = "Ongoing clarity check-in #${_sessionState.value.checkInCount} logged with UTC & location snapshot.",
            verificationTag = "CHECK-IN",
            profile = profile,
            connectionState = connectionState
        )
    }

    override fun setLocalParameterVote(
        parameterId: String,
        vote: ParameterParticipantVote,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ) {
        if (!canMutateSharedParameters(connectionState, selfieState)) return
        updateKnownIds(profile, connectionState)
        val now = System.currentTimeMillis()
        var targetParam: ConsentParameter? = null

        _parameters.update { list ->
            list.map { item ->
                if (item.id == parameterId) {
                    val updated = item.copy(
                        localVote = vote,
                        hasLocalResponded = true,
                        updatedAtMillis = now
                    )
                    targetParam = updated
                    updated
                } else {
                    item
                }
            }
        }

        targetParam?.let { changed ->
            invalidateFinalConfirmations()
            refreshCanonicalDigest()
            bluetoothTransport.sendParameterVote(_sessionState.value.sessionId, changed.id, vote, changed.note)
            recordTimelineEvent(
                type = TimelineEventType.PARAMETER,
                title = "Local Response: ${changed.title}",
                detail = "Local participant selected ${vote.label} (status: ${changed.statusLabelWithConditions}). Prior final confirmations cleared.",
                verificationTag = "PARAM-${vote.name}",
                profile = profile,
                connectionState = connectionState
            )
            appendImmutableVersion(
                changeSummary = "Activity '${changed.title}' updated to ${changed.status.label} (local: ${vote.label})",
                isWithdrawal = false,
                confirmedByLocal = false,
                confirmedByPartner = false,
                selfieSha256 = selfieState.imageSha256,
                profile = profile,
                connectionState = connectionState
            )
            persistWorkspaceState()
        }
    }

    override fun updateParameterNote(
        parameterId: String,
        note: String,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ) {
        if (!canMutateSharedParameters(connectionState, selfieState)) return
        updateKnownIds(profile, connectionState)
        val now = System.currentTimeMillis()
        var changedParam: ConsentParameter? = null
        _parameters.update { list ->
            list.map { item ->
                if (item.id == parameterId) {
                    val updated = item.copy(note = note, updatedAtMillis = now)
                    changedParam = updated
                    updated
                } else {
                    item
                }
            }
        }
        changedParam?.let { changed ->
            invalidateFinalConfirmations()
            refreshCanonicalDigest()
            bluetoothTransport.sendParameterVote(_sessionState.value.sessionId, changed.id, changed.localVote, changed.note)
            appendImmutableVersion(
                changeSummary = "Updated clarifying note on '${changed.title}'",
                isWithdrawal = false,
                confirmedByLocal = false,
                confirmedByPartner = false,
                selfieSha256 = selfieState.imageSha256,
                profile = profile,
                connectionState = connectionState
            )
            persistWorkspaceState()
        }
    }

    override fun addCustomParameter(
        category: ConsentParameterCategory,
        title: String,
        description: String,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ) {
        addCustomParameterResult(
            category = category,
            title = title,
            description = description,
            flagDiscussFirst = false,
            profile = profile,
            connectionState = connectionState,
            selfieState = selfieState
        )
    }

    override fun addCustomParameterResult(
        category: ConsentParameterCategory,
        title: String,
        description: String,
        flagDiscussFirst: Boolean,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ): Result<ConsentParameter> {
        if (!canMutateSharedParameters(connectionState, selfieState)) {
            return Result.failure(IllegalStateException("Session controls are currently paused or locked."))
        }
        val validation = CustomActivityValidator.validate(title, description)
        if (!validation.isValid) {
            return Result.failure(IllegalArgumentException(validation.errorMessage ?: "Invalid custom agreement wording."))
        }

        updateKnownIds(profile, connectionState)
        val now = System.currentTimeMillis()
        val nextVersion = _sessionState.value.currentVersionNumber + 1
        val initialLocalVote = if (flagDiscussFirst) ParameterParticipantVote.DISCUSS_FIRST else ParameterParticipantVote.NOT_DECIDED
        val newParam = ConsentParameter(
            id = "custom-${UUID.randomUUID().toString().take(8)}",
            category = category,
            title = title.trim(),
            description = description.trim().ifBlank { "Participant-entered custom agreement recorded separately from the standard catalogue." },
            localVote = initialLocalVote,
            partnerVote = ParameterParticipantVote.NOT_DECIDED,
            updatedAtMillis = now,
            versionIntroduced = nextVersion,
            hasLocalResponded = flagDiscussFirst,
            hasPartnerResponded = false,
            isStandardCatalogueItem = false,
            conditions = emptyList()
        )
        _parameters.update { it + newParam }
        invalidateFinalConfirmations()
        refreshCanonicalDigest()
        bluetoothTransport.sendCustomParameterAdded(_sessionState.value.sessionId, newParam)

        recordTimelineEvent(
            type = TimelineEventType.PARAMETER,
            title = "Custom Agreement Added: ${newParam.title}",
            detail = "Added under ${category.title} (v$nextVersion). Stored separately from standard catalogue; requires independent responses from both participants.",
            verificationTag = "CUSTOM-ADD",
            profile = profile,
            connectionState = connectionState
        )
        appendImmutableVersion(
            changeSummary = "Added custom agreement '${newParam.title}' (v$nextVersion)",
            isWithdrawal = false,
            confirmedByLocal = false,
            confirmedByPartner = false,
            selfieSha256 = selfieState.imageSha256,
            profile = profile,
            connectionState = connectionState
        )
        persistWorkspaceState()
        return Result.success(newParam)
    }

    override fun addActivityCondition(
        parameterId: String,
        type: ConditionType,
        description: String,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ): Result<ActivityCondition> {
        if (!canMutateSharedParameters(connectionState, selfieState)) {
            return Result.failure(IllegalStateException("Session controls are currently paused or locked."))
        }
        val validation = ConsentValidationService.validateCondition(type, description)
        if (!validation.isValid) {
            return Result.failure(IllegalArgumentException(validation.errorMessage ?: "Enter specific wording for this custom condition."))
        }
        val cleanDesc = description.trim().ifBlank { type.defaultGuidance }
        updateKnownIds(profile, connectionState)
        val now = System.currentTimeMillis()
        val cond = ActivityCondition(
            id = "cond-${UUID.randomUUID().toString().take(8)}",
            type = type,
            description = cleanDesc,
            proposedByLocal = true,
            localAck = ConditionAckStatus.ACKNOWLEDGED,
            partnerAck = ConditionAckStatus.PENDING,
            updatedAtMillis = now
        )
        var targetTitle = ""
        _parameters.update { list ->
            list.map { item ->
                if (item.id == parameterId) {
                    targetTitle = item.title
                    item.copy(conditions = item.conditions + cond, updatedAtMillis = now)
                } else item
            }
        }
        if (targetTitle.isBlank()) {
            return Result.failure(IllegalArgumentException("Activity not found in catalogue."))
        }

        invalidateFinalConfirmations()
        refreshCanonicalDigest()
        bluetoothTransport.sendActivityConditionAdded(_sessionState.value.sessionId, parameterId, cond)

        recordTimelineEvent(
            type = TimelineEventType.PARAMETER,
            title = "Condition Attached: $targetTitle",
            detail = "${type.label} — '${cond.description}'. Requires mutual acknowledgement before finalisation.",
            verificationTag = "COND-ADD",
            profile = profile,
            connectionState = connectionState
        )
        appendImmutableVersion(
            changeSummary = "Attached condition '${type.label}' on '$targetTitle'",
            isWithdrawal = false,
            confirmedByLocal = false,
            confirmedByPartner = false,
            selfieSha256 = selfieState.imageSha256,
            profile = profile,
            connectionState = connectionState
        )
        persistWorkspaceState()
        return Result.success(cond)
    }

    override fun respondToActivityCondition(
        parameterId: String,
        conditionId: String,
        ack: ConditionAckStatus,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ) {
        if (!canMutateSharedParameters(connectionState, selfieState)) return
        updateKnownIds(profile, connectionState)
        val now = System.currentTimeMillis()
        var targetTitle = ""
        var condLabel = ""
        _parameters.update { list ->
            list.map { item ->
                if (item.id == parameterId) {
                    targetTitle = item.title
                    item.copy(
                        conditions = item.conditions.map { c ->
                            if (c.id == conditionId) {
                                condLabel = c.type.label
                                c.copy(localAck = ack, updatedAtMillis = now)
                            } else c
                        },
                        updatedAtMillis = now
                    )
                } else item
            }
        }
        if (targetTitle.isBlank() || condLabel.isBlank()) return

        invalidateFinalConfirmations()
        refreshCanonicalDigest()
        bluetoothTransport.sendActivityConditionAck(_sessionState.value.sessionId, parameterId, conditionId, ack)

        recordTimelineEvent(
            type = TimelineEventType.PARAMETER,
            title = "Condition ${ack.label}: $targetTitle",
            detail = "Local participant marked '$condLabel' as ${ack.label}.",
            verificationTag = "COND-${ack.name}",
            profile = profile,
            connectionState = connectionState
        )
        appendImmutableVersion(
            changeSummary = "Updated condition '$condLabel' on '$targetTitle' -> ${ack.label}",
            isWithdrawal = false,
            confirmedByLocal = false,
            confirmedByPartner = false,
            selfieSha256 = selfieState.imageSha256,
            profile = profile,
            connectionState = connectionState
        )
        persistWorkspaceState()
    }

    override fun confirmFinalParametersLocally(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ): Result<SessionRecordVersion> {
        val gate = ConsentFinalisationEvaluator.evaluate(
            parameters = _parameters.value,
            sessionState = _sessionState.value,
            connectionState = connectionState,
            selfieState = selfieState
        )
        if (!gate.canConfirmLocally) {
            val message = if (gate.outstandingActivities.isNotEmpty()) {
                val outstandingDetail = gate.outstandingActivities.joinToString("; ") { item ->
                    "${item.title} [${item.formatPendingParticipants("Local", "Partner")}]"
                }
                "${ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE} Outstanding: $outstandingDetail."
            } else {
                gate.summaryMessage
            }
            return Result.failure(IllegalStateException(message))
        }

        updateKnownIds(profile, connectionState)
        val now = System.currentTimeMillis()
        val canonicalDigest = refreshCanonicalDigest()

        // Ensure there is an immutable version representing this exact parameter state.
        // Confirming an already-created unconfirmed version signs that exact version rather than bumping vN+1.
        val currentLatest = _recordVersions.value.firstOrNull()
        val targetVersion = if (currentLatest == null || currentLatest.canonicalParameterDigest != canonicalDigest) {
            appendImmutableVersion(
                changeSummary = "Committed parameter snapshot for mutual confirmation",
                isWithdrawal = false,
                confirmedByLocal = false,
                confirmedByPartner = false,
                selfieSha256 = selfieState.imageSha256,
                profile = profile,
                connectionState = connectionState
            )
        } else {
            currentLatest
        }

        val sessionId = _sessionState.value.sessionId
        val signingPayload = "$sessionId|${targetVersion.versionNumber}|$canonicalDigest".toByteArray(Charsets.UTF_8)
        val localSig = signingService.signConfirmationPayload(signingPayload)
            ?: return Result.failure(
                IllegalStateException("Android Keystore signing is unavailable. The confirmation was not recorded.")
            )

        val updatedVersion = targetVersion.copy(
            confirmedByLocal = true,
            localConfirmTimestampMillis = now,
            localSignatureBase64 = localSig.signatureBase64,
            localSignerKeySha256 = localSig.publicKeySha256
        )
        _recordVersions.update { list ->
            list.map { if (it.versionNumber == updatedVersion.versionNumber) updatedVersion else it }
        }

        _sessionState.update {
            it.copy(
                localParametersConfirmed = true,
                localConfirmedDigest = canonicalDigest,
                currentVersionNumber = updatedVersion.versionNumber,
                latestRecordSha256 = updatedVersion.recordSha256
            )
        }

        bluetoothTransport.sendParameterFinalConfirmation(
            sessionId = sessionId,
            confirmed = true,
            versionNumber = updatedVersion.versionNumber,
            canonicalDigest = canonicalDigest,
            signatureBase64 = localSig.signatureBase64,
            signerPublicKeyBase64 = localSig.publicKeyBase64,
            signerKeySha256 = localSig.publicKeySha256
        )

        recordTimelineEvent(
            type = TimelineEventType.VERSION,
            title = "Local Participant Confirmed Parameter Version v${updatedVersion.versionNumber}",
            detail = "Signed digest ${canonicalDigest.take(16)} with Android Keystore ECDSA (${localSig.publicKeySha256.take(16)}).",
            verificationTag = "CONFIRM-V${updatedVersion.versionNumber}",
            profile = profile,
            connectionState = connectionState
        )
        persistWorkspaceState()
        return Result.success(updatedVersion)
    }

    override fun withdrawConsentLocally(
        reason: String,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ) {
        if (_sessionState.value.status == SessionLifecycleStatus.WITHDRAWN) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Duplicate Local Withdrawal Ignored",
                detail = "This session is already withdrawn. The existing withdrawal record was preserved without creating a duplicate version.",
                hasDiscrepancy = false,
                verificationTag = "DUPLICATE-WITHDRAWAL-IGNORED",
                profile = profile,
                connectionState = connectionState
            )
            persistWorkspaceState()
            return
        }
        updateKnownIds(profile, connectionState)
        val cleanReason = reason.trim().ifBlank { "Participant exercised right to withdraw consent." }
        val now = System.currentTimeMillis()

        // Mark any previously agreed parameters as withdrawn immediately, even offline.
        // Never requires partner approval or an active Bluetooth socket.
        _parameters.update { list ->
            list.map { item ->
                if (item.localVote == ParameterParticipantVote.AGREE) {
                    item.copy(localVote = ParameterParticipantVote.DO_NOT_AGREE, updatedAtMillis = now)
                } else {
                    item
                }
            }
        }
        val newDigest = refreshCanonicalDigest()

        _sessionState.update {
            it.copy(
                status = SessionLifecycleStatus.WITHDRAWN,
                localParametersConfirmed = false,
                partnerParametersConfirmed = false,
                localConfirmedDigest = null,
                partnerConfirmedDigest = null,
                currentCanonicalParameterDigest = newDigest,
                withdrawalReason = cleanReason
            )
        }

        // Commit the withdrawal and its evidence record before attempting network delivery.
        // A Bluetooth send failure must never delay or roll back the local withdrawal.
        recordTimelineEvent(
            type = TimelineEventType.WITHDRAWAL,
            title = "Consent Withdrawn Immediately",
            detail = "$cleanReason — Effective immediately on this device, including while offline. All prior parameter confirmations invalidated.",
            hasDiscrepancy = false,
            verificationTag = "WITHDRAWN",
            profile = profile,
            connectionState = connectionState
        )

        appendImmutableVersion(
            changeSummary = "Consent withdrawn locally: $cleanReason",
            isWithdrawal = true,
            confirmedByLocal = false,
            confirmedByPartner = false,
            selfieSha256 = selfieState.imageSha256,
            profile = profile,
            connectionState = connectionState
        )
        if (!persistWorkspaceState()) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Withdrawal Persistence Could Not Be Confirmed",
                detail = "Withdrawal is applied in the current process, but encrypted workspace storage did not confirm a durable write. Partner notification was withheld; preserve the app state and retry storage recovery before closing the app.",
                hasDiscrepancy = true,
                verificationTag = "WITHDRAWAL-PERSISTENCE-FAILED",
                profile = profile,
                connectionState = connectionState
            )
            return
        }

        // Direct delivery is only an attempt; a successful transport write is not proof
        // of partner receipt. Reconciliation remains necessary after any interruption.
        val withdrawalSent = bluetoothTransport.sendConsentWithdrawal(
            _sessionState.value.sessionId,
            cleanReason
        )
        if (!withdrawalSent) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Partner Withdrawal Notification Not Confirmed",
                detail = "The local withdrawal is committed and effective on this device. Bluetooth did not confirm transmission; partner state must be reconciled after an authenticated reconnection.",
                hasDiscrepancy = true,
                verificationTag = "WITHDRAWAL-DELIVERY-PENDING",
                profile = profile,
                connectionState = bluetoothTransport.connectionState.value
            )
            persistWorkspaceState()
        }
    }

    private fun handleIncomingPartnerSync(envelope: IncomingParameterSyncEnvelope) {
        val event = envelope.event
        val activeSessionId = _sessionState.value.sessionId
        if (envelope.sessionId.isNullOrBlank() || envelope.sessionId != activeSessionId) {
            val rejectedProfile = ParticipantProfile(installationId = lastKnownLocalInstallId)
            val rejectedConnection = bluetoothTransport.connectionState.value
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Rejected Stale Bluetooth Session Update",
                detail = "Discarded a queued partner update because its authenticated consent-session ID did not match the active local session.",
                hasDiscrepancy = true,
                verificationTag = "QUEUED-EVENT-SESSION-MISMATCH",
                profile = rejectedProfile,
                connectionState = rejectedConnection
            )
            persistWorkspaceState()
            return
        }
        val emptyProfile = ParticipantProfile(installationId = lastKnownLocalInstallId)
        val conn = bluetoothTransport.connectionState.value
        val receiptPartnerId = envelope.authenticatedPartnerInstallationId
        val receiptPartnerKey = envelope.authenticatedPartnerSigningPublicKeyBase64
        val receiptFingerprint = envelope.authenticatedPartnerSigningKeyFingerprint
        // Receipt identity is captured at authenticated socket dispatch, not read later
        // from mutable connection state after a disconnect/reconnect.
        if (receiptPartnerId != null) {
            val receiptIdentityValid = receiptPartnerId.isNotBlank() &&
                !receiptPartnerKey.isNullOrBlank() &&
                !receiptFingerprint.isNullOrBlank() &&
                WorkspaceSerializer.isValidTrustedPartnerSigningKey(receiptPartnerKey, receiptFingerprint)
            val noPartnerBoundYet = lastKnownPartnerInstallId.isBlank() &&
                lastKnownPartnerSigningPublicKeyBase64.isBlank() &&
                lastKnownPartnerSigningKeyFingerprint.isBlank()
            if (noPartnerBoundYet && receiptIdentityValid && conn.isAuthenticated &&
                conn.partnerSummary?.installationId == receiptPartnerId &&
                conn.partnerSummary?.signingPublicKeyBase64 == receiptPartnerKey &&
                conn.partnerSummary?.signingPublicKeySha256.equals(receiptFingerprint, ignoreCase = true)
            ) {
                // First authenticated receipt may establish the initial trusted binding,
                // but only while the same authenticated peer is still the active connection.
                updateKnownIds(emptyProfile, conn)
                persistWorkspaceState()
            }
            val receiptBindingMismatch = !receiptIdentityValid ||
                receiptPartnerId != lastKnownPartnerInstallId ||
                receiptPartnerKey != lastKnownPartnerSigningPublicKeyBase64 ||
                !receiptFingerprint.equals(lastKnownPartnerSigningKeyFingerprint, ignoreCase = true)
            if (receiptBindingMismatch) {
                recordTimelineEvent(
                    type = TimelineEventType.INTEGRITY,
                    title = "Rejected Queued Bluetooth Event Identity",
                    detail = "Discarded a queued partner event because its authenticated receipt identity did not match the persisted trusted partner binding.",
                    hasDiscrepancy = true,
                    verificationTag = "QUEUED-EVENT-IDENTITY-MISMATCH",
                    profile = emptyProfile,
                    connectionState = conn
                )
                persistWorkspaceState()
                return
            }
        }
        if (rejectUnexpectedPartnerInstallation(emptyProfile, conn)) return
        val terminalStatus = _sessionState.value.status
        val withdrawalOrReconciliation = event is IncomingParameterSyncEvent.PartnerWithdrewConsent ||
            event is IncomingParameterSyncEvent.VersionReconciliationReceived
        if ((terminalStatus == SessionLifecycleStatus.WITHDRAWN ||
                terminalStatus == SessionLifecycleStatus.ENDED) &&
            !withdrawalOrReconciliation
        ) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Blocked Partner Update for Terminal Session",
                detail = "Ignored a partner parameter or confirmation update because this consent session is already ${terminalStatus.name.lowercase(Locale.ROOT)}.",
                hasDiscrepancy = true,
                verificationTag = "TERMINAL-SESSION-UPDATE-BLOCKED",
                profile = emptyProfile,
                connectionState = conn
            )
            persistWorkspaceState()
            return
        }
        when (event) {
            is IncomingParameterSyncEvent.PartnerVoteUpdated -> {
                if (_sessionState.value.status == SessionLifecycleStatus.WITHDRAWN) return
                val prevPartnerTs = lastPartnerVoteTimestampMs[event.parameterId]
                if (prevPartnerTs != null && event.receivedAtMillis < prevPartnerTs) {
                    recordTimelineEvent(
                        type = TimelineEventType.INTEGRITY,
                        title = "Ignored Out-of-Order Partner Vote",
                        detail = "Ignored stale partner update for '${event.parameterId}' (${event.receivedAtMillis} < $prevPartnerTs).",
                        hasDiscrepancy = true,
                        verificationTag = "STALE-VOTE-IGNORED",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    return
                }
                lastPartnerVoteTimestampMs[event.parameterId] = event.receivedAtMillis
                var targetTitle = ""
                _parameters.update { list ->
                    list.map { item ->
                        if (item.id == event.parameterId) {
                            targetTitle = item.title
                            item.copy(
                                partnerVote = event.partnerVote,
                                hasPartnerResponded = true,
                                note = if (event.note.isNotBlank() && item.note.isBlank()) event.note else item.note,
                                updatedAtMillis = maxOf(item.updatedAtMillis, event.receivedAtMillis)
                            )
                        } else item
                    }
                }
                invalidateFinalConfirmations()
                refreshCanonicalDigest()
                if (targetTitle.isNotBlank()) {
                    recordTimelineEvent(
                        type = TimelineEventType.PARAMETER,
                        title = "Partner Updated Response: $targetTitle",
                        detail = "Partner selected ${event.partnerVote.label}. Final confirmations reset.",
                        verificationTag = "SYNC-${event.partnerVote.name}",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    appendImmutableVersion(
                        changeSummary = "Partner updated '$targetTitle' to ${event.partnerVote.label}",
                        isWithdrawal = false,
                        confirmedByLocal = false,
                        confirmedByPartner = false,
                        selfieSha256 = null,
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    persistWorkspaceState()
                }
            }

            is IncomingParameterSyncEvent.CustomParameterAdded -> {
                if (_sessionState.value.status == SessionLifecycleStatus.WITHDRAWN) return
                val customValidation = ConsentValidationService.validateCustomActivity(
                    title = event.parameter.title,
                    description = event.parameter.description
                )
                if (!customValidation.isValid) {
                    recordTimelineEvent(
                        type = TimelineEventType.INTEGRITY,
                        title = "Blocked Invalid Partner Custom Agreement",
                        detail = "Rejected custom item '${event.parameter.title}': ${customValidation.errorMessage}",
                        hasDiscrepancy = true,
                        verificationTag = "INVALID-CUSTOM-SYNC-BLOCKED",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    return
                }
                val sanitizedCustom = event.parameter.copy(
                    localVote = ParameterParticipantVote.NOT_DECIDED,
                    hasLocalResponded = false,
                    isStandardCatalogueItem = false,
                    conditions = event.parameter.conditions
                        .filter { ConsentValidationService.validateCondition(it.type, it.description).isValid }
                        .map { cond ->
                            cond.copy(
                                proposedByLocal = false,
                                localAck = ConditionAckStatus.PENDING
                            )
                        }
                )
                _parameters.update { list ->
                    if (list.any { it.id == sanitizedCustom.id }) list else list + sanitizedCustom
                }
                invalidateFinalConfirmations()
                refreshCanonicalDigest()
                recordTimelineEvent(
                    type = TimelineEventType.PARAMETER,
                    title = "Partner Added Custom Agreement: ${sanitizedCustom.title}",
                    detail = "Synchronized over Bluetooth. Review wording and select your independent vote.",
                    verificationTag = "SYNC-ADD",
                    profile = emptyProfile,
                    connectionState = conn
                )
                appendImmutableVersion(
                    changeSummary = "Partner added custom agreement '${sanitizedCustom.title}'",
                    isWithdrawal = false,
                    confirmedByLocal = false,
                    confirmedByPartner = false,
                    selfieSha256 = null,
                    profile = emptyProfile,
                    connectionState = conn
                )
                persistWorkspaceState()
            }

            is IncomingParameterSyncEvent.PartnerConditionAdded -> {
                if (_sessionState.value.status == SessionLifecycleStatus.WITHDRAWN) return
                val condValidation = ConsentValidationService.validateCondition(
                    event.condition.type,
                    event.condition.description
                )
                if (!condValidation.isValid) {
                    recordTimelineEvent(
                        type = TimelineEventType.INTEGRITY,
                        title = "Blocked Invalid Partner Condition",
                        detail = "Rejected condition '${event.condition.type.label}': ${condValidation.errorMessage}",
                        hasDiscrepancy = true,
                        verificationTag = "INVALID-COND-SYNC-BLOCKED",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    return
                }
                val sanitizedCondition = event.condition.copy(
                    proposedByLocal = false,
                    localAck = ConditionAckStatus.PENDING
                )
                var targetTitle = ""
                _parameters.update { list ->
                    list.map { item ->
                        if (item.id == event.parameterId) {
                            targetTitle = item.title
                            if (item.conditions.any { it.id == sanitizedCondition.id }) item
                            else item.copy(
                                conditions = item.conditions + sanitizedCondition,
                                updatedAtMillis = maxOf(item.updatedAtMillis, event.receivedAtMillis)
                            )
                        } else item
                    }
                }
                invalidateFinalConfirmations()
                refreshCanonicalDigest()
                if (targetTitle.isNotBlank()) {
                    recordTimelineEvent(
                        type = TimelineEventType.PARAMETER,
                        title = "Partner Attached Condition: $targetTitle",
                        detail = "${sanitizedCondition.type.label} (${sanitizedCondition.description}) — requires local review.",
                        verificationTag = "SYNC-COND-ADD",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    appendImmutableVersion(
                        changeSummary = "Partner attached condition '${event.condition.type.label}' on '$targetTitle'",
                        isWithdrawal = false,
                        confirmedByLocal = false,
                        confirmedByPartner = false,
                        selfieSha256 = null,
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    persistWorkspaceState()
                }
            }

            is IncomingParameterSyncEvent.PartnerConditionAckUpdated -> {
                if (_sessionState.value.status == SessionLifecycleStatus.WITHDRAWN) return
                var targetTitle = ""
                var condLabel = ""
                _parameters.update { list ->
                    list.map { item ->
                        if (item.id == event.parameterId) {
                            targetTitle = item.title
                            item.copy(
                                conditions = item.conditions.map { c ->
                                    if (c.id == event.conditionId) {
                                        condLabel = c.type.label
                                        c.copy(partnerAck = event.partnerAck, updatedAtMillis = event.receivedAtMillis)
                                    } else c
                                },
                                updatedAtMillis = event.receivedAtMillis
                            )
                        } else item
                    }
                }
                invalidateFinalConfirmations()
                refreshCanonicalDigest()
                if (targetTitle.isNotBlank()) {
                    recordTimelineEvent(
                        type = TimelineEventType.PARAMETER,
                        title = "Partner Updated Condition: $targetTitle",
                        detail = "Condition '$condLabel' marked ${event.partnerAck.label} by partner.",
                        verificationTag = "SYNC-COND-${event.partnerAck.name}",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    appendImmutableVersion(
                        changeSummary = "Partner marked condition '$condLabel' on '$targetTitle' as ${event.partnerAck.label}",
                        isWithdrawal = false,
                        confirmedByLocal = false,
                        confirmedByPartner = false,
                        selfieSha256 = null,
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    persistWorkspaceState()
                }
            }

            is IncomingParameterSyncEvent.PartnerFinalConfirmationChanged -> {
                val session = _sessionState.value
                if (session.status == SessionLifecycleStatus.WITHDRAWN ||
                    session.status == SessionLifecycleStatus.ENDED ||
                    session.requiresReconciliation
                ) return
                val currentDigest = refreshCanonicalDigest()
                if (!event.confirmed) {
                    _sessionState.update {
                        it.copy(
                            partnerParametersConfirmed = false,
                            partnerConfirmedDigest = null
                        )
                    }
                    persistWorkspaceState()
                    return
                }

                // Mandatory finalisation gate: reject partner confirmation if any activity or condition is unresolved
                val unresolved = _parameters.value.filter {
                    !it.localVote.isResolved || !it.partnerVote.isResolved || it.hasUnresolvedOrConflictingConditions ||
                        (!it.isStandardCatalogueItem && !CustomActivityValidator.validate(it.title, it.description).isValid)
                }
                if (_parameters.value.isEmpty() || unresolved.isNotEmpty()) {
                    recordTimelineEvent(
                        type = TimelineEventType.INTEGRITY,
                        title = "Blocked Premature Partner Confirmation",
                        detail = "Partner attempted final confirmation while ${unresolved.size} activity(ies) or conditions remained unresolved (${unresolved.take(5).joinToString(", ") { it.title }}).",
                        hasDiscrepancy = true,
                        verificationTag = "UNRESOLVED-CONFIRM-BLOCKED",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    persistWorkspaceState()
                    return
                }

                // Reject stale approvals targeting an earlier parameter state
                if (event.canonicalDigest.isBlank() || event.canonicalDigest != currentDigest) {
                    recordTimelineEvent(
                        type = TimelineEventType.INTEGRITY,
                        title = "Rejected Stale Partner Confirmation",
                        detail = "Partner confirmation digest (${event.canonicalDigest.take(12)}) does not match current parameters (${currentDigest.take(12)}). Fresh confirmation required.",
                        hasDiscrepancy = true,
                        verificationTag = "STALE-CONFIRM-BLOCKED",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    persistWorkspaceState()
                    return
                }

                // A partner confirmation is valid only when signed by the key established
                // during authenticated pairing. Never accept an unsigned or unbound key.
                val trustedPartnerKey = conn.partnerSummary?.signingPublicKeyBase64
                val trustedPartnerFingerprint = conn.partnerSummary?.signingPublicKeySha256
                val suppliedPartnerKey = event.signerPublicKeyBase64
                val suppliedFingerprint = event.signerKeySha256
                if (
                    event.signatureBase64.isNullOrBlank() ||
                    trustedPartnerKey.isNullOrBlank() ||
                    trustedPartnerFingerprint.isNullOrBlank() ||
                    suppliedPartnerKey.isNullOrBlank() ||
                    suppliedFingerprint.isNullOrBlank()
                ) {
                    recordTimelineEvent(
                        type = TimelineEventType.INTEGRITY,
                        title = "Partner Signature Missing or Untrusted",
                        detail = "Rejected partner confirmation because its signature or authenticated signing-key metadata was missing.",
                        hasDiscrepancy = true,
                        verificationTag = "SIG-VERIFY-MISSING",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    persistWorkspaceState()
                    return
                }
                val computedSuppliedFingerprint = BluetoothSessionCipher.publicKeySha256(suppliedPartnerKey)
                // New protocol-v5 pairings persist the complete 64-hex SHA-256 fingerprint.
                // Existing locally stored workspaces may contain the former 24-hex preview;
                // accept that legacy form only when it is an exact prefix of the digest
                // recomputed from the exact authenticated public key (never as a new pairing).
                val trustedFingerprintMatchesComputed = when (trustedPartnerFingerprint.length) {
                    64 -> computedSuppliedFingerprint.equals(trustedPartnerFingerprint, ignoreCase = true)
                    24 -> computedSuppliedFingerprint?.startsWith(trustedPartnerFingerprint, ignoreCase = true) == true
                    else -> false
                }
                // The peer's authenticated summary may be a legacy 24-hex preview,
                // while a protocol-v5 final-confirmation frame carries the full 64-hex
                // digest. Compare both forms through the digest recomputed from the
                // exact pinned public key; never trust a supplied preview by itself.
                val suppliedFingerprintMatchesTrusted = when (trustedPartnerFingerprint.length) {
                    64 -> suppliedFingerprint.length == 64 &&
                        suppliedFingerprint.equals(trustedPartnerFingerprint, ignoreCase = true)
                    24 -> when (suppliedFingerprint.length) {
                        64 -> suppliedFingerprint.startsWith(trustedPartnerFingerprint, ignoreCase = true)
                        24 -> suppliedFingerprint.equals(trustedPartnerFingerprint, ignoreCase = true)
                        else -> false
                    }
                    else -> false
                }
                val suppliedFingerprintMatchesComputed = when (suppliedFingerprint.length) {
                    64 -> computedSuppliedFingerprint.equals(suppliedFingerprint, ignoreCase = true)
                    24 -> computedSuppliedFingerprint?.startsWith(suppliedFingerprint, ignoreCase = true) == true
                    else -> false
                }
                if (
                    suppliedPartnerKey != trustedPartnerKey ||
                    !suppliedFingerprintMatchesTrusted ||
                    !trustedFingerprintMatchesComputed ||
                    !suppliedFingerprintMatchesComputed
                ) {
                    recordTimelineEvent(
                        type = TimelineEventType.INTEGRITY,
                        title = "Partner Signing Key Mismatch",
                        detail = "Rejected partner confirmation because the supplied signing key does not match the key established during authenticated pairing.",
                        hasDiscrepancy = true,
                        verificationTag = "SIG-KEY-MISMATCH",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    persistWorkspaceState()
                    return
                }

                val latestBeforeConfirmation = _recordVersions.value.firstOrNull()
                val latestMatchesDigest = latestBeforeConfirmation?.canonicalParameterDigest == currentDigest
                val expectedVersionNumber = if (latestMatchesDigest) {
                    latestBeforeConfirmation.versionNumber
                } else {
                    (latestBeforeConfirmation?.versionNumber ?: _sessionState.value.currentVersionNumber) + 1
                }
                if (event.versionNumber != expectedVersionNumber) {
                    recordTimelineEvent(
                        type = TimelineEventType.INTEGRITY,
                        title = "Rejected Partner Confirmation for Stale Version",
                        detail = "Partner confirmation targeted v${event.versionNumber}; current expected version is v$expectedVersionNumber. Fresh confirmation required.",
                        hasDiscrepancy = true,
                        verificationTag = "STALE-VERSION-CONFIRM-BLOCKED",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    persistWorkspaceState()
                    return
                }

                val payload = "${_sessionState.value.sessionId}|${expectedVersionNumber}|${event.canonicalDigest}".toByteArray(Charsets.UTF_8)
                val sigValid = signingService.verifyConfirmationSignature(
                    payload = payload,
                    signatureBase64 = event.signatureBase64,
                    publicKeyBase64 = trustedPartnerKey
                )
                if (!sigValid) {
                    recordTimelineEvent(
                        type = TimelineEventType.INTEGRITY,
                        title = "Partner ECDSA Signature Verification Failed",
                        detail = "Rejected partner confirmation because detached ECDSA signature failed verification.",
                        hasDiscrepancy = true,
                        verificationTag = "SIG-VERIFY-FAILED",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    persistWorkspaceState()
                    return
                }

                val latest = _recordVersions.value.firstOrNull()
                    ?.takeIf { it.canonicalParameterDigest == currentDigest }
                    ?: appendImmutableVersion(
                        changeSummary = "Committed parameter snapshot for mutual confirmation",
                        isWithdrawal = false,
                        confirmedByLocal = _sessionState.value.localParametersConfirmed,
                        confirmedByPartner = false,
                        selfieSha256 = null,
                        profile = emptyProfile,
                        connectionState = conn
                    )

                val updatedVersion = latest.copy(
                    confirmedByPartner = true,
                    partnerConfirmTimestampMillis = event.receivedAtMillis,
                    partnerSignatureBase64 = event.signatureBase64,
                    partnerSignerKeySha256 = event.signerKeySha256 ?: conn.partnerSummary?.signingPublicKeySha256
                )
                _recordVersions.update { list ->
                    list.map { if (it.versionNumber == updatedVersion.versionNumber) updatedVersion else it }
                }
                _sessionState.update {
                    it.copy(
                        partnerParametersConfirmed = true,
                        partnerConfirmedDigest = event.canonicalDigest
                    )
                }

                recordTimelineEvent(
                    type = TimelineEventType.VERSION,
                    title = "Partner Confirmed Exact Parameter Version v${updatedVersion.versionNumber}",
                    detail = "Partner confirmed canonical digest ${event.canonicalDigest.take(16)}${if (!event.signatureBase64.isNullOrBlank()) " with verified ECDSA signature." else "."}",
                    verificationTag = "PARTNER-CONFIRM",
                    profile = emptyProfile,
                    connectionState = conn
                )
                persistWorkspaceState()
            }

            is IncomingParameterSyncEvent.PartnerWithdrewConsent -> {
                if (_sessionState.value.status == SessionLifecycleStatus.WITHDRAWN &&
                    _sessionState.value.withdrawalReason == event.reason
                ) {
                    recordTimelineEvent(
                        type = TimelineEventType.INTEGRITY,
                        title = "Duplicate Partner Withdrawal Ignored",
                        detail = "The same partner withdrawal was already recorded for this session. No duplicate version was created.",
                        hasDiscrepancy = false,
                        verificationTag = "DUPLICATE-WITHDRAWAL-IGNORED",
                        profile = emptyProfile,
                        connectionState = conn
                    )
                    persistWorkspaceState()
                    return
                }
                val now = event.receivedAtMillis
                _parameters.update { list ->
                    list.map { item ->
                        if (item.partnerVote == ParameterParticipantVote.AGREE) {
                            item.copy(partnerVote = ParameterParticipantVote.DO_NOT_AGREE, updatedAtMillis = now)
                        } else item
                    }
                }
                val newDigest = refreshCanonicalDigest()
                _sessionState.update {
                    it.copy(
                        status = SessionLifecycleStatus.WITHDRAWN,
                        localParametersConfirmed = false,
                        partnerParametersConfirmed = false,
                        localConfirmedDigest = null,
                        partnerConfirmedDigest = null,
                        currentCanonicalParameterDigest = newDigest,
                        requiresReconciliation = false,
                        reconciliationStatus = ReconciliationStatus.RECONCILED,
                        withdrawalReason = event.reason
                    )
                }
                recordTimelineEvent(
                    type = TimelineEventType.WITHDRAWAL,
                    title = "Partner Withdrew Consent",
                    detail = "${event.reason} — All prior confirmations ceased immediately.",
                    verificationTag = "PARTNER-WITHDREW",
                    profile = emptyProfile,
                    connectionState = conn
                )
                appendImmutableVersion(
                    changeSummary = "Consent withdrawn by partner: ${event.reason}",
                    isWithdrawal = true,
                    confirmedByLocal = false,
                    confirmedByPartner = false,
                    selfieSha256 = null,
                    profile = emptyProfile,
                    connectionState = conn
                )
                persistWorkspaceState()
            }

            is IncomingParameterSyncEvent.VersionReconciliationReceived -> {
                reconcileWithPartnerSnapshot(event, emptyProfile, conn)
                persistWorkspaceState()
            }
        }
    }

    private fun reconcileWithPartnerSnapshot(
        event: IncomingParameterSyncEvent.VersionReconciliationReceived,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        val localState = _sessionState.value
        if (event.sessionId.isBlank() || event.sessionId != localState.sessionId) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Rejected Reconciliation for Different Session",
                detail = "Ignored partner version snapshot because its session identifier did not match this local session.",
                hasDiscrepancy = true,
                verificationTag = "RECONCILE-SESSION-MISMATCH",
                profile = profile,
                connectionState = connectionState
            )
            return
        }
        if (event.partnerVersionNumber <= 0 ||
            event.partnerCanonicalDigest.isBlank() ||
            event.partnerParameters.isEmpty() ||
            event.partnerParameters.any { it.id.isBlank() } ||
            event.partnerParameters.map { it.id }.distinct().size != event.partnerParameters.size
        ) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Rejected Incomplete Partner Snapshot",
                detail = "Ignored reconciliation because the partner snapshot lacked a valid version, digest, or complete unique parameter set.",
                hasDiscrepancy = true,
                verificationTag = "RECONCILE-SNAPSHOT-INVALID",
                profile = profile,
                connectionState = connectionState
            )
            return
        }
        val localDigest = refreshCanonicalDigest()

        // 1. Offline withdrawal always wins over any active/confirmed state
        if (localState.status == SessionLifecycleStatus.WITHDRAWN ||
            event.partnerStatus == SessionLifecycleStatus.WITHDRAWN
        ) {
            val combinedReason = listOfNotNull(
                localState.withdrawalReason,
                event.partnerWithdrawalReason
            ).distinct().joinToString(" | ").ifBlank { "Consent withdrawn during disconnection." }

            if (localState.status != SessionLifecycleStatus.WITHDRAWN) {
                val now = event.receivedAtMillis
                _parameters.update { list ->
                    list.map { item ->
                        if (item.partnerVote == ParameterParticipantVote.AGREE) {
                            item.copy(partnerVote = ParameterParticipantVote.DO_NOT_AGREE, updatedAtMillis = now)
                        } else item
                    }
                }
                appendImmutableVersion(
                    changeSummary = "Reconciled offline partner withdrawal: $combinedReason",
                    isWithdrawal = true,
                    confirmedByLocal = false,
                    confirmedByPartner = false,
                    selfieSha256 = null,
                    profile = profile,
                    connectionState = connectionState
                )
            }
            _sessionState.update {
                it.copy(
                    status = SessionLifecycleStatus.WITHDRAWN,
                    localParametersConfirmed = false,
                    partnerParametersConfirmed = false,
                    localConfirmedDigest = null,
                    partnerConfirmedDigest = null,
                    requiresReconciliation = false,
                    reconciliationStatus = ReconciliationStatus.RECONCILED,
                    withdrawalReason = combinedReason
                )
            }
            recordTimelineEvent(
                type = TimelineEventType.WITHDRAWAL,
                title = "Reconciled Withdrawal After Reconnection",
                detail = "Withdrawal state ($combinedReason) preserved across reconnect.",
                verificationTag = "RECONCILE-WITHDRAW",
                profile = profile,
                connectionState = connectionState
            )
            return
        }

        // An ended session is terminal too. A stale active snapshot must never reopen it.
        if (localState.status == SessionLifecycleStatus.ENDED ||
            event.partnerStatus == SessionLifecycleStatus.ENDED
        ) {
            if (localState.status != SessionLifecycleStatus.ENDED) {
                val endedVersion = appendImmutableVersion(
                    changeSummary = "Reconciled session end from authenticated partner snapshot — no further edits permitted",
                    isWithdrawal = false,
                    confirmedByLocal = false,
                    confirmedByPartner = false,
                    selfieSha256 = null,
                    profile = profile,
                    connectionState = connectionState
                )
                _sessionState.update {
                    it.copy(
                        status = SessionLifecycleStatus.ENDED,
                        currentVersionNumber = endedVersion.versionNumber,
                        latestRecordSha256 = endedVersion.recordSha256,
                        localParametersConfirmed = false,
                        partnerParametersConfirmed = false,
                        localConfirmedDigest = null,
                        partnerConfirmedDigest = null,
                        requiresReconciliation = false,
                        reconciliationStatus = ReconciliationStatus.RECONCILED
                    )
                }
            } else {
                _sessionState.update {
                    it.copy(
                        status = SessionLifecycleStatus.ENDED,
                        localParametersConfirmed = false,
                        partnerParametersConfirmed = false,
                        localConfirmedDigest = null,
                        partnerConfirmedDigest = null,
                        requiresReconciliation = false,
                        reconciliationStatus = ReconciliationStatus.RECONCILED
                    )
                }
            }
            recordTimelineEvent(
                type = TimelineEventType.SESSION,
                title = "Reconciled Terminal Session End",
                detail = "An authenticated participant's session-end state was preserved. Stale active snapshots cannot reactivate this session.",
                hasDiscrepancy = false,
                verificationTag = "RECONCILE-ENDED",
                profile = profile,
                connectionState = connectionState
            )
            return
        }

        // 2. Identical parameter digest -> resume cleanly without losing confirmation status
        if (event.partnerCanonicalDigest == localDigest && event.partnerCanonicalDigest.isNotBlank()) {
            _sessionState.update {
                it.copy(
                    requiresReconciliation = false,
                    reconciliationStatus = ReconciliationStatus.RECONCILED
                )
            }
            recordTimelineEvent(
                type = TimelineEventType.VERSION,
                title = "Version Reconciled After Reconnect",
                detail = "Both devices match on v${localState.currentVersionNumber} (${localDigest.take(12)}). Shared controls unlocked.",
                verificationTag = "RECONCILE-MATCH",
                profile = profile,
                connectionState = connectionState
            )
            return
        }

        // 3. Diverged or newer partner state -> reconcile deterministically, clear stale confirmations, create reconciled version
        val partnerById = event.partnerParameters.associateBy { it.id }
        val localById = _parameters.value.associateBy { it.id }
        val allIds = (localById.keys + partnerById.keys).distinct()
        val reconciledParams = allIds.mapNotNull { id ->
            val localParam = localById[id]
            val partnerParam = partnerById[id]
            when {
                localParam != null && partnerParam != null -> {
                    // Each participant is authoritative for their own vote; local note is preserved and partner note appended/adopted if blank
                    val adoptedPartnerVote = partnerParam.partnerVote
                    val localCondsById = localParam.conditions.associateBy { it.id }
                    val partnerCondsById = partnerParam.conditions
                        .filter { ConsentValidationService.validateCondition(it.type, it.description).isValid }
                        .associateBy { it.id }
                    val mergedCondIds = (localCondsById.keys + partnerCondsById.keys).distinct()
                    val mergedConditions = mergedCondIds.mapNotNull { condId ->
                        val localCond = localCondsById[condId]
                        val partnerCond = partnerCondsById[condId]
                        when {
                            localCond != null && partnerCond != null -> localCond.copy(
                                partnerAck = partnerCond.partnerAck,
                                updatedAtMillis = maxOf(localCond.updatedAtMillis, partnerCond.updatedAtMillis)
                            )
                            localCond != null -> localCond
                            partnerCond != null -> partnerCond.copy(
                                proposedByLocal = false,
                                localAck = ConditionAckStatus.PENDING
                            )
                            else -> null
                        }
                    }
                    val mergedNote = when {
                        localParam.note.isBlank() -> partnerParam.note
                        partnerParam.note.isBlank() || partnerParam.note.trim() == localParam.note.trim() -> localParam.note
                        partnerParam.updatedAtMillis > localParam.updatedAtMillis && !localParam.note.contains(partnerParam.note.trim()) ->
                            "${localParam.note.trim()} | Partner: ${partnerParam.note.trim()}"
                        else -> localParam.note
                    }
                    localParam.copy(
                        partnerVote = adoptedPartnerVote,
                        hasPartnerResponded = partnerParam.hasPartnerResponded || partnerParam.partnerVote.isResolved,
                        note = mergedNote,
                        conditions = mergedConditions,
                        updatedAtMillis = maxOf(localParam.updatedAtMillis, partnerParam.updatedAtMillis)
                    )
                }
                localParam != null -> localParam
                partnerParam != null -> {
                    if (!partnerParam.isStandardCatalogueItem &&
                        !ConsentValidationService.validateCustomActivity(partnerParam.title, partnerParam.description).isValid
                    ) {
                        null
                    } else {
                        partnerParam.copy(
                            localVote = ParameterParticipantVote.NOT_DECIDED,
                            hasLocalResponded = false,
                            conditions = partnerParam.conditions
                                .filter { ConsentValidationService.validateCondition(it.type, it.description).isValid }
                                .map { cond ->
                                    cond.copy(
                                        proposedByLocal = false,
                                        localAck = ConditionAckStatus.PENDING
                                    )
                                }
                        )
                    }
                }
                else -> null
            }
        }

        _parameters.value = reconciledParams
        invalidateFinalConfirmations()
        refreshCanonicalDigest()

        val reconciledVersion = appendImmutableVersion(
            changeSummary = "Reconciled version after reconnection (local v${localState.currentVersionNumber}, partner v${event.partnerVersionNumber}) — fresh confirmation required",
            isWithdrawal = false,
            confirmedByLocal = false,
            confirmedByPartner = false,
            selfieSha256 = null,
            profile = profile,
            connectionState = connectionState
        )

        _sessionState.update {
            it.copy(
                requiresReconciliation = false,
                reconciliationStatus = ReconciliationStatus.CONFLICT_RESOLVED,
                currentVersionNumber = reconciledVersion.versionNumber,
                latestRecordSha256 = reconciledVersion.recordSha256
            )
        }

        recordTimelineEvent(
            type = TimelineEventType.VERSION,
            title = "Reconciled Diverged Version -> v${reconciledVersion.versionNumber}",
            detail = "Merged partner updates after Bluetooth reconnect and reset confirmations so both devices must re-confirm v${reconciledVersion.versionNumber}.",
            hasDiscrepancy = true,
            verificationTag = "RECONCILE-MERGED",
            profile = profile,
            connectionState = connectionState
        )
    }

    override fun recordTimelineEvent(
        type: TimelineEventType,
        title: String,
        detail: String,
        isSimulated: Boolean,
        hasDiscrepancy: Boolean,
        verificationTag: String,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ) {
        val snap = timeAndIntegrityService.captureSnapshot(
            profile = profile,
            bluetoothInterruptionCount = connectionState.bluetoothInterruptionCount,
            clockSkewMillis = connectionState.clockSkewMillis
        )
        _latestIntegritySnapshot.value = snap

        val event = createTimelineEvent(
            type = type,
            title = title,
            detail = detail,
            isSimulated = isSimulated,
            hasDiscrepancy = hasDiscrepancy || snap.clockDiscrepancyDetected,
            verificationTag = verificationTag,
            snapshot = snap,
            profile = profile
        )
        _timelineEvents.update { listOf(event) + it }
    }

    override fun generateReport(
        format: ReportFormat,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState,
        deviceKeyMetadata: DeviceKeyMetadata,
        publisherInfo: PublisherAttestationInfo,
        isSimulated: Boolean,
        languageCode: String
    ): Result<ConsentReport> {
        val currentSession = _sessionState.value
        val versionsSnapshot = _recordVersions.value
        val eventsSnapshot = _timelineEvents.value
        if (!ConsentValidationService.verifyWorkspaceIntegrity(versionsSnapshot, eventsSnapshot)) {
            return Result.failure(
                IllegalStateException("Report export blocked: the local version chain or its event references failed integrity verification.")
            )
        }
        val snapshotVersion = versionsSnapshot.firstOrNull()
        if (
            snapshotVersion == null ||
            snapshotVersion.versionNumber != currentSession.currentVersionNumber ||
            snapshotVersion.canonicalParameterDigest != currentSession.currentCanonicalParameterDigest
        ) {
            return Result.failure(
                IllegalStateException("Report export blocked: the latest committed version does not match the current session state.")
            )
        }
        val gate = ConsentFinalisationEvaluator.evaluate(
            parameters = _parameters.value,
            sessionState = currentSession,
            connectionState = connectionState,
            selfieState = selfieState,
            latestVersion = snapshotVersion
        )
        if (!gate.isMutuallyFinalised) {
            return Result.failure(IllegalStateException(gate.summaryMessage))
        }
        val committedVersion = snapshotVersion
            ?: return Result.failure(IllegalStateException("No committed parameter version available."))

        val effectiveSimulated = isSimulated ||
            sandboxActive ||
            connectionState.partnerSummary?.installationId == "dev_partner_inst_999" ||
            selfieState.imageSha256 == "dev_test_image_sha256_abcdef0123456789"

        val draftReport = ConsentReportBuilder.buildReport(
            format = format,
            committedVersion = committedVersion,
            currentSession = currentSession,
            allVersions = versionsSnapshot,
            allEvents = eventsSnapshot,
            profile = profile,
            connectionState = connectionState,
            selfieState = selfieState,
            deviceKeyMetadata = deviceKeyMetadata,
            publisherInfo = publisherInfo,
            isSimulated = effectiveSimulated,
            languageCode = languageCode
        )

        val exportResult = reportExporter.exportReport(
            format = format,
            report = draftReport,
            version = committedVersion,
            profile = profile,
            connectionState = connectionState,
            selfieState = selfieState,
            deviceKeyMetadata = deviceKeyMetadata,
            publisherInfo = publisherInfo,
            languageCode = languageCode
        )

        return exportResult.map { file ->
            val fileSha = sha256Hex(file.readBytes())
            val finalizedReport = draftReport.copy(
                exportedFileName = file.name,
                exportedFileSha256 = fileSha
            )
            _reports.update { listOf(finalizedReport) + it }
            recordTimelineEvent(
                type = TimelineEventType.REPORT,
                title = "Generated ${format.label} Report (v${committedVersion.versionNumber})",
                detail = "${finalizedReport.id} exported to ${file.name} (${format.classificationLabel}).",
                isSimulated = effectiveSimulated,
                verificationTag = "EXPORT-${format.label}",
                profile = profile,
                connectionState = connectionState
            )
            persistWorkspaceState()
            finalizedReport
        }
    }

    override fun simulateDeveloperCatalogueScenario(
        scenario: DeveloperCatalogueScenario,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ) {
        if (!DeveloperModeConfig.isDeveloperModeAllowed()) return
        if (!connectionState.isAuthenticated || !selfieState.isAccessUnlocked) return
        updateKnownIds(profile, connectionState)
        val now = System.currentTimeMillis()
        val baseParams = StandardIntimacyCatalogue.createInitialParameters(now)

        val scenarioParams = when (scenario) {
            DeveloperCatalogueScenario.ALL_MUTUALLY_AGREED -> {
                baseParams.map { p ->
                    val conds = if (p.id == "vag-intercourse") {
                        listOf(
                            ActivityCondition(
                                id = "dev-cond-1",
                                type = ConditionType.CONDOM_REQUIRED,
                                description = "External condom required throughout intercourse.",
                                proposedByLocal = true,
                                localAck = ConditionAckStatus.ACKNOWLEDGED,
                                partnerAck = ConditionAckStatus.ACKNOWLEDGED,
                                updatedAtMillis = now
                            )
                        )
                    } else emptyList()
                    p.copy(
                        localVote = ParameterParticipantVote.AGREE,
                        partnerVote = ParameterParticipantVote.AGREE,
                        hasLocalResponded = true,
                        hasPartnerResponded = true,
                        conditions = conds,
                        updatedAtMillis = now
                    )
                }
            }

            DeveloperCatalogueScenario.MIXED_DISAGREEMENTS_AND_DECLINES -> {
                baseParams.map { p ->
                    when (p.id) {
                        "anal-penetration", "anal-intercourse", "media-intimate-photos", "media-video" -> p.copy(
                            localVote = ParameterParticipantVote.DO_NOT_AGREE,
                            partnerVote = ParameterParticipantVote.DO_NOT_AGREE,
                            hasLocalResponded = true,
                            hasPartnerResponded = true,
                            updatedAtMillis = now
                        )
                        "oral-anal", "media-audio" -> p.copy(
                            localVote = ParameterParticipantVote.DO_NOT_AGREE,
                            partnerVote = ParameterParticipantVote.AGREE,
                            hasLocalResponded = true,
                            hasPartnerResponded = true,
                            updatedAtMillis = now
                        )
                        "vag-intercourse" -> p.copy(
                            localVote = ParameterParticipantVote.AGREE,
                            partnerVote = ParameterParticipantVote.AGREE,
                            hasLocalResponded = true,
                            hasPartnerResponded = true,
                            conditions = listOf(
                                ActivityCondition(
                                    id = "dev-cond-mix",
                                    type = ConditionType.CONDOM_REQUIRED,
                                    description = "Barrier protection + water-based lubricant required.",
                                    proposedByLocal = false,
                                    localAck = ConditionAckStatus.ACKNOWLEDGED,
                                    partnerAck = ConditionAckStatus.ACKNOWLEDGED,
                                    updatedAtMillis = now
                                )
                            ),
                            updatedAtMillis = now
                        )
                        else -> p.copy(
                            localVote = ParameterParticipantVote.AGREE,
                            partnerVote = ParameterParticipantVote.AGREE,
                            hasLocalResponded = true,
                            hasPartnerResponded = true,
                            updatedAtMillis = now
                        )
                    }
                }
            }

            DeveloperCatalogueScenario.UNRESOLVED_DISCUSS_AND_CONDITIONS -> {
                baseParams.map { p ->
                    when (p.id) {
                        "oral-female" -> p.copy(
                            localVote = ParameterParticipantVote.DISCUSS_FIRST,
                            partnerVote = ParameterParticipantVote.AGREE,
                            hasLocalResponded = true,
                            hasPartnerResponded = true,
                            conditions = listOf(
                                ActivityCondition(
                                    id = "dev-cond-pending",
                                    type = ConditionType.BARRIER_PROTECTION_REQUIRED,
                                    description = "Dental dam required before oral stimulation.",
                                    proposedByLocal = true,
                                    localAck = ConditionAckStatus.ACKNOWLEDGED,
                                    partnerAck = ConditionAckStatus.PENDING,
                                    updatedAtMillis = now
                                )
                            ),
                            updatedAtMillis = now
                        )
                        "anal-touching" -> p.copy(
                            localVote = ParameterParticipantVote.AGREE,
                            partnerVote = ParameterParticipantVote.NOT_DECIDED,
                            hasLocalResponded = true,
                            hasPartnerResponded = false,
                            updatedAtMillis = now
                        )
                        else -> p.copy(
                            localVote = ParameterParticipantVote.AGREE,
                            partnerVote = ParameterParticipantVote.AGREE,
                            hasLocalResponded = true,
                            hasPartnerResponded = true,
                            updatedAtMillis = now
                        )
                    }
                }
            }

            DeveloperCatalogueScenario.CUSTOM_AGREEMENT_AND_CONFLICT -> {
                val resolvedStandard = baseParams.map { p ->
                    p.copy(
                        localVote = ParameterParticipantVote.AGREE,
                        partnerVote = ParameterParticipantVote.AGREE,
                        hasLocalResponded = true,
                        hasPartnerResponded = true,
                        updatedAtMillis = now
                    )
                }
                val customItem = ConsentParameter(
                    id = "custom-dev-01",
                    category = ConsentParameterCategory.CUSTOM_AGREEMENTS,
                    title = "Quiet lighting & phone switched off",
                    description = "Keep overhead lights dimmed and silence notifications during intimacy.",
                    localVote = ParameterParticipantVote.AGREE,
                    partnerVote = ParameterParticipantVote.AGREE,
                    hasLocalResponded = true,
                    hasPartnerResponded = true,
                    isStandardCatalogueItem = false,
                    versionIntroduced = _sessionState.value.currentVersionNumber + 1,
                    conditions = listOf(
                        ActivityCondition(
                            id = "dev-cond-conflict",
                            type = ConditionType.NO_PHOTOGRAPHY,
                            description = "Phones remain turned face-down away from bed.",
                            proposedByLocal = true,
                            localAck = ConditionAckStatus.ACKNOWLEDGED,
                            partnerAck = ConditionAckStatus.DECLINED,
                            updatedAtMillis = now
                        )
                    ),
                    updatedAtMillis = now
                )
                resolvedStandard + customItem
            }
        }

        _parameters.value = scenarioParams
        invalidateFinalConfirmations()
        val digest = refreshCanonicalDigest()
        val committed = appendImmutableVersion(
            changeSummary = "Developer Sandbox Scenario: ${scenario.label}",
            isWithdrawal = false,
            confirmedByLocal = false,
            confirmedByPartner = false,
            selfieSha256 = selfieState.imageSha256,
            profile = profile,
            connectionState = connectionState
        )

        if (scenario == DeveloperCatalogueScenario.ALL_MUTUALLY_AGREED ||
            scenario == DeveloperCatalogueScenario.MIXED_DISAGREEMENTS_AND_DECLINES
        ) {
            val sessionId = _sessionState.value.sessionId
            val payload = "$sessionId|${committed.versionNumber}|$digest".toByteArray(Charsets.UTF_8)
            val localSig = signingService.signConfirmationPayload(payload)
            val finalVer = committed.copy(
                confirmedByLocal = true,
                confirmedByPartner = true,
                localConfirmTimestampMillis = now,
                partnerConfirmTimestampMillis = now,
                localSignatureBase64 = localSig?.signatureBase64,
                localSignerKeySha256 = localSig?.publicKeySha256,
                partnerSignatureBase64 = localSig?.signatureBase64,
                partnerSignerKeySha256 = "DEV-SYNTHETIC-PARTNER"
            )
            _recordVersions.update { list ->
                list.map { if (it.versionNumber == finalVer.versionNumber) finalVer else it }
            }
            _sessionState.update {
                it.copy(
                    localParametersConfirmed = true,
                    partnerParametersConfirmed = true,
                    localConfirmedDigest = digest,
                    partnerConfirmedDigest = digest,
                    currentVersionNumber = finalVer.versionNumber,
                    latestRecordSha256 = finalVer.recordSha256
                )
            }
        }

        recordTimelineEvent(
            type = TimelineEventType.PARAMETER,
            title = "Sandbox Scenario Loaded: ${scenario.label}",
            detail = scenario.description,
            isSimulated = true,
            verificationTag = "DEV-SCENARIO",
            profile = profile,
            connectionState = connectionState
        )
        persistWorkspaceState()
    }

    override fun deleteReport(reportId: String) {
        val target = _reports.value.firstOrNull { it.id == reportId }
        target?.exportedFileName?.let { reportExporter.deleteExportedFile(it) }
        _reports.update { list -> list.filterNot { it.id == reportId } }
        persistWorkspaceState()
    }

    override fun resetSessionData() {
        reportExporter.wipeAllExportedFiles()
        runCatching { encryptedStorage.deleteFile(activeStorageFile()) }
        lastPartnerVoteTimestampMs.clear()
        // A deliberate full local wipe also clears the previously paired partner identity.
        lastKnownPartnerInstallId = ""
        lastKnownPartnerSigningPublicKeyBase64 = ""
        lastKnownPartnerSigningKeyFingerprint = ""
        resetInMemoryWorkspaceState(
            title = "Local Session Reset",
            detail = "Previous session history, version records, and exported drafts cleared on device.",
            verificationTag = "RESET"
        )
    }

    private fun resetInMemoryWorkspaceState(
        title: String,
        detail: String,
        verificationTag: String = "LOCAL-INIT"
    ) {
        val now = System.currentTimeMillis()
        val freshParams = defaultParameters(now)
        val initialDigest = computeCanonicalDigest(
            parameters = freshParams,
            localInstallationId = lastKnownLocalInstallId,
            partnerInstallationId = lastKnownPartnerInstallId
        )
        _sessionState.value = ConsentSessionState(
            sessionId = "SES-${UUID.randomUUID().toString().take(6).uppercase()}",
            currentCanonicalParameterDigest = initialDigest
        )
        _parameters.value = freshParams
        _recordVersions.value = emptyList()
        _reports.value = emptyList()
        val snap = timeAndIntegrityService.captureSnapshot(ParticipantProfile(), 0, null)
        _latestIntegritySnapshot.value = snap
        _timelineEvents.value = listOf(
            createTimelineEvent(
                type = TimelineEventType.SESSION,
                title = title,
                detail = detail,
                isSimulated = sandboxActive,
                hasDiscrepancy = false,
                verificationTag = verificationTag,
                snapshot = snap,
                profile = ParticipantProfile()
            )
        )
    }

    override fun inspectLocalStorage(): LocalStorageInventory {
        val (encCount, encBytes) = encryptedStorage.inspectEncryptedStorage()
        val (expCount, expBytes) = reportExporter.inspectExportStorage()
        return LocalStorageInventory(
            encryptedFileCount = encCount,
            encryptedTotalBytes = encBytes,
            exportedReportCount = expCount,
            exportedTotalBytes = expBytes
        )
    }

    private fun canMutateSharedParameters(
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState
    ): Boolean {
        val session = _sessionState.value
        return selfieState.isAccessUnlocked &&
            connectionState.isAuthenticated &&
            !session.requiresReconciliation &&
            session.status != SessionLifecycleStatus.WITHDRAWN &&
            session.status != SessionLifecycleStatus.ENDED
    }

    /**
     * The workspace persists the previously paired partner installation ID. A newly
     * authenticated but different installation must not silently inherit that workspace.
     * Explicit local reset is required before establishing a different partner identity.
     */
    private fun rejectUnexpectedPartnerInstallation(
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ): Boolean {
        // Treat an authenticated-phase socket with a missing partner summary as an
        // identity failure, not as an unauthenticated idle connection. The derived
        // isAuthenticated property intentionally becomes false when summary metadata
        // is absent, so the phase + connected peer are the evidence for this rejection.
        if (connectionState.phase != ConnectionPhase.AUTHENTICATED ||
            connectionState.connectedPeer == null
        ) return false
        val summary = connectionState.partnerSummary
        val incomingPartnerId = summary?.installationId.orEmpty()
        val incomingSigningKey = summary?.signingPublicKeyBase64.orEmpty()
        val incomingKeyFingerprint = summary?.signingPublicKeySha256.orEmpty()
        val knownPartnerId = lastKnownPartnerInstallId
        val installationIdMissing = incomingPartnerId.isBlank()
        val identityMissing = summary == null || installationIdMissing ||
            !WorkspaceSerializer.isValidTrustedPartnerSigningKey(
                incomingSigningKey,
                incomingKeyFingerprint
            )
        val installationMismatch = knownPartnerId.isNotBlank() && knownPartnerId != incomingPartnerId
        val signingKeyMismatch = lastKnownPartnerSigningPublicKeyBase64.isNotBlank() &&
            (incomingSigningKey != lastKnownPartnerSigningPublicKeyBase64 ||
                !incomingKeyFingerprint.equals(lastKnownPartnerSigningKeyFingerprint, ignoreCase = true))
        val missingPreviouslyBoundKey = knownPartnerId.isNotBlank() &&
            (lastKnownPartnerSigningPublicKeyBase64.isBlank() || identityMissing)
        if (!identityMissing && !installationMismatch && !signingKeyMismatch && !missingPreviouslyBoundKey) return false
        val rejectionReasons = buildList {
            if (installationIdMissing) add("installation ID missing")
            if (identityMissing) add("missing or malformed signing-key identity")
            if (installationMismatch) add("installation ID changed")
            if (signingKeyMismatch) add("signing key changed")
            if (missingPreviouslyBoundKey) add("previously trusted signing-key binding is unavailable")
        }.joinToString(", ")

        _sessionState.update {
            it.copy(
                requiresReconciliation = true,
                reconciliationStatus = ReconciliationStatus.AWAITING_PARTNER_SYNC
            )
        }
        if (_timelineEvents.value.none {
                it.verificationTag == "PARTNER-IDENTITY-MISMATCH" &&
                    it.detail.contains("Presented installation '$incomingPartnerId'")
            }
        ) {
            recordTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Partner Identity Rejected",
                detail = "A Bluetooth-authenticated device failed partner identity continuity checks: $rejectionReasons. Presented installation '$incomingPartnerId'; previously trusted installation '$knownPartnerId'. The stored partner identity was not replaced; shared edits and confirmations remain blocked. Reset the local session deliberately before pairing a different partner.",
                hasDiscrepancy = true,
                verificationTag = "PARTNER-IDENTITY-MISMATCH",
                profile = profile,
                connectionState = connectionState
            )
        }
        persistWorkspaceState()
        return true
    }

    private fun updateKnownIds(profile: ParticipantProfile, connectionState: PartnerConnectionState) {
        if (profile.installationId.isNotBlank()) {
            lastKnownLocalInstallId = profile.installationId
        }
        val summary = connectionState.partnerSummary
        val partnerId = summary?.installationId
        val publicKey = summary?.signingPublicKeyBase64.orEmpty()
        val fingerprint = summary?.signingPublicKeySha256.orEmpty()
        if (connectionState.isAuthenticated && !partnerId.isNullOrBlank() &&
            WorkspaceSerializer.isValidTrustedPartnerSigningKey(publicKey, fingerprint)
        ) {
            lastKnownPartnerInstallId = partnerId
            lastKnownPartnerSigningPublicKeyBase64 = publicKey
            lastKnownPartnerSigningKeyFingerprint = fingerprint
        }
    }

    private fun refreshCanonicalDigest(): String {
        val digest = computeCanonicalDigest(
            parameters = _parameters.value,
            localInstallationId = lastKnownLocalInstallId,
            partnerInstallationId = lastKnownPartnerInstallId
        )
        _sessionState.update { it.copy(currentCanonicalParameterDigest = digest) }
        return digest
    }

    private fun computeCanonicalDigest(
        parameters: List<ConsentParameter>,
        localInstallationId: String,
        partnerInstallationId: String
    ): String = ConsentValidationService.computeCanonicalDigest(
        parameters = parameters,
        localInstallationId = localInstallationId,
        partnerInstallationId = partnerInstallationId
    )

    private fun invalidateFinalConfirmations() {
        _sessionState.update {
            it.copy(
                localParametersConfirmed = false,
                partnerParametersConfirmed = false,
                localConfirmedDigest = null,
                partnerConfirmedDigest = null
            )
        }
    }

    private fun appendImmutableVersion(
        changeSummary: String,
        isWithdrawal: Boolean,
        confirmedByLocal: Boolean,
        confirmedByPartner: Boolean,
        localConfirmMillis: Long? = null,
        partnerConfirmMillis: Long? = null,
        selfieSha256: String?,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState
    ): SessionRecordVersion {
        val existingVersions = _recordVersions.value
        val previous = existingVersions.firstOrNull()
        val nextNumber = (previous?.versionNumber ?: 0) + 1
        val prevHash = previous?.recordSha256 ?: "GENESIS"
        val snap = timeAndIntegrityService.captureSnapshot(
            profile = profile,
            bluetoothInterruptionCount = connectionState.bluetoothInterruptionCount,
            clockSkewMillis = connectionState.clockSkewMillis
        )
        _latestIntegritySnapshot.value = snap

        val paramsCopy = _parameters.value.map { it.copy() }
        val eventIds = _timelineEvents.value.map { it.id }
        // Use the same persisted, authenticated participant identities as
        // refreshCanonicalDigest(). A merely advertised partner summary must not
        // change the digest namespace before its signing key has been trusted.
        val canonicalDigest = computeCanonicalDigest(
            parameters = paramsCopy,
            localInstallationId = lastKnownLocalInstallId,
            partnerInstallationId = lastKnownPartnerInstallId
        )

        val recordHash = ConsentValidationService.computeVersionRecordSha256(
            versionNumber = nextNumber,
            previousVersionSha256 = prevHash,
            createdAtMillis = snap.capturedAtWallClockMillis,
            utcIsoTimestamp = snap.utcIsoTimestamp,
            changeSummary = changeSummary,
            isWithdrawalVersion = isWithdrawal,
            canonicalParameterDigest = canonicalDigest,
            selfieSha256 = selfieSha256,
            eventSequenceIds = eventIds,
            parameterSnapshot = paramsCopy
        )

        val version = SessionRecordVersion(
            versionNumber = nextNumber,
            createdAtMillis = snap.capturedAtWallClockMillis,
            utcIsoTimestamp = snap.utcIsoTimestamp,
            changeSummary = changeSummary,
            isWithdrawalVersion = isWithdrawal,
            previousVersionSha256 = prevHash,
            recordSha256 = recordHash,
            canonicalParameterDigest = canonicalDigest,
            confirmedByLocal = confirmedByLocal,
            confirmedByPartner = confirmedByPartner,
            localConfirmTimestampMillis = localConfirmMillis,
            partnerConfirmTimestampMillis = partnerConfirmMillis,
            selfieSha256 = selfieSha256,
            parameterSnapshot = paramsCopy,
            eventSequenceIds = eventIds,
            integritySnapshot = snap
        )

        _recordVersions.update { listOf(version) + it }
        _sessionState.update {
            it.copy(
                currentVersionNumber = version.versionNumber,
                latestRecordSha256 = version.recordSha256,
                currentCanonicalParameterDigest = canonicalDigest
            )
        }
        return version
    }

    private fun createTimelineEvent(
        type: TimelineEventType,
        title: String,
        detail: String,
        isSimulated: Boolean,
        hasDiscrepancy: Boolean,
        verificationTag: String,
        snapshot: TimeIntegritySnapshot,
        profile: ParticipantProfile
    ): TimelineEvent = TimelineEvent(
        id = UUID.randomUUID().toString(),
        timestampMillis = snapshot.capturedAtWallClockMillis,
        utcIsoTimestamp = snapshot.utcIsoTimestamp,
        timezoneId = snapshot.timezoneId,
        monotonicElapsedMillis = snapshot.monotonicElapsedRealtimeMillis,
        bootCount = snapshot.bootCount,
        latitude = profile.meetingLatitude,
        longitude = profile.meetingLongitude,
        locationAccuracyMeters = profile.locationAccuracyMeters,
        clockSkewMillis = snapshot.crossDeviceClockSkewMillis,
        type = type,
        title = title,
        detail = detail,
        isSimulated = isSimulated,
        hasDiscrepancy = hasDiscrepancy,
        verificationTag = verificationTag
    )

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }

    private fun defaultParameters(timestamp: Long): List<ConsentParameter> =
        StandardIntimacyCatalogue.createInitialParameters(timestamp)

    private fun persistWorkspaceState(): Boolean =
        runCatching {
            val payload = WorkspaceSerializer.encode(
                session = _sessionState.value,
                parameters = _parameters.value,
                events = _timelineEvents.value,
                versions = _recordVersions.value,
                localInstallId = lastKnownLocalInstallId,
                partnerInstallId = lastKnownPartnerInstallId,
                partnerSigningPublicKeyBase64 = lastKnownPartnerSigningPublicKeyBase64,
                partnerSigningKeyFingerprint = lastKnownPartnerSigningKeyFingerprint
            )
            encryptedStorage.writeEncryptedText(activeStorageFile(), payload)
            true
        }.getOrDefault(false)

    private fun restoreWorkspaceState() {
        runCatching {
            val raw = encryptedStorage.readEncryptedText(activeStorageFile()) ?: return
            val decoded = WorkspaceSerializer.decode(raw)
            val restoredSession = decoded.session
            val latestVersion = decoded.versions.maxByOrNull { it.versionNumber }
            val hasVersionHistory = decoded.versions.isNotEmpty()
            val integrityValid = restoredSession != null &&
                WorkspaceSerializer.verifyCanonicalDigests(decoded) &&
                ConsentValidationService.verifyWorkspaceIntegrity(decoded.versions, decoded.events) &&
                if (hasVersionHistory) {
                    latestVersion != null &&
                        latestVersion.versionNumber == restoredSession.currentVersionNumber &&
                        latestVersion.canonicalParameterDigest == restoredSession.currentCanonicalParameterDigest &&
                        latestVersion.recordSha256 == restoredSession.latestRecordSha256
                } else {
                    restoredSession.currentVersionNumber == 0
                }
            if (!integrityValid) {
                val event = createTimelineEvent(
                    type = TimelineEventType.INTEGRITY,
                    title = "Workspace Restore Blocked — Integrity Check Failed",
                    detail = "Stored session data was not loaded because its version chain, event references, or latest-session linkage failed validation. The encrypted source file was left untouched for investigation.",
                    isSimulated = false,
                    hasDiscrepancy = true,
                    verificationTag = "RESTORE-INTEGRITY-BLOCKED",
                    snapshot = _latestIntegritySnapshot.value,
                    profile = ParticipantProfile()
                )
                _timelineEvents.value = listOf(event) + _timelineEvents.value
                return
            }
            if (decoded.localInstallId.isNotBlank()) lastKnownLocalInstallId = decoded.localInstallId
            if (decoded.partnerInstallId.isNotBlank()) lastKnownPartnerInstallId = decoded.partnerInstallId
            lastKnownPartnerSigningPublicKeyBase64 = decoded.partnerSigningPublicKeyBase64
            lastKnownPartnerSigningKeyFingerprint = decoded.partnerSigningKeyFingerprint
            restoredSession?.let { _sessionState.value = it }
            if (decoded.parameters.isNotEmpty()) _parameters.value = decoded.parameters
            if (decoded.events.isNotEmpty()) _timelineEvents.value = decoded.events
            if (decoded.versions.isNotEmpty()) _recordVersions.value = decoded.versions
        }.onFailure {
            val event = createTimelineEvent(
                type = TimelineEventType.INTEGRITY,
                title = "Workspace Restore Failed",
                detail = "Stored workspace could not be decoded. No partial stored state was applied; the encrypted source file was left untouched.",
                isSimulated = false,
                hasDiscrepancy = true,
                verificationTag = "RESTORE-DECODE-FAILED",
                snapshot = _latestIntegritySnapshot.value,
                profile = ParticipantProfile()
            )
            _timelineEvents.value = listOf(event) + _timelineEvents.value
        }
    }

    companion object {
        private const val WORKSPACE_STORAGE_FILE = "session_workspace_v1.enc"
        private const val SANDBOX_STORAGE_FILE = "dev_sandbox_workspace_v1.enc"
    }
}
