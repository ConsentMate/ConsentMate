package com.example.domain.model

import java.security.MessageDigest

/**
 * Unified domain validation and integrity verification service for ConsentMate.
 * Centralizes 18+ eligibility checks, custom wording validation, strict finalisation gating,
 * canonical parameter digesting, and tamper-evident record/timeline verification.
 */
object ConsentValidationService {

    private val hexSha256Regex = Regex("^[0-9a-fA-F]{64}$")

    fun isHexSha256(value: String?): Boolean =
        !value.isNullOrBlank() && hexSha256Regex.matches(value.trim())

    fun validateParticipantProfile(
        profile: ParticipantProfile,
        referenceMillis: Long = System.currentTimeMillis()
    ): List<String> = buildList {
        if (profile.firstName.isBlank()) add("First name is mandatory.")
        if (profile.lastName.isBlank()) add("Last name is mandatory.")
        if (profile.dateOfBirthMillis == null) {
            add("Date of birth is mandatory.")
        } else if (!profile.isAdultByDob(referenceMillis)) {
            add("Participant must be at least 18 years old based on declared date of birth.")
        }
        if (profile.gender == null) add("Gender selection is required.")
        if (!profile.hasLocation) add("Device-derived meeting coordinates are required.")
        if (!profile.adultDeclarationConfirmed) add("Independent 18+ adult declaration must be confirmed.")
    }

    fun isPartnerEligible(summary: PartnerProfileSummary?): Boolean =
        summary != null && summary.calculatedAge >= 18 && summary.adultDeclared

    fun validateCustomActivity(title: String, description: String): CustomValidationResult =
        CustomActivityValidator.validate(title, description)

    fun validateCondition(type: ConditionType, description: String): CustomValidationResult {
        val cleanDesc = description.trim().ifBlank { type.defaultGuidance }
        if (type == ConditionType.CUSTOM_CONDITION && cleanDesc.count { it.isLetterOrDigit() } < 4) {
            return CustomValidationResult(
                false,
                "Enter specific wording (at least 4 alphanumeric characters) for this custom condition."
            )
        }
        return CustomValidationResult(true)
    }

    fun evaluateFinalisation(
        parameters: List<ConsentParameter>,
        sessionState: ConsentSessionState,
        connectionState: PartnerConnectionState,
        selfieState: JointSelfieState,
        latestVersion: SessionRecordVersion? = null
    ): FinalisationGateResult = ConsentFinalisationEvaluator.evaluate(
        parameters = parameters,
        sessionState = sessionState,
        connectionState = connectionState,
        selfieState = selfieState,
        latestVersion = latestVersion
    )

    fun computeCanonicalDigest(
        parameters: List<ConsentParameter>,
        localInstallationId: String,
        partnerInstallationId: String
    ): String {
        val localId = localInstallationId.ifBlank { "LOCAL" }
        val partnerId = partnerInstallationId.ifBlank { "PARTNER" }
        val seed = buildString {
            parameters.sortedBy { it.id }.forEach { p ->
                val votesByParticipant = listOf(
                    localId to p.localVote.name,
                    partnerId to p.partnerVote.name
                ).sortedBy { it.first }
                val condStr = p.conditions.sortedBy { it.id }.joinToString(";") { c ->
                    val acksByParticipant = listOf(
                        localId to c.localAck.name,
                        partnerId to c.partnerAck.name
                    ).sortedBy { it.first }
                    "${c.id}:${c.type.name}:${c.description.trim()}:${acksByParticipant.joinToString(",") { "${it.first}=${it.second}" }}"
                }
                append(p.id).append("|")
                    .append(p.category.name).append("|")
                    .append(p.isStandardCatalogueItem).append("|")
                    .append(p.title).append("|")
                    .append(p.description).append("|")
                    .append(p.note.trim()).append("|")
                    .append(condStr).append("|")
                    .append(votesByParticipant.joinToString(",") { "${it.first}=${it.second}" })
                    .append("\n")
            }
        }
        return sha256Hex(seed.toByteArray(Charsets.UTF_8)).uppercase()
    }

    fun computeVersionRecordSha256(
        versionNumber: Int,
        previousVersionSha256: String,
        createdAtMillis: Long,
        utcIsoTimestamp: String,
        changeSummary: String,
        isWithdrawalVersion: Boolean,
        canonicalParameterDigest: String,
        selfieSha256: String?,
        eventSequenceIds: List<String>,
        parameterSnapshot: List<ConsentParameter>
    ): String {
        val canonicalSeed = buildString {
            append("v").append(versionNumber)
            append("|prev=").append(previousVersionSha256)
            append("|ts=").append(createdAtMillis)
            append("|utc=").append(utcIsoTimestamp)
            append("|summary=").append(changeSummary)
            append("|withdrawal=").append(isWithdrawalVersion)
            append("|digest=").append(canonicalParameterDigest)
            append("|selfie=").append(selfieSha256 ?: "none")
            append("|events=").append(eventSequenceIds.joinToString(","))
            parameterSnapshot.forEach { p ->
                val condSig = p.conditions.sortedBy { it.id }.joinToString(";") { c ->
                    "${c.id}:${c.type.name}:${c.description.trim()}:${c.localAck.name}/${c.partnerAck.name}"
                }
                append("|").append(p.id)
                    .append(":").append(p.category.name)
                    .append(":").append(p.title)
                    .append(":").append(p.localVote.name)
                    .append("/").append(p.partnerVote.name)
                    .append("#").append(p.note)
                    .append("@").append(condSig)
            }
        }
        return sha256Hex(canonicalSeed.toByteArray(Charsets.UTF_8)).uppercase()
    }

    fun computeVersionRecordSha256(version: SessionRecordVersion): String =
        computeVersionRecordSha256(
            versionNumber = version.versionNumber,
            previousVersionSha256 = version.previousVersionSha256,
            createdAtMillis = version.createdAtMillis,
            utcIsoTimestamp = version.utcIsoTimestamp,
            changeSummary = version.changeSummary,
            isWithdrawalVersion = version.isWithdrawalVersion,
            canonicalParameterDigest = version.canonicalParameterDigest,
            selfieSha256 = version.selfieSha256,
            eventSequenceIds = version.eventSequenceIds,
            parameterSnapshot = version.parameterSnapshot
        )

    fun verifyRecordChain(versions: List<SessionRecordVersion>): Boolean {
        if (versions.isEmpty()) return true
        val ordered = versions.sortedBy { it.versionNumber }
        if (ordered.map { it.versionNumber }.distinct().size != ordered.size) return false

        for (idx in ordered.indices) {
            val v = ordered[idx]
            if (v.versionNumber <= 0) return false
            if (v.recordSha256.isBlank()) return false
            if (v.eventSequenceIds.distinct().size != v.eventSequenceIds.size) return false

            if (idx == 0) {
                if (v.previousVersionSha256 != "GENESIS") return false
            } else {
                val prev = ordered[idx - 1]
                if (v.versionNumber != prev.versionNumber + 1) return false
                if (v.previousVersionSha256 != prev.recordSha256) return false
                if (v.createdAtMillis < prev.createdAtMillis) return false
                if (!v.eventSequenceIds.containsAll(prev.eventSequenceIds)) return false
            }

            // For real SHA-256 versions (all app-created versions), verify exact payload digest
            if (isHexSha256(v.recordSha256) || v.canonicalParameterDigest.isNotBlank()) {
                val expectedHash = computeVersionRecordSha256(v)
                if (!v.recordSha256.equals(expectedHash, ignoreCase = true)) {
                    return false
                }
            }
        }
        return true
    }

    fun verifyWorkspaceIntegrity(
        versions: List<SessionRecordVersion>,
        events: List<TimelineEvent>
    ): Boolean {
        if (!verifyRecordChain(versions)) return false
        val eventIds = events.map { it.id }
        val eventIdSet = eventIds.toSet()
        if (eventIdSet.size != eventIds.size) return false
        for (version in versions) {
            if (version.eventSequenceIds.any { it !in eventIdSet }) {
                return false
            }
        }
        return true
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
}
