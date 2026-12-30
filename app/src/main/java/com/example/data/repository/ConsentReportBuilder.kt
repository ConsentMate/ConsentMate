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
            appendLine("Local Confirmation UTC: ${formatUtcMillis(committedVersion.localConfirmTimestampMillis, languageCode)}")
            append("Partner Confirmation UTC: ${formatUtcMillis(committedVersion.partnerConfirmTimestampMillis, languageCode)}")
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

        if (ConsentReportLocalization.isHindi(languageCode)) {
            sections.clear()
            if (isSimulated) {
                sections[ConsentReportLocalization.section(0, "Developer Sandbox Watermark", "डेवलपर सैंडबॉक्स चेतावनी", languageCode)] =
                    "${ConsentReportLocalization.syntheticWatermark(languageCode)} — एकल सत्यापन के लिए डेवलपर परीक्षण मोड में बनाया गया।"
            }
            sections[ConsentReportLocalization.section(1, "Participant Declarations", "प्रतिभागियों की घोषणाएँ", languageCode)] = buildString {
                val localGender = when (profile.gender?.name) {
                    "MALE" -> "पुरुष"
                    "FEMALE" -> "महिला"
                    else -> "उपलब्ध नहीं"
                }
                val partnerGender = when (connectionState.partnerSummary?.genderLabel) {
                    "Male" -> "पुरुष"
                    "Female" -> "महिला"
                    else -> connectionState.partnerSummary?.genderLabel ?: "उपलब्ध नहीं"
                }
                appendLine("स्थानीय प्रतिभागी: $participantA (आयु: ${profile.calculatedAgeYears() ?: "उपलब्ध नहीं"}, लिंग: $localGender, 18+ स्व-घोषित: ${profile.adultDeclarationConfirmed})")
                val partner = connectionState.partnerSummary
                appendLine("साथी प्रतिभागी: $participantB (आयु: ${partner?.calculatedAge ?: "उपलब्ध नहीं"}, लिंग: $partnerGender, 18+ स्व-घोषित: ${partner?.adultDeclared ?: false})")
                append("घोषणा: नाम, जन्मतिथि, लिंग और घोषणाएँ प्रतिभागियों द्वारा स्वयं बताई गई हैं और सरकार द्वारा सत्यापित नहीं हैं।")
            }
            sections[ConsentReportLocalization.section(2, "Session Reference & Confirmation Timestamps", "सत्र संदर्भ और पुष्टि के समय", languageCode)] = buildString {
                appendLine("सत्र ID: ${currentSession.sessionId} | रिकॉर्ड संस्करण: v${committedVersion.versionNumber} | स्थिति: ${ConsentReportLocalization.session(currentSession.status, languageCode)} | संस्करण निर्माण UTC: ${committedVersion.utcIsoTimestamp}")
                appendLine("स्थानीय पुष्टि UTC: ${formatUtcMillis(committedVersion.localConfirmTimestampMillis)}")
                append("साथी की पुष्टि UTC: ${formatUtcMillis(committedVersion.partnerConfirmTimestampMillis)}")
            }
            sections[ConsentReportLocalization.section(3, "Joint Selfie Evidence & Hash", "संयुक्त सेल्फ़ी साक्ष्य और हैश", languageCode)] =
                "डिवाइस पर ML Kit द्वारा पहचाने गए चेहरे: ${selfieState.detectedFaceCount} | स्थानीय स्वीकृति: ${ConsentReportLocalization.approval(selfieState.localDecision, languageCode)} | साथी की स्वीकृति: ${ConsentReportLocalization.approval(selfieState.partnerDecision, languageCode)} | छवि SHA-256: ${selfieState.imageSha256 ?: "संलग्न नहीं"}"
            sections[ConsentReportLocalization.section(4, "Mutual Confirmations", "पारस्परिक पुष्टियाँ", languageCode)] =
                "Bluetooth 1:1 लॉक: ${connectionState.isAuthenticated} (SAS: ${connectionState.sasVerificationCode ?: "उपलब्ध नहीं"}) | स्थानीय अंतिम पुष्टि: ${committedVersion.confirmedByLocal} | साथी की अंतिम पुष्टि: ${committedVersion.confirmedByPartner} | डाइजेस्ट मिलान: ${committedVersion.canonicalParameterDigest.take(16)}"
            sections[ConsentReportLocalization.section(5, "Activity Breakdown & Classifications", "गतिविधियों का विवरण और वर्गीकरण", languageCode)] = buildString {
                appendLine("सारांश गणना: कुल=${currentParams.size} | आपसी सहमति=$agreed | दोनों द्वारा अस्वीकृत=$withdrawn | प्रतिभागियों में मतभेद=$rejected | अंतिम रूप में अनिर्णीत=$pending")
                appendLine("व्यक्तिगत चयन: $participantA (सहमत=$localAgreed, असहमत=$localDeclined) | $participantB (सहमत=$partnerAgreed, असहमत=$partnerDeclined)")
                appendLine("आपसी सहमति वाली गतिविधियाँ (${mutuallyAgreedItems.size}): ${mutuallyAgreedItems.joinToString("; ") { formatActivityCompact(it, languageCode) }.ifBlank { "कोई नहीं" }}")
                appendLine("दोनों द्वारा अस्वीकृत गतिविधियाँ — असहमति (${mutuallyDeclinedItems.size}): ${mutuallyDeclinedItems.joinToString("; ") { reportActivityTitle(it, languageCode) }.ifBlank { "कोई नहीं" }}")
                appendLine("प्रतिभागियों में मतभेद — सहमति नहीं (${disagreementItems.size}): ${disagreementItems.joinToString("; ") { "${reportActivityTitle(it, languageCode)} (स्थानीय: ${ConsentReportLocalization.vote(it.localVote, languageCode)}, साथी: ${ConsentReportLocalization.vote(it.partnerVote, languageCode)})" }.ifBlank { "कोई नहीं" }}")
                appendLine("गतिविधि-विशिष्ट शर्तें (${conditionEntries.size}): ${conditionEntries.joinToString("; ") { (p, c) -> "${reportActivityTitle(p, languageCode)} -> [${ConsentReportLocalization.condition(c.type, languageCode)}: ${c.description} | स्थानीय=${ConsentReportLocalization.acknowledgement(c.localAck, languageCode)}, साथी=${ConsentReportLocalization.acknowledgement(c.partnerAck, languageCode)}]" }.ifBlank { "कोई नहीं" }}")
                appendLine("सुरक्षा और गर्भनिरोध चयन (${protectionItems.size}): ${protectionItems.joinToString("; ") { formatActivityCompact(it, languageCode) }.ifBlank { "कोई नहीं" }}")
                appendLine("कस्टम समझौते (${customItems.size}): ${customItems.joinToString("; ") { "[v${it.versionIntroduced} | ${ConsentReportLocalization.category(it.category, languageCode)}] ${it.title}: '${it.description}' (${ConsentReportLocalization.status(it.status, languageCode)}, स्थानीय=${ConsentReportLocalization.vote(it.localVote, languageCode)}, साथी=${ConsentReportLocalization.vote(it.partnerVote, languageCode)})" }.ifBlank { "कोई नहीं" }}")
                val localizedPriorDraftUnresolved = allVersions
                    .flatMap { ver ->
                        ver.parameterSnapshot
                            .filter { !it.localVote.isResolved || !it.partnerVote.isResolved || it.hasUnresolvedOrConflictingConditions }
                            .map { p ->
                                "v${ver.versionNumber}: ${reportActivityTitle(p, languageCode)} (स्थानीय: ${ConsentReportLocalization.vote(p.localVote, languageCode)}, साथी: ${ConsentReportLocalization.vote(p.partnerVote, languageCode)})"
                            }
                    }
                    .distinct()
                appendLine("पिछले मसौदों की अनिर्णीत प्रविष्टियाँ (${localizedPriorDraftUnresolved.size}): ${localizedPriorDraftUnresolved.take(12).joinToString("; ").ifBlank { "कोई नहीं" }}")
                appendLine("विस्तृत कैटलॉग प्रविष्टियाँ:")
                currentParams.forEach { p ->
                    val condSuffix = if (p.conditions.isNotEmpty()) {
                        " | शर्तें: " + p.conditions.joinToString(", ") { "${ConsentReportLocalization.condition(it.type, languageCode)} (${it.description})" }
                    } else ""
                    val customPrefix = if (!p.isStandardCatalogueItem) "[कस्टम] " else ""
                    appendLine("• $customPrefix[${p.category.number}. ${ConsentReportLocalization.category(p.category, languageCode)}] ${reportActivityTitle(p, languageCode)}: ${reportStatusLabel(p, languageCode)} (स्थानीय: ${ConsentReportLocalization.vote(p.localVote, languageCode)}, साथी: ${ConsentReportLocalization.vote(p.partnerVote, languageCode)})$condSuffix${if (p.note.isNotBlank()) " — टिप्पणी: ${p.note}" else ""}")
                }
            }.trimEnd()
            sections[ConsentReportLocalization.section(6, "Withdrawals, Version Changes & Event History", "वापसी, संस्करण परिवर्तन और घटना इतिहास", languageCode)] = buildString {
                appendLine("कुल संस्करण परिवर्तन: $versionCount | दर्ज सहमति वापसी: ${withdrawalEvents.size}")
                appendLine("संस्करण इतिहास:")
                allVersions.take(12).forEach { v ->
                    appendLine("• v${v.versionNumber} [${v.utcIsoTimestamp}] ${if (v.isWithdrawalVersion) "[सहमति वापसी] " else ""}${v.changeSummary}")
                }
                appendLine("समयरेखा की घटनाएँ:")
                val eventsText = allEvents
                    .filter { it.type == TimelineEventType.WITHDRAWAL || it.type == TimelineEventType.PARAMETER || it.type == TimelineEventType.VERSION }
                    .take(16)
                    .joinToString("\n") { e -> "[${e.utcIsoTimestamp}] (${ConsentReportLocalization.timeline(e.type, languageCode)}) ${e.title}: ${e.detail}" }
                append(eventsText.ifBlank { "कोई पैरामीटर संशोधन या सहमति वापसी दर्ज नहीं है।" })
            }
            sections[ConsentReportLocalization.section(7, "Location & Time-Integrity Observations", "स्थान और समय-अखंडता संबंधी अवलोकन", languageCode)] = buildString {
                appendLine("डिवाइस स्थान: ${profile.meetingLatitude}, ${profile.meetingLongitude} (सटीकता: ${profile.locationAccuracyMeters ?: "उपलब्ध नहीं"} मीटर, मॉक संकेतक: ${integrity.mockLocationIndicator})")
                appendLine("वॉल UTC: ${integrity.utcIsoTimestamp} | समय क्षेत्र: ${integrity.timezoneId} (${integrity.timezoneOffsetLabel})")
                appendLine("मोनोटोनिक बीता समय: ${integrity.monotonicElapsedRealtimeMillis} मिलीसेकंड | बूट गणना: ${integrity.bootCount ?: "उपलब्ध नहीं"} | निरंतरता अक्षुण्ण: ${integrity.continuityIntact}")
                appendLine("GNSS समय: ${integrity.gnssTimeSource} | नेटवर्क समय: ${integrity.networkTimeSource}")
                appendLine("समय क्षेत्र / स्थान जाँच: ${integrity.timezoneLocationNote}")
                appendLine("डिवाइसों के बीच घड़ी का अंतर: ${integrity.crossDeviceClockSkewMillis?.let { "$it मिलीसेकंड" } ?: "उपलब्ध नहीं"} | Bluetooth व्यवधान: ${integrity.bluetoothInterruptionCount}")
                append("रूट संकेतक (केवल सूचनात्मक): ${integrity.rootIndicatorDetails}")
            }
            sections[ConsentReportLocalization.section(8, "Device & Application Information", "डिवाइस और ऐप की जानकारी", languageCode)] =
                "ऐप: ConsentMate ${publisherInfo.versionName} (${publisherInfo.versionCode}) | पैकेज: ${publisherInfo.packageId} | डिवाइस: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL} (Android SDK ${android.os.Build.VERSION.SDK_INT})"
            sections[ConsentReportLocalization.section(9, "Cryptographic Integrity Manifest", "क्रिप्टोग्राफ़िक अखंडता विवरण", languageCode)] = buildString {
                appendLine("रिकॉर्ड SHA-256: ${committedVersion.recordSha256}")
                appendLine("पिछले संस्करण का SHA-256: ${committedVersion.previousVersionSha256}")
                appendLine("कैनोनिकल पैरामीटर डाइजेस्ट: ${committedVersion.canonicalParameterDigest}")
                appendLine("स्थानीय Keystore ECDSA हस्ताक्षर: ${committedVersion.localSignatureBase64?.take(24) ?: "उपलब्ध नहीं"} (कुंजी: ${committedVersion.localSignerKeySha256?.take(16) ?: deviceKeyMetadata.publicKeySha256Preview})")
                appendLine("साथी का ECDSA हस्ताक्षर: ${committedVersion.partnerSignatureBase64?.take(24) ?: "लंबित / कोई नहीं"} (कुंजी: ${committedVersion.partnerSignerKeySha256?.take(16) ?: "उपलब्ध नहीं"})")
                appendLine("हस्ताक्षर का दायरा: डिवाइस हस्ताक्षर केवल संस्करण से जुड़े प्रतिभागी-पुष्टि पेलोड पर लागू होते हैं; वे निर्यात की गई PDF/DOCX/XLSX फ़ाइल के डिजिटल हस्ताक्षर नहीं हैं।")
                appendLine("सत्यापन का दायरा: प्राप्त होने पर साथी के हस्ताक्षरों की जाँच की जाती है; यह निर्यात संग्रहीत हस्ताक्षर स्थिति दर्ज करता है और किसी हस्ताक्षर का स्वतंत्र पुनःसत्यापन नहीं करता।")
                append("सॉफ़्टवेयर प्रकाशक APK प्रमाणपत्र SHA-256: ${publisherInfo.apkSigningCertSha256} (${publisherInfo.attestationNote})")
            }
            sections[ConsentReportLocalization.section(10, "Legal Scope, Medical & Non-Irrevocability Notice", "कानूनी दायरा, चिकित्सा और गैर-अपरिवर्तनीयता सूचना", languageCode)] = buildString {
                appendLine("महत्वपूर्ण सूचना: ${ConsentReportLocalization.nonIrrevocableNotice(languageCode)}")
                appendLine("चिकित्सा और निर्णय क्षमता सूचना: ${ConsentReportLocalization.medicalCapacityNotice(languageCode)}")
                                append("निर्मित प्रारूप: ${ConsentReportLocalization.formatLabel(format, languageCode)} (${ConsentReportLocalization.classification(format, languageCode)}). ConsentMate केवल प्रतिभागियों द्वारा स्वतंत्र रूप से घोषित प्राथमिकताओं और तकनीकी घटनाओं को दर्ज करता है। देखभाल-पश्चात प्रविष्टियाँ बताई गई प्राथमिकताएँ हैं, कानूनी रूप से प्रवर्तनीय वचन नहीं। वास्तविक सहमति स्वैच्छिक, विशिष्ट, निरंतर और वापस ली जा सकने वाली होती है। यह रिपोर्ट कानूनी पहचान, आयु, मानसिक क्षमता, नशे के प्रभाव से मुक्त होने या वास्तविक / निरंतर सहमति का प्रमाण नहीं है। यह भारतीय साक्ष्य अधिनियम (BSA), 2023 की धाराओं 57, 61 या 63 अथवा किसी अन्य कानून के अंतर्गत कानूनी प्रवर्तनीयता या न्यायालय में स्वीकार्यता की गारंटी भी नहीं देती।")
            }
        }

        return ConsentReport(
            id = reportId,
            title = when {
                ConsentReportLocalization.isKannada(languageCode) ->
                    if (isSimulated) "[ಕೃತಕ] ConsentMate ದಾಖಲೆ ಆವೃತ್ತಿ v${committedVersion.versionNumber}" else "ConsentMate ದಾಖಲೆ ಆವೃತ್ತಿ v${committedVersion.versionNumber}"
                ConsentReportLocalization.isHindi(languageCode) ->
                    if (isSimulated) "[कृत्रिम] ConsentMate अभिलेख संस्करण v${committedVersion.versionNumber}" else "ConsentMate अभिलेख संस्करण v${committedVersion.versionNumber}"
                isSimulated -> "[SYNTHETIC] ConsentMate Record v${committedVersion.versionNumber}"
                else -> "ConsentMate Record v${committedVersion.versionNumber}"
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

    private fun reportActivityTitle(param: ConsentParameter, languageCode: String): String =
        if (param.isStandardCatalogueItem) {
            ConsentReportLocalization.activityTitle(param.id, param.title, languageCode)
        } else {
            param.title
        }

    private fun reportStatusLabel(param: ConsentParameter, languageCode: String): String = when {
        param.status == AgreementStatus.AGREED && param.conditions.any { it.hasConflictOrDecline } ->
            when { ConsentReportLocalization.isKannada(languageCode) -> "ಷರತ್ತಿನ ಸಂಘರ್ಷದಿಂದ ನಿರ್ಬಂಧಿಸಲಾಗಿದೆ"; ConsentReportLocalization.isHindi(languageCode) -> "शर्तों में मतभेद के कारण अवरುದ್ಧ"; else -> "Blocked by Condition Conflict" }
        param.status == AgreementStatus.AGREED && param.hasUnresolvedOrConflictingConditions ->
            when { ConsentReportLocalization.isKannada(languageCode) -> "ಷರತ್ತಿನ ಪರಿಶೀಲನೆ ಬಾಕಿ ಇದೆ"; ConsentReportLocalization.isHindi(languageCode) -> "शर्तों की समीक्षा लंबित"; else -> "Pending Condition Review" }
        param.status == AgreementStatus.AGREED && param.conditions.isNotEmpty() ->
            when { ConsentReportLocalization.isKannada(languageCode) -> "ಷರತ್ತುಗಳೊಂದಿಗೆ ಪರಸ್ಪರ ಒಪ್ಪಿಗೆ"; ConsentReportLocalization.isHindi(languageCode) -> "शर्तों सहित आपसी सहमति"; else -> "Mutually Agreed (With Conditions)" }
        else -> ConsentReportLocalization.status(param.status, languageCode)
    }

    private fun formatActivityCompact(param: ConsentParameter, languageCode: String = "en-IN"): String {
        val condSummary = if (param.conditions.isEmpty()) "" else {
            " [" + param.conditions.joinToString(", ") {
                "${ConsentReportLocalization.condition(it.type, languageCode)}: ${it.description}"
            } + "]"
        }
        return "${reportActivityTitle(param, languageCode)}$condSummary"
    }

    private fun formatUtcMillis(millis: Long?, languageCode: String): String {
        if (millis == null) return when (languageCode) { "kn-IN" -> "ಬಾಕಿ ಇದೆ"; "hi-IN" -> "लंबित"; else -> "Pending" }
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date(millis))
    }
}
