package com.example.data.repository

import com.example.domain.model.ActivityCondition
import com.example.domain.model.ConditionAckStatus
import com.example.domain.model.ConditionType
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentSessionState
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
    val partnerInstallId: String
)

internal object WorkspaceSerializer {

    fun encode(
        session: ConsentSessionState,
        parameters: List<ConsentParameter>,
        events: List<TimelineEvent>,
        versions: List<SessionRecordVersion>,
        localInstallId: String,
        partnerInstallId: String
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
        val rows = raw.lineSequence().filter { it.isNotBlank() }.map { it.split('|') }.toList()
        require(rows.isNotEmpty()) { "Workspace payload is empty." }
        require(rows.count { it.firstOrNull() == "SESSION" } == 1) {
            "Workspace must contain exactly one session header."
        }
        rows.forEach { parts ->
            val tag = parts.firstOrNull()
            val minimumFields = when (tag) {
                "SESSION" -> 19
                "PARAM" -> 10
                "EVENT" -> 17
                "VERSION" -> 22
                "VPARAM" -> 11
                else -> throw IllegalArgumentException("Unknown workspace record type.")
            }
            require(parts.size >= minimumFields) { "Malformed $tag workspace record." }
        }
        require(rows.filter { it[0] == "EVENT" }.map { it[1] }.distinct().size ==
            rows.count { it[0] == "EVENT" }) { "Duplicate timeline event identifiers." }
        require(rows.filter { it[0] == "PARAM" }.map { it[1] }.distinct().size ==
            rows.count { it[0] == "PARAM" }) { "Duplicate current parameter identifiers." }
        require(rows.filter { it[0] == "VERSION" }.map { it[1] }.distinct().size ==
            rows.count { it[0] == "VERSION" }) { "Duplicate version numbers." }

        var loadedSession: ConsentSessionState? = null
        val loadedParams = mutableListOf<ConsentParameter>()
        val loadedEvents = mutableListOf<TimelineEvent>()
        val loadedVersions = mutableListOf<SessionRecordVersion>()
        val versionParams = mutableMapOf<Int, MutableList<ConsentParameter>>()
        var localId = ""
        var partnerId = ""

        raw.lineSequence().filter { it.isNotBlank() }.forEach { line ->
            val parts = line.split('|')
            when (parts.firstOrNull()) {
                "SESSION" -> if (parts.size >= 19) {
                    localId = unesc(parts[17])
                    partnerId = unesc(parts[18])
                    loadedSession = ConsentSessionState(
                        sessionId = unesc(parts[1]),
                        status = SessionLifecycleStatus.entries.firstOrNull { it.name == parts[2] } ?: SessionLifecycleStatus.READY,
                        partnerDisplayName = unesc(parts[3]),
                        currentVersionNumber = parts[4].toIntOrNull() ?: 0,
                        latestRecordSha256 = unesc(parts[5]),
                        currentCanonicalParameterDigest = unesc(parts[6]),
                        localParametersConfirmed = parts[7].toBooleanStrictOrNull() ?: false,
                        partnerParametersConfirmed = parts[8].toBooleanStrictOrNull() ?: false,
                        localConfirmedDigest = unesc(parts[9]).ifBlank { null },
                        partnerConfirmedDigest = unesc(parts[10]).ifBlank { null },
                        requiresReconciliation = parts[11].toBooleanStrictOrNull() ?: false,
                        reconciliationStatus = ReconciliationStatus.entries.firstOrNull { it.name == parts[12] } ?: ReconciliationStatus.IDLE,
                        withdrawalReason = unesc(parts[13]).ifBlank { null },
                        startedAtMillis = parts[14].toLongOrNull(),
                        lastCheckInMillis = parts[15].toLongOrNull(),
                        checkInCount = parts[16].toIntOrNull() ?: 0
                    )
                }
                "PARAM" -> if (parts.size >= 10) {
                    val id = unesc(parts[1])
                    val localVote = ParameterParticipantVote.entries.firstOrNull { it.name == parts[5] } ?: ParameterParticipantVote.NOT_DECIDED
                    val partnerVote = ParameterParticipantVote.entries.firstOrNull { it.name == parts[6] } ?: ParameterParticipantVote.NOT_DECIDED
                    loadedParams += ConsentParameter(
                        id = id,
                        category = ConsentParameterCategory.fromSerializedName(parts[2]),
                        title = unesc(parts[3]),
                        description = unesc(parts[4]),
                        localVote = localVote,
                        partnerVote = partnerVote,
                        note = unesc(parts[7]),
                        updatedAtMillis = parts[8].toLongOrNull() ?: System.currentTimeMillis(),
                        versionIntroduced = parts[9].toIntOrNull() ?: 1,
                        hasLocalResponded = parts.getOrNull(10)?.toBooleanStrictOrNull() ?: (localVote != ParameterParticipantVote.NOT_DECIDED),
                        hasPartnerResponded = parts.getOrNull(11)?.toBooleanStrictOrNull() ?: (partnerVote != ParameterParticipantVote.NOT_DECIDED),
                        isStandardCatalogueItem = parts.getOrNull(12)?.toBooleanStrictOrNull() ?: (StandardIntimacyCatalogue.findById(id) != null),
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
                        type = TimelineEventType.entries.firstOrNull { it.name == parts[11] } ?: TimelineEventType.SESSION,
                        title = unesc(parts[12]),
                        detail = unesc(parts[13]),
                        isSimulated = parts[14].toBooleanStrictOrNull() ?: false,
                        hasDiscrepancy = parts[15].toBooleanStrictOrNull() ?: false,
                        verificationTag = unesc(parts[16])
                    )
                }
                "VERSION" -> if (parts.size >= 22) {
                    val vNum = parts[1].toIntOrNull() ?: return@forEach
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
                        isWithdrawalVersion = parts[5].toBooleanStrictOrNull() ?: false,
                        previousVersionSha256 = unesc(parts[6]),
                        recordSha256 = unesc(parts[7]),
                        canonicalParameterDigest = unesc(parts[8]),
                        confirmedByLocal = parts[9].toBooleanStrictOrNull() ?: false,
                        confirmedByPartner = parts[10].toBooleanStrictOrNull() ?: false,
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
                        isStandardCatalogueItem = parts.getOrNull(13)?.toBooleanStrictOrNull() ?: (StandardIntimacyCatalogue.findById(id) != null),
                        conditions = parts.getOrNull(14)?.let { decodeConditions(unesc(it)) }.orEmpty()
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
        val hydratedVersions = loadedVersions.map { v ->
            v.copy(parameterSnapshot = versionParams[v.versionNumber].orEmpty())
        }
        return DecodedWorkspace(
            session = loadedSession,
            parameters = loadedParams,
            events = loadedEvents,
            versions = hydratedVersions,
            localInstallId = localId,
            partnerInstallId = partnerId
        )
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
        return raw.split(";;").mapNotNull { entry ->
            val fields = entry.split("::")
            if (fields.size < 7) return@mapNotNull null
            ActivityCondition(
                id = unescSub(fields[0]),
                type = ConditionType.fromName(fields[1]),
                description = unescSub(fields[2]),
                proposedByLocal = fields[3].toBooleanStrictOrNull() ?: true,
                localAck = ConditionAckStatus.fromName(fields[4]),
                partnerAck = ConditionAckStatus.fromName(fields[5]),
                updatedAtMillis = fields[6].toLongOrNull() ?: 0L
            )
        }
    }

    private fun esc(input: String): String =
        input.replace("\\", "\\\\")
            .replace("|", "\\p")
            .replace("\n", "\\n")
            .replace("\r", "")

    private fun unesc(input: String): String {
        val sb = StringBuilder(input.length)
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (ch == '\\' && i + 1 < input.length) {
                when (input[i + 1]) {
                    '\\' -> sb.append('\\')
                    'p' -> sb.append('|')
                    'n' -> sb.append('\n')
                    else -> sb.append(input[i + 1])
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
