package com.example

import android.Manifest
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import androidx.compose.ui.test.onAllNodesWithTag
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
        // Evidence must survive Gradle's post-instrumentation uninstall cleanup.
        // Use the public Pictures directory only in the debug/test variant; the
        // release manifest never declares legacy shared-storage permission.
        val targetContext = instrumentation.targetContext
        android.util.Log.i("ConsentMateEvidence", "TARGET_PACKAGE=" + targetContext.packageName)
        val uiAutomationGrant = runCatching {
            instrumentation.uiAutomation.grantRuntimePermission(
                targetContext.packageName,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        }
        // Always verify through the shell package manager as well. On some API 24/25
        // emulator images the UiAutomation call returns without changing target state.
        val shellGrantOutput = runCatching {
            val command = listOf(
                "pm", "grant", targetContext.packageName, Manifest.permission.WRITE_EXTERNAL_STORAGE
            ).joinToString(" ")
            val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
            try {
                java.io.FileInputStream(descriptor.fileDescriptor).bufferedReader().use { it.readText() }
            } finally {
                descriptor.close()
            }
        }.getOrElse { "shell permission grant failed: ${it.message}" }
        if (uiAutomationGrant.isFailure || shellGrantOutput.isNotBlank()) {
            android.util.Log.w(
                "ConsentMateEvidence",
                "Legacy storage grant diagnostics: uiAutomation=${uiAutomationGrant.exceptionOrNull()?.message}; shell=$shellGrantOutput"
            )
        }
        assertTrue(
            "Debug instrumentation requires WRITE_EXTERNAL_STORAGE on API 24/25; package=${targetContext.packageName}; requested=${targetContext.packageManager.getPackageInfo(targetContext.packageName, android.content.pm.PackageManager.GET_PERMISSIONS).requestedPermissions?.joinToString()}",
            targetContext.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        )
        val picturesDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        evidenceDirectory = File(picturesDirectory, "ConsentMateEvidence")
        evidenceDirectory.deleteRecursively()

        // Some API 24/25 emulator images expose a mounted emulated-storage volume
        // but do not pre-create the public Pictures directory for the app process.
        // Bootstrap only this debug evidence directory through the shell identity,
        // then verify that the target app itself can write to it.
        val shellDirectoryDiagnostics = runCatching {
            val command = "mkdir -p '${evidenceDirectory.absolutePath}' && chmod 0777 '${evidenceDirectory.absolutePath}' && ls -ld '${picturesDirectory.absolutePath}' '${evidenceDirectory.absolutePath}'"
            val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
            try {
                java.io.FileInputStream(descriptor.fileDescriptor).bufferedReader().use { it.readText() }
            } finally {
                descriptor.close()
            }
        }.getOrElse { "shell directory bootstrap failed: ${it.message}" }

        val appCreatedDirectory = evidenceDirectory.mkdirs()
        val directoryReady = appCreatedDirectory || evidenceDirectory.isDirectory
        android.util.Log.i(
            "ConsentMateEvidence",
            "STORAGE_DIAGNOSTICS state=${Environment.getExternalStorageState()}; " +
                "picturesExists=${picturesDirectory.exists()}; picturesDirectory=${picturesDirectory.isDirectory}; " +
                "picturesCanWrite=${picturesDirectory.canWrite()}; evidenceExists=${evidenceDirectory.exists()}; " +
                "evidenceDirectory=${evidenceDirectory.isDirectory}; evidenceCanWrite=${evidenceDirectory.canWrite()}; " +
                "appMkdirs=$appCreatedDirectory; shell=$shellDirectoryDiagnostics"
        )
        assertTrue(
            "Unable to create shared evidence directory at ${evidenceDirectory.absolutePath}; " +
                "state=${Environment.getExternalStorageState()}; " +
                "picturesExists=${picturesDirectory.exists()}; picturesDirectory=${picturesDirectory.isDirectory}; " +
                "picturesCanWrite=${picturesDirectory.canWrite()}; evidenceExists=${evidenceDirectory.exists()}; " +
                "evidenceCanWrite=${evidenceDirectory.canWrite()}; appMkdirs=$appCreatedDirectory; " +
                "shell=$shellDirectoryDiagnostics",
            directoryReady && evidenceDirectory.canWrite()
        )

        val writeProbe = File(evidenceDirectory, ".app-write-probe")
        writeProbe.outputStream().use { it.write(byteArrayOf(0x43, 0x4D, 0x54)) }
        assertTrue("Target app could not read back its evidence write probe", writeProbe.readBytes().contentEquals(byteArrayOf(0x43, 0x4D, 0x54)))
        writeProbe.delete()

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

        composeRule.onNodeWithTag("welcome_developer_mode_button").performClick()
        awaitTag("dev_mode_code_input")
        capture("003-developer-login", "Debug-only developer access screen")
        composeRule.onNodeWithTag("dev_mode_code_input").performTextInput("12345678")
        composeRule.onNodeWithTag("dev_mode_submit_button").performClick()
        awaitTag("dev_sim_full_unlock")
        capture("004-developer-dashboard", "Developer sandbox controls")

        // This is explicitly synthetic, isolated test data. The app's own developer
        // controls watermark synthetic reports and do not touch production records.
        composeRule.onNodeWithTag("dev_sim_full_unlock").performClick()
        awaitTag("dev_open_dashboard")
        composeRule.onNodeWithTag("dev_open_dashboard").performClick()
        awaitTag("nav_tab_parameters")
        capture("005-session-dashboard", "Session workspace after synthetic unlock")

        composeRule.onNodeWithTag("nav_tab_parameters").performClick()
        composeRule.waitForIdle()
        capture("006-consent-catalogue-top", "Consent catalogue, initial viewport")
        composeRule.onRoot().performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        capture("007-consent-catalogue-scroll", "Consent catalogue, scrolled viewport")

        StandardIntimacyCatalogue.allEntries.groupBy { it.category }.forEach { (category, entries) ->
            val categoryChip = composeRule.onNodeWithTag("cat_chip_${category.name.lowercase()}", useUnmergedTree = true)
            categoryChip.performScrollTo()
            categoryChip.performClick()
            composeRule.waitForIdle()
            capture("catalogue-category-${category.number}", "Catalogue category ${category.number}: ${category.title}")
            entries.forEach { entry ->
                val infoButton = composeRule.onNodeWithTag("param_info_${entry.id}", useUnmergedTree = true)
                infoButton.performScrollTo()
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

        val manifest = File(evidenceDirectory, "capture-manifest.csv")
        manifest.writeText(
            buildString {
                appendLine("filename,screen,sha256,api_level,device,application_id,version_name,captured_utc,classification")
                manifestRows.forEach { appendLine(it) }
            }
        )
        assertTrue("Evidence gallery should contain at least 90 PNG captures", manifestRows.size >= 90)
        val uniqueScreenshotHashes = manifestRows.map { it.split(",")[2] }.distinct().size
        assertTrue("Evidence gallery should contain at least 50 unique screenshots; found $uniqueScreenshotHashes", uniqueScreenshotHashes >= 50)
        assertTrue("Capture manifest must exist", manifest.isFile && manifest.length() > 0)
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
    }
}
