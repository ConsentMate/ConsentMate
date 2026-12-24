package com.example

import android.content.Context
import android.util.AtomicFile
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.VectorDrawable
import com.example.data.local.LocalEncryptedStorageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `adaptive launcher icon exposes complete foreground and background layers`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appIcon = context.getDrawable(R.mipmap.ic_launcher)
    assertTrue("API 26+ launcher resource must resolve as adaptive icon", appIcon is AdaptiveIconDrawable)
    val adaptive = appIcon as AdaptiveIconDrawable
    assertTrue("Adaptive icon foreground must be present", adaptive.foreground != null)
    assertTrue("Adaptive icon background must be present", adaptive.background != null)
    val artwork = context.getDrawable(R.drawable.ic_launcher_foreground)
    assertTrue("Launcher foreground vector must inflate", artwork is VectorDrawable)
    assertEquals(108, artwork!!.intrinsicWidth)
    assertEquals(108, artwork.intrinsicHeight)
    val welcomeLogo = context.getDrawable(R.drawable.consentmate_logo)
    assertTrue("Branded splash logo must inflate", welcomeLogo != null)
    assertTrue("Branded splash logo dimensions must be non-zero", welcomeLogo!!.intrinsicWidth > 0 && welcomeLogo.intrinsicHeight > 0)
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }
  @Test
  fun `atomic encrypted-file replacement preserves previous complete file on interrupted write`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val target = java.io.File(context.cacheDir, "atomic-storage-test.bin")
    target.writeBytes("previous-complete-state".toByteArray(Charsets.UTF_8))
    val atomic = AtomicFile(target)

    val interrupted = atomic.startWrite()
    interrupted.write("partial-new-state".toByteArray(Charsets.UTF_8))
    interrupted.flush()
    interrupted.close()

    // A fresh AtomicFile instance models recovery after process death: the .bak
    // copy must win over an incomplete .new file.
    assertEquals(
      "previous-complete-state",
      AtomicFile(target).openRead().use { it.readBytes().toString(Charsets.UTF_8) }
    )
    atomic.delete()
  }

  @Test
  fun `atomic encrypted-file replacement publishes only completed content`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val target = java.io.File(context.cacheDir, "atomic-storage-complete-test.bin")
    val atomic = AtomicFile(target)
    val output = atomic.startWrite()
    output.write("complete-new-state".toByteArray(Charsets.UTF_8))
    output.flush()
    output.fd.sync()
    atomic.finishWrite(output)

    assertEquals(
      "complete-new-state",
      atomic.openRead().use { it.readBytes().toString(Charsets.UTF_8) }
    )
    atomic.delete()
  }

  @Test
  fun `encrypted storage inventory reports physical atomic recovery footprint`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "storage-inventory-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    java.io.File(directory, "workspace.enc").writeBytes(byteArrayOf(1, 2, 3))
    java.io.File(directory, "workspace.enc.bak").writeBytes(byteArrayOf(11, 12))
    java.io.File(directory, "recoverable.enc.bak").writeBytes(byteArrayOf(4, 5, 6, 7))
    java.io.File(directory, "unfinished.enc.new").writeBytes(byteArrayOf(8, 9))
    val external = java.io.File(context.cacheDir, "storage-inventory-external-test.bin")
    external.writeBytes(ByteArray(128) { 5 })
    java.nio.file.Files.createSymbolicLink(
      java.io.File(directory, "external-alias.enc").toPath(),
      external.toPath()
    )

    val inventory = LocalEncryptedStorageManager(directory).inspectEncryptedStorage()
    assertEquals("Inventory must not count or follow symbolic links", 4, inventory.first)
    assertEquals(11L, inventory.second)
    assertEquals(128L, external.length())
    external.delete()
    directory.deleteRecursively()
  }


  @Test
  fun `encrypted storage rejects traversal and ambiguous filenames`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "storage-filename-validation-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    val storage = LocalEncryptedStorageManager(directory)

    listOf(
      "../outside.enc",
      "nested/workspace.enc",
      "nested\\\\workspace.enc",
      "workspace enc",
      "workspace.enc ",
      "",
      ".",
      "..",
      "workspace.enc.",
      "workspace.enc.bak",
      "workspace.enc.new",
      "backup.BAK",
      "partial.NEW"
    ).forEach { unsafeName ->
      assertTrue(
        "Expected unsafe filename to be rejected: '$unsafeName'",
        runCatching { storage.readEncryptedBytes(unsafeName) }.isFailure
      )
    }

    assertEquals(null, storage.readEncryptedBytes("session_workspace_v1.enc"))
    directory.deleteRecursively()
  }


  @Test
  fun `existing truncated encrypted workspace fails closed instead of appearing absent`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "truncated-encrypted-workspace-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    val target = java.io.File(directory, "session_workspace_v1.enc")
    val corruptPayload = byteArrayOf(12, 1, 2, 3)
    target.writeBytes(corruptPayload)

    val storage = LocalEncryptedStorageManager(directory)
    val failure = runCatching { storage.readEncryptedBytes(target.name) }.exceptionOrNull()

    assertTrue("Expected truncated encrypted payload to fail", failure is IllegalArgumentException)
    assertTrue("Corrupt source must remain available for recovery/forensics", target.exists())
    assertTrue(corruptPayload.contentEquals(target.readBytes()))
    directory.deleteRecursively()
  }

  @Test
  fun `encrypted workspace rejects invalid GCM IV length without deleting source`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "invalid-iv-encrypted-workspace-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    val target = java.io.File(directory, "session_workspace_v1.enc")
    val invalidPayload = byteArrayOf(11) + ByteArray(11 + 16) { it.toByte() }
    target.writeBytes(invalidPayload)

    val storage = LocalEncryptedStorageManager(directory)
    val failure = runCatching { storage.readEncryptedBytes(target.name) }.exceptionOrNull()

    assertTrue("Expected invalid IV length to fail", failure is IllegalArgumentException)
    assertTrue("Invalid source must remain untouched", target.exists())
    assertTrue(invalidPayload.contentEquals(target.readBytes()))
    directory.deleteRecursively()
  }


  @Test
  fun `delete encrypted file also removes AtomicFile recovery artefacts`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "atomic-delete-recovery-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    val target = java.io.File(directory, "workspace.enc")
    target.writeBytes(byteArrayOf(1, 2, 3))
    java.io.File(directory, "workspace.enc.bak").writeBytes(byteArrayOf(4, 5))
    java.io.File(directory, "workspace.enc.new").writeBytes(byteArrayOf(6, 7))

    LocalEncryptedStorageManager(directory).deleteFile(target.name)

    assertTrue("Primary encrypted file must be deleted", !target.exists())
    assertTrue("AtomicFile backup must be deleted", !java.io.File(directory, "workspace.enc.bak").exists())
    assertTrue("AtomicFile temporary file must be deleted", !java.io.File(directory, "workspace.enc.new").exists())
    directory.deleteRecursively()
  }

  @Test
  fun `explicit full wipe removes orphaned AtomicFile artefacts`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "atomic-full-wipe-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    java.io.File(directory, "workspace.enc").writeBytes(byteArrayOf(1, 2, 3))
    java.io.File(directory, "orphaned.enc.bak").writeBytes(byteArrayOf(4, 5))
    java.io.File(directory, "unfinished.enc.new").writeBytes(byteArrayOf(6, 7))

    LocalEncryptedStorageManager(directory).wipeAllEncryptedFiles()

    assertTrue("Full wipe must leave no encrypted files or recovery artefacts", directory.listFiles().isNullOrEmpty())
    directory.deleteRecursively()
  }

  @Test
  fun `encrypted storage rejects internal and dangling symbolic links for every operation`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "symlink-storage-alias-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    val realTarget = java.io.File(directory, "real-workspace.enc")
    realTarget.writeBytes(byteArrayOf(3, 2, 1))
    val internalLink = java.io.File(directory, "alias.enc")
    java.nio.file.Files.createSymbolicLink(internalLink.toPath(), realTarget.toPath())
    val danglingLink = java.io.File(directory, "dangling.enc")
    java.nio.file.Files.createSymbolicLink(
      danglingLink.toPath(),
      java.io.File(directory, "missing-target.enc").toPath()
    )
    val storage = LocalEncryptedStorageManager(directory)

    listOf(internalLink, danglingLink).forEach { link ->
      assertTrue("Read must reject symbolic link: ${link.name}", runCatching {
        storage.readEncryptedBytes(link.name)
      }.exceptionOrNull() is IllegalArgumentException)
      assertTrue("Write must reject symbolic link: ${link.name}", runCatching {
        storage.writeEncryptedBytes(link.name, byteArrayOf(7))
      }.exceptionOrNull() is IllegalArgumentException)
      assertTrue("Delete must reject symbolic link: ${link.name}", runCatching {
        storage.deleteFile(link.name)
      }.exceptionOrNull() is IllegalArgumentException)
      assertTrue("Symbolic link must remain untouched for diagnosis", java.nio.file.Files.isSymbolicLink(link.toPath()))
    }

    assertTrue("The real in-directory target must remain untouched", realTarget.readBytes().contentEquals(byteArrayOf(3, 2, 1)))
    internalLink.delete()
    danglingLink.delete()
    realTarget.delete()
    directory.deleteRecursively()
  }

  @Test
  fun `encrypted storage rejects a symbolic link as its base directory`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val realDirectory = java.io.File(context.cacheDir, "storage-real-base-directory")
    val linkedDirectory = java.io.File(context.cacheDir, "storage-linked-base-directory")
    realDirectory.deleteRecursively()
    linkedDirectory.delete()
    assertTrue(realDirectory.mkdirs())
    java.nio.file.Files.createSymbolicLink(linkedDirectory.toPath(), realDirectory.toPath())

    val failure = runCatching { LocalEncryptedStorageManager(linkedDirectory) }.exceptionOrNull()

    assertTrue("A symbolic link must not be accepted as the storage directory", failure is IllegalArgumentException)
    assertTrue("The real storage directory must remain intact", realDirectory.isDirectory)
    linkedDirectory.delete()
    realDirectory.deleteRecursively()
  }

  @Test
  fun `explicit full wipe removes symbolic links without touching their targets`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "atomic-full-wipe-symlink-test")
    val external = java.io.File(context.cacheDir, "atomic-full-wipe-external-target.bin")
    directory.deleteRecursively()
    external.delete()
    assertTrue(directory.mkdirs())
    val protectedBytes = byteArrayOf(9, 8, 7, 6)
    external.writeBytes(protectedBytes)
    java.nio.file.Files.createSymbolicLink(
      java.io.File(directory, "external.enc").toPath(),
      external.toPath()
    )
    java.nio.file.Files.createSymbolicLink(
      java.io.File(directory, "orphan.enc.bak").toPath(),
      external.toPath()
    )

    LocalEncryptedStorageManager(directory).wipeAllEncryptedFiles()

    assertTrue("Full wipe must remove links from the storage directory", directory.listFiles().isNullOrEmpty())
    assertTrue("Full wipe must never delete or modify linked external data", external.readBytes().contentEquals(protectedBytes))
    external.delete()
    directory.deleteRecursively()
  }

  @Test
  fun `encrypted storage rejects symbolic links that escape its private directory`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "symlink-storage-confinement-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    val outside = java.io.File(context.cacheDir, "symlink-storage-outside.enc")
    outside.writeBytes(byteArrayOf(9, 8, 7))
    val link = java.io.File(directory, "linked.enc")
    java.nio.file.Files.createSymbolicLink(link.toPath(), outside.toPath())

    val failure = runCatching {
      LocalEncryptedStorageManager(directory).readEncryptedBytes(link.name)
    }.exceptionOrNull()

    assertTrue("A symbolic link must not escape the app-private encrypted directory", failure is IllegalArgumentException)
    assertTrue("The external target must remain untouched", outside.readBytes().contentEquals(byteArrayOf(9, 8, 7)))
    link.delete()
    outside.delete()
    directory.deleteRecursively()
  }

  @Test
  fun `encrypted storage rejects symlinked AtomicFile recovery artefacts`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "atomic-recovery-symlink-boundary-test")
    val outsideNew = java.io.File(context.cacheDir, "atomic-recovery-outside-new.bin")
    val outsideBackup = java.io.File(context.cacheDir, "atomic-recovery-outside-backup.bin")
    directory.deleteRecursively()
    outsideNew.delete()
    outsideBackup.delete()
    assertTrue(directory.mkdirs())
    val protectedNew = byteArrayOf(4, 5, 6, 7)
    val protectedBackup = byteArrayOf(8, 9, 10, 11)
    outsideNew.writeBytes(protectedNew)
    outsideBackup.writeBytes(protectedBackup)

    val newLink = java.io.File(directory, "new-target.enc.new")
    java.nio.file.Files.createSymbolicLink(newLink.toPath(), outsideNew.toPath())
    val backupLink = java.io.File(directory, "backup-target.enc.bak")
    java.nio.file.Files.createSymbolicLink(backupLink.toPath(), outsideBackup.toPath())
    val storage = LocalEncryptedStorageManager(directory)

    val writeFailure = runCatching {
      storage.writeEncryptedBytes("new-target.enc", byteArrayOf(1, 2, 3))
    }.exceptionOrNull()
    val readFailure = runCatching {
      storage.readEncryptedBytes("backup-target.enc")
    }.exceptionOrNull()

    assertTrue("A symlinked .new path must block writes", writeFailure is IllegalArgumentException)
    assertTrue("A symlinked .bak path must block recovery reads", readFailure is IllegalArgumentException)
    assertTrue("The .new link target must remain unchanged", outsideNew.readBytes().contentEquals(protectedNew))
    assertTrue("The .bak link target must remain unchanged", outsideBackup.readBytes().contentEquals(protectedBackup))
    assertTrue("The .new symlink must remain untouched", java.nio.file.Files.isSymbolicLink(newLink.toPath()))
    assertTrue("The .bak symlink must remain untouched", java.nio.file.Files.isSymbolicLink(backupLink.toPath()))

    newLink.delete()
    backupLink.delete()
    outsideNew.delete()
    outsideBackup.delete()
    directory.deleteRecursively()
  }

  @Test
  fun `encrypted storage rejects oversized plaintext before encryption`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "oversized-encrypted-write-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    val storage = LocalEncryptedStorageManager(directory)
    val oversized = ByteArray(32 * 1024 * 1024 - 27)

    val failure = runCatching {
      storage.writeEncryptedBytes("oversized.enc", oversized)
    }.exceptionOrNull()

    assertTrue("Oversized plaintext must be rejected before Keystore access", failure is IllegalArgumentException)
    assertTrue("Rejected writes must not create a target file", !java.io.File(directory, "oversized.enc").exists())
    directory.deleteRecursively()
  }

  @Test
  fun `encrypted storage bounds reads of oversized persisted payloads`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "oversized-encrypted-read-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    val target = java.io.File(directory, "oversized.enc")
    target.writeBytes(ByteArray(32 * 1024 * 1024 + 1) { 7 })

    val failure = runCatching {
      LocalEncryptedStorageManager(directory).readEncryptedBytes(target.name)
    }.exceptionOrNull()

    assertTrue("Oversized persisted payload must fail closed", failure is IllegalArgumentException)
    assertTrue("Rejected source must remain available for diagnosis", target.exists())
    assertEquals(32L * 1024L * 1024L + 1L, target.length())
    directory.deleteRecursively()
  }


  @Test
  fun `report export storage rejects a symbolic-link export directory`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val exporter = com.example.data.service.LocalReportDocumentExporter(context)
    exporter.setSandboxMode(true)
    val exportDir = java.io.File(context.filesDir, "dev_sandbox_exports")
    val outside = java.io.File(context.cacheDir, "report-export-outside-directory")
    exportDir.deleteRecursively()
    outside.deleteRecursively()
    assertTrue(outside.mkdirs())
    val sentinel = java.io.File(outside, "sentinel.txt")
    sentinel.writeText("must remain untouched")
    java.nio.file.Files.createSymbolicLink(exportDir.toPath(), outside.toPath())

    val failure = runCatching { exporter.getExportedFile("report.pdf") }.exceptionOrNull()

    assertTrue("A symlinked export directory must be rejected", failure is IllegalArgumentException || failure is IllegalStateException)
    assertEquals("must remain untouched", sentinel.readText())
    java.nio.file.Files.deleteIfExists(exportDir.toPath())
    outside.deleteRecursively()
  }

  @Test
  fun `report export storage rejects symlinked files and unsafe filenames`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val exporter = com.example.data.service.LocalReportDocumentExporter(context)
    exporter.setSandboxMode(true)
    val exportDir = java.io.File(context.filesDir, "dev_sandbox_exports")
    exportDir.deleteRecursively()
    assertTrue(exportDir.mkdirs())
    val outside = java.io.File(context.cacheDir, "report-export-external-file")
    outside.writeText("external report data")
    val alias = java.io.File(exportDir, "report.pdf")
    java.nio.file.Files.createSymbolicLink(alias.toPath(), outside.toPath())

    val linkFailure = runCatching { exporter.getExportedFile(alias.name) }.exceptionOrNull()
    val traversalFailure = runCatching { exporter.getExportedFile("../report.pdf") }.exceptionOrNull()
    val separatorFailure = runCatching { exporter.getExportedFile("nested/report.pdf") }.exceptionOrNull()

    assertTrue("A symlinked export file must be rejected", linkFailure is IllegalArgumentException)
    assertTrue("Traversal filenames must be rejected", traversalFailure is IllegalArgumentException)
    assertTrue("Path separators must be rejected", separatorFailure is IllegalArgumentException)
    assertEquals("external report data", outside.readText())
    assertTrue("The alias must remain available for diagnosis", java.nio.file.Files.isSymbolicLink(alias.toPath()))
    alias.delete()
    outside.delete()
    exportDir.deleteRecursively()
  }

  @Test
  fun `report export inventory ignores symbolic links without following targets`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val exporter = com.example.data.service.LocalReportDocumentExporter(context)
    exporter.setSandboxMode(true)
    val exportDir = java.io.File(context.filesDir, "dev_sandbox_exports")
    exportDir.deleteRecursively()
    assertTrue(exportDir.mkdirs())
    java.io.File(exportDir, "valid.pdf").writeBytes(byteArrayOf(1, 2, 3))
    val outside = java.io.File(context.cacheDir, "report-export-inventory-outside")
    outside.writeBytes(ByteArray(64) { 9 })
    java.nio.file.Files.createSymbolicLink(
      java.io.File(exportDir, "external-alias.pdf").toPath(),
      outside.toPath()
    )

    val inventory = exporter.inspectExportStorage()

    assertEquals(1, inventory.first)
    assertEquals(3L, inventory.second)
    assertEquals(64L, outside.length())
    exporter.wipeAllExportedFiles()
    assertTrue("Wipe must unlink the alias without touching its target", outside.length() == 64L)
    outside.delete()
    exportDir.deleteRecursively()
  }



  @Test
  fun `OpenXML escaping removes forbidden XML 1.0 characters and preserves valid Unicode`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val exporter = com.example.data.service.LocalReportDocumentExporter(context)
    val escape = exporter.javaClass
      .getDeclaredMethod("xmlEscape", String::class.java)
      .apply { isAccessible = true }
    val invalidInput = String(charArrayOf('A', 1.toChar(), 'B', ' ', '&', ' ', '<', 't', '>', ' ', '\uD800'))
    val escaped = escape.invoke(exporter, invalidInput) as String

    assertEquals("AB &amp; &lt;t&gt; ", escaped)
    assertEquals("ConsentMate 😀", escape.invoke(exporter, "ConsentMate 😀"))
    assertEquals("line1\nline2\tend", escape.invoke(exporter, "line1\nline2\tend"))
  }



  @Test
  fun `report exports atomically replace complete files and reject symlink targets`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val exporter = com.example.data.service.LocalReportDocumentExporter(context)
    val directory = java.io.File(context.cacheDir, "atomic-report-export-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    val target = java.io.File(directory, "report.pdf")
    target.writeText("previous-complete-report")
    val writer = exporter.javaClass
      .getDeclaredMethod("writeBytesAtomically", java.io.File::class.java, ByteArray::class.java)
      .apply { isAccessible = true }

    writer.invoke(exporter, target, "new-complete-report".toByteArray(Charsets.UTF_8))

    assertEquals("new-complete-report", target.readText())
    assertTrue(
      "Temporary export files must be removed after publication",
      directory.listFiles().orEmpty().none { it.name.startsWith(".consentmate-export-") }
    )

    val outside = java.io.File(context.cacheDir, "atomic-report-export-external")
    outside.writeText("external sentinel")
    val alias = java.io.File(directory, "linked-report.pdf")
    java.nio.file.Files.createSymbolicLink(alias.toPath(), outside.toPath())
    val failure = runCatching {
      writer.invoke(exporter, alias, "must-not-overwrite".toByteArray(Charsets.UTF_8))
    }.exceptionOrNull()

    assertTrue("A symbolic-link target must block atomic export", failure != null)
    assertEquals("external sentinel", outside.readText())
    assertTrue(java.nio.file.Files.isSymbolicLink(alias.toPath()))
    alias.delete()
    outside.delete()
    directory.deleteRecursively()
  }


}
