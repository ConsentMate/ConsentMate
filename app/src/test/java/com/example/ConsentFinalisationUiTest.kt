package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToKey
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConnectionPhase
import com.example.domain.model.ConsentFinalisationEvaluator
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.JointSelfiePhase
import com.example.domain.model.JointSelfieState
import com.example.domain.model.ApprovalDecision
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantGender
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PartnerProfileSummary
import com.example.domain.model.PrivacySettings
import com.example.domain.model.SessionLifecycleStatus
import com.example.ui.screens.ConsentParametersScreen
import com.example.ui.screens.ReportCentreScreen
import com.example.ui.theme.ConsentMateTheme
import com.example.ui.viewmodel.ConsentMateUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp-xxhdpi")
class ConsentFinalisationUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testProfile = ParticipantProfile(
        firstName = "Jordan",
        lastName = "Local",
        alias = "Participant A",
        dateOfBirthMillis = 900_000_000_000L,
        gender = ParticipantGender.FEMALE,
        meetingLatitude = 37.77,
        meetingLongitude = -122.41,
        adultDeclarationConfirmed = true,
        installationId = "CM-LOCAL-A"
    )

    private val testConnection = PartnerConnectionState(
        phase = ConnectionPhase.AUTHENTICATED,
        connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:FF", "Partner Pixel", isBonded = true),
        partnerSummary = PartnerProfileSummary(
            installationId = "CM-PARTNER-B",
            displayName = "Alex Partner",
            calculatedAge = 24,
            genderLabel = "Male",
            latitude = 37.77,
            longitude = -122.41,
            adultDeclared = true
        ),
        localSasConfirmed = true,
        remoteSasConfirmed = true,
        sessionLockedToTwoParticipants = true
    )

    private val testSelfie = JointSelfieState(
        phase = JointSelfiePhase.APPROVED_BY_BOTH,
        sessionId = "SES-1",
        encryptedFilePath = "s.enc",
        imageSha256 = "ABC123",
        detectedFaceCount = 2,
        localDecision = ApprovalDecision.APPROVED,
        partnerDecision = ApprovalDecision.APPROVED
    )

    @Test
    fun parametersScreen_rendersAllFourResponsesAndBlocksUnresolvedFinalisation() {
        val params = listOf(
            ConsentParameter(
                id = "p1",
                category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
                title = "Periodic Check-In",
                description = "Check in regularly.",
                localVote = ParameterParticipantVote.DISCUSS_FIRST,
                partnerVote = ParameterParticipantVote.NOT_DECIDED,
                updatedAtMillis = 1000L
            )
        )
        val session = ConsentSessionState(status = SessionLifecycleStatus.ACTIVE)
        val gate = ConsentFinalisationEvaluator.evaluate(params, session, testConnection, testSelfie)

        var selectedVote: ParameterParticipantVote? = null
        var confirmClicked = false

        composeRule.setContent {
            ConsentMateTheme {
                ConsentParametersScreen(
                    parameters = params,
                    sessionState = session,
                    finalisationGate = gate,
                    localParticipantLabel = "Participant A (You)",
                    partnerParticipantLabel = "Authenticated Partner",
                    isSelfieAccessUnlocked = true,
                    isBluetoothAuthenticated = true,
                    canEditOrConfirmShared = true,
                    onReconnectPartner = {},
                    onRequestReconciliation = {},
                    onLocalVoteChange = { _, vote -> selectedVote = vote },
                    onNoteChange = { _, _ -> },
                    onAddCustomParameter = { _, _, _, _ -> },
                    onConfirmFinalParameters = { confirmClicked = true },
                    onWithdrawConsent = {}
                )
            }
        }

        // Exact mandated gate banner + message + discreet participant labels
        composeRule.onNodeWithTag("params_finalisation_gate_banner").assertIsDisplayed()
        composeRule.onNodeWithText(ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE).assertIsDisplayed()
        composeRule.onNodeWithText(
            "• Periodic Check-In: Needs Participant A (You) (Discuss First), Authenticated Partner (Not Decided)"
        ).assertIsDisplayed()

        // Scroll LazyColumn to item key "p1" so all 4 response options & descriptions are composed
        composeRule.onNodeWithTag("params_lazy_column").performScrollToKey("p1")
        ParameterParticipantVote.entries.forEach { vote ->
            composeRule.onNodeWithTag("param_p1_${vote.name.lowercase()}").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText(vote.description).performScrollTo().assertIsDisplayed()
        }

        composeRule.onNodeWithTag("param_p1_do_not_agree").performScrollTo().performClick()
        assertEquals(ParameterParticipantVote.DO_NOT_AGREE, selectedVote)

        composeRule.onNodeWithTag("params_lazy_column").performScrollToIndex(0)
        composeRule.onNodeWithTag("params_confirm_final_button").performScrollTo().performClick()
        assertTrue(confirmClicked)
    }

    @Test
    fun reportCentreScreen_blocksReportExportWhenUnresolvedEvenIfNavigatedDirectly() {
        val params = listOf(
            ConsentParameter(
                id = "p1",
                category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
                title = "Periodic Check-In",
                description = "Check in regularly.",
                localVote = ParameterParticipantVote.AGREE,
                partnerVote = ParameterParticipantVote.DISCUSS_FIRST,
                updatedAtMillis = 1000L
            )
        )
        val uiState = ConsentMateUiState(
            profile = testProfile,
            connectionState = testConnection,
            selfieState = testSelfie,
            sessionState = ConsentSessionState(status = SessionLifecycleStatus.ACTIVE),
            parameters = params,
            privacySettings = PrivacySettings(discreetModeEnabled = true)
        )

        composeRule.setContent {
            ConsentMateTheme {
                ReportCentreScreen(
                    uiState = uiState,
                    onGenerateReport = {},
                    onGenerateDeviceSigningKey = {},
                    onGetExportedFile = { null },
                    onDeleteReport = {},
                    onOpenVersionHistory = {}
                )
            }
        }

        composeRule.onNodeWithTag("reports_non_irrevocable_notice").assertIsDisplayed()
        composeRule.onNodeWithText(ConsentFinalisationEvaluator.NON_IRREVOCABLE_NOTICE).assertIsDisplayed()
        composeRule.onNodeWithTag("reports_gate_blocked_notice").assertIsDisplayed()
        composeRule.onNodeWithText(ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE).assertIsDisplayed()
        composeRule.onNodeWithTag("reports_generate_button").assertIsNotEnabled()
    }
}
