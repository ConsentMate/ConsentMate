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
  fun `encrypted storage inventory counts recoverable records but ignores atomic temporary files`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val directory = java.io.File(context.cacheDir, "storage-inventory-test")
    directory.deleteRecursively()
    assertTrue(directory.mkdirs())
    java.io.File(directory, "workspace.enc").writeBytes(byteArrayOf(1, 2, 3))
    java.io.File(directory, "workspace.enc.bak").writeBytes(byteArrayOf(11, 12))
    java.io.File(directory, "recoverable.enc.bak").writeBytes(byteArrayOf(4, 5, 6, 7))
    java.io.File(directory, "unfinished.enc.new").writeBytes(byteArrayOf(8, 9))

    val inventory = LocalEncryptedStorageManager(directory).inspectEncryptedStorage()
    assertEquals(2, inventory.first)
    assertEquals(7L, inventory.second)
    directory.deleteRecursively()
  }

}
