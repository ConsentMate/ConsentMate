package com.example.data.local

import android.content.Context
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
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

    open fun isKeystoreReady(): Boolean = runCatching {
        getOrCreateSecretKey()
        true
    }.getOrDefault(false)

    open fun writeEncryptedBytes(fileName: String, plainBytes: ByteArray): File {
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
        val payload = AtomicFile(target).openRead().use { it.readBytes() }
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
        // Canonical containment alone permits a symlink whose target is another file
        // inside secureDir. Reject every symlink (including dangling links) so storage
        // names cannot alias other records or redirect AtomicFile operations.
        require(!isSymbolicLink(candidate)) {
            "Symbolic links are not valid encrypted storage targets."
        }
        val baseCanonical = secureDir.canonicalFile
        val targetCanonical = candidate.canonicalFile
        require(targetCanonical.parentFile == baseCanonical) {
            "Invalid encrypted storage path."
        }
        return candidate
    }

    /**
     * Uses Android's API-21 lstat so symlink protection works on the app's API 24
     * minimum. lstat examines the link itself, including dangling symbolic links.
     */
    private fun isSymbolicLink(file: File): Boolean = try {
        OsConstants.S_ISLNK(Os.lstat(file.absolutePath).st_mode)
    } catch (failure: ErrnoException) {
        if (failure.errno == OsConstants.ENOENT) false
        else throw IllegalStateException("Unable to inspect encrypted storage path.", failure)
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
