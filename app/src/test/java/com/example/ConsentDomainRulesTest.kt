package com.example

import com.example.domain.model.ApprovalDecision
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.JointSelfiePhase
import com.example.domain.model.JointSelfieState
import com.example.domain.model.LegalConsentState
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantGender
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PartnerProfileSummary
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionPipelineStage
import com.example.ui.viewmodel.ConsentMateUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ConsentDomainRulesTest {

    @Test
    fun `age calculation checks exact birthday boundary for 18 plus eligibility`() {
        val dobCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2005, Calendar.JUNE, 15, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayBefore18 = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2023, Calendar.JUNE, 14, 12, 0, 0)
        }
        val on18thBirthday = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2023, Calendar.JUNE, 15, 12, 0, 0)
        }

        val profile = ParticipantProfile(dateOfBirthMillis = dobCal.timeInMillis)
        assertEquals(17, profile.calculatedAgeYears(dayBefore18.timeInMillis))
        assertFalse(profile.isAdultByDob(dayBefore18.timeInMillis))

        assertEquals(18, profile.calculatedAgeYears(on18thBirthday.timeInMillis))
        assertTrue(profile.isAdultByDob(on18thBirthday.timeInMillis))
    }

    @Test
    fun `profile completeness rejects missing coordinates gender names or adult declaration`() {
        val adultDob = Calendar.getInstance().apply { add(Calendar.YEAR, -22) }.timeInMillis
        val complete = ParticipantProfile(
            firstName = "Jordan",
            lastName = "Taylor",
            dateOfBirthMillis = adultDob,
            gender = ParticipantGender.FEMALE,
            meetingLatitude = 37.7749,
            meetingLongitude = -122.4194,
            adultDeclarationConfirmed = true
        )
        assertTrue(complete.isComplete)
        assertFalse(complete.copy(firstName = "").isComplete)
        assertFalse(complete.copy(lastName = "").isComplete)
        assertFalse(complete.copy(gender = null).isComplete)
        assertFalse(complete.copy(meetingLatitude = null).isComplete)
        assertFalse(complete.copy(adultDeclarationConfirmed = false).isComplete)
    }

    @Test
    fun `partner authentication enforces both 18 plus eligibility and mutual SAS confirmation`() {
        val peer = BluetoothPeer(address = "AA:BB:CC:DD:EE:FF", deviceName = "Partner Phone", isBonded = true)
        val validPartner = PartnerProfileSummary(
            installationId = "CM-PARTNER-1",
            displayName = "Alex Morgan",
            calculatedAge = 24,
            genderLabel = "Male",
            latitude = 37.7749,
            longitude = -122.4194,
            adultDeclared = true
        )

        val authenticated = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = peer,
            partnerSummary = validPartner,
            localSasConfirmed = true,
            remoteSasConfirmed = true
        )
        assertTrue(authenticated.isAuthenticated)
        assertFalse(authenticated.copy(remoteSasConfirmed = false).isAuthenticated)
        assertFalse(authenticated.copy(partnerSummary = validPartner.copy(calculatedAge = 17)).isAuthenticated)
        assertFalse(authenticated.copy(partnerSummary = validPartner.copy(adultDeclared = false)).isAuthenticated)
    }

    @Test
    fun `joint selfie unlock requires dual approval two faces encrypted file and image sha256`() {
        val approved = JointSelfieState(
            phase = JointSelfiePhase.APPROVED_BY_BOTH,
            sessionId = "SES-1",
            encryptedFilePath = "selfie_SES-1.enc",
            imageSha256 = "A1B2C3D4E5F6",
            detectedFaceCount = 2,
            localDecision = ApprovalDecision.APPROVED,
            partnerDecision = ApprovalDecision.APPROVED
        )
        assertTrue(approved.isAccessUnlocked)
        assertFalse(approved.copy(partnerDecision = ApprovalDecision.PENDING).isAccessUnlocked)
        assertFalse(approved.copy(partnerDecision = ApprovalDecision.REJECTED, phase = JointSelfiePhase.REJECTED).isAccessUnlocked)
        assertFalse(approved.copy(detectedFaceCount = 1).isAccessUnlocked)
        assertFalse(approved.copy(detectedFaceCount = 3).isAccessUnlocked)
        assertFalse(approved.copy(encryptedFilePath = null).isAccessUnlocked)
        assertFalse(approved.copy(imageSha256 = null).isAccessUnlocked)
        assertFalse(approved.copy(imageSha256 = "").isAccessUnlocked)
    }

    @Test
    fun `single session state machine transitions cleanly across all seven pipeline stages`() {
        val adultDob = Calendar.getInstance().apply { add(Calendar.YEAR, -26) }.timeInMillis
        val readyProfile = ParticipantProfile(
            firstName = "Jordan",
            lastName = "Taylor",
            dateOfBirthMillis = adultDob,
            gender = ParticipantGender.MALE,
            meetingLatitude = 37.7749,
            meetingLongitude = -122.4194,
            adultDeclarationConfirmed = true,
            installationId = "CM-LOCAL-1"
        )
        val legal = LegalConsentState(
            acknowledgedRecordTool = true,
            acknowledgedRevocableConsent = true,
            acknowledgedUnverifiedIdentity = true,
            acceptedAtMillis = 12345L
        )
        val authenticatedConn = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:FF", "Partner", isBonded = true),
            partnerSummary = PartnerProfileSummary(
                installationId = "CM-2",
                displayName = "Partner",
                calculatedAge = 25,
                genderLabel = "Female",
                latitude = 37.7749,
                longitude = -122.4194,
                adultDeclared = true
            ),
            localSasConfirmed = true,
            remoteSasConfirmed = true,
            sessionLockedToTwoParticipants = true
        )
        val unlockedSelfie = JointSelfieState(
            phase = JointSelfiePhase.APPROVED_BY_BOTH,
            sessionId = "SES-1",
            encryptedFilePath = "selfie_SES-1.enc",
            imageSha256 = "DEAD1234BEEF",
            detectedFaceCount = 2,
            localDecision = ApprovalDecision.APPROVED,
            partnerDecision = ApprovalDecision.APPROVED
        )

        val incomplete = ConsentMateUiState()
        assertEquals(SessionPipelineStage.PROFILE_NOT_READY, incomplete.pipelineStage)

        val needsBt = incomplete.copy(
            profile = readyProfile,
            legalConsent = legal,
            essentialPermissionsGranted = true
        )
        assertEquals(SessionPipelineStage.BLUETOOTH_DISCONNECTED, needsBt.pipelineStage)

        val needsSelfie = needsBt.copy(connectionState = authenticatedConn)
        assertEquals(SessionPipelineStage.SELFIE_REQUIRED, needsSelfie.pipelineStage)

        val rejectedSelfie = needsSelfie.copy(
            selfieState = JointSelfieState(phase = JointSelfiePhase.REJECTED)
        )
        assertEquals(SessionPipelineStage.SELFIE_REJECTED, rejectedSelfie.pipelineStage)
        assertFalse(rejectedSelfie.isSessionAccessUnlocked)

        val paramsUnlocked = needsSelfie.copy(selfieState = unlockedSelfie)
        assertTrue(paramsUnlocked.isSessionAccessUnlocked)
        assertTrue(paramsUnlocked.canEditOrConfirmSharedParameters)
        assertEquals(SessionPipelineStage.PARAMETERS_UNLOCKED, paramsUnlocked.pipelineStage)

        val droppedConn = paramsUnlocked.copy(
            connectionState = authenticatedConn.copy(phase = ConnectionPhase.DISCONNECTED_RECOVERABLE)
        )
        assertFalse(droppedConn.canEditOrConfirmSharedParameters)
        assertTrue(droppedConn.isWorkspaceAccessible)
        assertEquals(SessionPipelineStage.CONNECTION_INTERRUPTED_PAUSED, droppedConn.pipelineStage)

        val reconciling = paramsUnlocked.copy(
            sessionState = ConsentSessionState(requiresReconciliation = true)
        )
        assertFalse(reconciling.canEditOrConfirmSharedParameters)
        assertEquals(SessionPipelineStage.RECONCILIATION_PENDING, reconciling.pipelineStage)

        val reportReady = paramsUnlocked.copy(
            parameters = listOf(
                ConsentParameter(
                    id = "aft-communication",
                    category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
                    title = "Periodic Check-Ins",
                    description = "Check in",
                    localVote = ParameterParticipantVote.AGREE,
                    partnerVote = ParameterParticipantVote.AGREE,
                    updatedAtMillis = 100L
                )
            ),
            sessionState = ConsentSessionState(
                status = SessionLifecycleStatus.ACTIVE,
                currentVersionNumber = 1,
                currentCanonicalParameterDigest = "DIGEST-V1",
                localParametersConfirmed = true,
                partnerParametersConfirmed = true,
                localConfirmedDigest = "DIGEST-V1",
                partnerConfirmedDigest = "DIGEST-V1"
            )
        )
        assertEquals(SessionPipelineStage.REPORT_AVAILABLE, reportReady.pipelineStage)

        val withdrawnOffline = droppedConn.copy(
            sessionState = reportReady.sessionState.copy(
                status = SessionLifecycleStatus.WITHDRAWN,
                localParametersConfirmed = false,
                partnerParametersConfirmed = false,
                localConfirmedDigest = null,
                partnerConfirmedDigest = null
            )
        )
        assertEquals(SessionPipelineStage.WITHDRAWN, withdrawnOffline.pipelineStage)
        assertTrue(withdrawnOffline.isWorkspaceAccessible)
        assertFalse(withdrawnOffline.canEditOrConfirmSharedParameters)
    }

    @Test
    fun `parameter response options define exact labels descriptions and resolution semantics`() {
        assertEquals(4, ParameterParticipantVote.entries.size)
        assertEquals("Agree", ParameterParticipantVote.AGREE.label)
        assertEquals("I am comfortable with this activity.", ParameterParticipantVote.AGREE.description)
        assertTrue(ParameterParticipantVote.AGREE.isResolved)
        assertFalse(ParameterParticipantVote.AGREE.isUnresolved)

        assertEquals("Do Not Agree", ParameterParticipantVote.DO_NOT_AGREE.label)
        assertEquals("I do not consent to this activity.", ParameterParticipantVote.DO_NOT_AGREE.description)
        assertTrue(ParameterParticipantVote.DO_NOT_AGREE.isResolved)
        assertFalse(ParameterParticipantVote.DO_NOT_AGREE.isUnresolved)

        assertEquals("Discuss First", ParameterParticipantVote.DISCUSS_FIRST.label)
        assertEquals("I need further discussion before deciding.", ParameterParticipantVote.DISCUSS_FIRST.description)
        assertFalse(ParameterParticipantVote.DISCUSS_FIRST.isResolved)
        assertTrue(ParameterParticipantVote.DISCUSS_FIRST.isUnresolved)

        assertEquals("Not Decided", ParameterParticipantVote.NOT_DECIDED.label)
        assertEquals("I have not made a decision.", ParameterParticipantVote.NOT_DECIDED.description)
        assertFalse(ParameterParticipantVote.NOT_DECIDED.isResolved)
        assertTrue(ParameterParticipantVote.NOT_DECIDED.isUnresolved)
    }

    @Test
    fun `parameter agreement status interprets all sixteen response combinations accurately`() {
        val base = ConsentParameter(
            id = "p_test",
            category = ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            title = "Boundary Check",
            description = "Test description",
            updatedAtMillis = 1_700_000_000_000L
        )
        val expectedMatrix = mapOf(
            (ParameterParticipantVote.AGREE to ParameterParticipantVote.AGREE) to com.example.domain.model.AgreementStatus.AGREED,
            (ParameterParticipantVote.AGREE to ParameterParticipantVote.DO_NOT_AGREE) to com.example.domain.model.AgreementStatus.NOT_MUTUALLY_AGREED,
            (ParameterParticipantVote.AGREE to ParameterParticipantVote.DISCUSS_FIRST) to com.example.domain.model.AgreementStatus.UNRESOLVED,
            (ParameterParticipantVote.AGREE to ParameterParticipantVote.NOT_DECIDED) to com.example.domain.model.AgreementStatus.UNRESOLVED,

            (ParameterParticipantVote.DO_NOT_AGREE to ParameterParticipantVote.AGREE) to com.example.domain.model.AgreementStatus.NOT_MUTUALLY_AGREED,
            (ParameterParticipantVote.DO_NOT_AGREE to ParameterParticipantVote.DO_NOT_AGREE) to com.example.domain.model.AgreementStatus.MUTUALLY_DECLINED,
            (ParameterParticipantVote.DO_NOT_AGREE to ParameterParticipantVote.DISCUSS_FIRST) to com.example.domain.model.AgreementStatus.UNRESOLVED,
            (ParameterParticipantVote.DO_NOT_AGREE to ParameterParticipantVote.NOT_DECIDED) to com.example.domain.model.AgreementStatus.UNRESOLVED,

            (ParameterParticipantVote.DISCUSS_FIRST to ParameterParticipantVote.AGREE) to com.example.domain.model.AgreementStatus.UNRESOLVED,
            (ParameterParticipantVote.DISCUSS_FIRST to ParameterParticipantVote.DO_NOT_AGREE) to com.example.domain.model.AgreementStatus.UNRESOLVED,
            (ParameterParticipantVote.DISCUSS_FIRST to ParameterParticipantVote.DISCUSS_FIRST) to com.example.domain.model.AgreementStatus.UNRESOLVED,
            (ParameterParticipantVote.DISCUSS_FIRST to ParameterParticipantVote.NOT_DECIDED) to com.example.domain.model.AgreementStatus.UNRESOLVED,

            (ParameterParticipantVote.NOT_DECIDED to ParameterParticipantVote.AGREE) to com.example.domain.model.AgreementStatus.UNRESOLVED,
            (ParameterParticipantVote.NOT_DECIDED to ParameterParticipantVote.DO_NOT_AGREE) to com.example.domain.model.AgreementStatus.UNRESOLVED,
            (ParameterParticipantVote.NOT_DECIDED to ParameterParticipantVote.DISCUSS_FIRST) to com.example.domain.model.AgreementStatus.UNRESOLVED,
            (ParameterParticipantVote.NOT_DECIDED to ParameterParticipantVote.NOT_DECIDED) to com.example.domain.model.AgreementStatus.UNRESOLVED
        )

        assertEquals(16, expectedMatrix.size)
        for (local in ParameterParticipantVote.entries) {
            for (partner in ParameterParticipantVote.entries) {
                val param = base.copy(localVote = local, partnerVote = partner)
                val expectedStatus = expectedMatrix.getValue(local to partner)
                assertEquals("Failed matrix check for ($local, $partner)", expectedStatus, param.status)
            }
        }
    }

    @Test
    fun `finalisation evaluator enforces strict resolution and digest rules across all combinations`() {
        val conn = PartnerConnectionState(
            phase = ConnectionPhase.AUTHENTICATED,
            connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:FF", "Partner", isBonded = true),
            partnerSummary = PartnerProfileSummary(
                installationId = "P2",
                displayName = "Alex",
                calculatedAge = 24,
                genderLabel = "Male",
                latitude = 12.9,
                longitude = 77.5,
                adultDeclared = true
            ),
            localSasConfirmed = true,
            remoteSasConfirmed = true
        )
        val selfie = JointSelfieState(
            phase = JointSelfiePhase.APPROVED_BY_BOTH,
            sessionId = "SES-1",
            encryptedFilePath = "s.enc",
            imageSha256 = "HASH",
            detectedFaceCount = 2,
            localDecision = ApprovalDecision.APPROVED,
            partnerDecision = ApprovalDecision.APPROVED
        )
        val session = ConsentSessionState(
            status = SessionLifecycleStatus.ACTIVE,
            currentVersionNumber = 1,
            currentCanonicalParameterDigest = "DIGEST-1",
            localParametersConfirmed = true,
            partnerParametersConfirmed = true,
            localConfirmedDigest = "DIGEST-1",
            partnerConfirmedDigest = "DIGEST-1"
        )
        val paramTemplate = ConsentParameter(
            id = "p1",
            category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
            title = "Check-In",
            description = "Desc",
            updatedAtMillis = 100L
        )

        // Empty catalogue blocks finalisation
        val emptyGate = com.example.domain.model.ConsentFinalisationEvaluator.evaluate(
            parameters = emptyList(),
            sessionState = session,
            connectionState = conn,
            selfieState = selfie
        )
        assertFalse(emptyGate.canConfirmLocally)
        assertFalse(emptyGate.isMutuallyFinalised)
        assertTrue(com.example.domain.model.FinalisationBlockReason.EMPTY_CATALOGUE in emptyGate.blockReasons)

        // Every combination where either participant is DISCUSS_FIRST or NOT_DECIDED MUST block finalisation
        for (local in ParameterParticipantVote.entries) {
            for (partner in ParameterParticipantVote.entries) {
                val gate = com.example.domain.model.ConsentFinalisationEvaluator.evaluate(
                    parameters = listOf(paramTemplate.copy(localVote = local, partnerVote = partner)),
                    sessionState = session,
                    connectionState = conn,
                    selfieState = selfie
                )
                val bothResolved = local.isResolved && partner.isResolved
                assertEquals("canConfirmLocally mismatch for ($local, $partner)", bothResolved, gate.canConfirmLocally)
                assertEquals("isMutuallyFinalised mismatch for ($local, $partner)", bothResolved, gate.isMutuallyFinalised)
                if (!bothResolved) {
                    assertEquals(
                        com.example.domain.model.ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE,
                        gate.summaryMessage
                    )
                    assertEquals(1, gate.outstandingActivities.size)
                    assertEquals(!local.isResolved, gate.outstandingActivities.first().needsLocalResponse)
                    assertEquals(!partner.isResolved, gate.outstandingActivities.first().needsPartnerResponse)
                }
            }
        }
    }

    @Test
    fun `final confirmation requires exact matching canonical digest on both devices and blocks withdrawal`() {
        val confirmed = ConsentSessionState(
            status = SessionLifecycleStatus.ACTIVE,
            currentVersionNumber = 2,
            currentCanonicalParameterDigest = "DIGEST-ABC",
            localParametersConfirmed = true,
            partnerParametersConfirmed = true,
            localConfirmedDigest = "DIGEST-ABC",
            partnerConfirmedDigest = "DIGEST-ABC"
        )
        assertTrue(confirmed.bothConfirmedFinalParameters)
        assertFalse(confirmed.copy(partnerConfirmedDigest = "STALE-DIGEST").bothConfirmedFinalParameters)
        assertFalse(confirmed.copy(requiresReconciliation = true).bothConfirmedFinalParameters)
        assertFalse(confirmed.copy(partnerParametersConfirmed = false).bothConfirmedFinalParameters)
        assertFalse(
            confirmed.copy(status = SessionLifecycleStatus.WITHDRAWN).bothConfirmedFinalParameters
        )
    }

    @Test
    fun `record version hash chain verification detects broken previousVersionSha256 links`() {
        val snap = com.example.domain.model.TimeIntegritySnapshot(
            capturedAtWallClockMillis = 1_700_000_000_000L,
            utcIsoTimestamp = "2023-11-14T22:13:20Z",
            timezoneId = "UTC",
            timezoneOffsetLabel = "+00:00",
            monotonicElapsedRealtimeMillis = 5000L,
            uptimeMillis = 4000L,
            bootCount = 1
        )
        val v1 = com.example.domain.model.SessionRecordVersion(
            versionNumber = 1,
            createdAtMillis = 1_700_000_000_000L,
            utcIsoTimestamp = "2023-11-14T22:13:20Z",
            changeSummary = "Initial confirmation",
            isWithdrawalVersion = false,
            previousVersionSha256 = "GENESIS",
            recordSha256 = "HASH_V1",
            confirmedByLocal = true,
            confirmedByPartner = true,
            selfieSha256 = "SELFIE_SHA256",
            parameterSnapshot = emptyList(),
            eventSequenceIds = listOf("evt1"),
            integritySnapshot = snap
        )
        val v2 = v1.copy(
            versionNumber = 2,
            changeSummary = "Consent withdrawn",
            isWithdrawalVersion = true,
            previousVersionSha256 = "HASH_V1",
            recordSha256 = "HASH_V2"
        )

        assertTrue(com.example.domain.model.ConsentValidationService.verifyRecordChain(listOf(v1, v2)))
        assertFalse(com.example.domain.model.ConsentValidationService.verifyRecordChain(listOf(v1, v2.copy(previousVersionSha256 = "BROKEN_LINK"))))
        assertFalse(com.example.domain.model.ConsentValidationService.verifyRecordChain(listOf(v1.copy(previousVersionSha256 = "NOT_GENESIS"), v2)))

        val referencedEvent = com.example.domain.model.TimelineEvent(
            id = "evt1",
            timestampMillis = 1_700_000_000_000L,
            type = com.example.domain.model.TimelineEventType.VERSION,
            title = "Version created",
            detail = "Test event",
            verificationTag = "TEST"
        )
        assertTrue(com.example.domain.model.ConsentValidationService.verifyWorkspaceIntegrity(listOf(v1, v2), listOf(referencedEvent)))
        assertFalse(com.example.domain.model.ConsentValidationService.verifyWorkspaceIntegrity(listOf(v1, v2), emptyList()))
        assertFalse(
            com.example.domain.model.ConsentValidationService.verifyWorkspaceIntegrity(
                listOf(v1, v2),
                listOf(referencedEvent, referencedEvent.copy(title = "Duplicate ID"))
            )
        )
    }
}
