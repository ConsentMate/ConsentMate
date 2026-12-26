package com.example

import android.Manifest
import android.content.Context
import android.view.inputmethod.InputMethodManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.printToLog
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.domain.model.StandardIntimacyCatalogue
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Captures genuine ConsentMate screens in an isolated debug sandbox.
 *
 * These images document UI and simulated workflows only. They are not evidence of a
 * real Bluetooth peer, real participant identity, or a real joint-camera capture.
 */
@RunWith(AndroidJUnit4::class)
class ConsentMateEvidenceCaptureTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private lateinit var evidenceDirectory: File
    private val manifestRows = mutableListOf<String>()

    @Test
    fun captureAutomatedEvidenceGallery() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        // Keep automated screenshots in the debuggable app's private files directory.
        // The CI runner installs/runs instrumentation manually and exports these files
        // with run-as before uninstalling either APK. This avoids legacy shared-storage
        // permissions and the API 24/25 emulated-storage mkdir failure entirely.
        val targetContext = instrumentation.targetContext
        android.util.Log.i("ConsentMateEvidence", "TARGET_PACKAGE=" + targetContext.packageName)
        evidenceDirectory = File(targetContext.filesDir, "ConsentMateEvidence")
        evidenceDirectory.deleteRecursively()
        assertTrue(
            "Unable to create private evidence directory at ${evidenceDirectory.absolutePath}; filesDir=${targetContext.filesDir.absolutePath}; writable=${targetContext.filesDir.canWrite()}",
            evidenceDirectory.mkdirs() || evidenceDirectory.isDirectory
        )

        awaitTag("welcome_developer_mode_button")
        capture("001-welcome", "Welcome / product purpose")

        // Accessibility settings are available before onboarding and do not require
        // any participant, Bluetooth, location, or camera permissions.
        val accessibilityButton = composeRule.onNodeWithTag(
            "welcome_a11y_settings_button",
            useUnmergedTree = true
        )
        // On the legacy 320x640 emulator the welcome screen is scrollable and this
        // control is below the initial viewport. Scroll it into view before tapping.
        accessibilityButton.performScrollTo()
        accessibilityButton.performClick()
        composeRule.waitForIdle()
        // Preserve the exact post-click UI even if route verification fails. CI pulls
        // this diagnostic capture on both success and failure for visual inspection.
        capture("diagnostic-002-after-accessibility-click", "Diagnostic UI immediately after accessibility settings click")
        awaitTag("accessibility_settings_screen")
        capture("002-accessibility-settings", "Accessibility preferences")

        // Return to the welcome route through the app's own top-level navigation.
        composeRule.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        awaitTag("welcome_developer_mode_button")

        val developerModeButton = composeRule.onNodeWithTag("welcome_developer_mode_button")
        // The developer entry point follows the primary CTA on the scrollable welcome screen.
        // Compose can locate an off-screen semantics node without bringing it into the viewport;
        // explicitly reveal it before clicking so the emulator performs the real UI interaction.
        developerModeButton.performScrollTo()
        developerModeButton.performClick()
        composeRule.waitForIdle()
        capture("diagnostic-003-after-developer-click", "Diagnostic UI immediately after developer mode click")
        awaitTag("dev_mode_code_input")
        capture("003-developer-login", "Debug-only developer access screen")
        composeRule.onNodeWithTag("dev_mode_code_input").performTextInput("12345678")
        composeRule.onNodeWithTag("dev_mode_submit_button").performClick()
        awaitTag("dev_sim_full_unlock")
        capture("004-developer-dashboard", "Developer sandbox controls")

        // This is explicitly synthetic, isolated test data. The app's own developer
        // controls watermark synthetic reports and do not touch production records.
        composeRule.onNodeWithTag("dev_sim_full_unlock").performClick()
        // The simulator commits profile, authenticated-peer and selfie state asynchronously.
        // Wait for the ViewModel's completion feedback before navigating, otherwise the
        // workspace access guard can correctly redirect an early tap to Permissions & Readiness.
        composeRule.waitUntil(timeoutMillis = 30_000) {
            composeRule.onAllNodesWithText(
                "Developer Mode: Full 1-to-1 session unlocked successfully in isolated sandbox.",
                useUnmergedTree = true
            ).fetchSemanticsNodes().isNotEmpty()
        }
        awaitTag("dev_open_dashboard")
        composeRule.onNodeWithTag("dev_open_dashboard").performClick()
        // The workspace opens on the Session tab; Parameters is a separate tab.
        // Wait for the actual start destination before selecting the catalogue.
        awaitTag("nav_tab_dashboard")
        capture("005-session-dashboard", "Session workspace after synthetic unlock")

        composeRule.onNodeWithTag("nav_tab_parameters").performClick()
        // A click returning from Compose does not prove the destination has rendered.
        // API 24/25 cold emulators can take longer on first composition; wait for the
        // destination LazyColumn before capturing or scrolling.
        // The catalogue filter chip is a stable marker for the active destination.
        // Avoid depending on the LazyColumn container tag, which is not consistently
        // exposed in merged/unmerged semantics trees on legacy API 24/25.
        awaitTag("cat_chip_all")
        dismissKeyboard()
        // Preserve the active destination semantics tree in CI logs before the long catalogue sweep.
        composeRule.onRoot(useUnmergedTree = true).printToLog("ConsentMateParametersScreenTree")
        capture("006-consent-catalogue-top", "Consent catalogue, initial viewport")
        composeRule.onRoot().performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        capture("007-consent-catalogue-scroll", "Consent catalogue, scrolled viewport")

        StandardIntimacyCatalogue.allEntries.groupBy { it.category }.forEach { (category, entries) ->
            val categoryChip = composeRule.onNodeWithTag("cat_chip_${category.name.lowercase()}", useUnmergedTree = true)
            categoryChip.performScrollTo()
            categoryChip.performClick()
            composeRule.waitForIdle()
            dismissKeyboard()
            capture("catalogue-category-${category.number}", "Catalogue category ${category.number}: ${category.title}")
            entries.forEach { entry ->
                val infoTag = "param_info_${entry.id}"
                // LazyColumn children outside the viewport are not composed. Scroll the
                // active screen until the requested card enters the semantics tree rather
                // than depending on the container tag, which is inconsistent on API 24/25.
                var scrollAttempts = 0
                while (
                    composeRule.onAllNodesWithTag(infoTag, useUnmergedTree = true)
                        .fetchSemanticsNodes().isEmpty() &&
                    composeRule.onAllNodesWithTag(infoTag, useUnmergedTree = false)
                        .fetchSemanticsNodes().isEmpty() &&
                    scrollAttempts < 30
                ) {
                    composeRule.onRoot().performTouchInput { swipeUp() }
                    composeRule.waitForIdle()
                    scrollAttempts++
                }
                val infoNodesUnmerged = composeRule.onAllNodesWithTag(infoTag, useUnmergedTree = true)
                    .fetchSemanticsNodes()
                val infoNodesMerged = composeRule.onAllNodesWithTag(infoTag, useUnmergedTree = false)
                    .fetchSemanticsNodes()
                assertTrue("Catalogue item $infoTag did not enter the UI after $scrollAttempts scrolls", infoNodesUnmerged.isNotEmpty() || infoNodesMerged.isNotEmpty())
                val infoButton = if (infoNodesUnmerged.isNotEmpty()) {
                    composeRule.onNodeWithTag(infoTag, useUnmergedTree = true)
                } else {
                    composeRule.onNodeWithTag(infoTag, useUnmergedTree = false)
                }
                infoButton.performClick()
                awaitTag("education_sheet_container")
                capture("catalogue-entry-${entry.id}", "Catalogue education: ${entry.standardName}")
                composeRule.activityRule.scenario.onActivity { activity ->
                    activity.onBackPressedDispatcher.onBackPressed()
                }
                composeRule.waitUntil(timeoutMillis = 15_000) {
                    composeRule.onAllNodesWithTag("education_sheet_container", useUnmergedTree = true)
                        .fetchSemanticsNodes().isEmpty()
                }
            }
        }

        val customCategoryChip = composeRule.onNodeWithTag("cat_chip_custom_agreements", useUnmergedTree = true)
        customCategoryChip.performScrollTo()
        customCategoryChip.performClick()
        composeRule.waitForIdle()
        capture("catalogue-category-12", "Category 12: custom agreements")
        composeRule.onNodeWithTag("params_add_fab").performClick()
        awaitTag("add_param_title_input")
        capture("catalogue-category-12-editor", "Category 12 custom agreement editor")

        composeRule.onNodeWithTag("nav_tab_timeline").performClick()
        composeRule.waitForIdle()
        capture("008-activity-timeline", "Activity timeline")

        composeRule.onNodeWithTag("nav_tab_reports").performClick()
        composeRule.waitForIdle()
        capture("009-report-centre", "Report centre")

        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.waitForIdle()
        capture("010-privacy-security", "Privacy and security settings")

        writeManifest()
        assertTrue("Evidence gallery should contain at least 90 PNG captures", manifestRows.size >= 90)
        val uniqueScreenshotHashes = manifestRows.map { it.split(",")[2] }.distinct().size
        assertTrue("Evidence gallery should contain at least 50 unique screenshots; found $uniqueScreenshotHashes", uniqueScreenshotHashes >= 50)
        assertTrue("Capture manifest must exist", File(evidenceDirectory, "capture-manifest.csv").let { it.isFile && it.length() > 0 })
    }

    private fun dismissKeyboard() {
        // Legacy emulator IME can cover the LazyColumn and intercept root swipes.
        composeRule.activityRule.scenario.onActivity { activity ->
            val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(activity.window.decorView.windowToken, 0)
            activity.currentFocus?.clearFocus()
        }
        composeRule.waitForIdle()
    }

    private fun awaitTag(tag: String) {
        try {
            composeRule.waitUntil(timeoutMillis = 30_000) {
                composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() ||
                    composeRule.onAllNodesWithTag(tag, useUnmergedTree = false).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.waitForIdle()
        } catch (failure: Throwable) {
            android.util.Log.e("ConsentMateEvidence", "TIMED_OUT_WAITING_FOR_TAG=" + tag + "; dumping semantics trees", failure)
            runCatching {
                composeRule.onRoot(useUnmergedTree = true).printToLog("ConsentMateEvidenceTreeUnmerged")
                composeRule.onRoot(useUnmergedTree = false).printToLog("ConsentMateEvidenceTreeMerged")
            }
            throw failure
        }
    }

    private fun capture(id: String, description: String) {
        composeRule.waitForIdle()
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            ?: error("Android UiAutomation did not return a screenshot for $id")
        val file = File(evidenceDirectory, "$id.png")
        val written = file.outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        bitmap.recycle()
        assertTrue("Unable to write screenshot $id", written && file.length() > 0)

        val digest = MessageDigest.getInstance("SHA-256")
            .digest(file.readBytes())
            .joinToString("") { "%02x".format(it) }
        val timestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT)
            .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
            .format(Date())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val safeDescription = description.replace(",", " ")
        val safeDevice = Build.MODEL.replace(",", " ")
        manifestRows += listOf(
            file.name,
            safeDescription,
            digest,
            Build.VERSION.SDK_INT.toString(),
            safeDevice,
            BuildConfig.APPLICATION_ID,
            BuildConfig.VERSION_NAME,
            timestamp,
            "AUTOMATED_DEBUG_SANDBOX"
        ).joinToString(",")
        // Persist the manifest after every capture so CI can export useful diagnostics
        // even when a later UI assertion times out.
        writeManifest()
    }

    private fun writeManifest() {
        val manifest = File(evidenceDirectory, "capture-manifest.csv")
        manifest.writeText(
            buildString {
                appendLine("filename,screen,sha256,api_level,device,application_id,version_name,captured_utc,classification")
                manifestRows.forEach { appendLine(it) }
            }
        )
    }
}
