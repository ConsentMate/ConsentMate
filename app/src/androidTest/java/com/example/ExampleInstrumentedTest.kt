package com.example

import android.system.Os
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.ByteArrayOutputStream
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.data.local.LocalEncryptedStorageManager
import com.example.domain.model.ConsentReport
import com.example.domain.model.ReportFormat
import java.io.File
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun launcherAndWelcomeLogoResourcesLoadOnLegacyAndroid() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val launcher = context.getDrawable(R.mipmap.ic_launcher)
        val welcomeLogo = context.getDrawable(R.drawable.consentmate_logo)
        assertTrue("Launcher icon must resolve on API 24/25", launcher != null)
        assertTrue("Launcher icon must have valid width", launcher!!.intrinsicWidth > 0)
        assertTrue("Launcher icon must have valid height", launcher.intrinsicHeight > 0)
        assertTrue("Welcome logo must resolve", welcomeLogo != null)
        assertTrue("Welcome logo must have valid width", welcomeLogo!!.intrinsicWidth > 0)
        assertTrue("Welcome logo must have valid height", welcomeLogo.intrinsicHeight > 0)
    }

    /**
     * Exercises Android's real PDF/Canvas text path on API 24/25 with Devanagari.
     * Robolectric's PdfDocument shadow does not reliably model native page creation;
     * this smoke test therefore runs on the emulator instead.
     */
    @Test
    fun nativePdfCanvasAcceptsHindiTextOnLegacyAndroidRuntimes() {
        val document = PdfDocument()
        try {
            val page = document.startPage(
                PdfDocument.PageInfo.Builder(595, 842, 1).create()
            )
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 16f
            }
            val layout = StaticLayout.Builder
                .obtain("हिन्दी परीक्षण — सहमति, सुरक्षा और पृष्ठ", 0,
                    "हिन्दी परीक्षण — सहमति, सुरक्षा और पृष्ठ".length, paint, 500)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setIncludePad(true)
                .build()
            layout.draw(page.canvas)
            document.finishPage(page)

            ByteArrayOutputStream().use { output ->
                document.writeTo(output)
                assertTrue("Hindi PDF output must contain a valid document payload", output.size() > 300)
                assertEquals("%PDF-", output.toByteArray().copyOfRange(0, 5).toString(Charsets.US_ASCII))
            }
        } finally {
            document.close()
        }
    }

    /**
     * Exercises the real Android PDF renderer with Kannada combining marks and long text.
     * This verifies the platform shaping/fallback path without changing bundled app fonts.
     */
    @Test
    fun consentMatePdfExporterRendersMultipageKannadaReport() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val exporter = com.example.data.service.LocalReportDocumentExporter(context)
        val output = File(context.cacheDir, "consentmate-kn-\${UUID.randomUUID()}.pdf")
        val repeatedKannada = ("ಕನ್ನಡ ಪರೀಕ್ಷಾ ಪಠ್ಯ — ಒಪ್ಪಿಗೆ, ಸುರಕ್ಷತೆ, ಗೌಪ್ಯತೆ, ಸ್ವಾಯತ್ತತೆ ಮತ್ತು ದಾಖಲೆಗಳ ಪರಿಶೀಲನೆ. " +
            "ಸ್ವರಚಿಹ್ನೆಗಳು, ಸಂಯುಕ್ತಾಕ್ಷರಗಳು, ದೀರ್ಘ ವಿವರಣೆಗಳು ಮತ್ತು ಪುಟ ವಿಭಜನೆಗಳನ್ನು ಪರಿಶೀಲಿಸಲಾಗುತ್ತಿದೆ. ").repeat(80)
        val report = ConsentReport(
            id = "kn-pdf-instrumentation-\${UUID.randomUUID()}",
            title = "ಕನ್ನಡ ಒಪ್ಪಿಗೆ ವರದಿ — ಬಹುಪುಟ ಪರೀಕ್ಷೆ",
            format = ReportFormat.PDF,
            createdAtMillis = System.currentTimeMillis(),
            utcIsoTimestamp = "2026-12-30T00:00:00Z",
            sessionId = "synthetic-kn-session",
            versionNumber = 1,
            recordSha256 = "a".repeat(64),
            previousVersionSha256 = "0".repeat(64),
            participantsSummary = "ಕೃತಕ ಪರೀಕ್ಷಾ ಭಾಗವಹಿಸುವವರು",
            agreedCount = 1,
            pendingCount = 0,
            rejectedCount = 0,
            withdrawnCount = 0,
            timelineCount = 1,
            selfieSha256Preview = "b".repeat(16),
            previewSections = linkedMapOf(
                "ಡೆವಲಪರ್ ಪರೀಕ್ಷಾ ಎಚ್ಚರಿಕೆ" to "ಡೆವಲಪರ್ ಪರೀಕ್ಷೆ — ಕೃತಕ ಡೇಟಾ — ಮಾನ್ಯ ಸಾಕ್ಷ್ಯವಲ್ಲ.",
                "ಕನ್ನಡ ವರದಿ ವಿಷಯ" to repeatedKannada,
                "ಕಾನೂನು ವ್ಯಾಪ್ತಿ" to "ಈ ವರದಿ ಕಾನೂನುಬದ್ಧ ಗುರುತು, ವಯಸ್ಸು, ಮಾನಸಿಕ ಸಾಮರ್ಥ್ಯ ಅಥವಾ ನೈಜ ಒಪ್ಪಿಗೆಯ ಪುರಾವೆಯಲ್ಲ."
            ),
            isSimulated = true
        )

        try {
            val writePdf = exporter.javaClass
                .getDeclaredMethod("writePdf", File::class.java, ConsentReport::class.java, String::class.java)
                .apply { isAccessible = true }
            writePdf.invoke(exporter, output, report, "kn-IN")

            assertTrue("Kannada PDF must be created", output.isFile)
            assertTrue("Kannada PDF must contain a non-empty document", output.length() > 700L)
            val bytes = output.readBytes()
            assertEquals("%PDF-", bytes.copyOfRange(0, 5).toString(Charsets.US_ASCII))
            val pdfStructure = bytes.toString(Charsets.ISO_8859_1)
            val pageObjects = Regex("/Type\\s*/Page\\b").findAll(pdfStructure).count()
            assertTrue("Long Kannada report should paginate to multiple PDF pages", pageObjects >= 2)
        } finally {
            output.delete()
        }
    }

    /**
     * Exercises the actual ConsentMate PDF report renderer with long Marathi content.
     * This validates Devanagari shaping and pagination on API 24/25 Android runtimes.
     */
    @Test
    fun consentMatePdfExporterRendersMultipageMarathiReport() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val exporter = com.example.data.service.LocalReportDocumentExporter(context)
        val output = File(context.cacheDir, "consentmate-mr-${UUID.randomUUID()}.pdf")
        val repeatedMarathi = ("हा कृत्रिम चाचणी परिच्छेद आहे. देवनागरी अक्षरे, मात्रा, जोडाक्षरे, " +
            "लांब वर्णने आणि पृष्ठ-विभाजन तपासले जात आहे. ").repeat(80)
        val report = ConsentReport(
            id = "mr-pdf-instrumentation-${UUID.randomUUID()}",
            title = "मराठी संमती अहवाल — बहुपृष्ठ चाचणी",
            format = ReportFormat.PDF,
            createdAtMillis = System.currentTimeMillis(),
            utcIsoTimestamp = "2026-12-30T00:00:00Z",
            sessionId = "synthetic-mr-session",
            versionNumber = 1,
            recordSha256 = "a".repeat(64),
            previousVersionSha256 = "0".repeat(64),
            participantsSummary = "कृत्रिम चाचणी सहभागी",
            agreedCount = 1,
            pendingCount = 0,
            rejectedCount = 0,
            withdrawnCount = 0,
            timelineCount = 1,
            selfieSha256Preview = "b".repeat(16),
            previewSections = linkedMapOf(
                "डेव्हलपर चाचणी सूचना" to "डेव्हलपर चाचणी — कृत्रिम डेटा — वैध पुरावा नाही.",
                "मराठी अहवाल मजकूर" to repeatedMarathi,
                "कायदेशीर व्याप्ती" to "हा अहवाल कायदेशीर ओळख, वय, मानसिक क्षमता किंवा वास्तविक संमतीचा पुरावा नाही."
            ),
            isSimulated = true
        )

        try {
            val writePdf = exporter.javaClass
                .getDeclaredMethod("writePdf", File::class.java, ConsentReport::class.java, String::class.java)
                .apply { isAccessible = true }
            writePdf.invoke(exporter, output, report, "mr-IN")

            assertTrue("Marathi PDF must be created", output.isFile)
            assertTrue("Marathi PDF must contain a non-empty document", output.length() > 700L)
            val bytes = output.readBytes()
            assertEquals("%PDF-", bytes.copyOfRange(0, 5).toString(Charsets.US_ASCII))
            val pdfStructure = bytes.toString(Charsets.ISO_8859_1)
            val pageObjects = Regex("/Type\\s*/Page\\b").findAll(pdfStructure).count()
            assertTrue("Long Marathi report should paginate to multiple PDF pages", pageObjects >= 2)
        } finally {
            output.delete()
        }
    }

    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(BuildConfig.APPLICATION_ID, appContext.packageName)
    }

    /**
     * Runs on API 24/25 emulators in CI. Those releases do not expose java.nio.file,
     * so LocalEncryptedStorageManager must take its reflective android.system.Os.lstat
     * fallback. The test also covers ordinary, dangling, and missing paths.
     */
    @Test
    fun symbolicLinkDetectionWorksOnLegacyAndroidRuntimes() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File(context.cacheDir, "symlink-probe-${UUID.randomUUID()}")
        assertTrue("Unable to create isolated test directory", root.mkdirs())

        val outsideTarget = File(context.cacheDir, "symlink-target-${UUID.randomUUID()}")
        val ordinaryFile = File(root, "ordinary.bin")
        val liveLink = File(root, "live-link")
        val danglingLink = File(root, "dangling-link")
        val missing = File(root, "missing")
        try {
            assertTrue(outsideTarget.writeText("external sentinel").let { outsideTarget.isFile })
            assertTrue(ordinaryFile.writeText("ordinary").let { ordinaryFile.isFile })
            Os.symlink(outsideTarget.absolutePath, liveLink.absolutePath)
            Os.symlink(File(context.cacheDir, "absent-${UUID.randomUUID()}").absolutePath, danglingLink.absolutePath)

            val storage = LocalEncryptedStorageManager(root)
            val detector = LocalEncryptedStorageManager::class.java
                .getDeclaredMethod("isSymbolicLink", File::class.java)
                .apply { isAccessible = true }

            fun detectsLink(file: File): Boolean =
                detector.invoke(storage, file) as Boolean

            assertFalse("Regular file must not be treated as a symbolic link", detectsLink(ordinaryFile))
            assertTrue("Live symbolic link must be detected", detectsLink(liveLink))
            assertTrue("Dangling symbolic link must be detected", detectsLink(danglingLink))
            assertFalse("Missing path must not be treated as a symbolic link", detectsLink(missing))
            assertEquals("external sentinel", outsideTarget.readText())
        } finally {
            root.deleteRecursively()
            outsideTarget.delete()
        }
    }

    /**
     * Exercises the exporter's reflective Os.lstat fallback on API 24/25,
     * where java.nio.file is unavailable.
     */
    @Test
    fun reportExportSymlinkDetectionWorksOnLegacyAndroidRuntimes() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File(context.cacheDir, "export-symlink-probe-${UUID.randomUUID()}")
        assertTrue("Unable to create isolated test directory", root.mkdirs())
        val outside = File(context.cacheDir, "export-symlink-target-${UUID.randomUUID()}")
        val ordinary = File(root, "ordinary.pdf")
        val liveLink = File(root, "linked.pdf")
        val danglingLink = File(root, "dangling.pdf")
        val missing = File(root, "missing.pdf")
        try {
            outside.writeText("external sentinel")
            ordinary.writeText("ordinary")
            Os.symlink(outside.absolutePath, liveLink.absolutePath)
            Os.symlink(File(context.cacheDir, "absent-export-${UUID.randomUUID()}").absolutePath, danglingLink.absolutePath)

            val exporter = com.example.data.service.LocalReportDocumentExporter(context)
            val detector = exporter.javaClass
                .getDeclaredMethod("isSymbolicLink", File::class.java)
                .apply { isAccessible = true }
            fun detects(file: File): Boolean = detector.invoke(exporter, file) as Boolean

            assertFalse("Regular file must not be treated as a link", detects(ordinary))
            assertTrue("Live export symlink must be detected", detects(liveLink))
            assertTrue("Dangling export symlink must be detected", detects(danglingLink))
            assertFalse("Missing export path must not be treated as a link", detects(missing))
            assertEquals("external sentinel", outside.readText())
        } finally {
            root.deleteRecursively()
            outside.delete()
        }
    }


    @Test
    fun reportExportAtomicRenameWorksOnLegacyAndroidRuntimes() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val exporter = com.example.data.service.LocalReportDocumentExporter(context)
        val directory = File(context.cacheDir, "atomic-export-${UUID.randomUUID()}")
        assertTrue(directory.mkdirs())
        val target = File(directory, "report.pdf")
        target.writeText("previous-complete-report")
        try {
            val writer = exporter.javaClass
                .getDeclaredMethod("writeBytesAtomically", File::class.java, ByteArray::class.java)
                .apply { isAccessible = true }

            writer.invoke(exporter, target, "new-complete-report".toByteArray(Charsets.UTF_8))

            assertEquals("new-complete-report", target.readText())
            assertTrue(
                "No temporary export file may remain after atomic publication",
                directory.listFiles().orEmpty().none { it.name.startsWith(".consentmate-export-") }
            )
        } finally {
            directory.deleteRecursively()
        }
    }


    /**
     * Exercises the actual ConsentMate PDF report renderer with long Hindi content.
     * This is intentionally an instrumentation test: the Android PdfDocument backend
     * is not faithfully represented by the Robolectric shadow used in local unit tests.
     */
    @Test
    fun consentMatePdfExporterRendersMultipageHindiReport() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val exporter = com.example.data.service.LocalReportDocumentExporter(context)
        val output = File(context.cacheDir, "consentmate-hi-${UUID.randomUUID()}.pdf")
        val repeatedHindi = ("यह एक कृत्रिम परीक्षण अनुच्छेद है। देवनागरी अक्षरों, मात्राओं, संयुक्ताक्षरों, " +
            "लंबे विवरण और पृष्ठ-विभाजन की जाँच की जा रही है। ").repeat(80)
        val report = ConsentReport(
            id = "hi-pdf-instrumentation-${UUID.randomUUID()}",
            title = "हिन्दी सहमति रिपोर्ट — बहुपृष्ठ परीक्षण",
            format = ReportFormat.PDF,
            createdAtMillis = System.currentTimeMillis(),
            utcIsoTimestamp = "2026-12-30T00:00:00Z",
            sessionId = "synthetic-hi-session",
            versionNumber = 1,
            recordSha256 = "a".repeat(64),
            previousVersionSha256 = "0".repeat(64),
            participantsSummary = "कृत्रिम परीक्षण प्रतिभागी",
            agreedCount = 1,
            pendingCount = 0,
            rejectedCount = 0,
            withdrawnCount = 0,
            timelineCount = 1,
            selfieSha256Preview = "b".repeat(16),
            previewSections = linkedMapOf(
                "डेवलपर परीक्षण चेतावनी" to "डेवलपर परीक्षण — कृत्रिम डेटा — वैध साक्ष्य नहीं।",
                "हिन्दी रिपोर्ट सामग्री" to repeatedHindi,
                "कानूनी दायरा" to "यह रिपोर्ट कानूनी पहचान, आयु, मानसिक क्षमता या वास्तविक सहमति का प्रमाण नहीं है।"
            ),
            isSimulated = true
        )

        try {
            val writePdf = exporter.javaClass
                .getDeclaredMethod("writePdf", File::class.java, ConsentReport::class.java, String::class.java)
                .apply { isAccessible = true }
            writePdf.invoke(exporter, output, report, "hi-IN")

            assertTrue("Hindi PDF must be created", output.isFile)
            assertTrue("Hindi PDF must contain a non-empty document", output.length() > 700L)
            val bytes = output.readBytes()
            assertEquals("%PDF-", bytes.copyOfRange(0, 5).toString(Charsets.US_ASCII))
            val pdfStructure = bytes.toString(Charsets.ISO_8859_1)
            val pageObjects = Regex("/Type\\s*/Page\\b").findAll(pdfStructure).count()
            assertTrue("Long Hindi report should paginate to multiple PDF pages", pageObjects >= 2)
        } finally {
            output.delete()
        }
    }

}
