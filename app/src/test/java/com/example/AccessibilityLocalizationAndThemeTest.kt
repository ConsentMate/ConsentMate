package com.example

import android.app.Application
import android.graphics.Bitmap
import com.example.data.service.LauncherAppearanceManager
import com.example.data.repository.ConsentReportLocalization
import com.example.domain.model.AccessibilityScaleSpec
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeId
import com.example.domain.model.BluetoothPeer
import com.example.domain.model.ConsentParameter
import com.example.domain.model.ConsentParameterCategory
import com.example.domain.model.ConsentReport
import com.example.domain.model.ConsentSessionState
import com.example.domain.model.DeviceKeyMetadata
import com.example.domain.model.DeviceReadinessItem
import com.example.domain.model.DeviceSignatureResult
import com.example.domain.model.JointSelfieState
import com.example.domain.model.LauncherAppearancePreset
import com.example.domain.model.LegalConsentState
import com.example.domain.model.LocalStorageInventory
import com.example.domain.model.LocationCaptureResult
import com.example.domain.model.ParameterParticipantVote
import com.example.domain.model.ParticipantProfile
import com.example.domain.model.PartnerConnectionState
import com.example.domain.model.PartnerProfileSummary
import com.example.domain.model.PrivacySettings
import com.example.domain.model.PublisherAttestationInfo
import com.example.domain.model.ReportFormat
import com.example.domain.model.SessionLifecycleStatus
import com.example.domain.model.SessionRecordVersion
import com.example.domain.model.ThemeMode
import com.example.domain.model.TimeIntegritySnapshot
import com.example.domain.model.TimelineEvent
import com.example.domain.model.TimelineEventType
import com.example.domain.repository.BluetoothTransportService
import com.example.domain.repository.ConsentSessionRepository
import com.example.domain.repository.CryptographicSigningService
import com.example.domain.repository.DeviceLocationService
import com.example.domain.repository.DeviceReadinessRepository
import com.example.domain.repository.IncomingParameterSyncEvent
import com.example.domain.repository.IncomingSelfieDecision
import com.example.domain.repository.IncomingSelfiePayload
import com.example.domain.repository.PartnerConnectionRepository
import com.example.domain.repository.ProfileRepository
import com.example.domain.repository.ReportDocumentExporter
import com.example.domain.repository.SelfieConfirmationRepository
import com.example.domain.repository.SettingsRepository
import com.example.ui.theme.ThemeCatalog
import com.example.ui.util.localizedUiTextForLocale
import com.example.ui.theme.WcagContrastChecker
import com.example.ui.viewmodel.ConsentMateViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

@OptIn(ExperimentalCoroutinesApi::class)
class AccessibilityLocalizationAndThemeTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `dynamic timeline and session feedback are localized in Hindi`() {
        val messages = listOf(
            "Legal & Identity Disclosures Accepted",
            "Encrypted Local Profile Saved",
            "SAS Pairing Code Confirmed Locally",
            "Partner Session Disconnected",
            "Joint Selfie Approval Sent",
            "Joint Selfie Rejected Locally",
            "Device Signing Key Ready in Android Keystore",
            "Simulated GPS Mock Flag",
            "This device rejected the joint selfie and invalidated local approvals; the rejection frame was accepted for transmission over the authenticated Bluetooth link; remote receipt is not independently confirmed.",
            "Both participants independently confirmed version v3. Reports unlocked.",
            "Local confirmation signed (v4). Waiting for partner confirmation.",
            "Generated watermarked synthetic PDF (consent-report.pdf)."
        )
        messages.forEach { english ->
            val hindi = localizedUiTextForLocale(english, "hi-IN")
            assertTrue("Expected Hindi translation for: $english", hindi != english)
            assertTrue("Expected Devanagari output for: $english", hindi.any { it in '\u0900'..'\u097F' })
            assertEquals("Non-Hindi locales must retain source text", english, localizedUiTextForLocale(english, "en-IN"))
        }

        val profileDetail = localizedUiTextForLocale(
            "Saved self-declared 18+ profile & coordinates (acc: 12 m) in Android Keystore storage.",
            "hi-IN"
        )
        assertTrue(profileDetail.contains("12 मीटर"))
    }

    @Test
    fun `Kannada dynamic feedback and report labels use Kannada rather than English or Hindi`() {
        val dynamicMessages = listOf(
            "Developer Mode",
            "No Timeline Events Match Filter",
            "Confirm Mutual Authentication Code",
            "Unable to generate report.",
            "Bluetooth link dropped. Shared edits & confirmations are paused until reconnect."
        )
        dynamicMessages.forEach { source ->
            val localized = localizedUiTextForLocale(source, "kn-IN")
            assertTrue("Expected Kannada for: $source", localized != source)
            assertTrue("Expected Kannada script for: $source", localized.any { it in '\u0C80'..'\u0CFF' })
        }
        assertEquals("ಇಬ್ಬರೂ ನಿರಾಕರಿಸಿದ್ದಾರೆ", ConsentReportLocalization.status(
            com.example.domain.model.AgreementStatus.MUTUALLY_DECLINED, "kn-IN"
        ))
        assertEquals("ಕೈ ಹಿಡಿಯುವುದು", ConsentReportLocalization.activityTitle(
            "aff-holding-hands", "Holding hands", "kn-IN"
        ))
        assertEquals("ಒಪ್ಪುತ್ತೇನೆ", ConsentReportLocalization.vote(ParameterParticipantVote.AGREE, "kn-IN"))
        assertTrue(ConsentReportLocalization.nonIrrevocableNotice("kn-IN").any { it in '\u0C80'..'\u0CFF' })
        val rootDetails = ConsentReportLocalization.systemText(
            "Build tags contain test-keys; Root binary indicator detected (2 path). Recorded for transparency only — device access is NOT restricted.",
            "kn-IN"
        )
        assertTrue(rootDetails.contains("ಬಿಲ್ಡ್ ಟ್ಯಾಗ್‌ಗಳಲ್ಲಿ"))
        assertTrue(rootDetails.contains("ರೂಟ್ ಬೈನರಿ ಸೂಚಕ"))
        assertFalse(rootDetails.contains("Build tags contain test-keys"))
        assertEquals("ಸ್ವಯಂಚಾಲಿತ ನೆಟ್‌ವರ್ಕ್ ಸಮಯ ಸಕ್ರಿಯವಾಗಿದೆ", ConsentReportLocalization.systemText("Automatic network time enabled", "kn-IN"))
    }

    @Test
    fun `Marathi dynamic feedback and report labels use Marathi rather than English or Hindi`() {
        val dynamicMessages = listOf(
            "Developer Mode",
            "No Timeline Events Match Filter",
            "Confirm Mutual Authentication Code",
            "Unable to generate report.",
            "Bluetooth link dropped. Shared edits & confirmations are paused until reconnect.",
            "Legal & Identity Disclosures Accepted",
            "Joint Selfie Approval Sent",
            "Session locked until Bluetooth sync, version reconciliation, and dual-approved selfie are complete.",
            "Partner does not satisfy the 18+ age requirement. Pairing was stopped.",
            "This device rejected and cleared the selfie locally, but the rejection could not be delivered to the partner phone. Reconnect and reconcile before relying on the partner's displayed state.",
            "Bluetooth security handshake timed out. Reconnect to the same trusted partner.",
            "Both participants independently approved the exact same joint selfie.",
            "Passed: Full session unlocked with synthetic participant and confirmed selfie.",
            "12-Category Catalogue Scenario Simulation",
            "Applied",
            "Passed: Underage profile (17 yrs) correctly blocked by eligibility rules.",
            "Test GPS Mock Flag",
            "Passed: Mock location indicator and accuracy telemetry recorded.",
            "Test Bluetooth Drop",
            "Passed: Bluetooth link dropped; shared edits paused safely.",
            "Passed: Selfie rejected; approvals invalidated.",
            "Passed: Diverged version reconciliation and side-by-side conflict prompt surfaced.",
            "Passed: Consent withdrawn immediately offline.",
            "Generate synthetic reports. All developer test reports are automatically watermarked: DEVELOPER TEST — SYNTHETIC DATA — NOT VALID EVIDENCE.",
            "Report Generate",
            "Reset: Cleared synthetic test records without affecting production data.",
            "Local Workspace Initialized",
            "Prepared offline session workspace with monotonic and UTC time tracking.",
            "Reconciliation Lock Persistence Failed",
            "The session is paused in memory, but encrypted storage did not confirm a durable reconciliation lock. Avoid force-closing the app until storage recovery succeeds.",
            "Terminal Session Cannot Be Reactivated",
            "Session Resumed",
            "Session Concluded",
            "Mutual Check-In Recorded",
            "Withdrawal Persistence Could Not Be Confirmed",
            "Partner Withdrawal Notification Not Confirmed",
            "Rejected Stale Bluetooth Session Update",
            "Partner Signature Missing or Untrusted",
            "Partner Signing Key Mismatch",
            "Rejected Partner Confirmation for Stale Version",
            "Partner ECDSA Signature Verification Failed",
            "Duplicate Partner Withdrawal Ignored",
            "Rejected Reconciliation for Different Session",
            "Rejected Incomplete Partner Snapshot",
            "Received selfie dimensions are invalid or exceed the safe on-device processing limit.",
            "Validating partner selfie on this device...",
            "Captured image is empty or exceeds the 8 MiB transfer limit. Please retake the selfie.",
            "Local Response: Holding hands",
            "Local participant selected Agreed (status: Agreed). Prior final confirmations cleared.",
            "Activity Holding hands updated to Agreed (local: Agreed)",
            "Condition Attached: Condom",
            "Partner Updated Response: Holding hands",
            "Partner selected Agreed. Final confirmations reset.",
            "Partner Withdrew Consent",
            "Both devices match on v2 (aabbccddeeff). Shared controls unlocked.",
            "Reconciled version after reconnection (local v2, partner v3) — fresh confirmation required",
            "Partner sent a selfie, but on-device detection found 1 face(s). Exactly two participants must be visible.",
            "Detected 1 face(s). Exactly two participants' faces must be clearly detected before continuing.",
            "1 faces detected. Review this image and confirm independently on both phones.",
            "Ongoing clarity check-in #3 logged with UTC & location snapshot.",
            "Consent Withdrawn Immediately",
            "Consent withdrawn locally: participant asked to stop",
            "Both devices match on v2 (aabbccddeeff). Shared controls unlocked.",
            "Partner confirmation targeted v2; current expected version is v3. Fresh confirmation required.",
            "A Bluetooth-authenticated device failed partner identity continuity checks: partner installation identity mismatch.",
            "Generated hardware-backed EC P-256 key (aabbccddeeff). Detached record signing remains reserved for multi-device PKI verification.",
            "Launcher preset updated to 'Minimal'. Android launchers may take several seconds to refresh.",
            "Developer Mode: Underage profile saved (17 yrs). Eligibility rule correctly restricts session.",
            "Quiet lighting & phone switched off",
            "Workspace Restore Blocked — Integrity Check Failed",
            "Partner Withdrew Consent",
            "Reconciled Withdrawal After Reconnection",
            "Local Session Reset",
            "Stored workspace could not be decoded. No partial stored state was applied; the encrypted source file was left untouched.",
            "Bluetooth discovery failed.",
            "Unable to open Bluetooth listener.",
            "Connection to Alex phone dropped. Reconnect to the same partner or close session.",
            "Condom — 'Use a barrier method'. Requires mutual acknowledgement before finalisation.",
            "Condom (Use a barrier method) — requires local review.",
            "Partner attached condition Condom on Holding hands",
            "Withdrawal state (both participants withdrew) preserved across reconnect.",
            "Generated PDF Report (v2)",
            "report-123 exported to consentmate.pdf (PDF)",
            "Quiet lighting & phone switched off",
            "Local Workspace Initialized",
            "Prepared offline session workspace with monotonic and UTC time tracking.",
            "Reconciliation Lock Persistence Failed",
            "The session is paused in memory, but encrypted storage did not confirm a durable reconciliation lock. Avoid force-closing the app until storage recovery succeeds.",
            "Nearby Bluetooth permissions have not yet been granted by Android.",
            "Permissions granted, but no Bluetooth radio is present on this hardware.",
            "Bluetooth permission granted; adapter is currently turned off.",
            "Bluetooth permissions granted and radio is active.",
            "Location permission is required to capture device-derived latitude and longitude.",
            "Precise location permission granted and Location Services ready.",
            "Camera permission is required for mandatory live joint selfie confirmation.",
            "Camera permission granted and hardware ready.",
            "Android Keystore AES-256-GCM encryption active inside app-private storage.",
            "Notifications permitted for session disconnection or partner action alerts.",
            "Required for direct 1-to-1 local discovery, peer authentication, and encrypted image transfer between two phones.",
            "Required to derive your present meeting latitude and longitude in your participant profile (foreground only).",
            "Required for mandatory live joint selfie capture and on-device face count detection. No background capture.",
            "Photos are encrypted in app-private storage, never saved to public gallery.",
            "First name is mandatory.",
            "Last name is mandatory.",
            "Date of birth is mandatory.",
            "Participant must be at least 18 years old based on declared date of birth.",
            "Gender selection is required.",
            "Device-derived meeting coordinates are required.",
            "Independent 18+ adult declaration must be confirmed.",
            "Enter specific wording (at least 4 alphanumeric characters) for this custom condition.",
            "Location permission is not granted.",
            "Location service is unavailable on this device.",
            "Device Location Services are turned off. Please enable GPS or Location in Android Settings.",
            "Unable to acquire a GPS/network fix right now. Move near a window or check device location settings.",
            "Android Keystore reports this EC P-256 key is protected by secure hardware. This does not independently establish a certified security level.",
            "Android Keystore reports this EC P-256 key is software-backed on this device.",
            "Key is stored in Android Keystore; hardware security level could not be determined on this device."
        )
        dynamicMessages.forEach { source ->
            val localized = localizedUiTextForLocale(source, "mr-IN")
            assertTrue("Expected Marathi for: $source", localized != source)
            assertTrue("Expected Devanagari script for: $source", localized.any { it in '\u0900'..'\u097F' })
        }
        assertEquals("दोघांनीही नकार दिला", ConsentReportLocalization.status(
            com.example.domain.model.AgreementStatus.MUTUALLY_DECLINED, "mr-IN"
        ))
        assertEquals("हातात हात धरणे", ConsentReportLocalization.activityTitle(
            "aff-holding-hands", "Holding hands", "mr-IN"
        ))
        assertEquals("स्नेह आणि प्रेमळ जवळीक", ConsentReportLocalization.category(
            ConsentParameterCategory.AFFECTION_ROMANTIC, "mr-IN"
        ))
        assertEquals("मी सहमत आहे", ConsentReportLocalization.vote(ParameterParticipantVote.AGREE, "mr-IN"))
        assertTrue(ConsentReportLocalization.nonIrrevocableNotice("mr-IN").any { it in '\u0900'..'\u097F' })
        assertEquals("स्वयंचलित नेटवर्क वेळ सुरू आहे", ConsentReportLocalization.systemText("Automatic network time enabled", "mr-IN"))
        assertEquals("प्रलंबित", localizedUiTextForLocale("Pending", "mr-IN"))
        assertEquals("1. सहभागी व्यक्तींची घोषणापत्रे", ConsentReportLocalization.section(
            1, "Participant Declarations", "Participant Declarations", "mr-IN"
        ))
        assertTrue(localizedUiTextForLocale("Local Participant: Alex (Age: 30)", "mr-IN").startsWith("स्थानिक सहभागी:"))

    }

    @Test
    fun `text scaling covers 50 to 200 percent in exact 5 percent steps without double scaling`() {
        val valid = AccessibilityScaleSpec.VALID_PERCENTS
        assertEquals(31, valid.size)
        assertEquals(85, AccessibilityScaleSpec.DEFAULT_PERCENT)
        assertEquals(85, PrivacySettings().textScalePercent)
        assertEquals(50, valid.first())
        assertEquals(200, valid.last())
        valid.zipWithNext().forEach { (prev, next) ->
            assertEquals("Expected exact 5% increment between $prev and $next", 5, next - prev)
        }

        // Sanitization clamps and snaps to nearest 5% step, preserving null for system default
        assertNull(AccessibilityScaleSpec.sanitizePercent(null))
        assertEquals(50, AccessibilityScaleSpec.sanitizePercent(15))
        assertEquals(200, AccessibilityScaleSpec.sanitizePercent(275))
        assertEquals(100, AccessibilityScaleSpec.sanitizePercent(102))
        assertEquals(105, AccessibilityScaleSpec.sanitizePercent(103))

        // Minus/Plus steps obey boundaries
        assertEquals(50, AccessibilityScaleSpec.stepDown(50))
        assertEquals(95, AccessibilityScaleSpec.stepDown(100))
        assertEquals(105, AccessibilityScaleSpec.stepUp(100))
        assertEquals(200, AccessibilityScaleSpec.stepUp(200))

        // Avoid double-scaling Android's system fontScale when app override is active
        assertEquals(1.4f, AccessibilityScaleSpec.resolveEffectiveFontScale(1.4f, null), 0.0001f)
        assertEquals(0.85f, AccessibilityScaleSpec.resolveEffectiveFontScale(1.4f, AccessibilityScaleSpec.DEFAULT_PERCENT), 0.0001f)
        assertEquals(0.5f, AccessibilityScaleSpec.resolveEffectiveFontScale(1.4f, 50), 0.0001f)
        assertEquals(1.5f, AccessibilityScaleSpec.resolveEffectiveFontScale(1.4f, 150), 0.0001f)
        assertEquals(2.0f, AccessibilityScaleSpec.resolveEffectiveFontScale(1.4f, 200), 0.0001f)
    }

    @Test
    fun `all 10 themes across light and dark modes pass WCAG 2_2 AA contrast checks`() {
        assertEquals(10, ThemeCatalog.allThemes.size)
        assertEquals(AppThemeId.entries.toSet(), ThemeCatalog.allThemes.map { it.themeId }.toSet())

        ThemeCatalog.allThemes.forEach { bundle ->
            listOf(
                "Light" to (bundle.lightScheme to bundle.lightExtended),
                "Dark" to (bundle.darkScheme to bundle.darkExtended)
            ).forEach { (modeLabel, pair) ->
                val (scheme, ext) = pair
                val prefix = "${bundle.themeId.displayName} [$modeLabel]"

                fun assertTextContrast(name: String, fg: androidx.compose.ui.graphics.Color, bg: androidx.compose.ui.graphics.Color) {
                    val ratio = WcagContrastChecker.contrastRatio(fg, bg)
                    assertTrue(
                        "$prefix $name contrast ratio $ratio is below WCAG AA 4.5:1",
                        ratio >= 4.5
                    )
                }

                fun assertNonTextContrast(name: String, fg: androidx.compose.ui.graphics.Color, bg: androidx.compose.ui.graphics.Color) {
                    val ratio = WcagContrastChecker.contrastRatio(fg, bg)
                    assertTrue(
                        "$prefix $name UI contrast ratio $ratio is below WCAG AA 3.0:1",
                        ratio >= 3.0
                    )
                }

                assertTextContrast("onBackground/background", scheme.onBackground, scheme.background)
                assertTextContrast("onSurface/surface", scheme.onSurface, scheme.surface)
                assertTextContrast("onSurfaceVariant/surface", scheme.onSurfaceVariant, scheme.surface)
                assertTextContrast("onSurfaceVariant/surfaceVariant", scheme.onSurfaceVariant, scheme.surfaceVariant)
                assertTextContrast("onPrimary/primary", scheme.onPrimary, scheme.primary)
                assertTextContrast("onPrimaryContainer/primaryContainer", scheme.onPrimaryContainer, scheme.primaryContainer)
                assertTextContrast("onSecondary/secondary", scheme.onSecondary, scheme.secondary)
                assertTextContrast("onSecondaryContainer/secondaryContainer", scheme.onSecondaryContainer, scheme.secondaryContainer)
                assertTextContrast("onTertiary/tertiary", scheme.onTertiary, scheme.tertiary)
                assertTextContrast("onTertiaryContainer/tertiaryContainer", scheme.onTertiaryContainer, scheme.tertiaryContainer)
                assertTextContrast("onError/error", scheme.onError, scheme.error)
                assertTextContrast("onErrorContainer/errorContainer", scheme.onErrorContainer, scheme.errorContainer)
                assertTextContrast("onSuccess/success", ext.onSuccess, ext.success)
                assertTextContrast("onWarning/warning", ext.onWarning, ext.warning)
                assertTextContrast("onGoldContainer/goldContainer", ext.onGoldContainer, ext.goldContainer)

                assertNonTextContrast("outline/background", scheme.outline, scheme.background)
                assertNonTextContrast("outline/surface", scheme.outline, scheme.surface)
                assertNonTextContrast("primary/surface", scheme.primary, scheme.surface)
                assertNonTextContrast("primary/background", scheme.primary, scheme.background)
            }
        }

        // High-contrast toggle overrides any active theme with HIGH_CONTRAST
        val forcedHc = ThemeCatalog.getBundle(AppThemeId.WARM_IVORY, highContrastOverride = true)
        assertEquals(AppThemeId.HIGH_CONTRAST, forcedHc.themeId)
    }

    @Test
    fun `accessibility theme and language settings are excluded from partner and session models`() {
        val forbiddenPreferenceProps = setOf(
            "textScalePercent",
            "appTheme",
            "appLanguage",
            "highContrastEnabled",
            "reducedMotionEnabled",
            "alwaysShowStatusLabels",
            "enhancedFocusOutlines",
            "screenCaptureProtectionEnabled",
            "themeMode"
        )

        val sharedOrRecordClasses = listOf(
            ParticipantProfile::class.java,
            PartnerProfileSummary::class.java,
            ConsentSessionState::class.java,
            SessionRecordVersion::class.java,
            ConsentReport::class.java
        )

        sharedOrRecordClasses.forEach { jClass ->
            val propNames = jClass.declaredFields.map { it.name }.toSet()
            val leaked = propNames.intersect(forbiddenPreferenceProps)
            assertTrue(
                "Local-only settings leaked into ${jClass.simpleName}: $leaked",
                leaked.isEmpty()
            )
        }
    }

    @Test
    fun `all 13 Indian locales are supported with exact XML key and placeholder parity`() {
        val expectedLocales = listOf(
            "en-IN" to "values",
            "sa-IN" to "values-sa-rIN",
            "hi-IN" to "values-hi-rIN",
            "mr-IN" to "values-mr-rIN",
            "gu-IN" to "values-gu-rIN",
            "ur-IN" to "values-ur-rIN",
            "pa-IN" to "values-pa-rIN",
            "ta-IN" to "values-ta-rIN",
            "ml-IN" to "values-ml-rIN",
            "kn-IN" to "values-kn-rIN",
            "te-IN" to "values-te-rIN",
            "or-IN" to "values-or-rIN",
            "bn-IN" to "values-bn-rIN"
        )

        assertEquals(13, AppLanguage.entries.size)
        assertEquals(expectedLocales.map { it.first }, AppLanguage.entries.map { it.localeCode })
        assertTrue(AppLanguage.UR_IN.isRtl)
        AppLanguage.entries.filter { it != AppLanguage.UR_IN }.forEach { lang ->
            assertFalse("Only ur-IN should be RTL, found ${lang.localeCode}", lang.isRtl)
        }
        assertFalse(AppLanguage.EN_IN.needsHumanLegalReview)
        AppLanguage.entries.filter { it != AppLanguage.EN_IN }.forEach { lang ->
            assertTrue("Non-English locale ${lang.localeCode} must display legal review notice", lang.needsHumanLegalReview)
        }

        val resDir = resolveResDir()
        assertTrue("Could not locate src/main/res from ${File(".").absolutePath}", resDir.isDirectory)

        val baseMap = parseStringsXml(File(resDir, "values/strings.xml"))
        assertEquals(
            "How ConsentMate stores, processes, and transmits your Data?",
            baseMap["privacy_policy_title"]
        )

        val placeholderRegex = Regex("%\\d+\\$[sd]|%[sd]")
        val basePlaceholders = baseMap.mapValues { (_, v) ->
            placeholderRegex.findAll(v).map { it.value }.toList()
        }

        // These keys were introduced for the hi-IN localization scope. Other Indian
        // locales retain their existing translations and use the English fallback for
        // these new additions; hi-IN must translate every one of them.
        val establishedParameterResourceKeys = setOf(
            "params_title",
            "params_subtitle",
            "params_filter_all",
            "params_locked_selfie",
            "params_confirm_final_btn",
            "params_withdraw_btn",
            "params_withdraw_offline_btn",
            "params_withdraw_dialog_title",
            "params_withdraw_dialog_body",
            "params_withdraw_confirm_btn",
            "params_add_cd"
        )
        val hiInOnlyKeys = baseMap.keys.filter { key ->
            key.startsWith("catalogue_") ||
                key.startsWith("condition_") ||
                key.startsWith("agreement_status_") ||
                key.startsWith("vote_") ||
                key.startsWith("parameter_") ||
                key.startsWith("report_localized_") ||
                key.startsWith("ui_localized_") ||
                (key.startsWith("params_") && key !in establishedParameterResourceKeys)
        }.toSet()

        assertTrue("Expected newly added Hindi localization keys", hiInOnlyKeys.isNotEmpty())

        expectedLocales.forEach { (localeCode, folderName) ->
            val xmlFile = File(resDir, "$folderName/strings.xml")
            assertTrue("Missing $folderName/strings.xml for $localeCode", xmlFile.isFile)
            val localeMap = parseStringsXml(xmlFile)

            val missingKeys = baseMap.keys - localeMap.keys
            val extraKeys = localeMap.keys - baseMap.keys
            assertTrue("$folderName missing keys: $missingKeys", missingKeys.isEmpty())
            assertTrue("$folderName has unexpected keys: $extraKeys", extraKeys.isEmpty())

            localeMap.forEach { (key, value) ->
                val optionalEmptyFallback = localeCode != "hi-IN" && baseMap[key].isNullOrBlank()
                assertTrue(
                    "$folderName/$key must not be blank unless the English fallback is intentionally empty",
                    value.isNotBlank() || optionalEmptyFallback
                )
                val expectedArgs = basePlaceholders[key].orEmpty()
                val actualArgs = placeholderRegex.findAll(value).map { it.value }.toList()
                assertEquals(
                    "Placeholder mismatch in $folderName/$key",
                    expectedArgs,
                    actualArgs
                )
            }

            if (folderName == "values-hi-rIN") {
                val untranslatedHiInKeys = hiInOnlyKeys.filter { key -> baseMap[key] == localeMap[key] }
                assertTrue(
                    "hi-IN has untranslated new localization keys: $untranslatedHiInKeys",
                    untranslatedHiInKeys.isEmpty()
                )
            }

            if (localeCode == "kn-IN") {
                val untranslatedKannadaKeys = baseMap.keys.filter { key ->
                    key != "app_name" && !baseMap[key].isNullOrBlank() && baseMap[key] == localeMap[key]
                }
                assertTrue(
                    "kn-IN has untranslated English resource values: $untranslatedKannadaKeys",
                    untranslatedKannadaKeys.isEmpty()
                )
                val missingKannadaScript = localeMap.filter { (key, value) ->
                    key != "app_name" && value.isNotBlank() && value.none { it in '\u0C80'..'\u0CFF' }
                }.keys
                assertTrue(
                    "kn-IN values missing Kannada script: $missingKannadaScript",
                    missingKannadaScript.isEmpty()
                )
            }

            if (folderName != "values") {
                val localizationBaselineKeys = baseMap.keys - hiInOnlyKeys
                val differentCount = localizationBaselineKeys.count { key -> baseMap[key] != localeMap[key] }
                val ratioLocalized = differentCount.toDouble() / localizationBaselineKeys.size.toDouble()
                assertTrue(
                    "$folderName appears insufficiently localized on its established resource set ($differentCount/${localizationBaselineKeys.size})",
                    ratioLocalized >= 0.85
                )
            }
        }
    }

    @Test
    fun `cold launch splash runs for 5000ms and supports tap-anywhere dismissal`() = runTest {
        var fakeElapsedMs = 1_000L
        val viewModel = ConsentMateViewModel(
            profileRepository = FakeProfileRepo(),
            settingsRepository = FakeSettingsRepo(),
            deviceReadinessRepository = FakeReadinessRepo(),
            deviceLocationService = FakeLocationService(),
            partnerConnectionRepository = FakePartnerConnectionRepo(),
            bluetoothTransportService = FakeBtService(),
            selfieConfirmationRepository = FakeSelfieRepo(),
            consentSessionRepository = FakeSessionRepo(),
            cryptographicSigningService = FakeSigningRepo(),
            reportDocumentExporter = FakeExporter(),
            launcherAppearanceManager = LauncherAppearanceManager(Application()),
            elapsedRealtimeProvider = { fakeElapsedMs }
        )

        assertEquals(5_000L, ConsentMateViewModel.LAUNCH_SPLASH_DURATION_MS)
        assertEquals(5_000L, viewModel.remainingLaunchSplashMs())

        fakeElapsedMs = 3_500L
        assertEquals(2_500L, viewModel.remainingLaunchSplashMs())

        fakeElapsedMs = 6_000L
        assertEquals(0L, viewModel.remainingLaunchSplashMs())

        // Reset clock scenario & verify tap-anywhere early dismissal
        fakeElapsedMs = 1_200L
        val viewModelEarlyDismiss = ConsentMateViewModel(
            profileRepository = FakeProfileRepo(),
            settingsRepository = FakeSettingsRepo(),
            deviceReadinessRepository = FakeReadinessRepo(),
            deviceLocationService = FakeLocationService(),
            partnerConnectionRepository = FakePartnerConnectionRepo(),
            bluetoothTransportService = FakeBtService(),
            selfieConfirmationRepository = FakeSelfieRepo(),
            consentSessionRepository = FakeSessionRepo(),
            cryptographicSigningService = FakeSigningRepo(),
            reportDocumentExporter = FakeExporter(),
            launcherAppearanceManager = LauncherAppearanceManager(Application()),
            elapsedRealtimeProvider = { fakeElapsedMs }
        )
        assertEquals(5_000L, viewModelEarlyDismiss.remainingLaunchSplashMs())
        viewModelEarlyDismiss.dismissLaunchSplash()
        assertEquals(0L, viewModelEarlyDismiss.remainingLaunchSplashMs())
        assertTrue(viewModelEarlyDismiss.uiState.first().launchSplashDismissed)
    }

    @Test
    fun `viewmodel direct calls block unresolved finalisation and report generation with discreet participant labels`() = runTest {
        val profileRepo = FakeProfileRepo().apply {
            profile.value = ParticipantProfile(
                firstName = "Jordan",
                lastName = "SecretName",
                alias = "AliasA",
                dateOfBirthMillis = 900_000_000_000L,
                gender = com.example.domain.model.ParticipantGender.FEMALE,
                meetingLatitude = 12.97,
                meetingLongitude = 77.59,
                adultDeclarationConfirmed = true
            )
            legalConsent.value = LegalConsentState(
                acknowledgedRecordTool = true,
                acknowledgedRevocableConsent = true,
                acknowledgedUnverifiedIdentity = true,
                acceptedAtMillis = 123L
            )
        }
        val settingsRepo = FakeSettingsRepo().apply {
            settings.value = PrivacySettings(discreetModeEnabled = true)
        }
        val readinessRepo = object : DeviceReadinessRepository {
            override fun evaluateReadiness(): List<DeviceReadinessItem> = emptyList()
            override fun areEssentialPermissionsGranted() = true
        }
        val connRepo = FakePartnerConnectionRepo().apply {
            connectionState.value = PartnerConnectionState(
                phase = com.example.domain.model.ConnectionPhase.AUTHENTICATED,
                connectedPeer = BluetoothPeer("AA:BB:CC:DD:EE:FF", "Partner", isBonded = true),
                partnerSummary = PartnerProfileSummary(
                    installationId = "P2",
                    displayName = "SensitivePartnerName",
                    calculatedAge = 24,
                    genderLabel = "Male",
                    latitude = 12.97,
                    longitude = 77.59,
                    adultDeclared = true
                ),
                localSasConfirmed = true,
                remoteSasConfirmed = true,
                sessionLockedToTwoParticipants = true
            )
        }
        val selfieRepo = FakeSelfieRepo().apply {
            selfieState.value = JointSelfieState(
                phase = com.example.domain.model.JointSelfiePhase.APPROVED_BY_BOTH,
                sessionId = "SES-1",
                encryptedFilePath = "s.enc",
                imageSha256 = "HASH",
                detectedFaceCount = 2,
                localDecision = com.example.domain.model.ApprovalDecision.APPROVED,
                partnerDecision = com.example.domain.model.ApprovalDecision.APPROVED
            )
        }
        val sessionRepo = FakeSessionRepo().apply {
            parameters.value = listOf(
                ConsentParameter(
                    id = "p1",
                    category = ConsentParameterCategory.AFTERCARE_PREFERENCES,
                    title = "Periodic Check-In",
                    description = "Check in",
                    localVote = ParameterParticipantVote.DISCUSS_FIRST,
                    partnerVote = ParameterParticipantVote.NOT_DECIDED,
                    updatedAtMillis = 100L
                )
            )
            sessionState.value = ConsentSessionState(status = SessionLifecycleStatus.ACTIVE)
        }

        val viewModel = ConsentMateViewModel(
            profileRepository = profileRepo,
            settingsRepository = settingsRepo,
            deviceReadinessRepository = readinessRepo,
            deviceLocationService = FakeLocationService(),
            partnerConnectionRepository = connRepo,
            bluetoothTransportService = FakeBtService(),
            selfieConfirmationRepository = selfieRepo,
            consentSessionRepository = sessionRepo,
            cryptographicSigningService = FakeSigningRepo(),
            reportDocumentExporter = FakeExporter(),
            launcherAppearanceManager = LauncherAppearanceManager(Application()),
            elapsedRealtimeProvider = { 0L }
        )

        val stateBefore = viewModel.uiState.first { it.parameters.isNotEmpty() }
        assertFalse(stateBefore.finalisationGate.canConfirmLocally)
        assertFalse(stateBefore.finalisationGate.isMutuallyFinalised)

        viewModel.confirmFinalParametersLocally()
        val afterConfirmAttempt = viewModel.uiState.first { it.latestFeedbackMessage != null }
        val msg = afterConfirmAttempt.latestFeedbackMessage.orEmpty()
        assertTrue(msg.contains(com.example.domain.model.ConsentFinalisationEvaluator.UNRESOLVED_GATE_MESSAGE))
        assertTrue(msg.contains("Periodic Check-In"))
        assertTrue(msg.contains("AliasA"))
        assertTrue(msg.contains("Authenticated Partner"))
        assertFalse(msg.contains("SensitivePartnerName"))
        assertFalse(msg.contains("SecretName"))

        viewModel.clearFeedbackMessage()
        viewModel.generateReport(ReportFormat.PDF)
        val afterReportAttempt = viewModel.uiState.first { it.latestFeedbackMessage != null }
        assertTrue(afterReportAttempt.reports.isEmpty())
    }

    private fun resolveResDir(): File {
        val candidates = listOf(
            File("src/main/res"),
            File("app/src/main/res")
        )
        return candidates.firstOrNull { it.isDirectory } ?: candidates.first()
    }

    private fun parseStringsXml(file: File): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = doc.getElementsByTagName("string")
        val map = linkedMapOf<String, String>()
        for (i in 0 until nodes.length) {
            val item = nodes.item(i)
            val nameAttr = item.attributes.getNamedItem("name")?.nodeValue ?: continue
            map[nameAttr] = item.textContent ?: ""
        }
        return map
    }

    private class FakeProfileRepo : ProfileRepository {
        override val profile = MutableStateFlow(ParticipantProfile())
        override val legalConsent = MutableStateFlow(LegalConsentState())
        override suspend fun saveProfile(profile: ParticipantProfile) { this.profile.value = profile }
        override suspend fun saveLegalConsent(
            acknowledgedRecordTool: Boolean,
            acknowledgedRevocableConsent: Boolean,
            acknowledgedUnverifiedIdentity: Boolean
        ) {}
        override suspend fun clearProfileAndLegal() {}
    }

    private class FakeSettingsRepo : SettingsRepository {
        override val settings = MutableStateFlow(PrivacySettings())
        override suspend fun setThemeMode(mode: ThemeMode) {}
        override suspend fun setAppTheme(theme: AppThemeId) {}
        override suspend fun setAppLanguage(language: AppLanguage) {}
        override suspend fun setTextScalePercent(percent: Int?) {}
        override suspend fun setHighContrastEnabled(enabled: Boolean) {}
        override suspend fun setReducedMotionEnabled(enabled: Boolean) {}
        override suspend fun setAlwaysShowStatusLabels(enabled: Boolean) {}
        override suspend fun setEnhancedFocusOutlines(enabled: Boolean) {}
        override suspend fun setScreenCaptureProtectionEnabled(enabled: Boolean) {}
        override suspend fun resetAccessibilityPreferences() {}
        override suspend fun setDiscreetMode(enabled: Boolean) {}
        override suspend fun setRequireLockOnResume(enabled: Boolean) {}
        override suspend fun setLocalRetentionDays(days: Int) {}
        override suspend fun setLauncherPreset(preset: LauncherAppearancePreset) {}
        override suspend fun resetDefaults() {}
    }

    private class FakeReadinessRepo : DeviceReadinessRepository {
        override fun evaluateReadiness(): List<DeviceReadinessItem> = emptyList()
        override fun areEssentialPermissionsGranted(): Boolean = false
    }

    private class FakeLocationService : DeviceLocationService {
        override suspend fun fetchCurrentLocation(): Result<LocationCaptureResult> =
            Result.failure(IllegalStateException("Unused"))
    }

    private class FakePartnerConnectionRepo : PartnerConnectionRepository {
        override val connectionState = MutableStateFlow(PartnerConnectionState())
        override fun refreshDevices() {}
        override fun startDiscovery() {}
        override fun stopDiscovery() {}
        override fun startHostListening(localProfile: ParticipantProfile) {}
        override fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile) {}
        override fun confirmSasMatch() {}
        override fun reconnectLockedPartner(localProfile: ParticipantProfile) {}
        override fun disconnectSession() {}
        override fun simulateDeveloperAuthenticatedSession() {}
        override fun simulateDeveloperBluetoothDrop() {}
    }

    private class FakeBtService : BluetoothTransportService {
        override val connectionState = MutableStateFlow(PartnerConnectionState())
        override val incomingSelfieFrame = MutableStateFlow<IncomingSelfiePayload?>(null)
        override val incomingSelfieDecision = MutableStateFlow<IncomingSelfieDecision?>(null)
        override val incomingSelfieReset = MutableStateFlow<String?>(null)
        override val incomingParameterSyncEvents = MutableStateFlow<IncomingParameterSyncEvent?>(null)
        override val thirdPartyRejectionEvents = MutableStateFlow<String?>(null)
        override fun refreshAdapterAndBondedDevices() {}
        override fun startDiscovery() {}
        override fun stopDiscovery() {}
        override fun startListeningAsHost(localProfile: ParticipantProfile) {}
        override fun connectToPeer(peer: BluetoothPeer, localProfile: ParticipantProfile) {}
        override fun confirmSasMatch() {}
        override fun sendSelfieImage(sessionId: String, jpegBytes: ByteArray, sha256: String, faceCount: Int) = false
        override fun sendSelfieDecision(sessionId: String, imageSha256: String, approved: Boolean) = false
        override fun sendSelfieReset(sessionId: String) = false
        override fun sendParameterVote(parameterId: String, vote: ParameterParticipantVote, note: String) = false
        override fun sendCustomParameterAdded(parameter: ConsentParameter) = false
        override fun sendParameterFinalConfirmation(
            confirmed: Boolean,
            versionNumber: Int,
            canonicalDigest: String,
            signatureBase64: String?,
            signerPublicKeyBase64: String?,
            signerKeySha256: String?
        ) = false
        override fun sendConsentWithdrawal(reason: String) = false
        override fun sendVersionSyncSnapshot(
            sessionId: String,
            versionNumber: Int,
            status: SessionLifecycleStatus,
            withdrawalReason: String?,
            canonicalDigest: String,
            parameters: List<ConsentParameter>
        ) = false
        override fun reconnectLockedPartner(localProfile: ParticipantProfile) {}
        override fun closePartnerSession() {}
        override fun simulateDeveloperAuthenticatedSession() {}
        override fun simulateDeveloperBluetoothDrop() {}
    }

    private class FakeSelfieRepo : SelfieConfirmationRepository {
        override val selfieState = MutableStateFlow(JointSelfieState())
        override suspend fun processCapturedSelfie(sessionId: String, bitmap: Bitmap, jpegBytes: ByteArray) {}
        override suspend fun loadDecryptedSelfieBitmap(): Bitmap? = null
        override fun approveLocalSelfie() {}
        override fun rejectLocalSelfie() {}
        override fun resetForNewCapture(sessionId: String) {}
        override fun clearSessionSelfie() {}
        override fun simulateDeveloperApprovedSelfie() {}
        override fun simulateDeveloperRejectedSelfie() {}
    }

    private class FakeSessionRepo : ConsentSessionRepository {
        override val sessionState = MutableStateFlow(ConsentSessionState())
        override val parameters = MutableStateFlow<List<ConsentParameter>>(emptyList())
        override val timelineEvents = MutableStateFlow<List<TimelineEvent>>(emptyList())
        override val recordVersions = MutableStateFlow<List<SessionRecordVersion>>(emptyList())
        override val reports = MutableStateFlow<List<ConsentReport>>(emptyList())
        override val latestIntegritySnapshot = MutableStateFlow(TimeIntegritySnapshot())
        override fun linkPartnerName(name: String) {}
        override fun syncParticipantContext(profile: ParticipantProfile, connectionState: PartnerConnectionState) {}
        override fun onConnectionLostDuringSession(profile: ParticipantProfile, connectionState: PartnerConnectionState) {}
        override fun onConnectionReauthenticatedNeedReconcile(profile: ParticipantProfile, connectionState: PartnerConnectionState) {}
        override fun requestManualVersionReconciliation(profile: ParticipantProfile, connectionState: PartnerConnectionState) {}
        override fun startOrResumeSession(profile: ParticipantProfile, connectionState: PartnerConnectionState) {}
        override fun pauseSession(reason: String, profile: ParticipantProfile, connectionState: PartnerConnectionState) {}
        override fun endSession(profile: ParticipantProfile, connectionState: PartnerConnectionState) {}
        override fun recordMutualCheckIn(profile: ParticipantProfile, connectionState: PartnerConnectionState) {}
        override fun setLocalParameterVote(parameterId: String, vote: ParameterParticipantVote, profile: ParticipantProfile, connectionState: PartnerConnectionState, selfieState: JointSelfieState) {}
        override fun updateParameterNote(parameterId: String, note: String, profile: ParticipantProfile, connectionState: PartnerConnectionState, selfieState: JointSelfieState) {}
        override fun addCustomParameter(category: ConsentParameterCategory, title: String, description: String, profile: ParticipantProfile, connectionState: PartnerConnectionState, selfieState: JointSelfieState) {}
        override fun confirmFinalParametersLocally(profile: ParticipantProfile, connectionState: PartnerConnectionState, selfieState: JointSelfieState): Result<SessionRecordVersion> = Result.failure(IllegalStateException("Unused"))
        override fun withdrawConsentLocally(reason: String, profile: ParticipantProfile, connectionState: PartnerConnectionState, selfieState: JointSelfieState) {}
        override fun refreshIntegritySnapshot(profile: ParticipantProfile, connectionState: PartnerConnectionState) {}
        override fun recordTimelineEvent(type: TimelineEventType, title: String, detail: String, isSimulated: Boolean, hasDiscrepancy: Boolean, verificationTag: String, profile: ParticipantProfile, connectionState: PartnerConnectionState) {}
        override fun generateReport(format: ReportFormat, profile: ParticipantProfile, connectionState: PartnerConnectionState, selfieState: JointSelfieState, deviceKeyMetadata: DeviceKeyMetadata, publisherInfo: PublisherAttestationInfo, isSimulated: Boolean, languageCode: String): Result<ConsentReport> = Result.failure(IllegalStateException("Unused"))
        override fun deleteReport(reportId: String) {}
        override fun resetSessionData() {}
        override fun inspectLocalStorage() = LocalStorageInventory()
    }

    private class FakeSigningRepo : CryptographicSigningService {
        override fun inspectDeviceSigningKey() = DeviceKeyMetadata()
        override fun generateDeviceSigningKeyIfNeeded() = DeviceKeyMetadata()
        override fun signConfirmationPayload(payload: ByteArray): DeviceSignatureResult? = null
        override fun verifyConfirmationSignature(payload: ByteArray, signatureBase64: String, publicKeyBase64: String) = false
        override fun getPublisherAttestationInfo() = PublisherAttestationInfo("com.consentmate.app", "1.0.0", 1L, "TEST")
        override fun verifyRecordChain(versions: List<SessionRecordVersion>) = true
    }

    private class FakeExporter : ReportDocumentExporter {
        override fun exportReport(format: ReportFormat, report: ConsentReport, version: SessionRecordVersion, profile: ParticipantProfile, connectionState: PartnerConnectionState, selfieState: JointSelfieState, deviceKeyMetadata: DeviceKeyMetadata, publisherInfo: PublisherAttestationInfo, languageCode: String): Result<File> = Result.failure(IllegalStateException("Unused"))
        override fun getExportedFile(fileName: String): File? = null
        override fun deleteExportedFile(fileName: String) {}
        override fun wipeAllExportedFiles() {}
        override fun inspectExportStorage() = 0 to 0L
    }
}
