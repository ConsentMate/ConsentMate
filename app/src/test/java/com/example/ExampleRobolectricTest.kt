package com.example

import android.content.Context
import android.util.AtomicFile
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

    val inventory = LocalEncryptedStorageManager(directory).inspectEncryptedStorage()
    assertEquals(4, inventory.first)
    assertEquals(11L, inventory.second)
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

}
