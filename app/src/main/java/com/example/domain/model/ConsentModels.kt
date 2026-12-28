package com.example.domain.model

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class AppThemeId(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val preferredDarkDefault: Boolean
) {
    CONSENTMATE_NAVY(
        id = "consentmate_navy",
        displayName = "ConsentMate Navy",
        subtitle = "Deep navy, electric blue, violet & subtle gold accents",
        preferredDarkDefault = true
    ),
    MIDNIGHT_VIOLET(
        id = "midnight_violet",
        displayName = "Midnight Violet",
        subtitle = "Evening violet & indigo with warm amber highlights",
        preferredDarkDefault = true
    ),
    SAPPHIRE(
        id = "sapphire",
        displayName = "Sapphire",
        subtitle = "Crisp cobalt sapphire & cool sky surfaces",
        preferredDarkDefault = false
    ),
    ARCTIC_LIGHT(
        id = "arctic_light",
        displayName = "Arctic Light",
        subtitle = "Bright high-legibility ice surfaces & deep royal ink",
        preferredDarkDefault = false
    ),
    SLATE_PROFESSIONAL(
        id = "slate_professional",
        displayName = "Slate Professional",
        subtitle = "Neutral mineral slate & muted steel contrast",
        preferredDarkDefault = false
    ),
    EMERALD_SECURE(
        id = "emerald_secure",
        displayName = "Emerald Secure",
        subtitle = "Forest teal-emerald & balanced botanical contrast",
        preferredDarkDefault = true
    ),
    WARM_IVORY(
        id = "warm_ivory",
        displayName = "Warm Ivory",
        subtitle = "Warm sandstone paper & burgundy-bronze legibility",
        preferredDarkDefault = false
    ),
    GRAPHITE(
        id = "graphite",
        displayName = "Graphite",
        subtitle = "Low-glare carbon monochrome with crisp cyan focus",
        preferredDarkDefault = true
    ),
    OCEAN_TEAL(
        id = "ocean_teal",
        displayName = "Ocean Teal",
        subtitle = "Deep oceanic cyan & calm turquoise accents",
        preferredDarkDefault = true
    ),
    HIGH_CONTRAST(
        id = "high_contrast",
        displayName = "High Contrast",
        subtitle = "Maximum WCAG AAA-grade foreground/border contrast",
        preferredDarkDefault = true
    );

    companion object {
        fun fromId(id: String?): AppThemeId =
            entries.firstOrNull { it.id == id } ?: CONSENTMATE_NAVY
    }
}

enum class AppLanguage(
    val localeCode: String,
    val dropdownLabel: String,
    val isRtl: Boolean = false,
    val needsHumanLegalReview: Boolean = true
) {
    EN_IN("en-IN", "English (en-IN)", isRtl = false, needsHumanLegalReview = false),
    SA_IN("sa-IN", "Sanskrit (sa-IN)", isRtl = false, needsHumanLegalReview = true),
    HI_IN("hi-IN", "Hindi (hi-IN)", isRtl = false, needsHumanLegalReview = true),
    MR_IN("mr-IN", "Marathi (mr-IN)", isRtl = false, needsHumanLegalReview = true),
    GU_IN("gu-IN", "Gujarati (gu-IN)", isRtl = false, needsHumanLegalReview = true),
    UR_IN("ur-IN", "Urdu (ur-IN)", isRtl = true, needsHumanLegalReview = true),
    PA_IN("pa-IN", "Punjabi (pa-IN)", isRtl = false, needsHumanLegalReview = true),
    TA_IN("ta-IN", "Tamil (ta-IN)", isRtl = false, needsHumanLegalReview = true),
    ML_IN("ml-IN", "Malayalam (ml-IN)", isRtl = false, needsHumanLegalReview = true),
    KN_IN("kn-IN", "Kannada (kn-IN)", isRtl = false, needsHumanLegalReview = true),
    TE_IN("te-IN", "Telugu (te-IN)", isRtl = false, needsHumanLegalReview = true),
    OR_IN("or-IN", "Odia (or-IN)", isRtl = false, needsHumanLegalReview = true),
    BN_IN("bn-IN", "Bengali (bn-IN)", isRtl = false, needsHumanLegalReview = true);

    fun toLocale(): Locale = Locale.forLanguageTag(localeCode)

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.localeCode.equals(code, ignoreCase = true) } ?: EN_IN
    }
}

object AccessibilityScaleSpec {
    const val DEFAULT_PERCENT = 85
    const val MIN_PERCENT = 50
    const val MAX_PERCENT = 200
    const val STEP_PERCENT = 5

    val VALID_PERCENTS: List<Int> = (MIN_PERCENT..MAX_PERCENT step STEP_PERCENT).toList()

    fun sanitizePercent(percent: Int?): Int? {
        percent ?: return null
        val clamped = percent.coerceIn(MIN_PERCENT, MAX_PERCENT)
        val stepsFromMin = ((clamped - MIN_PERCENT) + (STEP_PERCENT / 2)) / STEP_PERCENT
        return (MIN_PERCENT + stepsFromMin * STEP_PERCENT).coerceIn(MIN_PERCENT, MAX_PERCENT)
    }

    fun stepDown(currentPercent: Int?, systemFontScale: Float = 1.0f): Int {
        val base = sanitizePercent(currentPercent)
            ?: sanitizePercent((systemFontScale * 100f).roundToInt())
            ?: 100
        return (base - STEP_PERCENT).coerceIn(MIN_PERCENT, MAX_PERCENT)
    }

    fun stepUp(currentPercent: Int?, systemFontScale: Float = 1.0f): Int {
        val base = sanitizePercent(currentPercent)
            ?: sanitizePercent((systemFontScale * 100f).roundToInt())
            ?: 100
        return (base + STEP_PERCENT).coerceIn(MIN_PERCENT, MAX_PERCENT)
    }

    /**
     * Prevents double-scaling:
     * - When [overridePercent] is null, Android's system [systemFontScale] is used directly.
     * - When [overridePercent] is set (50%..200% in 5% steps), it cleanly sets the active
     *   Compose fontScale directly to (overridePercent / 100f) rather than multiplying by systemFontScale.
     */
    fun resolveEffectiveFontScale(systemFontScale: Float, overridePercent: Int?): Float {
        val sanitized = sanitizePercent(overridePercent)
        return if (sanitized == null) {
            systemFontScale.coerceIn(0.5f, 2.5f)
        } else {
            sanitized / 100f
        }
    }

    fun effectivePercent(systemFontScale: Float, overridePercent: Int?): Int {
        return sanitizePercent(overridePercent) ?: (systemFontScale * 100f).roundToInt().coerceIn(50, 250)
    }
}

enum class LauncherAppearancePreset(
    val id: String,
    val label: String,
    val subtitle: String,
    val aliasClassName: String
) {
    DEFAULT(
        id = "default",
        label = "ConsentMate (Default)",
        subtitle = "Standard shield emblem & ConsentMate title",
        aliasClassName = "com.example.LauncherDefault"
    ),
    JOURNAL(
        id = "journal",
        label = "Personal Notes",
        subtitle = "Predefined discreet title on home screen",
        aliasClassName = "com.example.LauncherNotes"
    ),
    WELLNESS(
        id = "wellness",
        label = "Wellness Log",
        subtitle = "Neutral wellbeing utility title",
        aliasClassName = "com.example.LauncherWellness"
    )
}

enum class ParticipantGender(val label: String) {
    MALE("Male"),
    FEMALE("Female")
}

data class ParticipantProfile(
    val firstName: String = "",
    val middleName: String = "",
    val lastName: String = "",
    val alias: String = "",
    val dateOfBirthMillis: Long? = null,
    val gender: ParticipantGender? = null,
    val meetingLatitude: Double? = null,
    val meetingLongitude: Double? = null,
    val locationAccuracyMeters: Float? = null,
    val locationProvider: String = "",
    val locationCapturedAtMillis: Long? = null,
    val locationIsMocked: Boolean = false,
    val adultDeclarationConfirmed: Boolean = false,
    val installationId: String = ""
) {
    val fullName: String
        get() = listOf(firstName, middleName, lastName)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString(" ")

    val displayName: String
        get() = fullName.ifBlank { alias.trim() }

    val discreetAlias: String
        get() = alias.trim()

    fun calculatedAgeYears(referenceMillis: Long = System.currentTimeMillis()): Int? {
        val dob = dateOfBirthMillis ?: return null
        val birthCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = dob }
        val refCal = Calendar.getInstance().apply { timeInMillis = referenceMillis }
        var age = refCal.get(Calendar.YEAR) - birthCal.get(Calendar.YEAR)
        val refMonth = refCal.get(Calendar.MONTH)
        val birthMonth = birthCal.get(Calendar.MONTH)
        if (refMonth < birthMonth ||
            (refMonth == birthMonth && refCal.get(Calendar.DAY_OF_MONTH) < birthCal.get(Calendar.DAY_OF_MONTH))
        ) {
            age--
        }
        return age.coerceAtLeast(0)
    }

    fun isAdultByDob(referenceMillis: Long = System.currentTimeMillis()): Boolean {
        val age = calculatedAgeYears(referenceMillis) ?: return false
        return age >= 18
    }

    val hasLocation: Boolean
        get() = meetingLatitude != null && meetingLongitude != null

    val isComplete: Boolean
        get() = firstName.isNotBlank() &&
            lastName.isNotBlank() &&
            dateOfBirthMillis != null &&
            isAdultByDob() &&
            gender != null &&
            hasLocation &&
            adultDeclarationConfirmed
}

data class LegalConsentState(
    val acknowledgedRecordTool: Boolean = false,
    val acknowledgedRevocableConsent: Boolean = false,
    val acknowledgedUnverifiedIdentity: Boolean = false,
    val acceptedAtMillis: Long? = null,
    val policyVersion: String = "3.0-local"
) {
    val isAccepted: Boolean
        get() = acknowledgedRecordTool &&
            acknowledgedRevocableConsent &&
            acknowledgedUnverifiedIdentity &&
            acceptedAtMillis != null
}

enum class ReadinessStatus {
    GRANTED,
    ACTION_NEEDED,
    HARDWARE_UNAVAILABLE
}

data class DeviceReadinessItem(
    val id: String,
    val title: String,
    val rationale: String,
    val status: ReadinessStatus,
    val hardwareDetail: String,
    val permissions: List<String>,
    val isEssential: Boolean,
    val requiresRuntimePermission: Boolean,
    val systemNote: String
)

enum class BluetoothAdapterStatus {
    AVAILABLE_ENABLED,
    AVAILABLE_DISABLED,
    UNAVAILABLE
}

enum class ConnectionPhase {
    IDLE,
    SCANNING,
    LISTENING,
    CONNECTING,
    HANDSHAKING,
    AWAITING_SAS_CONFIRMATION,
    AUTHENTICATED,
    DISCONNECTED_RECOVERABLE,
    ERROR
}

data class BluetoothPeer(
    val address: String,
    val deviceName: String,
    val isBonded: Boolean,
    val rssi: Int? = null
)

data class PartnerProfileSummary(
    val installationId: String,
    val displayName: String,
    val calculatedAge: Int,
    val genderLabel: String,
    val latitude: Double,
    val longitude: Double,
    val adultDeclared: Boolean,
    val partnerWallClockMillis: Long? = null,
    val partnerTimezoneId: String? = null,
    val partnerElapsedRealtimeMillis: Long? = null,
    val signingPublicKeyBase64: String? = null,
    val signingPublicKeySha256: String? = null
)

data class PartnerConnectionState(
    val adapterStatus: BluetoothAdapterStatus = BluetoothAdapterStatus.UNAVAILABLE,
    val phase: ConnectionPhase = ConnectionPhase.IDLE,
    val discoveredPeers: List<BluetoothPeer> = emptyList(),
    val connectedPeer: BluetoothPeer? = null,
    val partnerSummary: PartnerProfileSummary? = null,
    val sasVerificationCode: String? = null,
    val localSasConfirmed: Boolean = false,
    val remoteSasConfirmed: Boolean = false,
    val sessionLockedToTwoParticipants: Boolean = false,
    val rejectedThirdPartyAttempts: Int = 0,
    val bluetoothInterruptionCount: Int = 0,
    val clockSkewMillis: Long? = null,
    val statusMessage: String = "Bluetooth adapter ready to scan or listen.",
    val errorMessage: String? = null
) {
    val isAuthenticated: Boolean
        get() = phase == ConnectionPhase.AUTHENTICATED &&
            connectedPeer != null &&
            partnerSummary != null &&
            partnerSummary.calculatedAge >= 18 &&
            partnerSummary.adultDeclared &&
            localSasConfirmed &&
            remoteSasConfirmed
}

data class NormalizedFaceBox(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

data class FaceDetectionResult(
    val faceCount: Int,
    val boundingBoxes: List<NormalizedFaceBox> = emptyList(),
    val disclaimer: String = "On-device face detection only. Confirms face count, not identity or age."
)

enum class ApprovalDecision(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

enum class JointSelfiePhase {
    CAMERA_READY,
    PROCESSING_CAPTURE,
    FACE_CHECK_FAILED,
    PENDING_DUAL_APPROVAL,
    APPROVED_BY_BOTH,
    REJECTED
}

data class JointSelfieState(
    val phase: JointSelfiePhase = JointSelfiePhase.CAMERA_READY,
    val sessionId: String = "",
    val encryptedFilePath: String? = null,
    val imageSha256: String? = null,
    val capturedByLocalDevice: Boolean = false,
    val detectedFaceCount: Int = 0,
    val faceBoxes: List<NormalizedFaceBox> = emptyList(),
    val localDecision: ApprovalDecision = ApprovalDecision.PENDING,
    val partnerDecision: ApprovalDecision = ApprovalDecision.PENDING,
    val capturedAtMillis: Long? = null,
    val statusMessage: String = "Position both participants clearly inside the live camera frame.",
    val transferStatusMessage: String = ""
) {
    val isAccessUnlocked: Boolean
        get() = phase == JointSelfiePhase.APPROVED_BY_BOTH &&
            localDecision == ApprovalDecision.APPROVED &&
            partnerDecision == ApprovalDecision.APPROVED &&
            detectedFaceCount == 2 &&
            !imageSha256.isNullOrBlank() &&
            !encryptedFilePath.isNullOrBlank()
}

enum class AgreementStatus(val label: String) {
    AGREED("Mutually Agreed"),
    NOT_MUTUALLY_AGREED("Not Mutually Agreed"),
    MUTUALLY_DECLINED("Mutually Declined"),
    UNRESOLVED("Unresolved / Draft")
}

enum class ParameterParticipantVote(val label: String, val description: String) {
    AGREE("Agree", "I am comfortable with this activity."),
    DO_NOT_AGREE("Do Not Agree", "I do not consent to this activity."),
    DISCUSS_FIRST("Discuss First", "I need further discussion before deciding."),
    NOT_DECIDED("Not Decided", "I have not made a decision.");

    val isResolved: Boolean
        get() = this == AGREE || this == DO_NOT_AGREE

    val isUnresolved: Boolean
        get() = this == DISCUSS_FIRST || this == NOT_DECIDED
}

data class ConsentParameter(
    val id: String,
    val category: ConsentParameterCategory,
    val title: String,
    val description: String,
    val localVote: ParameterParticipantVote = ParameterParticipantVote.NOT_DECIDED,
    val partnerVote: ParameterParticipantVote = ParameterParticipantVote.NOT_DECIDED,
    val note: String = "",
    val updatedAtMillis: Long,
    val versionIntroduced: Int = 1,
    val hasLocalResponded: Boolean = localVote != ParameterParticipantVote.NOT_DECIDED,
    val hasPartnerResponded: Boolean = partnerVote != ParameterParticipantVote.NOT_DECIDED,
    val isStandardCatalogueItem: Boolean = StandardIntimacyCatalogue.findById(id) != null,
    val conditions: List<ActivityCondition> = emptyList()
) {
    val status: AgreementStatus
        get() = when {
            localVote == ParameterParticipantVote.NOT_DECIDED || partnerVote == ParameterParticipantVote.NOT_DECIDED ||
                localVote == ParameterParticipantVote.DISCUSS_FIRST || partnerVote == ParameterParticipantVote.DISCUSS_FIRST -> AgreementStatus.UNRESOLVED
            localVote == ParameterParticipantVote.AGREE && partnerVote == ParameterParticipantVote.AGREE -> AgreementStatus.AGREED
            localVote == ParameterParticipantVote.DO_NOT_AGREE && partnerVote == ParameterParticipantVote.DO_NOT_AGREE -> AgreementStatus.MUTUALLY_DECLINED
            else -> AgreementStatus.NOT_MUTUALLY_AGREED
        }

    val hasUnresolvedOrConflictingConditions: Boolean
        get() = conditions.any { !it.isResolvedForBoth }

    val hasProtectionCondition: Boolean
        get() = conditions.any { it.type.isProtectionCondition }

    val statusLabelWithConditions: String
        get() = when {
            status == AgreementStatus.AGREED && conditions.any { it.hasConflictOrDecline } ->
                "Blocked by Condition Conflict"
            status == AgreementStatus.AGREED && hasUnresolvedOrConflictingConditions ->
                "Pending Condition Review"
            status == AgreementStatus.AGREED && conditions.isNotEmpty() ->
                "Mutually Agreed (With Conditions)"
            else -> status.label
        }
}

enum class TimelineEventType(val label: String) {
    LEGAL("Legal"),
    CONNECTION("Connection"),
    CONFIRMATION("Confirmation"),
    PARAMETER("Parameter"),
    INTEGRITY("Integrity"),
    WITHDRAWAL("Withdrawal"),
    VERSION("Version"),
    SESSION("Session"),
    REPORT("Report")
}

data class TimeIntegritySnapshot(
    val capturedAtWallClockMillis: Long = System.currentTimeMillis(),
    val utcIsoTimestamp: String = "",
    val timezoneId: String = "",
    val timezoneOffsetLabel: String = "",
    val monotonicElapsedRealtimeMillis: Long = 0L,
    val uptimeMillis: Long = 0L,
    val bootCount: Int? = null,
    val autoTimeEnabled: Boolean = false,
    val autoTimezoneEnabled: Boolean = false,
    val gnssTimeMillis: Long? = null,
    val gnssTimeSource: String = "Unavailable",
    val networkTimeMillis: Long? = null,
    val networkTimeSource: String = "Unavailable",
    val timezoneMatchesLocation: Boolean? = null,
    val timezoneLocationNote: String = "Location required to evaluate solar timezone alignment.",
    val crossDeviceClockSkewMillis: Long? = null,
    val clockDiscrepancyDetected: Boolean = false,
    val clockDiscrepancyReason: String? = null,
    val mockLocationIndicator: Boolean = false,
    val bluetoothInterruptionCount: Int = 0,
    val rootIndicatorDetected: Boolean = false,
    val rootIndicatorDetails: String = "Informational check only; rooted devices are not blocked.",
    val continuityIntact: Boolean = true
)

data class TimelineEvent(
    val id: String,
    val timestampMillis: Long,
    val utcIsoTimestamp: String = "",
    val timezoneId: String = "",
    val monotonicElapsedMillis: Long = 0L,
    val bootCount: Int? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationAccuracyMeters: Float? = null,
    val clockSkewMillis: Long? = null,
    val type: TimelineEventType,
    val title: String,
    val detail: String,
    val isSimulated: Boolean = false,
    val hasDiscrepancy: Boolean = false,
    val verificationTag: String
)

data class DeviceSignatureResult(
    val algorithm: String = "SHA256withECDSA",
    val publicKeyBase64: String,
    val publicKeySha256: String,
    val signatureBase64: String
)

data class SessionRecordVersion(
    val versionNumber: Int,
    val createdAtMillis: Long,
    val utcIsoTimestamp: String,
    val changeSummary: String,
    val isWithdrawalVersion: Boolean = false,
    val previousVersionSha256: String,
    val recordSha256: String,
    val canonicalParameterDigest: String = "",
    val confirmedByLocal: Boolean,
    val confirmedByPartner: Boolean,
    val localConfirmTimestampMillis: Long? = null,
    val partnerConfirmTimestampMillis: Long? = null,
    val localSignatureBase64: String? = null,
    val localSignerKeySha256: String? = null,
    val partnerSignatureBase64: String? = null,
    val partnerSignerKeySha256: String? = null,
    val selfieSha256: String?,
    val parameterSnapshot: List<ConsentParameter>,
    val eventSequenceIds: List<String>,
    val integritySnapshot: TimeIntegritySnapshot
)

enum class ReportFormat(
    val extension: String,
    val mimeType: String,
    val label: String,
    val classificationLabel: String
) {
    PDF(
        extension = "pdf",
        mimeType = "application/pdf",
        label = "PDF",
        classificationLabel = "Primary Evidence-Oriented Format"
    ),
    DOCX(
        extension = "docx",
        mimeType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        label = "DOCX",
        classificationLabel = "Editable Copy (Convenience Only)"
    ),
    XLSX(
        extension = "xlsx",
        mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        label = "XLSX",
        classificationLabel = "Editable Copy (Convenience Only)"
    )
}

enum class SignatureArchitectureStatus(val label: String) {
    NOT_YET_SIGNED("Architecture Ready — Cryptographic Signatures Pending"),
    LOCAL_KEY_REGISTERED_UNVERIFIED("Device ECDSA Key Registered — Confirmation Signature Not Verified"),
    PARTNER_SIGNATURE_RECORDED_UNVERIFIED("Partner Confirmation Signature Recorded — Local Confirmation Pending"),
    SIGNATURE_METADATA_INCOMPLETE("Confirmation Metadata Incomplete — Signature Status Unverified"),
    SIGNED_BY_BOTH_DEVICES("Both Device Confirmation Signatures Recorded — Export File Not Digitally Signed")
}

data class DeviceKeyMetadata(
    val keyAlias: String = "consentmate_participant_signing_ec_v1",
    val keyGenerated: Boolean = false,
    val algorithm: String = "EC P-256 / SHA256withECDSA",
    val publicKeyBase64: String = "",
    val publicKeySha256Preview: String = "Not generated",
    val hardwareBackedNote: String = "Stored inside Android Keystore; never exported."
)

data class PublisherAttestationInfo(
    val packageId: String,
    val versionName: String,
    val versionCode: Long,
    val apkSigningCertSha256: String,
    val attestationNote: String = "Identifies software build only. Developer does NOT witness, verify, or certify participant identity or interaction truth."
)

data class ConsentReport(
    val id: String,
    val title: String,
    val format: ReportFormat = ReportFormat.PDF,
    val createdAtMillis: Long,
    val utcIsoTimestamp: String,
    val sessionId: String,
    val versionNumber: Int,
    val recordSha256: String,
    val previousVersionSha256: String,
    val participantsSummary: String,
    val agreedCount: Int,
    val pendingCount: Int,
    val rejectedCount: Int,
    val withdrawnCount: Int,
    val localAgreedCount: Int = 0,
    val localDeclinedCount: Int = 0,
    val partnerAgreedCount: Int = 0,
    val partnerDeclinedCount: Int = 0,
    val unresolvedDraftHistoryCount: Int = 0,
    val withdrawalEventCount: Int = 0,
    val versionChangeCount: Int = 0,
    val customAgreementCount: Int = 0,
    val activeConditionCount: Int = 0,
    val timelineCount: Int,
    val selfieSha256Preview: String,
    val signatureStatus: SignatureArchitectureStatus = SignatureArchitectureStatus.NOT_YET_SIGNED,
    val exportedFileName: String? = null,
    val exportedFileSha256: String? = null,
    val previewSections: Map<String, String> = emptyMap(),
    val isSimulated: Boolean = false
)

enum class SessionLifecycleStatus(val label: String) {
    READY("Ready"),
    ACTIVE("Active"),
    PAUSED("Paused"),
    WITHDRAWN("Consent Withdrawn"),
    ENDED("Ended")
}

enum class ReconciliationStatus(val label: String) {
    IDLE("Synchronized"),
    AWAITING_PARTNER_SYNC("Reconciling Latest Version..."),
    RECONCILED("Version Reconciled After Reconnect"),
    CONFLICT_RESOLVED("Divergence Reconciled — Fresh Confirmation Required")
}

enum class SessionPipelineStage(val stepNumber: Int, val label: String) {
    PROFILE_NOT_READY(1, "Complete Profile & Permissions"),
    BLUETOOTH_DISCONNECTED(2, "Pair & Authenticate via Bluetooth"),
    SELFIE_REQUIRED(3, "Capture Fresh Joint Selfie"),
    SELFIE_REJECTED(3, "Selfie Rejected — Retake or Close"),
    SELFIE_PENDING_MUTUAL_APPROVAL(4, "Approve Same Selfie on Both Devices"),
    CONNECTION_INTERRUPTED_PAUSED(5, "Connection Dropped — Edits Paused"),
    RECONCILIATION_PENDING(5, "Reconciling Version After Reconnect"),
    PARAMETERS_UNLOCKED(6, "Confirm Exact Same Parameter Version"),
    REPORT_AVAILABLE(7, "Mutually Confirmed — Report Available"),
    WITHDRAWN(7, "Consent Withdrawn Immediately"),
    ENDED(7, "Session Concluded")
}

data class ConsentSessionState(
    val sessionId: String = "SES-LOCAL-101",
    val status: SessionLifecycleStatus = SessionLifecycleStatus.READY,
    val partnerDisplayName: String = "No Partner Linked",
    val currentVersionNumber: Int = 0,
    val latestRecordSha256: String = "UNCOMMITTED",
    val currentCanonicalParameterDigest: String = "",
    val localParametersConfirmed: Boolean = false,
    val partnerParametersConfirmed: Boolean = false,
    val localConfirmedDigest: String? = null,
    val partnerConfirmedDigest: String? = null,
    val requiresReconciliation: Boolean = false,
    val reconciliationStatus: ReconciliationStatus = ReconciliationStatus.IDLE,
    val withdrawalReason: String? = null,
    val startedAtMillis: Long? = null,
    val lastCheckInMillis: Long? = null,
    val checkInCount: Int = 0
) {
    val bothConfirmedFinalParameters: Boolean
        get() = status != SessionLifecycleStatus.WITHDRAWN &&
            status != SessionLifecycleStatus.ENDED &&
            !requiresReconciliation &&
            currentVersionNumber > 0 &&
            currentCanonicalParameterDigest.isNotBlank() &&
            localParametersConfirmed &&
            partnerParametersConfirmed &&
            localConfirmedDigest == currentCanonicalParameterDigest &&
            partnerConfirmedDigest == currentCanonicalParameterDigest
}

data class PrivacySettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val appTheme: AppThemeId = AppThemeId.CONSENTMATE_NAVY,
    val appLanguage: AppLanguage = AppLanguage.EN_IN,
    val textScalePercent: Int? = AccessibilityScaleSpec.DEFAULT_PERCENT,
    val highContrastEnabled: Boolean = false,
    val reducedMotionEnabled: Boolean = false,
    val alwaysShowStatusLabels: Boolean = true,
    val enhancedFocusOutlines: Boolean = true,
    val screenCaptureProtectionEnabled: Boolean = false,
    val discreetModeEnabled: Boolean = false,
    val requireLockOnResume: Boolean = false,
    val localRetentionDays: Int = 30,
    val launcherPreset: LauncherAppearancePreset = LauncherAppearancePreset.DEFAULT
)

data class LocationCaptureResult(
    val latitude: Double,
    val longitude: Double,
    val provider: String,
    val accuracyMeters: Float?,
    val capturedAtMillis: Long,
    val isMockLocation: Boolean = false
)

data class LocalStorageInventory(
    val encryptedFileCount: Int = 0,
    val encryptedTotalBytes: Long = 0L,
    val exportedReportCount: Int = 0,
    val exportedTotalBytes: Long = 0L
)

enum class FinalisationBlockReason {
    SESSION_WITHDRAWN,
    SESSION_ENDED,
    SELFIE_NOT_UNLOCKED,
    BLUETOOTH_NOT_AUTHENTICATED,
    RECONCILIATION_PENDING,
    EMPTY_CATALOGUE,
    UNRESOLVED_ACTIVITIES,
    UNRESOLVED_OR_CONFLICTING_CONDITIONS,
    INVALID_CUSTOM_ACTIVITY,
    VERSION_NOT_CONFIRMED_BY_BOTH,
    CONFIRMATION_DIGEST_MISMATCH
}

data class OutstandingActivity(
    val parameterId: String,
    val title: String,
    val localVote: ParameterParticipantVote,
    val partnerVote: ParameterParticipantVote,
    val needsLocalResponse: Boolean,
    val needsPartnerResponse: Boolean,
    val conditionIssueSummary: String? = null,
    val invalidCustomReason: String? = null
) {
    fun formatPendingParticipants(
        localLabel: String,
        partnerLabel: String
    ): String {
        val parts = buildList {
            if (needsLocalResponse) add("$localLabel (${localVote.label})")
            if (needsPartnerResponse) add("$partnerLabel (${partnerVote.label})")
            if (!conditionIssueSummary.isNullOrBlank()) add(conditionIssueSummary)
            if (!invalidCustomReason.isNullOrBlank()) add(invalidCustomReason)
        }
        return parts.joinToString(", ")
    }
}

data class FinalisationGateResult(
    val canConfirmLocally: Boolean,
    val isMutuallyFinalised: Boolean,
    val blockReasons: List<FinalisationBlockReason>,
    val outstandingActivities: List<OutstandingActivity>,
    val summaryMessage: String
)

object ConsentFinalisationEvaluator {
    const val UNRESOLVED_GATE_MESSAGE =
        "Your consent record cannot be finalised yet. Both participants must independently resolve every listed activity as either Agree or Do Not Agree."

    const val CONDITION_GATE_MESSAGE =
        "Your consent record cannot be finalised yet. All attached activity conditions and protection requirements must be mutually acknowledged without conflict."

    const val NON_IRREVOCABLE_NOTICE =
        "Recorded selections represent participants' independently declared decisions at the relevant recorded time only — NOT irrevocable permission, NOT universal consent for an encounter or relationship, and NOT proof of continuing consent."

    const val MEDICAL_AND_CAPACITY_NOTICE =
        "Educational & sexual-health notes are general information only, NOT medical or legal advice. Completing this questionnaire cannot establish sobriety, absence of intoxication, or legal decision-making capacity."

    fun evaluate(
        parameters: List<ConsentParameter>,
        sessionState: ConsentSessionState,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState,
        latestVersion: SessionRecordVersion? = null
    ): FinalisationGateResult {
        val reasons = mutableListOf<FinalisationBlockReason>()
        if (sessionState.status == SessionLifecycleStatus.WITHDRAWN) {
            reasons.add(FinalisationBlockReason.SESSION_WITHDRAWN)
        }
        if (sessionState.status == SessionLifecycleStatus.ENDED) {
            reasons.add(FinalisationBlockReason.SESSION_ENDED)
        }
        if (!selfieState.isAccessUnlocked) {
            reasons.add(FinalisationBlockReason.SELFIE_NOT_UNLOCKED)
        }
        if (!connectionState.isAuthenticated) {
            reasons.add(FinalisationBlockReason.BLUETOOTH_NOT_AUTHENTICATED)
        }
        if (sessionState.requiresReconciliation) {
            reasons.add(FinalisationBlockReason.RECONCILIATION_PENDING)
        }
        if (parameters.isEmpty()) {
            reasons.add(FinalisationBlockReason.EMPTY_CATALOGUE)
        }

        var hasUnresolvedVotes = false
        var hasConditionBlock = false
        var hasInvalidCustom = false

        val outstanding = parameters.mapNotNull { param ->
            val localNeeds = !param.localVote.isResolved
            val partnerNeeds = !param.partnerVote.isResolved
            if (localNeeds || partnerNeeds) {
                hasUnresolvedVotes = true
            }

            val unresolvedCond = param.conditions.filter { !it.isResolvedForBoth }
            val conditionSummary = if (unresolvedCond.isNotEmpty()) {
                hasConditionBlock = true
                unresolvedCond.joinToString("; ") { cond ->
                    val statusTag = if (cond.hasConflictOrDecline) "Condition declined/conflicting" else "Condition awaiting mutual review"
                    "$statusTag: ${cond.type.label}"
                }
            } else {
                null
            }

            val customCheck = if (!param.isStandardCatalogueItem) {
                CustomActivityValidator.validate(param.title, param.description)
            } else {
                CustomValidationResult(true)
            }
            val customError = if (!customCheck.isValid) {
                hasInvalidCustom = true
                customCheck.errorMessage ?: "Invalid custom activity wording"
            } else {
                null
            }

            if (localNeeds || partnerNeeds || conditionSummary != null || customError != null) {
                OutstandingActivity(
                    parameterId = param.id,
                    title = param.title,
                    localVote = param.localVote,
                    partnerVote = param.partnerVote,
                    needsLocalResponse = localNeeds,
                    needsPartnerResponse = partnerNeeds,
                    conditionIssueSummary = conditionSummary,
                    invalidCustomReason = customError
                )
            } else {
                null
            }
        }
        if (hasUnresolvedVotes) {
            reasons.add(FinalisationBlockReason.UNRESOLVED_ACTIVITIES)
        }
        if (hasConditionBlock) {
            reasons.add(FinalisationBlockReason.UNRESOLVED_OR_CONFLICTING_CONDITIONS)
        }
        if (hasInvalidCustom) {
            reasons.add(FinalisationBlockReason.INVALID_CUSTOM_ACTIVITY)
        }

        val canConfirmLocally = FinalisationBlockReason.SESSION_WITHDRAWN !in reasons &&
            FinalisationBlockReason.SESSION_ENDED !in reasons &&
            FinalisationBlockReason.SELFIE_NOT_UNLOCKED !in reasons &&
            FinalisationBlockReason.BLUETOOTH_NOT_AUTHENTICATED !in reasons &&
            FinalisationBlockReason.RECONCILIATION_PENDING !in reasons &&
            FinalisationBlockReason.EMPTY_CATALOGUE !in reasons &&
            outstanding.isEmpty()

        val digest = sessionState.currentCanonicalParameterDigest
        val bothConfirmedSameDigest = sessionState.currentVersionNumber > 0 &&
            digest.isNotBlank() &&
            sessionState.localParametersConfirmed &&
            sessionState.partnerParametersConfirmed &&
            sessionState.localConfirmedDigest == digest &&
            sessionState.partnerConfirmedDigest == digest

        if (canConfirmLocally && !bothConfirmedSameDigest) {
            if (sessionState.localParametersConfirmed != sessionState.partnerParametersConfirmed ||
                (!sessionState.localParametersConfirmed && !sessionState.partnerParametersConfirmed)
            ) {
                reasons.add(FinalisationBlockReason.VERSION_NOT_CONFIRMED_BY_BOTH)
            } else {
                reasons.add(FinalisationBlockReason.CONFIRMATION_DIGEST_MISMATCH)
            }
        }

        val latestVersionValid = if (latestVersion == null) {
            true
        } else {
            !latestVersion.isWithdrawalVersion &&
                latestVersion.confirmedByLocal &&
                latestVersion.confirmedByPartner &&
                latestVersion.canonicalParameterDigest == digest &&
                latestVersion.parameterSnapshot.isNotEmpty() &&
                latestVersion.parameterSnapshot.all {
                    it.localVote.isResolved &&
                        it.partnerVote.isResolved &&
                        !it.hasUnresolvedOrConflictingConditions
                }
        }

        if (canConfirmLocally && bothConfirmedSameDigest && !latestVersionValid) {
            reasons.add(FinalisationBlockReason.CONFIRMATION_DIGEST_MISMATCH)
        }

        val isMutuallyFinalised = canConfirmLocally && bothConfirmedSameDigest && latestVersionValid

        val message = when {
            FinalisationBlockReason.SESSION_WITHDRAWN in reasons ->
                "Consent was withdrawn. This session cannot be finalised; earlier exported reports remain preserved."
            FinalisationBlockReason.SESSION_ENDED in reasons ->
                "Session has ended and can no longer be finalised."
            FinalisationBlockReason.SELFIE_NOT_UNLOCKED in reasons ->
                "Both participants must capture and independently approve the mandatory joint selfie first."
            FinalisationBlockReason.BLUETOOTH_NOT_AUTHENTICATED in reasons ->
                "Active 1-to-1 Bluetooth authentication is required before finalising."
            FinalisationBlockReason.RECONCILIATION_PENDING in reasons ->
                "Version reconciliation after reconnect must finish before finalising."
            FinalisationBlockReason.EMPTY_CATALOGUE in reasons ->
                "At least one consent activity must be present in the catalogue."
            hasInvalidCustom ->
                "All custom agreements must contain specific, unambiguous wording before finalising."
            hasUnresolvedVotes ->
                UNRESOLVED_GATE_MESSAGE
            hasConditionBlock ->
                CONDITION_GATE_MESSAGE
            !isMutuallyFinalised ->
                "Both participants must independently confirm the exact same catalogue version (${digest.take(12).ifBlank { "pending" }})."
            else ->
                "Both participants independently resolved all activities and confirmed version v${sessionState.currentVersionNumber}."
        }

        return FinalisationGateResult(
            canConfirmLocally = canConfirmLocally,
            isMutuallyFinalised = isMutuallyFinalised,
            blockReasons = reasons,
            outstandingActivities = outstanding,
            summaryMessage = message
        )
    }
}

