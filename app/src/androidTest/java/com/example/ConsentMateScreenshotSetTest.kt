package com.example

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.domain.model.AppLanguage
import com.example.domain.model.ConsentParameterCategory
import com.example.ui.util.LocaleFormatters
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Captures three separately configured, genuine ConsentMate UI galleries.
 *
 * All participant/session data used to reach protected destinations is synthetic,
 * isolated debug-sandbox state. These screenshots are product-UI documentation only:
 * they are not evidence of real participants, real Bluetooth pairing, or actual consent.
 * Developer Mode and diagnostic screens are used only as a navigation fixture and are
 * never captured or included in the output gallery.
 */
@RunWith(AndroidJUnit4::class)
class ConsentMateScreenshotSetTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private lateinit var evidenceDirectory: File
    private val manifestRows = mutableListOf<String>()
    private lateinit var setId: String
    private lateinit var localeCode: String
    private lateinit var themeId: String
    private lateinit var brightnessMode: String

    @Test
    fun captureConfiguredFortyScreenshotSet() {
        val args = InstrumentationRegistry.getArguments()
        setId = args.getString("set_id") ?: error("Missing set_id instrumentation argument")
        localeCode = args.getString("locale") ?: error("Missing locale instrumentation argument")
        themeId = args.getString("theme") ?: error("Missing theme instrumentation argument")
        brightnessMode = args.getString("mode") ?: error("Missing mode instrumentation argument")
        require(setId.matches(Regex("[A-Za-z0-9-]+")))
        require(localeCode in setOf("en-IN", "ta-IN", "hi-IN"))
        require(themeId in setOf("consentmate_navy", "emerald_secure", "warm_ivory"))
        require(brightnessMode in setOf("dark", "light"))

        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        evidenceDirectory = File(targetContext.filesDir, "ConsentMateEvidence/$setId")
        evidenceDirectory.deleteRecursively()
        assertTrue(
            "Unable to create app-private screenshot directory",
            evidenceDirectory.mkdirs() || evidenceDirectory.isDirectory
        )

        // Dismiss the real launch overlay if this fresh installation presents it.
        if (composeRule.onAllNodesWithTag("brand_launch_splash", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        ) {
            composeRule.onNodeWithTag("brand_launch_splash", useUnmergedTree = true).performClick()
        }
        awaitTag("welcome_splash_screen")
        awaitTag("welcome_get_started_button")
        configureRequestedAppearance()

        // Informational screens are captured before onboarding changes the app state.
        composeRule.onNodeWithTag("welcome_app_info_button").performScrollTo().performClick()
        awaitTag("app_info_scroll_content")
        captureScrollablePages("app_info_scroll_content", "about", 6)

        goBack()
        awaitTag("welcome_get_started_button")
        composeRule.onNodeWithTag("wcag_target_badge").performScrollTo().performClick()
        awaitTag("accessibility_statement_scroll_content")
        captureScrollablePages("accessibility_statement_scroll_content", "accessibility-statement", 4)

        goBack()
        awaitTag("welcome_get_started_button")
        composeRule.onNodeWithTag("welcome_privacy_policy_button").performScrollTo().performClick()
        awaitTag("privacy_policy_scroll_content")
        captureScrollablePages("privacy_policy_scroll_content", "privacy-policy", 8)

        goBack()
        awaitTag("welcome_splash_screen")
        awaitTag("welcome_get_started_button")

        // The five actual onboarding gates, in the app's implemented order.
        // Scroll the action into view, then wait for the actual destination root.
        composeRule.onNodeWithTag("welcome_get_started_button")
            .performScrollTo()
            .performClick()
        awaitTag("legal_disclaimer_screen")
        awaitTag("legal_continue_button")
        composeRule.onNodeWithTag("legal_disclaimer_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("legal_continue_button").assertIsDisplayed()
        captureCurrent("onboarding-01-legal-disclaimer")

        composeRule.onNodeWithTag("legal_ack_record_checkbox").performScrollTo().performClick()
        composeRule.onNodeWithTag("legal_ack_unverified_checkbox").performScrollTo().performClick()
        composeRule.onNodeWithTag("legal_ack_revocable_checkbox").performScrollTo().performClick()
        composeRule.onNodeWithTag("legal_continue_button").performClick()

        awaitTag("permissions_readiness_screen")
        awaitTag("readiness_continue_button")
        composeRule.onNodeWithTag("readiness_refresh_button").performClick()
        composeRule.onNodeWithTag("readiness_continue_button").assertIsEnabled()
        captureCurrent("onboarding-02-permissions-readiness")
        composeRule.onNodeWithTag("readiness_continue_button").performClick()
        awaitTag("profile_setup_screen")
        awaitTag("profile_continue_button")
        captureCurrent("onboarding-03-participant-profile")
        composeRule.onNodeWithTag("profile_first_name_input").performScrollTo().performTextInput("Alex")
        composeRule.onNodeWithTag("profile_last_name_input").performScrollTo().performTextInput("Example")
        dismissKeyboard()
        composeRule.onNodeWithTag("profile_dob_picker_button").performScrollTo().performClick()
        awaitTag("profile_dob_confirm_button")
        composeRule.onNodeWithTag("profile_dob_confirm_button").performClick()
        composeRule.onNodeWithTag("profile_gender_male").performScrollTo().performClick()
        composeRule.onNodeWithTag("profile_capture_location_button").performScrollTo().performClick()
        awaitTag("profile_location_captured")
        dismissKeyboard()
        composeRule.onNodeWithTag("profile_adult_declaration_toggle").performScrollTo().performClick()
        composeRule.onNodeWithTag("profile_continue_button").performClick()
        awaitTag("bluetooth_connection_screen")
        awaitTag("bt_continue_button")
        captureCurrent("onboarding-04-bluetooth-pairing")

        // Return to welcome, then use the existing isolated debug fixture to reach
        // the final selfie UI. No developer/diagnostic frame is captured.
        repeat(4) { goBack() }
        awaitTag("welcome_get_started_button")
        composeRule.onNodeWithTag("welcome_developer_mode_button").performScrollTo().performClick()
        awaitTag("dev_mode_code_input")
        composeRule.onNodeWithTag("dev_mode_code_input").performTextInput("12345678")
        composeRule.onNodeWithTag("dev_mode_submit_button").performClick()
        awaitTag("dev_sim_full_unlock")
        composeRule.onNodeWithTag("dev_sim_full_unlock").performClick()
        // Wait for the asynchronous synthetic profile, peer and selfie setup to
        // finish before opening the real selfie screen.
        awaitTag("dev_full_unlock_ready")
        // The app presents this feedback through SnackbarHostState. Advance the
        // Compose test clock (not wall-clock sleep) so the snackbar timeout completes
        // before any gallery images are captured.
        composeRule.mainClock.advanceTimeBy(6_000)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(
                "Developer Mode: Full 1-to-1 session unlocked successfully in isolated sandbox.",
                useUnmergedTree = true
            ).fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("dev_open_joint_selfie").performScrollTo().performClick()
        awaitTag("joint_selfie_screen")
        awaitAnyTag("selfie_continue_button", "selfie_capture_button", "selfie_approve_button")
        composeRule.onNodeWithTag("joint_selfie_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("selfie_continue_button").assertIsDisplayed()
        captureCurrent("onboarding-05-joint-selfie")
        composeRule.onNodeWithTag("selfie_continue_button").performClick()
        awaitTag("session_dashboard_screen")
        awaitTag("nav_tab_dashboard")

        // The session dashboard is already the workspace root. Navigate directly
        // through its visible tab bar; backing out would leave the Compose activity.
        awaitTag("nav_tab_dashboard")
        composeRule.onNodeWithTag("nav_tab_parameters").performClick()
        awaitTag("params_lazy_column")
        awaitTag("category_filter_row")
        dismissKeyboard()

        val categoryRow = composeRule.onNodeWithTag("category_filter_row", useUnmergedTree = true)
        val categoryTopHashes = linkedMapOf<ConsentParameterCategory, String>()
        ConsentParameterCategory.entries.forEach { category ->
            val categoryTag = "cat_chip_${category.name.lowercase()}"
            categoryRow.performScrollToNode(hasTestTag(categoryTag))
            composeRule.onNodeWithTag(categoryTag, useUnmergedTree = true).performClick()
            awaitTag("params_lazy_column")
            dismissKeyboard()
            // Each category's own explanatory subtitle must be visible in its overview capture.
            val catalogueList = composeRule.onNodeWithTag("params_lazy_column")
            catalogueList.performScrollToIndex(0)
            composeRule.onNodeWithText(category.subtitle, useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
            val hash = captureCurrent("category-${category.number.toString().padStart(2, '0')}-${category.name.lowercase()}")
            categoryTopHashes[category] = hash
        }

        // Fill the remaining slots with additional, distinct catalogue scroll states.
        // The larger categories are traversed first; each category's top frame is already
        // present, and only new viewport hashes are admitted to the final gallery.
        val extraTraversalOrder = listOf(
            ConsentParameterCategory.AFFECTION_ROMANTIC,
            ConsentParameterCategory.NON_GENITAL_TOUCH,
            ConsentParameterCategory.PROTECTION_CONTRACEPTION,
            ConsentParameterCategory.INTIMATE_MEDIA,
            ConsentParameterCategory.BOUNDARIES_RESTRICTIONS,
            ConsentParameterCategory.AFTERCARE_PREFERENCES,
            ConsentParameterCategory.SUBSTANCE_CAPACITY,
            ConsentParameterCategory.GENITAL_MANUAL,
            ConsentParameterCategory.ANAL_SEXUAL,
            ConsentParameterCategory.ORAL_SEXUAL,
            ConsentParameterCategory.VAGINAL_SEXUAL
        )
        for (category in extraTraversalOrder) {
            if (manifestRows.size >= 40) break
            val categoryTag = "cat_chip_${category.name.lowercase()}"
            categoryRow.performScrollToNode(hasTestTag(categoryTag))
            composeRule.onNodeWithTag(categoryTag, useUnmergedTree = true).performClick()
            val list = composeRule.onNodeWithTag("params_lazy_column", useUnmergedTree = true)
            dismissKeyboard()

            // Return the list to its top before collecting additional viewports.
            repeat(8) {
                list.performTouchInput { swipeDown() }
                composeRule.waitForIdle()
            }
            var previousHash = categoryTopHashes.getValue(category)
            while (manifestRows.size < 40) {
                list.performTouchInput { swipeUp() }
                composeRule.waitForIdle()
                val bitmap = takeScreenshot()
                val hash = sha256(bitmap)
                if (hash == previousHash) {
                    bitmap.recycle()
                    break
                }
                saveBitmap(bitmap, "category-${category.number.toString().padStart(2, '0')}-continued")
                previousHash = hash
            }
        }

        assertEquals("Each locale/theme set must contain exactly 40 screenshots", 40, manifestRows.size)
        val uniqueHashes = manifestRows.map { it.split(",")[7] }.distinct().size
        assertEquals("All 40 screenshots must be visually distinct by SHA-256", 40, uniqueHashes)
        assertEquals("Every category must be represented", 12, categoryTopHashes.size)
        writeManifest()
    }

    private fun configureRequestedAppearance() {
        composeRule.onNodeWithTag("welcome_theme_lang_button").performScrollTo().performClick()
        awaitTag("language_dropdown_field")
        composeRule.onNodeWithTag("language_dropdown_field").performClick()
        val languageTag = "language_option_$localeCode"
        awaitTag(languageTag)
        composeRule.onNodeWithTag(languageTag).performClick()

        composeRule.onNodeWithTag("theme_mode_$brightnessMode").performClick()
        val themeTag = "theme_card_$themeId"
        val themeCard = composeRule.onNodeWithTag(themeTag, useUnmergedTree = true)
        themeCard.performScrollTo().performClick()
        composeRule.waitForIdle()

        // ThemeAndLanguageScreen exposes the real applied/preview state through
        // the card's StateDescription semantics ("Applied" or "Previewing").
        // Read that contract directly; do not infer selection from localized card text.
        val selectedState = themeCard.fetchSemanticsNode().config[
            SemanticsProperties.StateDescription
        ]
        when (selectedState) {
            "Applied" -> Unit // Requested theme was already active; no Apply action is needed.
            "Previewing" -> {
                awaitTag("theme_apply_button")
                composeRule.onNodeWithTag("theme_apply_button").performClick()
                composeRule.waitForIdle()
            }
            else -> error(
                "Theme $themeId did not reach an applied or previewing state; " +
                    "Compose reported StateDescription='$selectedState'"
            )
        }

        val finalThemeState = themeCard.fetchSemanticsNode().config[
            SemanticsProperties.StateDescription
        ]
        assertEquals("Requested theme must be applied before capture", "Applied", finalThemeState)

        goBack()
        awaitTag("welcome_get_started_button")
        composeRule.onNodeWithTag("welcome_a11y_settings_button").performScrollTo().performClick()
        awaitTag("a11y_scale_decrease_button")
        repeat(3) {
            composeRule.onNodeWithTag("a11y_scale_decrease_button").performClick()
        }
        // The visible label is exposed through Compose Custom semantics rather
        // than Text semantics, so assert the slider's explicit StateDescription.
        val expectedScale = LocaleFormatters.formatPercent(85, AppLanguage.fromCode(localeCode))
        val actualScale = composeRule.onNodeWithTag("a11y_text_scale_slider")
            .fetchSemanticsNode().config[SemanticsProperties.StateDescription]
        assertEquals("Requested text scale must be applied", expectedScale, actualScale)
        goBack()
        awaitTag("welcome_get_started_button")
    }

    private fun captureScrollablePages(scrollTag: String, prefix: String, maxPages: Int) {
        val scrollNode = composeRule.onNodeWithTag(scrollTag, useUnmergedTree = true)
        var previousHash = captureCurrent("${prefix}-p01")
        var page = 1
        while (page < maxPages) {
            scrollNode.performTouchInput { swipeUp() }
            composeRule.waitForIdle()
            val bitmap = takeScreenshot()
            val hash = sha256(bitmap)
            if (hash == previousHash) {
                bitmap.recycle()
                return
            }
            page++
            saveBitmap(bitmap, "${prefix}-p${page.toString().padStart(2, '0')}")
            previousHash = hash
        }

        // Prove that the final saved page reached the end; otherwise the content would
        // be incomplete and the run must fail instead of silently truncating a policy.
        scrollNode.performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        val endHash = screenshotHashAndRecycle()
        assertEquals("$prefix exceeded its allocated full-content page budget", previousHash, endHash)
    }

    private fun captureCurrent(label: String): String {
        // Compose can report idle before the platform has presented the newly
        // navigated frame, especially on large-screen emulator profiles. Allow
        // one short presentation window so captures cannot retain the prior route.
        composeRule.waitForIdle()
        Thread.sleep(750)
        val bitmap = takeScreenshot()
        return saveBitmap(bitmap, label)
    }

    private fun saveBitmap(bitmap: Bitmap, label: String): String {
        val index = manifestRows.size + 1
        val filename = "${index.toString().padStart(3, '0')}-$label.png"
        val file = File(evidenceDirectory, filename)
        val bytes = ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.toByteArray()
        }
        bitmap.recycle()
        file.writeBytes(bytes)
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
        val timestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT)
            .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
            .format(Date())
        val device = Build.MODEL.replace(",", " ")
        val safeLabel = label.replace(",", " ")
        manifestRows += listOf(
            filename,
            setId,
            localeCode,
            brightnessMode,
            themeId,
            "85%",
            safeLabel,
            hash,
            Build.VERSION.SDK_INT.toString(),
            device,
            BuildConfig.APPLICATION_ID,
            BuildConfig.VERSION_NAME,
            timestamp,
            "AUTOMATED_DEBUG_SANDBOX"
        ).joinToString(",")
        writeManifest()
        return hash
    }

    private fun takeScreenshot(): Bitmap =
        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            ?: error("UiAutomation did not return a screenshot bitmap")

    private fun sha256(bitmap: Bitmap): String {
        val bytes = ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.toByteArray()
        }
        return MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
    }

    private fun screenshotHashAndRecycle(): String {
        val bitmap = takeScreenshot()
        val hash = sha256(bitmap)
        bitmap.recycle()
        return hash
    }

    private fun writeManifest() {
        File(evidenceDirectory, "capture-manifest.csv").writeText(
            buildString {
                appendLine("filename,set_id,locale,brightness_mode,theme,text_size,screen,sha256,api_level,device,application_id,version_name,captured_utc,classification")
                manifestRows.forEach { appendLine(it) }
            }
        )
    }

    private fun dismissKeyboard() {
        composeRule.activityRule.scenario.onActivity { activity ->
            val imm = activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(activity.window.decorView.windowToken, 0)
            activity.currentFocus?.clearFocus()
        }
        composeRule.waitForIdle()
    }

    private fun goBack() {
        composeRule.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
    }

    private fun awaitTag(tag: String) {
        composeRule.waitUntil(timeoutMillis = 30_000) {
            composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag(tag, useUnmergedTree = false)
                    .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    private fun awaitAnyTag(vararg tags: String) {
        composeRule.waitUntil(timeoutMillis = 30_000) {
            tags.any { tag ->
                composeRule.onAllNodesWithTag(tag, useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty() ||
                    composeRule.onAllNodesWithTag(tag, useUnmergedTree = false)
                        .fetchSemanticsNodes().isNotEmpty()
            }
        }
        composeRule.waitForIdle()
    }
}
