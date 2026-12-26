package com.example.data.repository

import com.example.domain.model.ActivityCondition
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.ConsentValidationService
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ReconciliationStatus
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionRecordVersion
import com.example.domain.model.StandardIntimacyCatalogue
import com.example.domain.model.TimeIntegritySnapshot
import com.example.domain.model.TimelineEvent
import com.example.domain.model.TimelineEventType

internal data class DecodedWorkspace(
    val session: ConsentSessionState?,
    val parameters: List<ConsentParameter>,
    val events: List<TimelineEvent>,
    val versions: List<SessionRecordVersion>,
    val localInstallId: String,
    val partnerInstallId: String,
    val partnerSigningPublicKeyBase64: String,
    val partnerSigningKeyFingerprint: String
)

internal object WorkspaceSerializer {

    // Keep restore input bounded before split()/toList() can amplify attacker-controlled
    // strings into many retained row and field objects. The encrypted storage layer has
    // a matching 32 MiB ciphertext ceiling; this character ceiling is a conservative
    // upper bound for UTF-16 payloads and avoids allocating a second UTF-8 copy here.
    private const val MAX_SERIALIZED_WORKSPACE_CHARS = 32 * 1024 * 1024
    private const val MAX_WORKSPACE_RECORDS = 100_000

    fun encode(
        session: ConsentSessionState,
        parameters: List<ConsentParameter>,
        events: List<TimelineEvent>,
        versions: List<SessionRecordVersion>,
        localInstallId: String,
        partnerInstallId: String,
        partnerSigningPublicKeyBase64: String = "",
        partnerSigningKeyFingerprint: String = ""
    ): String = buildString {
        append("SESSION|")
            .append(esc(session.sessionId)).append('|')
            .append(session.status.name).append('|')
            .append(esc(session.partnerDisplayName)).append('|')
            .append(session.currentVersionNumber).append('|')
            .append(esc(session.latestRecordSha256)).append('|')
            .append(esc(session.currentCanonicalParameterDigest)).append('|')
            .append(session.localParametersConfirmed).append('|')
            .append(session.partnerParametersConfirmed).append('|')
            .append(esc(session.localConfirmedDigest ?: "")).append('|')
            .append(esc(session.partnerConfirmedDigest ?: "")).append('|')
            .append(session.requiresReconciliation).append('|')
            .append(session.reconciliationStatus.name).append('|')
            .append(esc(session.withdrawalReason ?: "")).append('|')
            .append(session.startedAtMillis?.toString() ?: "").append('|')
            .append(session.lastCheckInMillis?.toString() ?: "").append('|')
            .append(session.checkInCount).append('|')
            .append(esc(localInstallId)).append('|')
            .append(esc(partnerInstallId))
            .append('\n')

        if (partnerSigningPublicKeyBase64.isNotBlank() || partnerSigningKeyFingerprint.isNotBlank()) {
            append("PARTNER_KEY|")
                .append(esc(partnerSigningPublicKeyBase64)).append('|')
                .append(esc(partnerSigningKeyFingerprint))
                .append('\n')
        }

        parameters.forEach { p ->
            append("PARAM|")
                .append(esc(p.id)).append('|')
                .append(p.category.name).append('|')
                .append(esc(p.title)).append('|')
                .append(esc(p.description)).append('|')
                .append(p.localVote.name).append('|')
                .append(p.partnerVote.name).append('|')
                .append(esc(p.note)).append('|')
                .append(p.updatedAtMillis).append('|')
                .append(p.versionIntroduced).append('|')
                .append(p.hasLocalResponded).append('|')
                .append(p.hasPartnerResponded).append('|')
                .append(p.isStandardCatalogueItem).append('|')
                .append(esc(encodeConditions(p.conditions)))
                .append('\n')
        }

        events.forEach { e ->
            append("EVENT|")
                .append(esc(e.id)).append('|')
                .append(e.timestampMillis).append('|')
                .append(esc(e.utcIsoTimestamp)).append('|')
                .append(esc(e.timezoneId)).append('|')
                .append(e.monotonicElapsedMillis).append('|')
                .append(e.bootCount?.toString() ?: "").append('|')
                .append(e.latitude?.toString() ?: "").append('|')
                .append(e.longitude?.toString() ?: "").append('|')
                .append(e.locationAccuracyMeters?.toString() ?: "").append('|')
                .append(e.clockSkewMillis?.toString() ?: "").append('|')
                .append(e.type.name).append('|')
                .append(esc(e.title)).append('|')
                .append(esc(e.detail)).append('|')
                .append(e.isSimulated).append('|')
                .append(e.hasDiscrepancy).append('|')
                .append(esc(e.verificationTag))
                .append('\n')
        }

        versions.forEach { v ->
            append("VERSION|")
                .append(v.versionNumber).append('|')
                .append(v.createdAtMillis).append('|')
                .append(esc(v.utcIsoTimestamp)).append('|')
                .append(esc(v.changeSummary)).append('|')
                .append(v.isWithdrawalVersion).append('|')
                .append(esc(v.previousVersionSha256)).append('|')
                .append(esc(v.recordSha256)).append('|')
                .append(esc(v.canonicalParameterDigest)).append('|')
                .append(v.confirmedByLocal).append('|')
                .append(v.confirmedByPartner).append('|')
                .append(v.localConfirmTimestampMillis?.toString() ?: "").append('|')
                .append(v.partnerConfirmTimestampMillis?.toString() ?: "").append('|')
                .append(esc(v.localSignatureBase64 ?: "")).append('|')
                .append(esc(v.localSignerKeySha256 ?: "")).append('|')
                .append(esc(v.partnerSignatureBase64 ?: "")).append('|')
                .append(esc(v.partnerSignerKeySha256 ?: "")).append('|')
                .append(esc(v.selfieSha256 ?: "")).append('|')
                .append(esc(v.eventSequenceIds.joinToString(","))).append('|')
                .append(esc(v.integritySnapshot.utcIsoTimestamp)).append('|')
                .append(esc(v.integritySnapshot.timezoneId)).append('|')
                .append(esc(v.integritySnapshot.timezoneOffsetLabel))
                .append('\n')
            v.parameterSnapshot.forEach { p ->
                append("VPARAM|")
                    .append(v.versionNumber).append('|')
                    .append(esc(p.id)).append('|')
                    .append(p.category.name).append('|')
                    .append(esc(p.title)).append('|')
                    .append(esc(p.description)).append('|')
                    .append(p.localVote.name).append('|')
                    .append(p.partnerVote.name).append('|')
                    .append(esc(p.note)).append('|')
                    .append(p.updatedAtMillis).append('|')
                    .append(p.versionIntroduced).append('|')
                    .append(p.hasLocalResponded).append('|')
                    .append(p.hasPartnerResponded).append('|')
                    .append(p.isStandardCatalogueItem).append('|')
                    .append(esc(encodeConditions(p.conditions)))
                    .append('\n')
            }
        }
    }

    fun decode(raw: String): DecodedWorkspace {
        require(raw.length <= MAX_SERIALIZED_WORKSPACE_CHARS) {
            "Workspace payload exceeds the supported restore size limit."
        }
        // Count logical records before split() materialises per-row field lists. This
        // keeps the record ceiling effective as an allocation guard, not merely a
        // post-allocation validation check.
        val recordCount = raw.lineSequence().count { it.isNotBlank() }
        require(recordCount <= MAX_WORKSPACE_RECORDS) {
            "Workspace payload contains too many records."
        }
        val rows = raw.lineSequence().filter { it.isNotBlank() }.map { it.split('|') }.toList()
        require(rows.isNotEmpty()) { "Workspace payload is empty." }
        require(rows.count { it.firstOrNull() == "SESSION" } == 1) {
            "Workspace must contain exactly one session header."
        }
        rows.forEach { parts ->
            val tag = parts.firstOrNull()
            val expectedFields = when (tag) {
                "SESSION" -> 19
                "PARAM" -> 14
                "EVENT" -> 17
                "VERSION" -> 22
                "VPARAM" -> 15
                "PARTNER_KEY" -> 3
                else -> throw IllegalArgumentException("Unknown workspace record type.")
            }
            require(parts.size == expectedFields) { "Malformed $tag workspace record field count." }
            fun requiredInt(index: Int) {
                require(parts[index].toIntOrNull() != null) { "Invalid integer in $tag record." }
            }
            fun requiredLong(index: Int) {
                require(parts[index].toLongOrNull() != null) { "Invalid timestamp/number in $tag record." }
            }
            fun optionalLong(index: Int) {
                require(parts[index].isBlank() || parts[index].toLongOrNull() != null) { "Invalid optional number in $tag record." }
            }
            fun optionalInt(index: Int) {
                require(parts[index].isBlank() || parts[index].toIntOrNull() != null) { "Invalid optional integer in $tag record." }
            }
            fun strictBoolean(index: Int) {
                require(parts[index].toBooleanStrictOrNull() != null) { "Invalid boolean in $tag record." }
            }
            when (tag) {
                "SESSION" -> {
                    require(parts[2] in SessionLifecycleStatus.entries.map { it.name })
                    require(parts[12] in ReconciliationStatus.entries.map { it.name })
                    requiredInt(4); strictBoolean(7); strictBoolean(8); strictBoolean(11)
                    optionalLong(14); optionalLong(15); requiredInt(16)
                    require(parts[1].isNotBlank())
                    require(parts[16].toInt() >= 0) { "Negative session check-in count." }
                    require(parts[14].isBlank() || parts[14].toLong() >= 0L) { "Invalid session start time." }
                    require(parts[15].isBlank() || parts[15].toLong() >= 0L) { "Invalid session check-in time." }
                    require(parts[14].isBlank() || parts[15].isBlank() || parts[15].toLong() >= parts[14].toLong()) {
                        "Session check-in time precedes session start."
                    }
                }
                "PARAM", "VPARAM" -> {
                    val offset = if (tag == "PARAM") 0 else 1
                    val idIndex = 1 + offset
                    val categoryIndex = 2 + offset
                    val localVoteIndex = 5 + offset
                    val partnerVoteIndex = 6 + offset
                    val updatedIndex = 8 + offset
                    val introducedIndex = 9 + offset
                    require(parts[idIndex].isNotBlank())
                    require(ConsentParameterCategory.entries.any { it.name == parts[categoryIndex] })
                    require(parts[localVoteIndex] in ParameterParticipantVote.entries.map { it.name })
                    require(parts[partnerVoteIndex] in ParameterParticipantVote.entries.map { it.name })
                    requiredLong(updatedIndex); requiredInt(introducedIndex)
                    require(parts[updatedIndex].toLong() >= 0L) { "Negative parameter update time." }
                    require(parts[introducedIndex].toInt() > 0) { "Invalid parameter introduction version." }
                    strictBoolean(10 + offset); strictBoolean(11 + offset); strictBoolean(12 + offset)
                }
                "EVENT" -> {
                    require(parts[1].isNotBlank())
                    requiredLong(2); requiredLong(5)
                    require(parts[2].toLong() >= 0L && parts[5].toLong() >= 0L) {
                        "Negative event timestamp or monotonic time."
                    }
                    optionalInt(6); optionalLong(10)
                    require(parts[6].isBlank() || parts[6].toInt() >= 0) { "Negative event boot count." }
                    val latitude = parts[7].takeIf { it.isNotBlank() }?.toDouble()
                    val longitude = parts[8].takeIf { it.isNotBlank() }?.toDouble()
                    val accuracy = parts[9].takeIf { it.isNotBlank() }?.toFloat()
                    require(latitude == null || latitude.isFinite() && latitude in -90.0..90.0) {
                        "Event latitude is outside valid bounds."
                    }
                    require(longitude == null || longitude.isFinite() && longitude in -180.0..180.0) {
                        "Event longitude is outside valid bounds."
                    }
                    require((latitude == null) == (longitude == null)) {
                        "Event location must contain both latitude and longitude."
                    }
                    require(accuracy == null || accuracy.isFinite() && accuracy >= 0f) {
                        "Invalid event location accuracy."
                    }
                    require(parts[11] in TimelineEventType.entries.map { it.name })
                    strictBoolean(14); strictBoolean(15)
                }
                "PARTNER_KEY" -> {
                    require(isValidTrustedPartnerSigningKey(parts[1], parts[2])) {
                        "Invalid trusted partner signing-key material or fingerprint."
                    }
                }
                "VERSION" -> {
                    requiredInt(1); requiredLong(2); strictBoolean(5)
                    strictBoolean(9); strictBoolean(10)
                    optionalLong(11); optionalLong(12)
                    require(parts[1].toInt() > 0)
                    require(parts[2].toLong() >= 0L) { "Negative version creation time." }
                    require(parts[7].isNotBlank() && parts[8].isNotBlank())
                }
            }
        }
        require(rows.count { it[0] == "PARTNER_KEY" } <= 1) { "Duplicate trusted partner signing-key binding." }
        require(rows.filter { it[0] == "EVENT" }.map { it[1] }.distinct().size ==
            rows.count { it[0] == "EVENT" }) { "Duplicate timeline event identifiers." }
        require(rows.filter { it[0] == "PARAM" }.map { it[1] }.distinct().size ==
            rows.count { it[0] == "PARAM" }) { "Duplicate current parameter identifiers." }
        require(rows.filter { it[0] == "VERSION" }.map { it[1] }.distinct().size ==
            rows.count { it[0] == "VERSION" }) { "Duplicate version numbers." }

        // A persisted "confirmed" flag is meaningful only when its complete signed
        // confirmation tuple is present. Never restore a partial or unsigned approval.
        rows.filter { it[0] == "VERSION" }.forEach { parts ->
            fun hasValue(index: Int) = parts[index].isNotBlank()
            fun requireConfirmationTuple(
                confirmedIndex: Int,
                timestampIndex: Int,
                signatureIndex: Int,
                keyHashIndex: Int,
                participant: String
            ) {
                val confirmed = parts[confirmedIndex].toBooleanStrict()
                val tuplePresent = hasValue(timestampIndex) &&
                    hasValue(signatureIndex) && hasValue(keyHashIndex)
                val tupleAbsent = !hasValue(timestampIndex) &&
                    !hasValue(signatureIndex) && !hasValue(keyHashIndex)
                require(if (confirmed) tuplePresent else tupleAbsent) {
                    "Inconsistent $participant confirmation metadata in version ${parts[1]}."
                }
            }
            requireConfirmationTuple(9, 11, 13, 14, "local")
            requireConfirmationTuple(10, 12, 15, 16, "partner")
        }

        val sessionRow = rows.single { it[0] == "SESSION" }
        val currentVersion = sessionRow[4].toInt()
        val localConfirmed = sessionRow[7].toBooleanStrict()
        val partnerConfirmed = sessionRow[8].toBooleanStrict()
        val localDigest = sessionRow[9]
        val partnerDigest = sessionRow[10]
        val currentDigest = sessionRow[6]
        require(localConfirmed == localDigest.isNotBlank()) {
            "Local session confirmation flag and digest are inconsistent."
        }
        require(partnerConfirmed == partnerDigest.isNotBlank()) {
            "Partner session confirmation flag and digest are inconsistent."
        }
        if (localConfirmed) require(localDigest == currentDigest) {
            "Local confirmation does not match the current session digest."
        }
        if (partnerConfirmed) require(partnerDigest == currentDigest) {
            "Partner confirmation does not match the current session digest."
        }
        val latestVersionRow = rows.filter { it[0] == "VERSION" }
            .maxByOrNull { it[1].toInt() }
        val sessionStatus = SessionLifecycleStatus.valueOf(sessionRow[2])
        val requiresReconciliation = sessionRow[11].toBooleanStrict()
        val reconciliationStatus = ReconciliationStatus.valueOf(sessionRow[12])
        val withdrawalReason = unesc(sessionRow[13])
        if (requiresReconciliation) {
            require(reconciliationStatus == ReconciliationStatus.AWAITING_PARTNER_SYNC) {
                "A workspace awaiting reconciliation must retain the pending reconciliation status."
            }
        } else {
            require(reconciliationStatus != ReconciliationStatus.AWAITING_PARTNER_SYNC) {
                "A workspace cannot claim reconciliation is complete while retaining a pending status."
            }
        }
        if (sessionStatus == SessionLifecycleStatus.WITHDRAWN) {
            require(withdrawalReason.isNotBlank()) {
                "A withdrawn session must retain its withdrawal reason."
            }
            require(!localConfirmed && !partnerConfirmed) {
                "A withdrawn session cannot retain final parameter confirmations."
            }
            // A terminal withdrawal can still be awaiting delivery/reconciliation with
            // the partner. Terminal lifecycle guards prevent edits while this lock remains.
            require(latestVersionRow?.get(5)?.toBooleanStrict() == true) {
                "A withdrawn session must end with a withdrawal version."
            }
        } else {
            // Older serialized sessions may retain a reason field independently of
            // lifecycle status. The immutable version marker, not that optional text,
            // is authoritative for whether the latest record represents withdrawal.
            require(latestVersionRow?.get(5)?.toBooleanStrict() != true) {
                "Only a withdrawn session may end with a withdrawal version."
            }
        }
        if (sessionStatus == SessionLifecycleStatus.ENDED) {
            require(!localConfirmed && !partnerConfirmed) {
                "An ended session cannot retain final parameter confirmations."
            }
            // An ended session can remain pending until its terminal state reaches the
            // authenticated partner. The terminal status itself continues to block edits.
        }
        if (currentVersion == 0) {
            require(latestVersionRow == null && !localConfirmed && !partnerConfirmed) {
                "An unversioned session cannot contain final confirmations."
            }
        } else {
            require(latestVersionRow != null && latestVersionRow[1].toInt() == currentVersion) {
                "Current session version is missing from version history."
            }
            require(latestVersionRow[8] == currentDigest) {
                "Current session digest does not match its latest version."
            }
            require(latestVersionRow[9].toBooleanStrict() == localConfirmed &&
                latestVersionRow[10].toBooleanStrict() == partnerConfirmed) {
                "Session confirmation flags do not match the latest version."
            }
        }

        var loadedSession: ConsentSessionState? = null
        val loadedParams = mutableListOf<ConsentParameter>()
        val loadedEvents = mutableListOf<TimelineEvent>()
        val loadedVersions = mutableListOf<SessionRecordVersion>()
        val versionParams = mutableMapOf<Int, MutableList<ConsentParameter>>()
        var localId = ""
        var partnerId = ""
        var partnerSigningPublicKeyBase64 = ""
        var partnerSigningKeyFingerprint = ""

        // Reuse the already validated token rows. Re-splitting the raw payload here
        // duplicated every record's strings and arrays during restore, increasing peak
        // memory for larger histories without adding validation coverage.
        rows.forEach { parts ->
            when (parts.firstOrNull()) {
                "PARTNER_KEY" -> {
                    partnerSigningPublicKeyBase64 = unesc(parts[1])
                    partnerSigningKeyFingerprint = unesc(parts[2])
                }
                "SESSION" -> if (parts.size >= 19) {
                    localId = unesc(parts[17])
                    partnerId = unesc(parts[18])
                    loadedSession = ConsentSessionState(
                        sessionId = unesc(parts[1]),
                        status = SessionLifecycleStatus.valueOf(parts[2]),
                        partnerDisplayName = unesc(parts[3]),
                        currentVersionNumber = parts[4].toInt(),
                        latestRecordSha256 = unesc(parts[5]),
                        currentCanonicalParameterDigest = unesc(parts[6]),
                        localParametersConfirmed = parts[7].toBooleanStrict(),
                        partnerParametersConfirmed = parts[8].toBooleanStrict(),
                        localConfirmedDigest = unesc(parts[9]).ifBlank { null },
                        partnerConfirmedDigest = unesc(parts[10]).ifBlank { null },
                        requiresReconciliation = parts[11].toBooleanStrict(),
                        reconciliationStatus = ReconciliationStatus.valueOf(parts[12]),
                        withdrawalReason = unesc(parts[13]).ifBlank { null },
                        startedAtMillis = parts[14].toLongOrNull(),
                        lastCheckInMillis = parts[15].toLongOrNull(),
                        checkInCount = parts[16].toInt()
                    )
                }
                "PARAM" -> if (parts.size >= 10) {
                    val id = unesc(parts[1])
                    val localVote = ParameterParticipantVote.valueOf(parts[5])
                    val partnerVote = ParameterParticipantVote.valueOf(parts[6])
                    loadedParams += ConsentParameter(
                        id = id,
                        category = ConsentParameterCategory.fromSerializedName(parts[2]),
                        title = unesc(parts[3]),
                        description = unesc(parts[4]),
                        localVote = localVote,
                        partnerVote = partnerVote,
                        note = unesc(parts[7]),
                        updatedAtMillis = parts[8].toLong(),
                        versionIntroduced = parts[9].toInt(),
                        hasLocalResponded = parts[10].toBooleanStrict(),
                        hasPartnerResponded = parts[11].toBooleanStrict(),
                        isStandardCatalogueItem = parts[12].toBooleanStrict(),
                        conditions = parts.getOrNull(13)?.let { decodeConditions(unesc(it)) }.orEmpty()
                    )
                }
                "EVENT" -> if (parts.size >= 17) {
                    loadedEvents += TimelineEvent(
                        id = unesc(parts[1]),
                        timestampMillis = parts[2].toLongOrNull() ?: 0L,
                        utcIsoTimestamp = unesc(parts[3]),
                        timezoneId = unesc(parts[4]),
                        monotonicElapsedMillis = parts[5].toLongOrNull() ?: 0L,
                        bootCount = parts[6].toIntOrNull(),
                        latitude = parts[7].toDoubleOrNull(),
                        longitude = parts[8].toDoubleOrNull(),
                        locationAccuracyMeters = parts[9].toFloatOrNull(),
                        clockSkewMillis = parts[10].toLongOrNull(),
                        type = TimelineEventType.valueOf(parts[11]),
                        title = unesc(parts[12]),
                        detail = unesc(parts[13]),
                        isSimulated = parts[14].toBooleanStrict(),
                        hasDiscrepancy = parts[15].toBooleanStrict(),
                        verificationTag = unesc(parts[16])
                    )
                }
                "VERSION" -> if (parts.size >= 22) {
                    val vNum = parts[1].toInt()
                    val snap = TimeIntegritySnapshot(
                        capturedAtWallClockMillis = parts[2].toLongOrNull() ?: 0L,
                        utcIsoTimestamp = unesc(parts[19]),
                        timezoneId = unesc(parts[20]),
                        timezoneOffsetLabel = unesc(parts[21])
                    )
                    loadedVersions += SessionRecordVersion(
                        versionNumber = vNum,
                        createdAtMillis = parts[2].toLongOrNull() ?: 0L,
                        utcIsoTimestamp = unesc(parts[3]),
                        changeSummary = unesc(parts[4]),
                        isWithdrawalVersion = parts[5].toBooleanStrict(),
                        previousVersionSha256 = unesc(parts[6]),
                        recordSha256 = unesc(parts[7]),
                        canonicalParameterDigest = unesc(parts[8]),
                        confirmedByLocal = parts[9].toBooleanStrict(),
                        confirmedByPartner = parts[10].toBooleanStrict(),
                        localConfirmTimestampMillis = parts[11].toLongOrNull(),
                        partnerConfirmTimestampMillis = parts[12].toLongOrNull(),
                        localSignatureBase64 = unesc(parts[13]).ifBlank { null },
                        localSignerKeySha256 = unesc(parts[14]).ifBlank { null },
                        partnerSignatureBase64 = unesc(parts[15]).ifBlank { null },
                        partnerSignerKeySha256 = unesc(parts[16]).ifBlank { null },
                        selfieSha256 = unesc(parts[17]).ifBlank { null },
                        parameterSnapshot = emptyList(),
                        eventSequenceIds = unesc(parts[18]).split(',').filter { it.isNotBlank() },
                        integritySnapshot = snap
                    )
                }
                "VPARAM" -> if (parts.size >= 11) {
                    val vNum = parts[1].toIntOrNull() ?: return@forEach
                    val id = unesc(parts[2])
                    val localVote = ParameterParticipantVote.entries.firstOrNull { it.name == parts[6] } ?: ParameterParticipantVote.NOT_DECIDED
                    val partnerVote = ParameterParticipantVote.entries.firstOrNull { it.name == parts[7] } ?: ParameterParticipantVote.NOT_DECIDED
                    versionParams.getOrPut(vNum) { mutableListOf() } += ConsentParameter(
                        id = id,
                        category = ConsentParameterCategory.fromSerializedName(parts[3]),
                        title = unesc(parts[4]),
                        description = unesc(parts[5]),
                        localVote = localVote,
                        partnerVote = partnerVote,
                        note = unesc(parts[8]),
                        updatedAtMillis = parts[9].toLongOrNull() ?: 0L,
                        versionIntroduced = parts[10].toIntOrNull() ?: 1,
                        hasLocalResponded = parts.getOrNull(11)?.toBooleanStrictOrNull() ?: (localVote != ParameterParticipantVote.NOT_DECIDED),
                        hasPartnerResponded = parts.getOrNull(12)?.toBooleanStrictOrNull() ?: (partnerVote != ParameterParticipantVote.NOT_DECIDED),
                        isStandardCatalogueItem = parts[13].toBooleanStrict(),
                        conditions = decodeConditions(unesc(parts[14]))
                    )
                }
            }
        }

        val versionNumbers = loadedVersions.map { it.versionNumber }.toSet()
        require(versionParams.keys.all { it in versionNumbers }) {
            "Version parameter snapshot references an unknown version."
        }
        versionParams.values.forEach { snapshot ->
            require(snapshot.map { it.id }.distinct().size == snapshot.size) {
                "Duplicate parameter identifiers in a version snapshot."
            }
        }
        require(partnerSigningPublicKeyBase64.isBlank() == partnerSigningKeyFingerprint.isBlank()) {
            "Trusted partner signing-key binding is incomplete."
        }
        require(partnerSigningPublicKeyBase64.isBlank() || partnerId.isNotBlank()) {
            "Trusted partner signing-key binding has no associated installation ID."
        }
        val hydratedVersions = loadedVersions.map { v ->
            v.copy(parameterSnapshot = versionParams[v.versionNumber].orEmpty())
        }
        return DecodedWorkspace(
            session = loadedSession,
            parameters = loadedParams,
            events = loadedEvents,
            versions = hydratedVersions,
            localInstallId = localId,
            partnerInstallId = partnerId,
            partnerSigningPublicKeyBase64 = partnerSigningPublicKeyBase64,
            partnerSigningKeyFingerprint = partnerSigningKeyFingerprint
        )
    }


    /**
     * Recompute canonical digests from restored parameter material instead of trusting
     * the digest strings stored beside it. Record-chain verification authenticates the
     * snapshot bytes, but without this check a self-consistent record could still bind
     * a digest that does not describe its parameter snapshot.
     */
    internal fun verifyCanonicalDigests(workspace: DecodedWorkspace): Boolean {
        val session = workspace.session ?: return false
        val currentDigest = ConsentValidationService.computeCanonicalDigest(
            parameters = workspace.parameters,
            localInstallationId = workspace.localInstallId,
            partnerInstallationId = workspace.partnerInstallId
        )
        if (!currentDigest.equals(session.currentCanonicalParameterDigest, ignoreCase = true)) {
            return false
        }
        return workspace.versions.all { version ->
            val snapshotDigest = ConsentValidationService.computeCanonicalDigest(
                parameters = version.parameterSnapshot,
                localInstallationId = workspace.localInstallId,
                partnerInstallationId = workspace.partnerInstallId
            )
            snapshotDigest.equals(version.canonicalParameterDigest, ignoreCase = true)
        }
    }

    private fun encodeConditions(conditions: List<ActivityCondition>): String {
        if (conditions.isEmpty()) return ""
        return conditions.joinToString(";;") { c ->
            listOf(
                escSub(c.id),
                c.type.name,
                escSub(c.description),
                c.proposedByLocal.toString(),
                c.localAck.name,
                c.partnerAck.name,
                c.updatedAtMillis.toString()
            ).joinToString("::")
        }
    }

    private fun decodeConditions(raw: String): List<ActivityCondition> {
        if (raw.isBlank()) return emptyList()
        val entries = raw.split(";;")
        val conditions = entries.map { entry ->
            val fields = entry.split("::")
            require(fields.size == 7) { "Malformed activity condition record." }
            val id = unescSub(fields[0])
            require(id.isNotBlank()) { "Activity condition identifier is missing." }
            require(ConditionType.fromName(fields[1]).name == fields[1]) {
                "Unknown activity condition type."
            }
            val description = unescSub(fields[2])
            require(description.isNotBlank()) { "Activity condition description is missing." }
            val proposedByLocal = fields[3].toBooleanStrictOrNull()
                ?: throw IllegalArgumentException("Invalid activity condition proposer flag.")
            require(ConditionAckStatus.fromName(fields[4]).name == fields[4]) {
                "Unknown local activity condition acknowledgement."
            }
            require(ConditionAckStatus.fromName(fields[5]).name == fields[5]) {
                "Unknown partner activity condition acknowledgement."
            }
            val updatedAt = fields[6].toLongOrNull()
                ?: throw IllegalArgumentException("Invalid activity condition timestamp.")
            require(updatedAt >= 0L) { "Activity condition timestamp cannot be negative." }
            ActivityCondition(
                id = id,
                type = ConditionType.fromName(fields[1]),
                description = description,
                proposedByLocal = proposedByLocal,
                localAck = ConditionAckStatus.fromName(fields[4]),
                partnerAck = ConditionAckStatus.fromName(fields[5]),
                updatedAtMillis = updatedAt
            )
        }
        require(conditions.map { it.id }.distinct().size == conditions.size) {
            "Duplicate activity condition identifiers."
        }
        return conditions
    }

    internal fun isValidTrustedPartnerSigningKey(publicKeyBase64: String, fingerprint: String): Boolean =
        runCatching {
            require(publicKeyBase64.isNotBlank())
            require(fingerprint.matches(Regex("([A-Fa-f0-9]{24}|[A-Fa-f0-9]{64})")))
            val encoded = decodeBase64Strict(publicKeyBase64)
            val publicKey = java.security.KeyFactory.getInstance("EC")
                .generatePublic(java.security.spec.X509EncodedKeySpec(encoded))
            require(publicKey.algorithm.equals("EC", ignoreCase = true))
            val digest = java.security.MessageDigest.getInstance("SHA-256").digest(encoded)
            val expected = if (fingerprint.length == 64) {
                digest.joinToString("") { "%02X".format(it) }
            } else {
                digest.take(12).joinToString("") { "%02X".format(it) }
            }
            expected.equals(fingerprint, ignoreCase = true)
        }.getOrDefault(false)

    // Strict RFC 4648 decoding avoids Android API-level dependencies in persistence validation.
    private fun decodeBase64Strict(value: String): ByteArray {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        require(value.isNotEmpty() && value.none { it.isWhitespace() })
        val firstPadding = value.indexOf('=')
        val data = if (firstPadding >= 0) {
            require(value.substring(firstPadding).all { it == '=' })
            require(value.length - firstPadding <= 2)
            value.substring(0, firstPadding)
        } else value
        require(data.length % 4 != 1)
        if (firstPadding >= 0) {
            require(value.length % 4 == 0)
            require((value.length - firstPadding == 1 && data.length % 4 == 3) ||
                (value.length - firstPadding == 2 && data.length % 4 == 2))
        }
        val output = ByteArray(data.length * 3 / 4 + 2)
        var accumulator = 0
        var bits = 0
        var outputSize = 0
        data.forEach { char ->
            val digit = alphabet.indexOf(char)
            require(digit >= 0)
            accumulator = (accumulator shl 6) or digit
            bits += 6
            if (bits >= 8) {
                bits -= 8
                output[outputSize++] = ((accumulator shr bits) and 0xff).toByte()
            }
        }
        if (bits > 0) require((accumulator and ((1 shl bits) - 1)) == 0)
        return output.copyOf(outputSize)
    }

    private fun esc(input: String): String =
        input.replace("\\", "\\\\")
            .replace("|", "\\p")
            .replace("\n", "\\n")
            .replace("\r", "\\r")

    private fun unesc(input: String): String {
        val sb = StringBuilder(input.length)
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (ch == '\\') {
                require(i + 1 < input.length) { "Incomplete workspace escape sequence." }
                when (input[i + 1]) {
                    '\\' -> sb.append('\\')
                    'p' -> sb.append('|')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    else -> throw IllegalArgumentException("Unknown workspace escape sequence.")
                }
                i += 2
            } else {
                sb.append(ch)
                i++
            }
        }
        return sb.toString()
    }

    private fun escSub(input: String): String =
        input.replace("%", "%25")
            .replace("::", "%3A%3A")
            .replace(";;", "%3B%3B")

    private fun unescSub(input: String): String =
        input.replace("%3B%3B", ";;")
            .replace("%3A%3A", "::")
            .replace("%25", "%")
}
