package com.example

import com.example.data.repository.WorkspaceSerializer
import com.example.domain.model.ActivityCondition
import com.example.domain.model.ConditionType
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.ConsentValidationService
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionRecordVersion
import com.example.domain.model.TimeIntegritySnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.util.Base64

class WorkspaceSerializerTest {

    @Test
    fun `workspace restore rejects oversized serialized input before tokenization`() {
        val oversized = "x".repeat(32 * 1024 * 1024 + 1)
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(oversized)
        }
    }

    @Test
    fun `workspace restore rejects excessive record counts`() {
        val session = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        val excessiveRecords = session + "\n" + "X\n".repeat(100_000)
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(excessiveRecords)
        }
    }

    @Test
    fun `empty workspace payload is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("")
        }
    }

    @Test
    fun `workspace without exactly one session header is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("EVENT|evt-1")
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(
                "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner\n" +
                    "SESSION|two|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
            )
        }
    }

    @Test
    fun `unknown and truncated workspace records are rejected`() {
        val session = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$session\nUNRECOGNISED|payload")
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$session\nEVENT|evt-1")
        }
    }
    @Test
    fun `invalid session enums booleans and numbers are rejected instead of defaulted`() {
        val valid = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(valid.replace("|READY|", "|UNKNOWN_STATUS|"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(valid.replace("|false|false|", "|perhaps|false|"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(valid.replace("|0|UNCOMMITTED|", "|not-a-number|UNCOMMITTED|"))
        }
    }

    @Test
    fun `extra fields are rejected to prevent ambiguous record parsing`() {
        val valid = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$valid|unexpected")
        }
    }

    @Test
    fun `withdrawn workspace requires reason and withdrawal version without confirmations`() {
        val session = "SESSION|one|WITHDRAWN|Partner|1|record-hash|digest|false|false|||false|RECONCILED|Stopped|||0|local|partner"
        val version = listOf(
            "VERSION", "1", "100", "utc", "Withdrawal", "true", "GENESIS",
            "record-hash", "digest", "false", "false", "", "", "", "",
            "", "", "", "", "utc", "timezone", "+05:30"
        ).joinToString("|")
        WorkspaceSerializer.decode("$session\n$version")
        val pendingWithdrawal = session.replace(
            "|false|RECONCILED|",
            "|true|AWAITING_PARTNER_SYNC|"
        )
        val restoredPending = WorkspaceSerializer.decode("$pendingWithdrawal\n$version")
        assertEquals(true, restoredPending.session?.requiresReconciliation)
        assertEquals(
            com.example.domain.model.ReconciliationStatus.AWAITING_PARTNER_SYNC,
            restoredPending.session?.reconciliationStatus
        )
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(session.replace("|Stopped|", "||") + "\n" + version)
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(
                session.replace("|false|false|||", "|true|false|digest||") + "\n" + version
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(
                "$session\n" + version.replace("|Withdrawal|true|", "|Withdrawal|false|")
            )
        }
    }

    @Test
    fun `ended workspace cannot restore final confirmations and preserves pending sync`() {
        val session = "SESSION|one|ENDED|Partner|1|record-hash|digest|false|false|||false|RECONCILED||||0|local|partner"
        val version = listOf(
            "VERSION", "1", "100", "utc", "Session ended", "false", "GENESIS",
            "record-hash", "digest", "false", "false", "", "", "", "",
            "", "", "", "", "utc", "timezone", "+05:30"
        ).joinToString("|")
        WorkspaceSerializer.decode("$session\n$version")
        val pendingEnd = session.replace(
            "|false|RECONCILED|",
            "|true|AWAITING_PARTNER_SYNC|"
        )
        val restoredPending = WorkspaceSerializer.decode("$pendingEnd\n$version")
        assertEquals(true, restoredPending.session?.requiresReconciliation)
        assertEquals(
            com.example.domain.model.ReconciliationStatus.AWAITING_PARTNER_SYNC,
            restoredPending.session?.reconciliationStatus
        )
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(
                session.replace("|false|false|||", "|true|false|digest||") + "\n" + version
            )
        }
    }

    @Test
    fun `restored lifecycle rejects stale withdrawal metadata and mismatched terminal version`() {
        val activeWithStaleReason =
            "SESSION|one|ACTIVE|Partner|1|record-hash|digest|false|false|||false|RECONCILED|Old withdrawal reason|||0|local|partner"
        val activeVersion = listOf(
            "VERSION", "1", "100", "utc", "Ordinary update", "false", "GENESIS",
            "record-hash", "digest", "false", "false", "", "", "", "",
            "", "", "", "", "utc", "timezone", "+05:30"
        ).joinToString("|")
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$activeWithStaleReason\n$activeVersion")
        }

        val endedSession =
            "SESSION|one|ENDED|Partner|1|record-hash|digest|false|false|||false|RECONCILED||||0|local|partner"
        val withdrawalVersion = activeVersion.replace(
            "|Ordinary update|false|",
            "|Withdrawal|true|"
        )
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$endedSession\n$withdrawalVersion")
        }
    }

    @Test
    fun `confirmed version without complete signature metadata is rejected`() {
        val session = "SESSION|one|READY|Partner|1|record-hash|digest|true|false|digest||false|IDLE||||0|local|partner"
        val version = listOf(
            "VERSION", "1", "100", "utc", "confirmed", "false", "GENESIS",
            "record-hash", "digest", "true", "false", "100", "", "", "",
            "", "", "", "utc", "timezone", "+05:30"
        ).joinToString("|")
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$session\n$version")
        }
    }

    @Test
    fun `session confirmation digest must match the active digest`() {
        val invalid = "SESSION|one|READY|Partner|0|UNCOMMITTED|active-digest|true|false|stale-digest||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(invalid)
        }
    }

    @Test
    fun `unknown and incomplete workspace escape sequences are rejected`() {
        val base = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(base.replace("Partner", "Bad\\qName"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(base.replace("Partner", "Trailing\\"))
        }
    }

    @Test
    fun `signature metadata survives encrypted workspace serialization round trip`() {
        val digest = "canonical-digest"
        val session = ConsentSessionState(
            sessionId = "session-1",
            status = SessionLifecycleStatus.ACTIVE,
            currentVersionNumber = 1,
            latestRecordSha256 = "record-hash",
            currentCanonicalParameterDigest = digest,
            localParametersConfirmed = true,
            partnerParametersConfirmed = true,
            localConfirmedDigest = digest,
            partnerConfirmedDigest = digest
        )
        val version = SessionRecordVersion(
            versionNumber = 1,
            createdAtMillis = 100L,
            utcIsoTimestamp = "2026-12-23T00:00:00Z",
            changeSummary = "Mutual confirmation",
            previousVersionSha256 = "GENESIS",
            recordSha256 = "record-hash",
            canonicalParameterDigest = digest,
            confirmedByLocal = true,
            confirmedByPartner = true,
            localConfirmTimestampMillis = 101L,
            partnerConfirmTimestampMillis = 102L,
            localSignatureBase64 = "local-signature",
            localSignerKeySha256 = "LOCAL-KEY-FINGERPRINT",
            partnerSignatureBase64 = "partner-signature",
            partnerSignerKeySha256 = "PARTNER-KEY-FINGERPRINT",
            selfieSha256 = null,
            parameterSnapshot = emptyList(),
            eventSequenceIds = emptyList(),
            integritySnapshot = TimeIntegritySnapshot(
                capturedAtWallClockMillis = 100L,
                utcIsoTimestamp = "2026-12-23T00:00:00Z",
                timezoneId = "Asia/Kolkata",
                timezoneOffsetLabel = "+05:30"
            )
        )

        val partnerKey = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair().public.encoded
        val partnerKeyBase64 = Base64.getEncoder().encodeToString(partnerKey)
        val partnerKeyFingerprint = MessageDigest.getInstance("SHA-256").digest(partnerKey)
            .take(12).joinToString("") { "%02X".format(it) }
        val encoded = WorkspaceSerializer.encode(
            session = session,
            parameters = emptyList(),
            events = emptyList(),
            versions = listOf(version),
            localInstallId = "local-install",
            partnerInstallId = "partner-install",
            partnerSigningPublicKeyBase64 = partnerKeyBase64,
            partnerSigningKeyFingerprint = partnerKeyFingerprint
        )
        val restored = WorkspaceSerializer.decode(encoded)
        val restoredVersion = restored.versions.single()

        assertEquals("local-signature", restoredVersion.localSignatureBase64)
        assertEquals("LOCAL-KEY-FINGERPRINT", restoredVersion.localSignerKeySha256)
        assertEquals("partner-signature", restoredVersion.partnerSignatureBase64)
        assertEquals("PARTNER-KEY-FINGERPRINT", restoredVersion.partnerSignerKeySha256)
        assertEquals(101L, restoredVersion.localConfirmTimestampMillis)
        assertEquals(102L, restoredVersion.partnerConfirmTimestampMillis)
        assertEquals(digest, restored.session?.localConfirmedDigest)
        assertEquals(digest, restored.session?.partnerConfirmedDigest)
        assertEquals(partnerKeyBase64, restored.partnerSigningPublicKeyBase64)
        assertEquals(partnerKeyFingerprint, restored.partnerSigningKeyFingerprint)
    }


    @Test
    fun `workspace text round trip preserves carriage returns pipes and backslashes`() {
        val originalName = "Partner\r|\\Name\nSecond line"
        val originalReason = "Line one\rLine two |\\"
        val session = ConsentSessionState(
            sessionId = "session-escape-test",
            partnerDisplayName = originalName,
            withdrawalReason = originalReason
        )
        val encoded = WorkspaceSerializer.encode(
            session = session,
            parameters = emptyList(),
            events = emptyList(),
            versions = emptyList(),
            localInstallId = "local-install",
            partnerInstallId = "partner-install"
        )

        val restored = WorkspaceSerializer.decode(encoded).session
        assertEquals(originalName, restored?.partnerDisplayName)
        assertEquals(originalReason, restored?.withdrawalReason)
    }

    @Test
    fun `workspace condition records require unique ids descriptions and nonnegative timestamps`() {
        val session = ConsentSessionState(sessionId = "condition-session")
        val parameter = ConsentParameter(
            id = "condition-param",
            category = ConsentParameterCategory.CUSTOM_AGREEMENTS,
            title = "Custom agreement",
            description = "Specific agreement",
            updatedAtMillis = 100L,
            conditions = listOf(
                ActivityCondition(
                    id = "condition-1",
                    type = ConditionType.CONDOM_REQUIRED,
                    description = "Barrier protection required",
                    proposedByLocal = true,
                    updatedAtMillis = 200L
                )
            )
        )
        fun encode(conditions: List<ActivityCondition>): String =
            WorkspaceSerializer.encode(
                session = session,
                parameters = listOf(parameter.copy(conditions = conditions)),
                events = emptyList(),
                versions = emptyList(),
                localInstallId = "local",
                partnerInstallId = "partner"
            )

        val valid = encode(parameter.conditions)
        assertEquals(
            "Barrier protection required",
            WorkspaceSerializer.decode(valid).parameters.single().conditions.single().description
        )
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(
                encode(listOf(parameter.conditions.single().copy(description = "   ")))
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(
                encode(listOf(parameter.conditions.single().copy(updatedAtMillis = -1L)))
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(
                encode(listOf(parameter.conditions.single(), parameter.conditions.single()))
            )
        }
    }

    @Test
    fun `negative session counters and out of range event coordinates are rejected`() {
        val session = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||-1|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(session)
        }

        val validSession = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        val invalidEvent = listOf(
            "EVENT", "evt-1", "100", "utc", "timezone", "10", "", "91.0", "20.0",
            "3.0", "", "SESSION", "title", "detail", "false", "false", "tag"
        ).joinToString("|")
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$validSession\n$invalidEvent")
        }
    }

    @Test
    fun `malformed trusted partner signing key binding is rejected`() {
        val session = "SESSION|one|READY|Partner|0|UNCOMMITTED||false|false|||false|IDLE||||0|local|partner"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$session\nPARTNER_KEY||AABBCCDDEEFF001122334455")
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$session\nPARTNER_KEY|public-key|AABBCCDDEEFF001122334455")
        }
        val keyBytes = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair().public.encoded
        val keyBase64 = Base64.getEncoder().encodeToString(keyBytes)
        val wrongFingerprint = "000000000000000000000000"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$session\nPARTNER_KEY|$keyBase64|$wrongFingerprint")
        }
        val validFingerprint = MessageDigest.getInstance("SHA-256").digest(keyBytes)
            .take(12).joinToString("") { "%02X".format(it) }
        val sessionWithoutPartnerId = session.substringBeforeLast("|") + "|"
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$sessionWithoutPartnerId\nPARTNER_KEY|$keyBase64|$validFingerprint")
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode("$session\nPARTNER_KEY|public-key|AABBCCDDEEFF001122334455\nPARTNER_KEY|public-key|AABBCCDDEEFF001122334455")
        }
    }


    @Test
    fun `condition serialization round trip preserves delimiters percent sequences and acknowledgement state`() {
        val session = ConsentSessionState(sessionId = "condition-escape-session")
        val original = listOf(
            ActivityCondition(
                id = "condition::one;;%3A%3A",
                type = ConditionType.CONDOM_REQUIRED,
                description = "Text with :: separator ;; marker and literal %3A%3A",
                proposedByLocal = true,
                localAck = com.example.domain.model.ConditionAckStatus.ACKNOWLEDGED,
                partnerAck = com.example.domain.model.ConditionAckStatus.DECLINED,
                updatedAtMillis = 987654321L
            ),
            ActivityCondition(
                id = "second-condition",
                type = ConditionType.NO_PHOTOGRAPHY,
                description = "Second condition",
                proposedByLocal = false,
                localAck = com.example.domain.model.ConditionAckStatus.PENDING,
                partnerAck = com.example.domain.model.ConditionAckStatus.ACKNOWLEDGED,
                updatedAtMillis = 0L
            )
        )
        val parameter = ConsentParameter(
            id = "condition-escape-param",
            category = ConsentParameterCategory.CUSTOM_AGREEMENTS,
            title = "Conditions",
            description = "Serialization test",
            updatedAtMillis = 987654321L,
            conditions = original
        )
        val encoded = WorkspaceSerializer.encode(
            session = session,
            parameters = listOf(parameter),
            events = emptyList(),
            versions = emptyList(),
            localInstallId = "local",
            partnerInstallId = "partner"
        )

        val restored = WorkspaceSerializer.decode(encoded).parameters.single().conditions
        assertEquals(original, restored)
    }

    @Test
    fun `malformed condition records and invalid acknowledgement enums are rejected`() {
        val valid = ConsentParameter(
            id = "condition-invalid-param",
            category = ConsentParameterCategory.CUSTOM_AGREEMENTS,
            title = "Conditions",
            description = "Test",
            updatedAtMillis = 1L,
            conditions = listOf(
                ActivityCondition(
                    id = "condition-valid",
                    type = ConditionType.CONDOM_REQUIRED,
                    description = "Valid description",
                    proposedByLocal = true,
                    updatedAtMillis = 1L
                )
            )
        )
        val encoded = WorkspaceSerializer.encode(
            session = ConsentSessionState(sessionId = "condition-invalid"),
            parameters = listOf(valid),
            events = emptyList(),
            versions = emptyList(),
            localInstallId = "local",
            partnerInstallId = "partner"
        )
        val paramRow = encoded.lineSequence().first { it.startsWith("PARAM|") }
        val conditionsIndex = 13
        val fields = paramRow.split("|").toMutableList()
        val nested = fields[conditionsIndex]
        val malformedNested = nested.substringBefore("::") + "::UNKNOWN_CONDITION::" +
            nested.substringAfter("::").substringAfter("::")
        fields[conditionsIndex] = malformedNested
        val invalidEnum = encoded.replace(paramRow, fields.joinToString("|"))
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(invalidEnum)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(encoded.replace("::true::ACKNOWLEDGED::PENDING::", "::maybe::ACKNOWLEDGED::PENDING::"))
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            WorkspaceSerializer.decode(encoded.replace("::ACKNOWLEDGED::PENDING::", "::UNKNOWN_ACK::PENDING::"))
        }
    }



    @Test
    fun `restore digest validation recomputes current parameters instead of trusting stored digest`() {
        val parameter = ConsentParameter(
            id = "digest-bound-parameter",
            category = ConsentParameterCategory.CUSTOM_AGREEMENTS,
            title = "Original title",
            description = "Digest integrity test",
            updatedAtMillis = 100L
        )
        val localId = "local-digest-test"
        val partnerId = "partner-digest-test"
        val digest = ConsentValidationService.computeCanonicalDigest(
            listOf(parameter), localId, partnerId
        )
        val session = ConsentSessionState(
            sessionId = "digest-bound-session",
            currentCanonicalParameterDigest = digest
        )
        val encoded = WorkspaceSerializer.encode(
            session = session,
            parameters = listOf(parameter),
            events = emptyList(),
            versions = emptyList(),
            localInstallId = localId,
            partnerInstallId = partnerId
        )
        val decoded = WorkspaceSerializer.decode(encoded)
        assertEquals(true, WorkspaceSerializer.verifyCanonicalDigests(decoded))

        val tampered = WorkspaceSerializer.decode(
            encoded.replace("Original title", "Tampered title")
        )
        assertEquals(false, WorkspaceSerializer.verifyCanonicalDigests(tampered))
    }

}
