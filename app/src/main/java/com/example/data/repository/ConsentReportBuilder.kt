package com.example.data.repository

import com.example.domain.model.AgreementStatus
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentReport
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.JointSelfieState
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionRecordVersion
import com.example.domain.model.SignatureArchitectureStatus
import com.example.domain.model.TimelineEvent
import com.example.domain.model.TimelineEventType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

internal object ConsentReportBuilder {
    const val SYNTHETIC_WATERMARK = "DEVELOPER TEST — SYNTHETIC DATA — NOT VALID EVIDENCE"

    internal fun signatureArchitectureStatus(
        version: SessionRecordVersion,
        deviceKeyMetadata: DeviceKeyMetadata
    ): SignatureArchitectureStatus {
        val localMetadataPresent = !version.localSignatureBase64.isNullOrBlank() ||
            !version.localSignerKeySha256.isNullOrBlank() || version.localConfirmTimestampMillis != null
        val partnerMetadataPresent = !version.partnerSignatureBase64.isNullOrBlank() ||
            !version.partnerSignerKeySha256.isNullOrBlank() || version.partnerConfirmTimestampMillis != null
        val localComplete = version.confirmedByLocal &&
            !version.localSignatureBase64.isNullOrBlank() &&
            !version.localSignerKeySha256.isNullOrBlank() &&
            version.localConfirmTimestampMillis != null
        val partnerComplete = version.confirmedByPartner &&
            !version.partnerSignatureBase64.isNullOrBlank() &&
            !version.partnerSignerKeySha256.isNullOrBlank() &&
            version.partnerConfirmTimestampMillis != null

        if ((localMetadataPresent && !localComplete) ||
            (partnerMetadataPresent && !partnerComplete) ||
            (version.confirmedByLocal && !localComplete) ||
            (version.confirmedByPartner && !partnerComplete)
        ) return SignatureArchitectureStatus.SIGNATURE_METADATA_INCOMPLETE

        return when {
            localComplete && partnerComplete -> SignatureArchitectureStatus.SIGNED_BY_BOTH_DEVICES
            partnerComplete -> SignatureArchitectureStatus.PARTNER_SIGNATURE_RECORDED_UNVERIFIED
            localComplete -> SignatureArchitectureStatus.LOCAL_KEY_REGISTERED_UNVERIFIED
            deviceKeyMetadata.keyGenerated -> SignatureArchitectureStatus.LOCAL_KEY_REGISTERED_UNVERIFIED
            else -> SignatureArchitectureStatus.NOT_YET_SIGNED
        }
    }

    fun buildReport(
        format: ReportFormat,
        committedVersion: SessionRecordVersion,
        currentSession: ConsentSessionState,
        allVersions: List<SessionRecordVersion>,
        allEvents: List<TimelineEvent>,
        profile: ParticipantProfile,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState,
        deviceKeyMetadata: DeviceKeyMetadata,
        publisherInfo: PublisherAttestationInfo,
        isSimulated: Boolean,
        languageCode: String = "en-IN"
    ): ConsentReport {
        val currentParams = committedVersion.parameterSnapshot
        val agreed = currentParams.count { it.status == AgreementStatus.AGREED }
        val pending = currentParams.count { it.status == AgreementStatus.UNRESOLVED }
        val rejected = currentParams.count { it.status == AgreementStatus.NOT_MUTUALLY_AGREED }
        val withdrawn = currentParams.count { it.status == AgreementStatus.MUTUALLY_DECLINED }
        val localAgreed = currentParams.count { it.localVote == ParameterParticipantVote.AGREE }
        val localDeclined = currentParams.count { it.localVote == ParameterParticipantVote.DO_NOT_AGREE }
        val partnerAgreed = currentParams.count { it.partnerVote == ParameterParticipantVote.AGREE }
        val partnerDeclined = currentParams.count { it.partnerVote == ParameterParticipantVote.DO_NOT_AGREE }

        val customItems = currentParams.filter { !it.isStandardCatalogueItem || it.category == ConsentParameterCategory.CUSTOM_AGREEMENTS }
        val conditionEntries = currentParams.flatMap { p ->
            p.conditions.map { c -> p to c }
        }
        val protectionItems = currentParams.filter {
            it.category == ConsentParameterCategory.PROTECTION_CONTRACEPTION || it.hasProtectionCondition
        }

        val priorDraftUnresolved = allVersions
            .flatMap { ver ->
                ver.parameterSnapshot
                    .filter { !it.localVote.isResolved || !it.partnerVote.isResolved || it.hasUnresolvedOrConflictingConditions }
                    .map { p ->
                        "v${ver.versionNumber}: ${p.title} (Local: ${p.localVote.label}, Partner: ${p.partnerVote.label})"
                    }
            }
            .distinct()
        val withdrawalEvents = allEvents.filter { it.type == TimelineEventType.WITHDRAWAL }
        val versionCount = allVersions.size

        val participantA = profile.displayName.ifBlank { "Local Participant" }
        val participantB = connectionState.partnerSummary?.displayName ?: currentSession.partnerDisplayName
        val integrity = committedVersion.integritySnapshot
        val reportId = "RPT-V${committedVersion.versionNumber}-${UUID.randomUUID().toString().take(5).uppercase()}"

        val reportSignatureStatus = signatureArchitectureStatus(committedVersion, deviceKeyMetadata)

        val mutuallyAgreedItems = currentParams.filter { it.status == AgreementStatus.AGREED }
        val mutuallyDeclinedItems = currentParams.filter { it.status == AgreementStatus.MUTUALLY_DECLINED }
        val disagreementItems = currentParams.filter { it.status == AgreementStatus.NOT_MUTUALLY_AGREED }

        val sections = linkedMapOf<String, String>()
        if (isSimulated) {
            sections["0. Developer Sandbox Watermark"] =
                "$SYNTHETIC_WATERMARK — Generated in Developer Test Mode for solo verification only."
        }
        sections["1. Participant Declarations"] = buildString {
            appendLine("Local Participant: $participantA (Age: ${profile.calculatedAgeYears() ?: "N/A"}, Gender: ${profile.gender?.label ?: "N/A"}, 18+ Self-Declared: ${profile.adultDeclarationConfirmed})")
            val partner = connectionState.partnerSummary
            appendLine("Partner Participant: $participantB (Age: ${partner?.calculatedAge ?: "N/A"}, Gender: ${partner?.genderLabel ?: "N/A"}, 18+ Self-Declared: ${partner?.adultDeclared ?: false})")
            append("Disclosure: Names, DOB, gender, and declarations are self-declared and NOT government-verified.")
        }
        sections["2. Session Reference & Confirmation Timestamps"] = buildString {
            appendLine("Session ID: ${currentSession.sessionId} | Record Version: v${committedVersion.versionNumber} | Status: ${currentSession.status.label} | Version Created UTC: ${committedVersion.utcIsoTimestamp}")
            appendLine("Local Confirmation UTC: ${formatUtcMillis(committedVersion.localConfirmTimestampMillis)}")
            append("Partner Confirmation UTC: ${formatUtcMillis(committedVersion.partnerConfirmTimestampMillis)}")
        }
        sections["3. Joint Selfie Evidence & Hash"] =
            "Faces Detected (On-Device ML Kit): ${selfieState.detectedFaceCount} | Local Approval: ${selfieState.localDecision.label} | Partner Approval: ${selfieState.partnerDecision.label} | Image SHA-256: ${selfieState.imageSha256 ?: "Not attached"}"
        sections["4. Mutual Confirmations"] =
            "Bluetooth 1:1 Lock: ${connectionState.isAuthenticated} (SAS: ${connectionState.sasVerificationCode ?: "N/A"}) | Local Final Confirm: ${committedVersion.confirmedByLocal} | Partner Final Confirm: ${committedVersion.confirmedByPartner} | Digest Match: ${committedVersion.canonicalParameterDigest.take(16)}"
        sections["5. Activity Breakdown & Classifications"] = buildString {
            appendLine("Summary Counts: Total=${currentParams.size} | Mutually Agreed=$agreed | Mutually Declined=$withdrawn | Participant Disagreements (Not Mutually Agreed)=$rejected | Unresolved in Final=$pending")
            appendLine("Individual Selections: $participantA (Agreed=$localAgreed, Declined=$localDeclined) | $participantB (Agreed=$partnerAgreed, Declined=$partnerDeclined)")
            appendLine("Mutually Agreed Activities (${mutuallyAgreedItems.size}): ${mutuallyAgreedItems.joinToString("; ") { formatActivityCompact(it) }.ifBlank { "None" }}")
            appendLine("Mutually Declined Activities — Non-Consent (${mutuallyDeclinedItems.size}): ${mutuallyDeclinedItems.joinToString("; ") { it.title }.ifBlank { "None" }}")
            appendLine("Participant Disagreements — Not Consent (${disagreementItems.size}): ${disagreementItems.joinToString("; ") { "${it.title} (Local: ${it.localVote.label}, Partner: ${it.partnerVote.label})" }.ifBlank { "None" }}")
            appendLine("Activity-Specific Conditions (${conditionEntries.size}): ${conditionEntries.joinToString("; ") { (p, c) -> "${p.title} -> [${c.type.label}: ${c.description} | Local=${c.localAck.label}, Partner=${c.partnerAck.label}]" }.ifBlank { "None" }}")
            appendLine("Protection & Contraception Selections (${protectionItems.size}): ${protectionItems.joinToString("; ") { formatActivityCompact(it) }.ifBlank { "None" }}")
            appendLine("Custom Agreements (${customItems.size}): ${customItems.joinToString("; ") { "[v${it.versionIntroduced} | ${it.category.title}] ${it.title}: '${it.description}' (${it.status.label}, Local=${it.localVote.label}, Partner=${it.partnerVote.label})" }.ifBlank { "None" }}")
            appendLine("Prior Draft Unresolved Entries (${priorDraftUnresolved.size}): ${priorDraftUnresolved.take(12).joinToString("; ").ifBlank { "None" }}")
            appendLine("Detailed Catalogue Entries:")
            currentParams.forEach { p ->
                val condSuffix = if (p.conditions.isNotEmpty()) {
                    " | Conditions: " + p.conditions.joinToString(", ") { "${it.type.label} (${it.description})" }
                } else ""
                val customPrefix = if (!p.isStandardCatalogueItem) "[CUSTOM] " else ""
                appendLine("• $customPrefix[${p.category.number}. ${p.category.title}] ${p.title}: ${p.statusLabelWithConditions} (Local: ${p.localVote.label}, Partner: ${p.partnerVote.label})$condSuffix${if (p.note.isNotBlank()) " — Note: ${p.note}" else ""}")
            }
        }.trimEnd()
        sections["6. Withdrawals, Version Changes & Event History"] = buildString {
            appendLine("Total Version Changes: $versionCount | Total Withdrawals Recorded: ${withdrawalEvents.size}")
            appendLine("Version History:")
            allVersions.take(12).forEach { v ->
                appendLine("• v${v.versionNumber} [${v.utcIsoTimestamp}] ${if (v.isWithdrawalVersion) "[WITHDRAWAL] " else ""}${v.changeSummary}")
            }
            appendLine("Timeline Events:")
            val eventsText = allEvents
                .filter {
                    it.type == TimelineEventType.WITHDRAWAL ||
                        it.type == TimelineEventType.PARAMETER ||
                        it.type == TimelineEventType.VERSION
                }
                .take(16)
                .joinToString("\n") { e -> "[${e.utcIsoTimestamp}] (${e.type.label}) ${e.title}: ${e.detail}" }
            append(eventsText.ifBlank { "No parameter modifications or withdrawals recorded." })
        }
        sections["7. Location & Time-Integrity Observations"] = buildString {
            appendLine("Device Location: ${profile.meetingLatitude}, ${profile.meetingLongitude} (Accuracy: ${profile.locationAccuracyMeters ?: "N/A"} m, Mock indicator: ${integrity.mockLocationIndicator})")
            appendLine("Wall UTC: ${integrity.utcIsoTimestamp} | Timezone: ${integrity.timezoneId} (${integrity.timezoneOffsetLabel})")
            appendLine("Monotonic Elapsed: ${integrity.monotonicElapsedRealtimeMillis} ms | Boot Count: ${integrity.bootCount ?: "N/A"} | Continuity Intact: ${integrity.continuityIntact}")
            appendLine("GNSS Time: ${integrity.gnssTimeSource} | Network Time: ${integrity.networkTimeSource}")
            appendLine("Timezone/Location Check: ${integrity.timezoneLocationNote}")
            appendLine("Cross-Device Clock Skew: ${integrity.crossDeviceClockSkewMillis?.let { "${it} ms" } ?: "N/A"} | BT Interruptions: ${integrity.bluetoothInterruptionCount}")
            append("Root Indicator (Informational Only): ${integrity.rootIndicatorDetails}")
        }
        sections["8. Device & Application Information"] =
            "App: ConsentMate ${publisherInfo.versionName} (${publisherInfo.versionCode}) | Package: ${publisherInfo.packageId} | Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} (Android SDK ${android.os.Build.VERSION.SDK_INT})"
        sections["9. Cryptographic Integrity Manifest"] = buildString {
            appendLine("Record SHA-256: ${committedVersion.recordSha256}")
            appendLine("Previous Version SHA-256: ${committedVersion.previousVersionSha256}")
            appendLine("Canonical Parameter Digest: ${committedVersion.canonicalParameterDigest}")
            appendLine("Local Keystore ECDSA Signature: ${committedVersion.localSignatureBase64?.take(24) ?: "Unavailable"} (Key: ${committedVersion.localSignerKeySha256?.take(16) ?: deviceKeyMetadata.publicKeySha256Preview})")
            appendLine("Partner ECDSA Signature: ${committedVersion.partnerSignatureBase64?.take(24) ?: "Pending/None"} (Key: ${committedVersion.partnerSignerKeySha256?.take(16) ?: "N/A"})")
            appendLine("Signature Scope: Device signatures apply to the version-bound participant confirmation payloads only; they are NOT digital signatures of this exported PDF/DOCX/XLSX file.")
            appendLine("Verification Scope: Partner signatures are checked when received; this export records the stored signature state and does not independently re-verify either signature.")
            append("Software Publisher APK Cert SHA-256: ${publisherInfo.apkSigningCertSha256} (${publisherInfo.attestationNote})")
        }
        sections["10. Legal Scope, Medical & Non-Irrevocability Notice"] = buildString {
            appendLine("PROMINENT NOTICE: ${ConsentFinalisationEvaluator.NON_IRREVOCABLE_NOTICE}")
            appendLine("MEDICAL & CAPACITY NOTICE: ${ConsentFinalisationEvaluator.MEDICAL_AND_CAPACITY_NOTICE}")
            append("Generated ${format.label} (${format.classificationLabel}). ConsentMate records independently declared preferences and technical events only. Aftercare entries represent stated preferences, not enforceable legal promises. Actual consent remains voluntary, specific, ongoing, and revocable. This report does NOT prove legal identity, age, mental capacity, sobriety, or genuine/continuing consent, and does NOT guarantee legal enforceability or admissibility under Bharatiya Sakshya Adhiniyam (BSA) 2023 Sections 57, 61, or 63 or any other statute.")
        }

        return ConsentReport(
            id = reportId,
            title = if (isSimulated) {
                "[SYNTHETIC] ConsentMate Record v${committedVersion.versionNumber}"
            } else {
                "ConsentMate Record v${committedVersion.versionNumber}"
            },
            format = format,
            createdAtMillis = committedVersion.createdAtMillis,
            utcIsoTimestamp = committedVersion.utcIsoTimestamp,
            sessionId = currentSession.sessionId,
            versionNumber = committedVersion.versionNumber,
            recordSha256 = committedVersion.recordSha256,
            previousVersionSha256 = committedVersion.previousVersionSha256,
            participantsSummary = "$participantA & $participantB",
            agreedCount = agreed,
            pendingCount = pending,
            rejectedCount = rejected,
            withdrawnCount = withdrawn,
            localAgreedCount = localAgreed,
            localDeclinedCount = localDeclined,
            partnerAgreedCount = partnerAgreed,
            partnerDeclinedCount = partnerDeclined,
            unresolvedDraftHistoryCount = priorDraftUnresolved.size,
            withdrawalEventCount = withdrawalEvents.size,
            versionChangeCount = versionCount,
            customAgreementCount = customItems.size,
            activeConditionCount = conditionEntries.size,
            timelineCount = allEvents.size,
            selfieSha256Preview = selfieState.imageSha256?.take(16)?.uppercase() ?: "NONE",
            signatureStatus = reportSignatureStatus,
            previewSections = sections,
            isSimulated = isSimulated
        )
    }

    private fun formatActivityCompact(param: ConsentParameter): String {
        val condSummary = if (param.conditions.isEmpty()) "" else {
            " [" + param.conditions.joinToString(", ") { "${it.type.label}: ${it.description}" } + "]"
        }
        return "${param.title}$condSummary"
    }

    private fun formatUtcMillis(millis: Long?): String {
        if (millis == null) return "Pending"
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date(millis))
    }
}
