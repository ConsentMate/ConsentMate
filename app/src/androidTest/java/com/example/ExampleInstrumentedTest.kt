package com.example

import android.system.Os
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.data.local.LocalEncryptedStorageManager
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

}
