package com.example

import android.graphics.Bitmap
import android.os.Build
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.domain.model.*
import com.example.ui.components.CatalogueEducationSheet
import com.example.ui.screens.*
import com.example.ui.theme.ConsentMateTheme
import com.example.ui.viewmodel.ConsentMateUiState
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.Assume.assumeTrue
import org.junit.runner.RunWith

/**
 * Set 1 documentation captures. Each frame is rendered by a production screen
 * composable under the production ConsentMate theme. Workspace fixtures are
 * isolated UI state only; they do not unlock MainActivity, create a participant
 * session, or represent real consent evidence.
 */
@RunWith(AndroidJUnit4::class)
class ConsentMateSet1PortraitCaptureTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val instrumentation
        get() = InstrumentationRegistry.getInstrumentation()

    private val targetContext
        get() = instrumentation.targetContext

    private lateinit var outputDirectory: File
    private var activeContent by mutableStateOf<@Composable () -> Unit>({})
    private var renderGeneration by mutableIntStateOf(0)
    private val manifestRows = mutableListOf<String>()

    @Test
    fun captureExactlyFortySet1ProductionUiScreens() {
        assumeTrue("Set 1 screenshots require the API 35 Pixel 6 emulator profile", Build.VERSION.SDK_INT == 35)
        outputDirectory = File(targetContext.filesDir, "ConsentMateSet1")
        outputDirectory.deleteRecursively()
        assertTrue(outputDirectory.mkdirs() || outputDirectory.isDirectory)
        composeRule.activity.setContent {
            ConsentMateTheme(
                themeMode = ThemeMode.SYSTEM,
                appTheme = AppThemeId.CONSENTMATE_NAVY,
                textScalePercent = 85,
                appLanguage = AppLanguage.EN_IN
            ) {
                key(renderGeneration) {
                    activeContent()
                }
            }
        }

        val uiState = ConsentMateUiState()
        val settings = PrivacySettings()
        val noOp: () -> Unit = {}

        render("001-welcome", "Welcome / product purpose") {
            WelcomeSplashScreen(false, false, noOp, noOp, noOp, noOp, noOp, noOp, noOp, noOp, noOp)
        }
        render("002-legal-disclaimer", "Onboarding 1 — Legal Disclaimer") {
            LegalDisclaimerScreen(LegalConsentState(), noOp, noOp, noOp) { _, _, _ -> }
        }
        render("003-permissions-readiness", "Onboarding 2 — Permissions & Readiness") {
            PermissionsReadinessScreen(emptyList(), false, noOp, noOp, noOp)
        }
        render("004-profile-setup", "Onboarding 3 — Participant Profile") {
            ProfileSetupScreen(
                profile = ParticipantProfile(),
                onCaptureDeviceLocation = { Result.failure(IllegalStateException("UI capture fixture")) },
                onNavigateBack = noOp,
                onSaveAndContinue = { _, _, _, _, _, _, _, _, _, _, _, _, _ -> }
            )
        }
        render("005-bluetooth-connection", "Onboarding 4 — Bluetooth Connection") {
            BluetoothConnectionScreen(
                connectionState = PartnerConnectionState(),
                onRefreshDevices = noOp,
                onStartScan = noOp,
                onStopScan = noOp,
                onStartHostListening = noOp,
                onConnectPeer = {},
                onConfirmSasMatch = noOp,
                onReconnectLocked = noOp,
                onDisconnect = noOp,
                onNavigateBack = noOp,
                onContinue = noOp
            )
        }
        render("006-joint-selfie", "Onboarding 5 — Joint Selfie / UI state only") {
            JointSelfieScreen(
                selfieState = JointSelfieState(),
                partnerName = "Partner",
                onProcessCapturedSelfie = { _, _ -> },
                onLoadDecryptedBitmap = { null },
                onApproveLocalSelfie = noOp,
                onRejectLocalSelfie = noOp,
                onRetakeSelfie = noOp,
                onCloseSession = noOp,
                onNavigateBack = noOp,
                onUnlockWorkspace = noOp
            )
        }
        render("007-about", "About / App Information") {
            AppInfoScreen(
                PublisherAttestationInfo(
                    "com.consentmate.app", "1.0.0", 1L, "NOT AVAILABLE — UI FIXTURE",
                    "This capture uses isolated UI fixture data; it is not a publisher attestation."
                ),
                noOp, noOp, noOp, noOp
            )
        }
        render("008-accessibility-statement", "Accessibility Statement") {
            AccessibilityStatementScreen(noOp, noOp)
        }
        render("009-privacy-policy", "Privacy Policy") {
            PrivacyPolicyScreen(noOp)
        }
        render("010-accessibility-settings", "Accessibility Settings") {
            AccessibilitySettingsScreen(
                settings, {}, {}, {}, {}, {}, {}, noOp, noOp, noOp
            )
        }
        show {
            ThemeAndLanguageScreen(settings, null, {}, {}, noOp, noOp, {}, noOp)
        }
        // Prove the intended production screen is in the Compose tree before
        // capturing; global idleness alone can leave the previous screen visible.
        composeRule.onNodeWithTag("themes_languages_screen").fetchSemanticsNode()
        renderCurrent("011-themes-languages", "Themes & Languages — ConsentMate Navy / Dark / en-IN")
        render("012-session-dashboard", "Session Dashboard — isolated UI fixture") {
            SessionDashboardScreen(uiState, noOp, noOp, noOp, noOp, noOp, {}, noOp, noOp, noOp, noOp, noOp, noOp, noOp, noOp)
        }

        render("013-activity-timeline", "Activity Timeline — isolated UI fixture") {
            ActivityTimelineScreen(emptyList(), TimeIntegritySnapshot(), ParticipantProfile(), noOp, noOp)
        }
        render("014-version-history", "Version History — isolated UI fixture") {
            VersionHistoryScreen(emptyList(), true, noOp)
        }
        render("015-report-centre", "Report Centre — isolated UI fixture") {
            ReportCentreScreen(uiState, {}, noOp, { null }, {}, noOp)
        }
        render("016-privacy-security", "Privacy & Security Settings — isolated UI fixture") {
            PrivacySecuritySettingsScreen(
                uiState, {}, {}, {}, {}, {}, noOp, noOp, noOp, noOp, noOp,
                noOp, noOp, noOp, noOp, noOp, noOp, noOp
            )
        }

        val parameters = StandardIntimacyCatalogue.createInitialParameters(System.currentTimeMillis())
        ConsentParameterCategory.entries.sortedBy { it.number }.forEach { category ->
            show {
                    ConsentParametersScreen(
                        parameters = parameters,
                        sessionState = ConsentSessionState(),
                        finalisationGate = uiState.finalisationGate,
                        localParticipantLabel = "Participant A",
                        partnerParticipantLabel = "Participant B",
                        isSelfieAccessUnlocked = false,
                        isBluetoothAuthenticated = false,
                        canEditOrConfirmShared = false,
                        onReconnectPartner = noOp,
                        onRequestReconciliation = noOp,
                        onLocalVoteChange = { _, _ -> },
                        onNoteChange = { _, _ -> },
                        onAddCustomParameter = { _, _, _, _ -> },
                        onConfirmFinalParameters = noOp,
                        onWithdrawConsent = {}
                    )
            }
            composeRule.waitForIdle()
            val chipTag = "cat_chip_${category.name.lowercase(Locale.ROOT)}"
            // The category chips live in a LazyRow. Off-screen items do not
            // exist in the semantics tree until their index is brought into view.
            // Index 0 is the "All 12 Categories" chip; category numbers are 1–12.
            composeRule.onNodeWithTag("category_filter_row", useUnmergedTree = true)
                .performScrollToIndex(category.number)
            composeRule.onNodeWithTag(chipTag, useUnmergedTree = true).performClick()
            composeRule.waitForIdle()
            renderCurrent(
                "%03d-category-%02d".format(Locale.ROOT, 16 + category.number, category.number),
                "Catalogue Category ${category.number} — ${category.title}"
            )
        }

        val representativeEntries = StandardIntimacyCatalogue.allEntries
            .groupBy { it.category }
            .toSortedMap(compareBy { it.number })
            .mapValues { (_, entries) -> entries.first() } +
            (ConsentParameterCategory.CUSTOM_AGREEMENTS to CatalogueEntryDefinition(
                id = "set1-category-12-ui-fixture",
                category = ConsentParameterCategory.CUSTOM_AGREEMENTS,
                standardName = "Custom Activities & Agreements",
                simpleDefinition = "Participant-entered expectations are recorded separately from the standard catalogue.",
                anatomicalOrPracticalExplanation = "Each custom entry requires specific wording and independent consideration by both participants.",
                healthAndSafetyInfo = "Use clear, voluntary, and unambiguous language. Either participant may decline or withdraw.",
                protectionConsiderations = "Any applicable safety or protection condition must be separately discussed and mutually acknowledged.",
                furtherInformation = "This is a UI documentation fixture, not a real participant agreement."
            ))
        representativeEntries.toSortedMap(compareBy { it.number }).forEach { (category, entry) ->
            render("%03d-education-category-%02d".format(Locale.ROOT, 28 + category.number, category.number),
                "Catalogue education sheet — Category ${category.number}: ${entry.standardName}") {
                CatalogueEducationSheet(entry, noOp)
            }
        }

        assertEquals("Set 1 must contain exactly 40 captures", 40, manifestRows.size)
        assertEquals("Set 1 must contain 40 unique image hashes", 40, manifestRows.map { it.split(",")[2] }.toSet().size)
        writeManifest()
    }

    private fun show(content: @Composable () -> Unit) {
        composeRule.runOnIdle {
            activeContent = content
            renderGeneration += 1
        }
        composeRule.waitForIdle()
        instrumentation.waitForIdleSync()
        awaitNextDraw()
    }

    /**
     * Compose idleness only guarantees composition/layout work is settled; it
     * does not guarantee SurfaceFlinger has presented the newly composed frame.
     * Wait for a real View draw after invalidating the decor view so UiAutomation
     * cannot capture the previous screen's still-presented buffer.
     */
    private fun awaitNextDraw() {
        val decorView = composeRule.activity.window.decorView
        val drawn = CountDownLatch(1)
        lateinit var drawListener: ViewTreeObserver.OnDrawListener
        instrumentation.runOnMainSync {
            drawListener = ViewTreeObserver.OnDrawListener { drawn.countDown() }
            decorView.viewTreeObserver.addOnDrawListener(drawListener)
            decorView.invalidate()
            decorView.postInvalidateOnAnimation()
        }
        check(drawn.await(5, TimeUnit.SECONDS)) {
            "Timed out waiting for the newly composed screen to draw"
        }
        instrumentation.runOnMainSync {
            val observer = decorView.viewTreeObserver
            if (observer.isAlive) observer.removeOnDrawListener(drawListener)
        }
        composeRule.waitForIdle()
        instrumentation.waitForIdleSync()
    }

    private fun render(id: String, description: String, content: @Composable () -> Unit) {
        show(content)
        when (id) {
            "007-about" -> composeRule.onNodeWithTag("app_info_screen").fetchSemanticsNode()
            "008-accessibility-statement" -> composeRule.onNodeWithTag("accessibility_statement_screen").fetchSemanticsNode()
            "009-privacy-policy" -> composeRule.onNodeWithTag("privacy_policy_screen").fetchSemanticsNode()
            "011-themes-languages" -> composeRule.onNodeWithTag("themes_languages_screen").fetchSemanticsNode()
            "012-session-dashboard" -> composeRule.onNodeWithTag("session_dashboard_screen").fetchSemanticsNode()
        }
        if (id.startsWith("029-education-") || id.startsWith("030-education-") ||
            id.startsWith("031-education-") || id.startsWith("032-education-") ||
            id.startsWith("033-education-") || id.startsWith("034-education-") ||
            id.startsWith("035-education-") || id.startsWith("036-education-") ||
            id.startsWith("037-education-") || id.startsWith("038-education-") ||
            id.startsWith("039-education-") || id.startsWith("040-education-")) {
            composeRule.waitUntil(10_000) {
                runCatching {
                    composeRule.onNodeWithTag("education_sheet_container")
                        .fetchSemanticsNode().boundsInRoot.height > 900f
                }.getOrDefault(false)
            }
            composeRule.onNodeWithTag("education_sheet_container").fetchSemanticsNode()
            // A stable tag avoids text-matcher ambiguity while proving
            // the production sheet's title composable is present.
            composeRule.waitUntil(10_000) {
                runCatching {
                    composeRule.onNodeWithTag("education_sheet_title")
                        .fetchSemanticsNode()
                    true
                }.getOrDefault(false)
            }
            composeRule.onNodeWithTag("education_sheet_title").fetchSemanticsNode()
        }
        renderCurrent(id, description)
    }

    private fun renderCurrent(id: String, description: String) {
        composeRule.waitForIdle()
        val bitmap = instrumentation.uiAutomation.takeScreenshot()
            ?: error("Android UiAutomation did not return a screenshot for $id")
        val file = File(outputDirectory, "$id.png")
        val written = file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        assertTrue("Unable to write screenshot $id", written && file.length() > 0)

        val digest = MessageDigest.getInstance("SHA-256")
            .digest(file.readBytes())
            .joinToString("") { "%02x".format(it) }
        val timestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date())
        val safeDescription = description.replace(",", " ").replace("\n", " ")
        manifestRows += listOf(
            file.name, safeDescription, digest, Build.VERSION.SDK_INT.toString(),
            Build.MODEL.replace(",", " "), "com.consentmate.app", "1.0.0", timestamp,
            "en-IN", "CONSENTMATE_NAVY", "DARK", "85",
            "PRODUCTION_COMPOSABLE_UI_RENDER_NOT_SESSION_EVIDENCE"
        ).joinToString(",")
        writeManifest()
    }

    private fun writeManifest() {
        File(outputDirectory, "capture-manifest.csv").writeText(buildString {
            appendLine("filename,screen,sha256,api_level,device,application_id,version_name,captured_utc,locale,app_theme,appearance,app_text_scale_percent,capture_classification")
            manifestRows.forEach { appendLine(it) }
        })
    }
}
