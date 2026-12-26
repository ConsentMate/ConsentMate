package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore-managed AES-256-GCM encryption manager for app-private storage.
 * The Android Keystore protects the key material; whether that protection is hardware-backed
 * depends on the device and is not asserted by this class.
 * All files remain inside app-private filesDir (`secure/`) and are never written
 * to external storage or public media galleries.
 */
open class LocalEncryptedStorageManager(baseDir: File) {

    constructor(context: Context) : this(File(context.filesDir, "secure"))

    private val secureDir = baseDir.apply {
        require(!isSymbolicLink(this)) {
            "Encrypted storage directory must not be a symbolic link."
        }
        if (!exists() && !mkdirs()) {
            throw IllegalStateException("Unable to create app-private encrypted storage directory.")
        }
        require(!isSymbolicLink(this)) {
            "Encrypted storage directory must not be a symbolic link."
        }
        require(isDirectory) { "Encrypted storage path is not a directory." }
    }
    private val keyAlias = "consentmate_master_aes_v1"

    private companion object {
        // Covers the largest supported local evidence payload with room for the
        // AES-GCM IV and tag, while preventing unbounded storage allocations.
        const val MAX_ENCRYPTED_FILE_BYTES = 32 * 1024 * 1024
        const val ENCRYPTED_OVERHEAD_BYTES = 1 + 12 + 16
        const val MAX_PLAINTEXT_BYTES = MAX_ENCRYPTED_FILE_BYTES - ENCRYPTED_OVERHEAD_BYTES
    }

    open fun isKeystoreReady(): Boolean = runCatching {
        getOrCreateSecretKey()
        true
    }.getOrDefault(false)

    open fun writeEncryptedBytes(fileName: String, plainBytes: ByteArray): File {
        require(plainBytes.size <= MAX_PLAINTEXT_BYTES) {
            "Encrypted storage plaintext exceeds the supported size limit."
        }
        val target = resolveConfinedFile(fileName)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainBytes)

        // Format: [1 byte iv length][iv bytes][ciphertext + GCM tag]
        val output = ByteArray(1 + iv.size + cipherBytes.size)
        output[0] = iv.size.toByte()
        System.arraycopy(iv, 0, output, 1, iv.size)
        System.arraycopy(cipherBytes, 0, output, 1 + iv.size, cipherBytes.size)
        val atomicFile = AtomicFile(target)
        var outputStream: java.io.FileOutputStream? = null
        try {
            outputStream = atomicFile.startWrite()
            outputStream.write(output)
            outputStream.flush()
            outputStream.fd.sync()
            atomicFile.finishWrite(outputStream)
            outputStream = null
        } catch (failure: Throwable) {
            outputStream?.let { atomicFile.failWrite(it) }
            throw failure
        }
        return target
    }

    open fun readEncryptedBytes(fileName: String): ByteArray? {
        val target = resolveConfinedFile(fileName)
        val backup = File(target.path + ".bak")
        if (!target.exists() && !backup.exists()) return null

        // AtomicFile restores a previous complete file when a process died mid-write.
        // Authentication/format failures deliberately propagate to the repository so
        // corruption is recorded as a restore failure, not mistaken for an empty workspace.
        // Never trust a persisted file's reported length as an allocation size.
        // Read incrementally and stop as soon as the encrypted-file budget is exceeded.
        val payload = AtomicFile(target).openRead().use { input ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8 * 1024)
            var total = 0
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                total += count
                require(total <= MAX_ENCRYPTED_FILE_BYTES) {
                    "Encrypted storage payload exceeds the supported size limit."
                }
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        }
        require(payload.size >= 1 + 12 + 16) {
            "Encrypted storage payload is truncated."
        }
        val ivLength = payload[0].toInt() and 0xFF
        require(ivLength == 12) { "Encrypted storage IV length is invalid." }
        require(payload.size >= 1 + ivLength + 16) {
            "Encrypted storage authentication tag is missing."
        }

        val iv = payload.copyOfRange(1, 1 + ivLength)
        val cipherBytes = payload.copyOfRange(1 + ivLength, payload.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
        return cipher.doFinal(cipherBytes)
    }

    open fun writeEncryptedText(fileName: String, plainText: String): File =
        writeEncryptedBytes(fileName, plainText.toByteArray(Charsets.UTF_8))

    open fun readEncryptedText(fileName: String): String? =
        readEncryptedBytes(fileName)?.toString(Charsets.UTF_8)

    open fun deleteFile(fileName: String) {
        val target = resolveConfinedFile(fileName)
        AtomicFile(target).delete()
    }

    open fun wipeAllEncryptedFiles() {
        secureDir.listFiles()?.forEach { file ->
            if (!file.name.endsWith(".bak") && !file.name.endsWith(".new")) {
                AtomicFile(file).delete()
            }
        }
        // Remove orphaned AtomicFile recovery artefacts only as part of an explicit full wipe.
        secureDir.listFiles()?.filter {
            it.name.endsWith(".bak") || it.name.endsWith(".new")
        }?.forEach { it.delete() }
    }

    fun inspectEncryptedStorage(): Pair<Int, Long> {
        // Report the physical encrypted-storage footprint, including AtomicFile
        // recovery backups and interrupted-write temporary files.
        // Do not follow links while measuring the private storage footprint. A rogue
        // link must not cause inventory to inspect files outside this directory.
        val files = secureDir.listFiles()?.filter { !isSymbolicLink(it) && it.isFile }.orEmpty()
        return files.size to files.sumOf { it.length() }
    }

    private fun resolveConfinedFile(fileName: String): File {
        // Reject unsafe names instead of normalising them: normalisation can make two
        // distinct caller inputs resolve to the same encrypted file.
        require(fileName.length in 1..128) { "Invalid encrypted storage file name length." }
        require(fileName.matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]{0,127}"))) {
            "Encrypted storage file name contains unsupported characters."
        }
        require(fileName != "." && fileName != ".." && !fileName.endsWith(".")) {
            "Encrypted storage file name is not a valid file component."
        }
        // AtomicFile owns these suffixes for its backup and interrupted-write files.
        // A caller must never be allowed to address an artefact as an independent file.
        require(!fileName.endsWith(".bak", ignoreCase = true) &&
            !fileName.endsWith(".new", ignoreCase = true)) {
            "Encrypted storage file name uses a reserved AtomicFile suffix."
        }
        val candidate = File(secureDir, fileName)
        // AtomicFile also touches sibling .bak and .new paths. Checking only the
        // primary name leaves a write-through escape: startWrite opens .new and
        // openRead may restore .bak. Reject links at all three paths before handing
        // any path to AtomicFile, including dangling links.
        val atomicPaths = listOf(candidate, File(candidate.path + ".bak"), File(candidate.path + ".new"))
        require(atomicPaths.none(::isSymbolicLink)) {
            "Symbolic links are not valid encrypted storage targets or recovery artefacts."
        }
        val baseCanonical = secureDir.canonicalFile
        val targetCanonical = candidate.canonicalFile
        require(targetCanonical.parentFile == baseCanonical) {
            "Invalid encrypted storage path."
        }
        return candidate
    }

    /**
     * Use NIO's no-follow symbolic-link test where Android provides it (API 26+).
     * On API 24/25, use Android's API-21 lstat. Both inspect the link itself,
     * including dangling links. Reflection avoids loading API-26 NIO types on
     * older Android releases and keeps this class usable in plain JVM tests.
     */
    private fun isSymbolicLink(file: File): Boolean {
        try {
            val path = File::class.java.getMethod("toPath").invoke(file)
            val pathClass = Class.forName("java.nio.file.Path")
            return Class.forName("java.nio.file.Files")
                .getMethod("isSymbolicLink", pathClass)
                .invoke(null, path) as Boolean
        } catch (_: ClassNotFoundException) {
            // Android API 24/25 do not provide java.nio.file.
        } catch (_: NoSuchMethodException) {
            // Older Android runtimes may expose File without the NIO bridge.
        } catch (failure: ReflectiveOperationException) {
            throw IllegalStateException("Unable to inspect encrypted storage path.", failure)
        }

        try {
            val osClass = Class.forName("android.system.Os")
            val stat = osClass.getMethod("lstat", String::class.java)
                .invoke(null, file.absolutePath)
            val mode = stat.javaClass.getField("st_mode").getInt(stat)
            val constants = Class.forName("android.system.OsConstants")
            return constants.getMethod("S_ISLNK", Int::class.javaPrimitiveType)
                .invoke(null, mode) as Boolean
        } catch (failure: java.lang.reflect.InvocationTargetException) {
            val cause = failure.targetException
            if (cause.javaClass.name == "android.system.ErrnoException") {
                val errno = cause.javaClass.getField("errno").getInt(cause)
                val noEntry = Class.forName("android.system.OsConstants").getField("ENOENT").getInt(null)
                if (errno == noEntry) return false
                throw IllegalStateException("Unable to inspect encrypted storage path.", cause)
            }
            throw IllegalStateException("Unable to inspect encrypted storage path.", cause)
        } catch (failure: ReflectiveOperationException) {
            throw IllegalStateException("Unable to inspect encrypted storage path.", failure)
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }
}
